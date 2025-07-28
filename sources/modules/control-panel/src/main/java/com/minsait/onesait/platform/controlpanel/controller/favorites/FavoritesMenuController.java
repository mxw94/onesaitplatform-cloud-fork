/*
 * Copyright Indra Soluciones Tecnologías de la Información, S.L.U.
 * 2013-2024 SPAIN
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *      http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.minsait.onesait.platform.controlpanel.controller.favorites;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.config.model.ConsoleMenu;
import com.minsait.onesait.platform.config.model.MenuFavorites;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.repository.ConsoleMenuRepository;
import com.minsait.onesait.platform.config.repository.MenuFavoritesRepository;
import com.minsait.onesait.platform.config.services.exceptions.UserServiceException;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.controlpanel.controller.consolemenu.MenuOptionDTO;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;

import edu.emory.mathcs.backport.java.util.Arrays;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/favorites")
@Slf4j
public class FavoritesMenuController {

	private final static String MAIN_URL = "/main";
	private final static String FAVORITES_URL = "favorites/show";
	private final static String SUCCESS_MESSAGE = "favorites.success";
	private final static String CHILDREN = "children";
	private final static String STATE = "state";
	private final static String CHECKED = "checked";
	private final static String ID = "id";
	private final static String APPLICATIONS = "applications";
	private final static String NAVIGATION = "navigation";
	private final static String TITLE = "title";
	private final static String ICON = "icon";
	private final static String EN = "EN";
	private final static String SUBMENU = "submenu";
	private final static String FAVORITES = "favorites";

	@Autowired
	private ConsoleMenuRepository consoleMenuRepository;

	@Autowired
	private MenuFavoritesRepository favoritesRepository;

	@Autowired
	private AppWebUtils utils;

	@Autowired
	private UserService userService;

	@Autowired
	private AppWebUtils webUtils;

	private ObjectMapper mapper = new ObjectMapper();

	@GetMapping(value = "/show", produces = "text/html")
	public String list(Model model) {
		User user = userService.getUser(utils.getUserId());
		ConsoleMenu menu = consoleMenuRepository.findByRoleType(user.getRole());
		model.addAttribute("treeOptions", buildMenuOptions(menu.getJson(), user));
		model.addAttribute("user", user);
		model.addAttribute("successMessage", webUtils.getMessage(SUCCESS_MESSAGE, SUCCESS_MESSAGE));
		return FAVORITES_URL;
	}

	@PostMapping(value = "/update")
	public @ResponseBody Map<String, String> updateFavorites(RedirectAttributes redirect, @RequestParam String data,
			@RequestParam String userId, HttpServletRequest request) {

		try {
			User user = userService.getUser(userId);
			MenuFavorites fav = favoritesRepository.findByUser(user);
			if (fav == null) {
				fav = new MenuFavorites();
				fav.setUser(userService.getUser(userId));
			}
			List<String> favorites = getMenuFavorites(mapper.readTree(data));
			fav.setFavorites(String.join(",", favorites));
			favoritesRepository.save(fav);

			String menu = webUtils.validateAndReturnJson(consoleMenuRepository.findByRoleType(user.getRole()).getJson(),
					favorites);
			utils.setSessionAttribute(request, "menu", menu);
			

			return Collections.singletonMap("url", FAVORITES_URL);

		} catch (final UserServiceException | JsonProcessingException e) {
			log.debug("Cannot update menu favorites");
			utils.addRedirectMessage(MAIN_URL, redirect);
			return Collections.singletonMap("url", MAIN_URL);

		}

	}

	private List<String> getMenuFavorites(JsonNode menuJson) {
		List<String> favorites = new ArrayList<>();
		if (menuJson.isArray()) {
			menuJson.forEach(parent -> {
				if (parent.has(CHILDREN) && !parent.get(CHILDREN).isEmpty()) {
					JsonNode children = parent.get(CHILDREN);
					children.forEach(child -> {
						if (child.get(STATE).get(CHECKED).asBoolean()) {
							favorites.add(child.get(ID).asText());
						}
					});
				} else if (parent.get(ID).asText().equals(APPLICATIONS)) {
					if (parent.get(STATE).get(CHECKED).asBoolean()) {
						favorites.add(parent.get(ID).asText());
					}
				}
			});
		}
		return favorites;
	}

	private List<MenuOptionDTO> buildMenuOptions(String json, User user) {
		List<MenuOptionDTO> options = new ArrayList<>();
		List<String> favorites = new ArrayList<>();
		MenuFavorites mFav = favoritesRepository.findByUser(user);
		if (mFav != null && mFav.getFavorites() != null) {
			favorites = Arrays.asList(mFav.getFavorites().split(","));
		}
		JsonNode menu;
		try {
			menu = mapper.readTree(json);
			if (menu.has(NAVIGATION)) {
				JsonNode nav = menu.get(NAVIGATION);
				if (nav.isArray()) {
					for (JsonNode n : nav) {
						if (!n.get(ID).asText().equals(FAVORITES) && !n.get(ID).asText().equals("divider")) {
							MenuOptionDTO parent = new MenuOptionDTO();
							List<MenuOptionDTO> children = new ArrayList<>();
							parent.setName(n.get(TITLE).get(EN).asText());
							parent.setIcon(n.get(ICON).asText());
							parent.setActive(favorites.contains(n.get(ID).asText()));
							if (n.has(ID)) {
								parent.setId(n.get(ID).asText());
							}
							JsonNode subOptions = n.get(SUBMENU);
							if (subOptions.isArray()) {
								for (JsonNode s : subOptions) {
									MenuOptionDTO child = new MenuOptionDTO();
									child.setName(s.get(TITLE).get(EN).asText());
									child.setActive(favorites.contains(s.get(ID).asText()));
									child.setId(s.get(ID).asText());
									children.add(child);
								}
								parent.setChildren(children);
							}
							options.add(parent);
						}
					}
					;
				}
			}
		} catch (JsonProcessingException e) {
			log.error("Error processing Menu JSON.", e);
		}
		return options;
	}
}
