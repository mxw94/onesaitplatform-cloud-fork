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
package com.minsait.onesait.platform.llm.flow.manager.sync;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.minsait.onesait.platform.commons.flowise.FlowiseInstanceDTO;
import com.minsait.onesait.platform.config.model.FlowiseInstance;
import com.minsait.onesait.platform.config.repository.FlowiseInstanceRepository;
import com.minsait.onesait.platform.llm.flow.service.LlmFlowManagerAdminService;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.multitenant.config.services.MultitenancyService;

import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class LlmFlowManagerSyncMonitorImpl implements LlmFlowManagerSyncMonitor, Runnable {

	@Value("${onesaitplatform.flowise.sync.monitor.interval.sec:30}")
	private int monitorInterval;
	@Value("${onesaitplatform.flowise.sync.monitor.initial.delay.sec:20}")
	private int initialSyncDelay;
	@Value("${onesaitplatform.flowise.reboot.count.monitor.sec:1800}")
	private int rebootCountWindow;
	@Value("${onesaitplatform.flowise.reboot.count.monitor.max:10}")
	private int maxRebootAmount;

	@Autowired
	private FlowiseInstanceRepository flowiseInstanceRepository;
	@Autowired
	private LlmFlowManagerAdminService flowiseManagerAdminClient;
	@Autowired
	private MultitenancyService masterUserService;

	private ScheduledExecutorService monitor;

	@Override
	public void run() {
		try {
			final List<FlowiseInstanceDTO> flowiseInstanceStatusList = flowiseManagerAdminClient
					.getAllFlowiseInstances();
			if (flowiseInstanceStatusList != null) {
				for (final FlowiseInstanceDTO flowiseInstanceStatus : flowiseInstanceStatusList) {
					final FlowiseInstance flowiseInstance = masterUserService.getAllVerticals().stream().map(v -> {
						MultitenancyContextHolder.setVerticalSchema(v.getSchema());
						return flowiseInstanceRepository.findByIdentification(flowiseInstanceStatus.getName());
					}).filter(Objects::nonNull).findFirst().orElse(null);
					analyzeDomainStatus(flowiseInstance, flowiseInstanceStatus);
				}
			} else {
				log.error("Unable to retrieve Flowise instance's statuses.");
			}
		} catch (final Exception e) {
			log.error("Unable to retrieve Flowise instance statuses. Cause = {}, message = {}", e.getCause(),
					e.getClass());
		}
	}

	private void analyzeDomainStatus(FlowiseInstance flowiseInstance, FlowiseInstanceDTO flowiseInstanceStatus) {
		if (flowiseInstance == null) {
			log.warn(
					"Flowise insntance {} not found in CDB. Request for deletion will be asked to FlowiseManagerAdminClient.",
					flowiseInstanceStatus.getName());
			flowiseManagerAdminClient.deleteFlowiseInstance(flowiseInstanceStatus);
		} else {
			// In case an instance has stopped (by not controlled
			// causes)
			if (flowiseInstanceStatus.getStatus().equals("STOP")) {
				if (!flowiseInstanceStatus.getStatus().equals(flowiseInstance.getState())) {
					flowiseInstance.setState(flowiseInstanceStatus.getStatus());
				}
			}
			flowiseInstanceRepository.saveState(flowiseInstance.getState(), flowiseInstance.getId());
		}
	}

	@Override
	public void stopMonitor() {
		if (null != monitor) {
			monitor.shutdown();
		}
	}

	@PreDestroy
	public void destroy() {
		monitor.shutdown();
	}

	@Override
	public void startMonitor() {
		monitor = Executors.newScheduledThreadPool(1);

		// Synchronize DB with the FlowEngine info on start
		final Runnable synchMF = () -> {

			try {
				flowiseManagerAdminClient.synchronizeMF(getAllCdbFlowiseInstnaces());
			} catch (final Exception e) {
				log.error("Unable to sync CDB domains with NodeRedAdmin process. Cause = {}, message = {}.",
						e.getCause(), e.getMessage());
			}
		};
		monitor.schedule(synchMF, initialSyncDelay, TimeUnit.SECONDS);

		// Schedule checking
		monitor.scheduleAtFixedRate(this, monitorInterval, monitorInterval, TimeUnit.SECONDS);
	}

	private List<FlowiseInstanceDTO> getAllCdbFlowiseInstnaces() {
		final List<FlowiseInstanceDTO> flowiseInstancesToSync = new ArrayList<>();
		masterUserService.getAllVerticals().forEach(v -> {
			MultitenancyContextHolder.setVerticalSchema(v.getSchema());
			final List<FlowiseInstance> flowiseInstnaceList = flowiseInstanceRepository.findAll();
			for (final FlowiseInstance flowiseInstance : flowiseInstnaceList) {
				final FlowiseInstanceDTO flowiseInstanceStatus = new FlowiseInstanceDTO();
				flowiseInstanceStatus.setName(flowiseInstance.getIdentification());
				flowiseInstanceStatus.setPort(flowiseInstance.getPort());
				flowiseInstanceStatus.setStatus(flowiseInstance.getState());
				flowiseInstanceStatus.setVertical(v.getSchema());
				flowiseInstanceStatus.setUser(flowiseInstance.getUser().getUserId());
				flowiseInstanceStatus.setCode(flowiseInstance.getToken());
				flowiseInstancesToSync.add(flowiseInstanceStatus);
			}
			MultitenancyContextHolder.clear();
		});
		return flowiseInstancesToSync;
	}
}
