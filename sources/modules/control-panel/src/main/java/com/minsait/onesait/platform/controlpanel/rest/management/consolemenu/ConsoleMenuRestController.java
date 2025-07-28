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
package com.minsait.onesait.platform.controlpanel.rest.management.consolemenu;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.minsait.onesait.platform.config.model.ConsoleMenu;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.menu.MenuServiceImpl;
import com.minsait.onesait.platform.config.services.user.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

@Tag(name = "Console Menu Management")
@RestController
@RequestMapping("api/consoleMenu")
public class ConsoleMenuRestController {
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private MenuServiceImpl menuService;
	
	
	private static final String MSG_ERROR_VALIDATION_SCHEMA = "The structure of json is not valid";

	
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	@Operation(summary="Get all menus")
	@GetMapping("/list")
	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=ConsoleMenu[].class))))
	public ResponseEntity<List<ConsoleMenu>> getAllConsoleMenu(){
		
		return ResponseEntity.ok(menuService.findAll());
	}
	
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	@Operation(summary="Get menu by Id")
	@GetMapping("/{id}")
	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=ConsoleMenu.class))))
	public ResponseEntity<ConsoleMenu> getConsoleMenuById(@PathVariable("id") String id){
		
		ConsoleMenu consoleMenu = menuService.findById(id).orElseGet(() -> menuService.findByRoleType(userService.getUserRoleById(id))); 

		return consoleMenu != null ? ResponseEntity.ok(consoleMenu) : ResponseEntity.notFound().build();
	}
	
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	@Operation(summary="Get menu by User")
	@GetMapping("/user")
	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=ConsoleMenu.class))))
	public ResponseEntity<Object> getConsoleMenuByUser(@RequestParam String userId){
		
		User user = userService.getUserByIdentification(userId);
		if(user == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(menuService.findByRoleType(user.getRole()));
	}
	
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	@Operation(summary="Update json schema of menu")
	@PutMapping("/update/{id}")
	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=ConsoleMenu.class))))
	public ResponseEntity<Object> updateConsoleMenu(@PathVariable("id") String id, @Parameter(description = "JsonSchema", required = true) @RequestBody String menuJson) 
			throws JsonMappingException, JsonProcessingException{
		
		ConsoleMenu consoleMenu = menuService.findById(id).orElseGet(() -> menuService.findByRoleType(userService.getUserRoleById(id))); 
		if(consoleMenu == null ) {
				return ResponseEntity.notFound().build();
		}
		try {
			if(!menuService.updateMenuJson(consoleMenu, menuJson)) {
				return ResponseEntity.badRequest().body(MSG_ERROR_VALIDATION_SCHEMA);
			}
			ConsoleMenu opt = menuService.findById(consoleMenu.getId()).orElse(null); 

			return opt != null ? ResponseEntity.ok(opt) : ResponseEntity.notFound().build(); 

		} catch (final RuntimeException e) {
			return ResponseEntity.badRequest().build();
		}
	}
	
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	@Operation(summary="Rollback jsonSchema")
	@PostMapping(value = "/rollback/{menuId}")
	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=String.class))))
	public ResponseEntity<String> rollbackMenu(@PathVariable("menuId") String menuId) throws ClassNotFoundException, IOException {

		ConsoleMenu consoleMenu = menuService.findById(menuId).orElseGet(() -> menuService.findByRoleType(userService.getUserRoleById(menuId))); 
		if(consoleMenu == null ) {
				return ResponseEntity.notFound().build();
		}
		ConsoleMenu originalMenu = menuService.rollbackMenu(consoleMenu);
		
		return ResponseEntity.ok(originalMenu.getJson());
	
	}
	

}
