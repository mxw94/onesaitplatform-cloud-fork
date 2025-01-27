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
package com.minsait.onesait.platform.config.services.digitaltwin.device;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.minsait.onesait.platform.config.model.DigitalTwin;
import com.minsait.onesait.platform.config.model.DigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.repository.DigitalTwinRepository;
import com.minsait.onesait.platform.config.repository.DigitalTwinRepositoryPageable;
import com.minsait.onesait.platform.config.repository.DigitalTwinTemplateRepository;
import com.minsait.onesait.platform.config.services.digitaltwin.device.dto.DigitalTwinDTO;
import com.minsait.onesait.platform.config.services.exceptions.DigitalTwinServiceException;
import com.minsait.onesait.platform.config.services.exceptions.OPResourceServiceException;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.config.services.project.ProjectService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.multitenant.config.model.MasterDigitalTwinDeviceToken;
import com.minsait.onesait.platform.multitenant.config.repository.MasterDigitalTwinDeviceTokenRepository;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DigitalTwinServiceImpl implements DigitalTwinService {

	@Autowired
	private DigitalTwinRepository digitalTwinRepo;

	@Autowired
	private DigitalTwinTemplateRepository digitalTwinTemplateRepo;

	@Autowired
	private DigitalTwinRepositoryPageable digitalTwinRepositoryPageable;

	@Autowired
	private UserService userService;

	@Autowired
	@Lazy
	private OPResourceService resourceService;

	@Autowired
	ProjectService projectService;

	@Autowired
	private MasterDigitalTwinDeviceTokenRepository masterTokenRepository;

	@Override
	public List<String> getAllIdentifications() {
		final List<DigitalTwin> digitalDevices = digitalTwinRepo.findAllByOrderByIdentificationAsc();
		final List<String> identifications = new ArrayList<>();
		for (final DigitalTwin device : digitalDevices) {
			identifications.add(device.getIdentification());
		}
		return identifications;
	}

	@Override
	public List<DigitalTwin> getAll() {
		return digitalTwinRepo.findAll();
	}

	@Override
	public List<String> getAllDigitalTwinTemplateNames(String userId) {
		final User user = userService.getUser(userId);
		if (userService.isUserAdministrator(user)) {
			return digitalTwinTemplateRepo.findAllIdentifications();
		} else {
			List<DigitalTwinTemplate> templates = digitalTwinTemplateRepo.findByUserAndIsPublic(user);
			Set<DigitalTwinTemplate> dtSharedProj = projectService.getResourcesForUserOfType(userId,
					DigitalTwinTemplate.class);
			templates.addAll(dtSharedProj);
			return templates.stream().map(DigitalTwinTemplate::getIdentification).distinct()
					.collect(Collectors.toList());
		}
	}

	@Override
	public String generateToken() {
		return UUID.randomUUID().toString().replaceAll("-", "");
	}

	@Override
	public String getLogicFromTemplate(String templateId) {
		final DigitalTwinTemplate digitalTwinTemplate = digitalTwinTemplateRepo.findByIdentification(templateId);
		if (digitalTwinTemplate != null) {
			final String logic = digitalTwinTemplate.getLogic();
			if (logic != null) {
				return logic;
			} else {
				log.error("Error, logic not found for Digital Twin Template: " + templateId);
				return null;
			}
		} else {
			log.error("Error, Digital Twin Template not found: " + templateId);
			return null;
		}

	}

	@Override
	public void createDigitalTwin(DigitalTwin digitalTwin, HttpServletRequest httpServletRequest) {

		try {
			final String type = httpServletRequest.getParameter("typeSelected").trim();
			final String ipv6 = httpServletRequest.getParameter("ipv6Selected").trim();
			final String ispublic = httpServletRequest.getParameter("publicSelected").trim();
			if (type != null && type != "") {
				final DigitalTwinTemplate digitalTwinType = digitalTwinTemplateRepo.findByIdentification(type);
				if (digitalTwinType == null) {
					log.error("Digital Twin Template : " + type + "doesn't exist.");
					return;
				}
				String thingDesc = buildThingDescription(digitalTwinType.getThingModel());
				digitalTwin.setThingDescription(thingDesc);
				digitalTwin.setIp("");
				final User user = userService.getUser(digitalTwin.getUser().getUserId());
				if (user != null) {
					digitalTwin.setUser(user);
					digitalTwin.setIpv6(Boolean.valueOf(ipv6));
					digitalTwin.setTemplateId(digitalTwinType);
					digitalTwin.setPublic(Boolean.valueOf(ispublic));
					digitalTwinRepo.save(digitalTwin);
				} else {
					log.error("Invalid user");
					return;
				}
			} else {
				log.error("Invalid Digital Twin Template.");
				return;
			}
		} catch (final Exception e) {
			throw new DigitalTwinServiceException("Problems creating the digital twin device", e);
		}
	}

	@Override
	public void createDigitalTwin(DigitalTwin digitalTwin) {
		try {
			final DigitalTwinTemplate digitalTwinType = digitalTwin.getTemplateId();
			String thingDesc = buildThingDescription(digitalTwinType.getThingModel());
			digitalTwin.setThingDescription(thingDesc);

			digitalTwinRepo.save(digitalTwin);
		} catch (final Exception e) {
			throw new DigitalTwinServiceException("Problems creating the digital twin device", e);
		}
	}

	private String buildThingDescription(String thingModel) {
		ObjectMapper mapper = new ObjectMapper();
		try {
			JsonNode tm = mapper.readTree(thingModel);
			ObjectNode otm = (ObjectNode) tm;
			otm.remove("@type");
			ObjectNode securityDefinitions = otm.putObject("securityDefinitions");
			ObjectNode apikey = securityDefinitions.putObject("apikey");
			apikey.put("scheme", "apikey");
			apikey.put("in", "header");
			apikey.put("name", "X-OP-APIKey");
			otm.put("security", "apikey");

			return mapper.writeValueAsString(otm);

		} catch (Exception e) {
			log.error("Error building thing description for DigitalTwin. ", e);
			return null;
		}
	}

	@Override
	public void getDigitalTwinToUpdate(Model model, String id) {
		final DigitalTwin digitalTwinDevice = digitalTwinRepo.findById(id).orElse(null);
		if (digitalTwinDevice != null) {
			model.addAttribute("digitaltwindevice", digitalTwinDevice);
			boolean locationValue = true;
			if (digitalTwinDevice.getLatitude().isBlank() || digitalTwinDevice.getLongitude().isBlank()) {
				locationValue = false;
			}
			model.addAttribute("location", locationValue);
			model.addAttribute("logic", digitalTwinDevice.getTemplateId().getLogic());
			model.addAttribute("typeDigital", digitalTwinDevice.getTemplateId().getIdentification());
		} else {
			log.error("DigitalTwin with id:" + id + ", not found.");
		}
	}

	@Override
	public DigitalTwin getDigitalTwinById(String id) {
		return digitalTwinRepo.findById(id).orElse(null);
	}

	@Override
	@Transactional
	public void updateDigitalTwin(DigitalTwin digitalTwin, HttpServletRequest httpServletRequest) {
		// Update DigitalTwinDevice
		digitalTwinRepo.findById(digitalTwin.getId()).ifPresent(digitalTwinDeviceDb -> {
			final User user = digitalTwinDeviceDb.getUser();
			final String id = digitalTwinDeviceDb.getId();
			digitalTwin.setUser(user);
			digitalTwin.setId(id);
			digitalTwinTemplateRepo.deleteById(digitalTwinDeviceDb.getId());
			createDigitalTwin(digitalTwin, httpServletRequest);
		});

	}

	@Override
	@Transactional
	public void updateDigitalTwin(DigitalTwin digitalTwin) {
		// Update DigitalTwinDevice
		digitalTwinRepo.findById(digitalTwin.getId()).ifPresent(digitalTwinDeviceDb -> {
			final User user = digitalTwinDeviceDb.getUser();
			final String id = digitalTwinDeviceDb.getId();
			digitalTwin.setUser(user);
			digitalTwin.setId(id);
			digitalTwinTemplateRepo.deleteById(digitalTwinDeviceDb.getId());
			createDigitalTwin(digitalTwin);
		});

	}

	@Override
	public void deleteDigitalTwin(DigitalTwin digitalTwin) {
		if (resourceService.isResourceSharedInAnyProject(digitalTwin))
			throw new OPResourceServiceException(
					"This DigitalTwinDevice is shared within a Project, revoke access from project prior to deleting");
		final DigitalTwinTemplate template = digitalTwin.getTemplateId();
		template.getDigitalTwins().remove(digitalTwin);
		digitalTwinTemplateRepo.save(template);
		digitalTwinRepo.deleteById(digitalTwin.getId());
	}

	@Override
	public void deleteDigitalTwinById(String userId, String id) {

		List<DigitalTwin> lDtwinsByIdentification = this.getAllByUserIdAndIdentification(userId, id);
		Optional<DigitalTwin> optDigitalTwinById = this.getByUserIdAndId(userId, id);

		lDtwinsByIdentification.forEach(dt -> {
			this.deleteDigitalTwin(null);
		});

		if (optDigitalTwinById.isPresent()) {
			this.deleteDigitalTwin(optDigitalTwinById.get());
		}

	}

	@Override
	public List<String> getDigitalTwinByTemplateId(String typeId) {
		return digitalTwinRepo.findNamesByTemplateId(digitalTwinTemplateRepo.findByIdentification(typeId));
	}

	@Override
	public List<DigitalTwin> getAllDigitalTwinByTemplateId(String templateId) {
		return digitalTwinRepo.findByTemplateId(digitalTwinTemplateRepo.findByIdentification(templateId));
	}

	@Override
	public List<DigitalTwin> getAllDigitalTwinByUserAndTemplateId(String userId, String templateId) {
		final User user = userService.getUser(userId);

		final Optional<DigitalTwinTemplate> digitalTwinTemplate = digitalTwinTemplateRepo.findById(templateId);

		if (digitalTwinTemplate.isEmpty()) {
			return new ArrayList<DigitalTwin>();
		}

		if (userService.isUserAdministrator(user)) {
			return digitalTwinRepo.findAllByTemplateId(digitalTwinTemplate.get());
		} else {
			return digitalTwinRepo.findAllByUserAndTypeId(user, digitalTwinTemplate.get());
		}
	}

	@Override
	public List<DigitalTwin> getAllDigitalTwinByUserAndTemplateIdentificatoin(String userId,
			String templateIdentification) {
		final User user = userService.getUser(userId);

		final DigitalTwinTemplate digitalTwinTemplate = digitalTwinTemplateRepo
				.findByIdentification(templateIdentification);

		if (digitalTwinTemplate == null) {
			return new ArrayList<DigitalTwin>();
		}

		if (userService.isUserAdministrator(user)) {
			return digitalTwinRepo.findAllByTemplateId(digitalTwinTemplate);
		} else {
			return digitalTwinRepo.findAllByUserAndTypeId(user, digitalTwinTemplate);
		}
	}

	@Override
	public List<String> getDigitalTwinIdsByUser(String userId) {
		final User user = userService.getUser(userId);
		if (userService.isUserAdministrator(user)) {
			return digitalTwinRepo.findAllIds();
		} else {
			return digitalTwinRepo.findIdsByUser(userService.getUser(userId));
		}

	}

	@Override
	public List<String> getDigitalTwinIdsByUserAndTemplateId(String userId, String templateId) {
		final User user = userService.getUser(userId);
		if (userService.isUserAdministrator(user)) {
			return digitalTwinRepo.findIdsByTemplateId(digitalTwinTemplateRepo.findByIdentification(templateId));
		} else {
			return digitalTwinRepo.findIdsByUserAndTypeId(user,
					digitalTwinTemplateRepo.findByIdentification(templateId));
		}
	}

	@Override
	public DigitalTwin getDigitalTwinbyName(String name) {
		return digitalTwinRepo.findByIdentification(name);
	}

	@Override
	public Integer getNumOfByTemplateId(String template) {
		final DigitalTwinTemplate digitalTwinTemplate = digitalTwinTemplateRepo.findByIdentification(template);
		if (digitalTwinTemplate != null) {
			return digitalTwinRepo.findByTemplateId(digitalTwinTemplate).size();
		} else {
			return 0;
		}
	}

	@Override
	public List<DigitalTwin> getAllByUserId(String userId) {
		final User user = userService.getUser(userId);
		if (userService.isUserAdministrator(user)) {
			return digitalTwinRepo.findAll();
		} else {
			return digitalTwinRepo.findByUserAndIsPublic(user);
		}

	}

	@Override
	public List<DigitalTwinDTO> getAllByUserIdPageable(User user, String identification, String filter,
			String columName, String order, Integer page, Integer limit) {

		int offset = page;
		if (page != 0) {
			offset = (page / limit);
		}

		List<DigitalTwin> lDts;
		if (userService.isUserAdministrator(user)) {
			if(columName.equals("templateId")) {
				lDts = digitalTwinRepositoryPageable.findDigitalTwinByIdentificationLikeLikePageable(identification.toLowerCase(), filter.toLowerCase(),
						PageRequest.of(offset, limit, Sort.by(Direction.fromString(order.toUpperCase()), "templateId.identification")));
			}else {
				lDts = digitalTwinRepositoryPageable.findDigitalTwinByIdentificationLikeLikePageable(identification.toLowerCase(), filter.toLowerCase(),
						PageRequest.of(offset, limit, Sort.by(Direction.fromString(order.toUpperCase()), columName)));
			}
		} else {
			if(columName.equals("templateId")) {
				lDts = digitalTwinRepositoryPageable.findDigitalTwinByIdentificationLikeLikePageable(identification.toLowerCase(), filter.toLowerCase(),
						PageRequest.of(offset, limit, Sort.by(Direction.fromString(order.toUpperCase()), "templateId.identification")));
			}else {
				lDts = digitalTwinRepositoryPageable.findDigitalTwinByUserByIdentificationLikeLikePageable(user,
						identification.toLowerCase(), filter.toLowerCase(), PageRequest.of(offset, limit, Sort.by(Direction.fromString(order.toUpperCase()), columName)));
			}
		}

		List<DigitalTwinDTO> toReturn = lDts.stream()
				.map(dt -> new DigitalTwinDTO(dt.getId(), dt.getIdentification(),
						dt.getTemplateId().getIdentification(), dt.getCreatedAt(), dt.getUpdatedAt(), dt.isPublic(),
						dt.getUser()))
				.collect(Collectors.toList());

		return toReturn;

	}

	public int countAllByUserId(String userId, String filter) {
		Integer numDigitalTwins = 0;

		final User sessionUser = userService.getUser(userId);
		try {
			if (userService.isUserAdministrator(sessionUser)) {

				numDigitalTwins = digitalTwinRepositoryPageable.countAll();

			} else {
				numDigitalTwins = digitalTwinRepositoryPageable.countByUserAndIsPublic(sessionUser);
			}
		} catch (final Exception e) {
			log.error(e.getMessage());
		}
		return numDigitalTwins;

	}

	@Override
	public List<DigitalTwin> getAllByUserIdAndIdentification(String userId, String identification) {
		final User user = userService.getUser(userId);
		if (userService.isUserAdministrator(user)) {
			return digitalTwinRepo.findByIdentificationContaining(identification);
		} else {
			return digitalTwinRepo.findByUserAndIsPublicTrueAndIdentificationLike(user, identification);
		}

	}

	@Override
	public Optional<DigitalTwin> getByUserIdAndId(String userId, String id) {
		final User user = userService.getUser(userId);
		if (userService.isUserAdministrator(user)) {
			return digitalTwinRepo.findById(id);
		} else {
			return digitalTwinRepo.findByUserAndIsPublicTrueAndId(user, id);
		}

	}

	@Override
	public boolean hasUserEditAccess(String id, String userId) {
		final User user = userService.getUser(userId);
		final OPResource resource = resourceService.getResourceById(id);

		boolean isPublicResource = false;
		if (resource instanceof DigitalTwin) {
			DigitalTwin digitalTwin = (DigitalTwin) resource;
			isPublicResource = digitalTwin.isPublic();
		} else if (resource instanceof DigitalTwinTemplate) {
			DigitalTwinTemplate digitalTwinTemplate = (DigitalTwinTemplate) resource;
			isPublicResource = digitalTwinTemplate.isPublic();
		}

		if (resource.getUser().equals(user) || userService.isUserAdministrator(user) || isPublicResource)
			return true;
		else
			return resourceService.hasAccess(userId, id, ResourceAccessType.MANAGE);
	}

	@Override
	public boolean hasUserAccess(String id, String userId) {
		final User user = userService.getUser(userId);
		final OPResource resource = resourceService.getResourceById(id);
		if (resource.getUser().equals(user) || userService.isUserAdministrator(user))
			return true;
		else
			return resourceService.hasAccess(userId, id, ResourceAccessType.VIEW);
	}

	@Override
	public DigitalTwin getDigitalTwinbyName(String apiKey, String name) {
		final Optional<MasterDigitalTwinDeviceToken> token = Optional
				.ofNullable(masterTokenRepository.findByTokenName(apiKey));
		token.ifPresent(t -> {
			MultitenancyContextHolder.setTenantName(t.getTenant());
			MultitenancyContextHolder.setVerticalSchema(t.getVerticalSchema());
		});
		return digitalTwinRepo.findByIdentification(name);
	}

	@Override
	public DigitalTwin save(DigitalTwin digitalTwin) {
		return digitalTwinRepo.save(digitalTwin);
	}

}
