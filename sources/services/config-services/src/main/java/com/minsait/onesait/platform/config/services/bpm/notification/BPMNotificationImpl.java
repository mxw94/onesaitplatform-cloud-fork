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
package com.minsait.onesait.platform.config.services.bpm.notification;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.minsait.onesait.platform.config.model.BpmNotification;
import com.minsait.onesait.platform.config.model.Ontology;
import com.minsait.onesait.platform.config.repository.BpmNotificationRepository;
import com.minsait.onesait.platform.config.repository.OntologyRepository;

@Service
public class BPMNotificationImpl implements BPMNotificationService {

	@Autowired
	BpmNotificationRepository notificationRepo;

	@Autowired
	OntologyRepository ontologyRepository;

	@Override
	public void createNotification(Ontology ontology, JsonNode bpmNotifications) {
		if (bpmNotifications.isArray()) {
			for (final JsonNode notification : bpmNotifications) {
				BpmNotification n = new BpmNotification();
				n.setMessageId(notification.get("messageId").asText());
				n.setProcessId(notification.get("processId").asText());
				n.setMessageName(notification.get("messageName").asText());
				n.setProcessName(notification.get("processName").asText());
				n.setOntology(ontology);
				notificationRepo.save(n);
			}
		}
	}

	@Override
	public void deleteNotificationsByOntology(Ontology ontology) {
		List<BpmNotification> notifications = notificationRepo.findByOntology(ontology);
		for (BpmNotification n : notifications) {
			notificationRepo.delete(n);
		}
	}

	@Override
	public List<BpmNotification> getNotificationsByOntology(Ontology ontology) {
		return notificationRepo.findByOntology(ontology);
	}

}
