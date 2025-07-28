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

import org.eclipse.persistence.config.SessionCustomizer;
import org.eclipse.persistence.descriptors.DescriptorEvent;
import org.eclipse.persistence.descriptors.DescriptorEventAdapter;
import org.eclipse.persistence.sessions.Session;

public class GlobalDescriptorEventCustomizer implements SessionCustomizer {

	private static final String CONFIG_MODEL_PACKAGE = "com.minsait.onesait.platform.config";

	@Override
	public void customize(Session session) {

		session.getDescriptors().values().forEach(d -> {
			d.getEventManager().addListener(new DescriptorEventAdapter() {

				@Override
				public void postUpdate(DescriptorEvent event) {
					final Object entity = event.getObject();
					if (entity.getClass().getName().startsWith(CONFIG_MODEL_PACKAGE)) {
						HazelcastSessionListener.publishStatic(entity);
					}
				}

				@Override
				public void postDelete(DescriptorEvent event) {
					final Object entity = event.getObject();
					if (entity.getClass().getName().startsWith(CONFIG_MODEL_PACKAGE)) {
						HazelcastSessionListener.publishStatic(entity);
					}
				}
			});
		});
	}
}
