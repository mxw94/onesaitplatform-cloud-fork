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
package com.minsait.onesait.platform.config.services.flowise;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.minsait.onesait.platform.config.model.FlowiseInstance;
import com.minsait.onesait.platform.config.model.FlowiseInstance.State;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.repository.FlowiseInstanceRepository;
import com.minsait.onesait.platform.config.services.exceptions.FlowiseInstanceServiceException;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.config.services.usertoken.UserTokenService;
import com.minsait.onesait.platform.multitenant.config.services.MultitenancyService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class FlowiseInstanceServiceImp implements FlowiseInstanceService {
	
	@Value("${onesaitplatform.flowise.launcher.port.instance.min:28000}")
	private int flowiseInstancePortMin;
	@Value("${onesaitplatform.flowise.launcher.port.instance.max:28100}")
	private int flowiseInstancePortMax;
	@Value("${onesaitplatform.flowise.data.path:/data/flowise/}")
	private String homeBase;

	@Autowired
	private FlowiseInstanceRepository flowiseInstanceRepository;
	@Autowired
	@Lazy
	private OPResourceService resourceService;
	@Autowired
	private UserService userService;
	@Autowired
	private MultitenancyService multitenancyService;
	@Autowired
	private UserTokenService userToketnService;
	
	@Override
	public List<FlowiseInstance> getFlowiseInstanceByUser(User user) {
		if (user.isAdmin()) {
			return flowiseInstanceRepository.findAll();
		}
		final List<FlowiseInstance> instances = flowiseInstanceRepository.findByUserAndPermissions(user);
		instances.addAll(resourceService.getResourcesForUser(user.getUserId(), FlowiseInstance.class));
		// remove duplicate instances
		Set<FlowiseInstance> nodups = new HashSet<FlowiseInstance>();
		nodups.addAll(instances);
		instances.clear();
		instances.addAll(nodups);
		return instances;
	}

	@Override
	public FlowiseInstance getFlowiseInstanceByIdentification(String identification) {
		return flowiseInstanceRepository.findByIdentification(identification);
	}

	@Override
	public void deleteFlowiseInstancesForUser(String identification, User user) {
		final FlowiseInstance instance = flowiseInstanceRepository.findByUserAndIdentification(user, identification);
		flowiseInstanceRepository.delete(instance);
	}

	@Override
	public void deleteFlowiseInstance(String identification) {
		final FlowiseInstance instance = flowiseInstanceRepository.findByIdentification(identification);
		flowiseInstanceRepository.delete(instance);
	}

	@Override
	public FlowiseInstance createFlowiseInstance(String identification, User user) {
		// validate against global definitions (multitenancy)
		if (multitenancyService.getFlowiseInstanceByIdentification(identification) != null) {
			if (log.isDebugEnabled()) {
				log.debug("Flowise instance {} already exist.", identification);
			}
			throw new FlowiseInstanceServiceException("The requested Flowise instance already exists in CDB");
		}

		final FlowiseInstance instance= new FlowiseInstance();
		instance.setIdentification(identification);
		instance.setState(State.STOP.name());
		instance.setUser(user);
		instance.setHome(homeBase + user.getUserId());
		// Check free instance ports
		final List<Integer> usedInstancePorts = multitenancyService.getAllFlowiseInstancePorts();
		Integer selectedPort = flowiseInstancePortMin;
		boolean portFound = false;
		while (selectedPort <= flowiseInstancePortMax && !portFound) {
			if (!usedInstancePorts.contains(selectedPort)) {
				portFound = true;
			} else {
				selectedPort++;
			}
		}
		if (!portFound) {
			log.error("No port available found for instance = {}.", identification);
			throw new FlowiseInstanceServiceException("No port available found for instance " + identification);
		}
		instance.setPort(selectedPort);
		instance.setToken(userToketnService.getToken(user).getToken());
		flowiseInstanceRepository.save(instance);
		return instance;
	}

	@Override
	public boolean flowiseInstanceExists(FlowiseInstance instance) {
		return flowiseInstanceRepository.findByUserAndIdentification(instance.getUser(),
				instance.getIdentification()) != null;
	}

	@Override
	public void updateFlowiseInstance(FlowiseInstance instance) {
		if (!flowiseInstanceExists(instance)) {
			log.error("Instance not found for identification = {}.", instance.getIdentification());
			throw new FlowiseInstanceServiceException("Instance " + instance.getIdentification() + " not found.");
		} else {
			flowiseInstanceRepository.save(instance);
		}
	}

	@Override
	public boolean flowiseInstanceIdentificationExists(String instanceIdentification) {
		return flowiseInstanceRepository.findByIdentification(instanceIdentification) != null;
	}

	@Override
	public FlowiseInstance getFlowiseInstanceById(String id) {
		return flowiseInstanceRepository.findById(id).orElse(null);
	}

	@Override
	public boolean hasUserManageAccess(String id, String userId) {
		final Optional<FlowiseInstance> opt = flowiseInstanceRepository.findById(id);
		if (!opt.isPresent()) {
			return false;
		}
		final FlowiseInstance instance = opt.get();
		if (instance.getUser().getUserId().equals(userId)) {
			return true;
		} else if (userService.getUser(userId).isAdmin()) {
			return true;
		} else {
			return resourceService.hasAccess(userId, id, ResourceAccessType.MANAGE);
		}
	}

	@Override
	public boolean hasUserViewAccess(String id, String userId) {
		final Optional<FlowiseInstance> opt = flowiseInstanceRepository.findById(id);
		if (!opt.isPresent()) {
			return false;
		}
		final FlowiseInstance instance = opt.get();
		if (instance.getUser().getUserId().equals(userId)) {
			return true;
		} else if (userService.getUser(userId).isAdmin()) {
			return true;
		} else {
			return resourceService.hasAccess(userId, id, ResourceAccessType.VIEW);
		}
	}

}
