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

import java.lang.reflect.Field;

import jakarta.persistence.Id;

public class HazelcastSessionListener {

	private static volatile EntityChangePublisher publisher;

	public static void setPublisher(EntityChangePublisher pub) {
		publisher = pub;
	}

	private static EntityChangePublisher getPublisher() {
		return publisher;
	}

	public static void publishStatic(Object entity) {
		final EntityChangePublisher pub = getPublisher();
		if (pub == null || entity == null) {
			return;
		}

		final String className = entity.getClass().getName();
		final String id = getEntityId(entity);

		if (id != null) {
			pub.publish(className, id);
		}
	}

	private static String getEntityId(Object entity) {
		Class<?> clazz = entity.getClass();
		while (clazz != null && clazz != Object.class) {
			for (final Field f : clazz.getDeclaredFields()) {
				if (f.isAnnotationPresent(Id.class)) {
					f.setAccessible(true);
					try {
						return String.valueOf(f.get(entity));
					} catch (final IllegalAccessException e) {
						return null;
					}
				}
			}
			clazz = clazz.getSuperclass();
		}
		return null;
	}

}
