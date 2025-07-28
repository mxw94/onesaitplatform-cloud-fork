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
package com.minsait.onesait.platform.bpm.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class CustomExpressionLanguage {

	@Getter
	@Setter
	private static String propertiesPath;

	@Getter
	@Setter
	private static Properties properties = new Properties();

	public static String getVar(String propertyName) throws IOException {

		String prop = properties.getProperty(propertyName);
		if (prop == null) {
			log.error("Property not found for key: {}", propertyName);
			throw new NullPointerException("Property '" + propertyName + "' not found or is null.");
		}
		return prop;

	}

	public static void loadProperties() {
		Path path = Paths.get(propertiesPath);
		try (InputStream inputStream = Files.newInputStream(path)) {

			properties.load(inputStream);

		} catch (IOException e) {
			log.error("Error reading properties from {}", propertiesPath, e);
		}
	}

}
