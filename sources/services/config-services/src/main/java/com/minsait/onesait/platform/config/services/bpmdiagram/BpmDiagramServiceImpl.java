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
package com.minsait.onesait.platform.config.services.bpmdiagram;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minsait.onesait.platform.config.model.BPMTenant;
import com.minsait.onesait.platform.config.model.BpmDiagram;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.Role;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.repository.BPMTenantRepository;
import com.minsait.onesait.platform.config.repository.BpmDiagramRepository;
import com.minsait.onesait.platform.config.repository.UserRepository;
import com.minsait.onesait.platform.config.services.exceptions.BPMServiceException;
import com.minsait.onesait.platform.config.services.exceptions.FormServiceException;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.config.services.user.UserService;
@Service
public class BpmDiagramServiceImpl implements BpmDiagramService {

	@Autowired
	private BpmDiagramRepository bpmDiagramRepository;

	@Autowired
	private UserService userService;
	@Autowired
	private BPMTenantRepository bpmTenantRepository;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private OPResourceService resourceService;

	/*
	 * @Override public boolean hasUserAccess(String userId, String bpmId,
	 * ResourceAccessType accessType) { final Form form = this.getDBForm(formId);
	 * final User u = userService.getUser(userId); if (form != null && u != null) {
	 * return form.getUser().getUserId().equals(userId) ||
	 * u.getRole().getId().equals(Role.Type.ROLE_ADMINISTRATOR.name()) ||
	 * resourceService.hasAccess(userId, form.getId(), accessType); } return false;
	 * }
	 */

	@Override
	@Transactional
	public BpmDiagram create(BpmDiagramCreateDTO bpmDiagramData, String userId) {
		if (bpmDiagramRepository.existsByIdentification(bpmDiagramData.getIdentification())) {
			throw new BPMServiceException("Bpm with that identification already exists");
		}

		final User u = new User();
		u.setUserId(userId);
		final BpmDiagram f = new BpmDiagram();
		f.setUser(u);
		f.setIdentification(bpmDiagramData.getIdentification());
		f.setDescription(bpmDiagramData.getDescription());
		f.setXmlSchema(bpmDiagramData.getXmlSchema());
		f.setType(bpmDiagramData.getType());
		final BpmDiagram savedBpmDiagram = bpmDiagramRepository.saveAndFlush(f);

		final String createdId = savedBpmDiagram.getId();

		savedBpmDiagram.setId(createdId);
		return savedBpmDiagram;
	}

	@Override
	public List<BpmDiagramDTO> getBpms(String userId) {

		final User u = userService.getUser(userId);
		if (u != null) {

			if (u.getRole().getId().equals(Role.Type.ROLE_ADMINISTRATOR.name())) {
				return bpmDiagramRepository.findAll().stream().map(f -> mapToBpmDiagramDTO(f))
						.collect(Collectors.toList());
			} else {
				return bpmDiagramRepository.findByUser(u).stream().map(f -> mapToBpmDiagramDTO(f))
						.collect(Collectors.toList());
			}
		}
		return null;
	}

	private BpmDiagramDTO mapToBpmDiagramDTO(BpmDiagram f) {
		final User user = f.getUser();
		final String createdAt = formatDateString(f.getCreatedAt());
		final String updatedAt = formatDateString(f.getUpdatedAt());

		return BpmDiagramDTO.builder().id(f.getId()).userId(user != null ? user.getUserId() : null)
				.identification(f.getIdentification()).xmlSchema(f.getXmlSchema()).dateCreated(createdAt)
				.dateUpdated(updatedAt).description(f.getDescription()).type(f.getType()).processId(f.getProcessId())
				.build();
	}

	private String formatDateString(Date date) {
		if (date != null) {
			final String pattern = "dd-MM-yyyy";
			final DateFormat df = new SimpleDateFormat(pattern);
			return df.format(date);
		}
		return null;
	}

	@Override
	public List<BPMTenant> getTenantsForUser(String userId) {
		return bpmTenantRepository.findAll();

	}

	@Override
	public BpmDiagramDTO getBpmById(String id) {

		final Optional<BpmDiagram> f = bpmDiagramRepository.findById(id);
		if (f.isPresent()) {
			return BpmDiagramDTO.builder().id(f.get().getId()).userId(f.get().getUserJson())
					.identification(f.get().getIdentification()).xmlSchema(f.get().getXmlSchema()).processId(f.get().getProcessId())
					.dateCreated(f.get().getCreatedAt()).dateUpdated(f.get().getUpdatedAt())
					.description(f.get().getDescription()).build();

		}
		return null;
	}

	@Override
	public void deleteBpm(String id, String userId) {

		if (hasUserEditPermission(bpmDiagramRepository.findById(id).orElse(null), userId)) {
			final Optional<BpmDiagram> f = bpmDiagramRepository.findById(id);
			if (f != null) {
				if (resourceService.isResourceSharedInAnyProject(f.get())) {
					throw new FormServiceException(FormServiceException.ErrorType.NOT_FOUND,
							"This BPM Diagram is shared within a Project, revoke access from project prior to deleting");
				}
				bpmDiagramRepository.deleteById(f.get().getId());
			}
		}

	}

	@Override
	public BpmDiagram updateBpm(BpmDiagramCreateDTO bpmdiagram, String id, String userId) {

		final User u = userService.getUser(userId);
		final BpmDiagram f = bpmDiagramRepository.findById(id).orElse(null);

		if (hasUserEditPermission(f, userId)) {
			f.setXmlSchema(bpmdiagram.getXmlSchema());
			f.setIdentification(bpmdiagram.getIdentification());
			f.setDescription(bpmdiagram.getDescription());
			f.setId(id);
			bpmDiagramRepository.save(f);
			return f;
		} else {
			throw new FormServiceException(FormServiceException.ErrorType.NOT_FOUND,
					"Cannot update form that does not exist");
		}

	}

	@Override
	public Boolean updateBpmProcessId(String diagramId, String processId, User u) {

		final BpmDiagram f = bpmDiagramRepository.findById(diagramId).orElse(null);

		if (hasUserEditPermission(f, u.getUserId())) {
			f.setProcessId(processId);
			bpmDiagramRepository.save(f);
			return true;
		} else {
			throw new FormServiceException(FormServiceException.ErrorType.NOT_FOUND,
					"Cannot update bpm that does not exist");
		}

	}

	public boolean hasUserEditPermission(BpmDiagram f, String userId) {
		final User user = userRepository.findByUserId(userId);
		if (user.isAdmin()) {
			return true;
		} else {
			return f != null && (f.getUser().getUserId().equals(userId)
					|| resourceService.hasAccess(userId, f.getId(), ResourceAccessType.MANAGE));
		}
	}

}
