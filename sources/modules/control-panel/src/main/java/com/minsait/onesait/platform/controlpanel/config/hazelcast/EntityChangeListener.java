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
package com.minsait.onesait.platform.controlpanel.config.hazelcast;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import com.hazelcast.topic.ITopic;
import com.hazelcast.topic.Message;
import com.hazelcast.topic.MessageListener;

import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManagerFactory;
import lombok.extern.slf4j.Slf4j;

@Component
@Lazy(false)
@Slf4j
public class EntityChangeListener implements MessageListener<String> {

	@Autowired
	private EntityManagerFactory emf;

	@Autowired
	@Qualifier("entityChangedTopic")
	private ITopic<String> topic;

	@PostConstruct
	public void subscribe() {
		topic.addMessageListener(this);
	}

	@Override
	public void onMessage(Message<String> message) {
		final String[] parts = message.getMessageObject().split(":");
		if (parts.length != 2) {
			return;
		}

		final String className = parts[0];
		final String id = parts[1];

		try {
			emf.getCache().evict(Class.forName(className), id);
		} catch (final ClassNotFoundException e) {
			log.warn("Error al invalidar caché, clase no encontrada: {}", className, e);
		} catch (final Exception e) {
			log.error("Error al invalidar caché para {} con ID {}: {}", className, id, e.getMessage(), e);
		}
	}
}
