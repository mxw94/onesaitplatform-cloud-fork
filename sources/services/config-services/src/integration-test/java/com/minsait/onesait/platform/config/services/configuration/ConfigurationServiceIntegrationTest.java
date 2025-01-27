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
package com.minsait.onesait.platform.config.services.configuration;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.StringReader;
import java.io.Writer;
import java.util.HashMap;

import org.junit.Assert;
import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.experimental.categories.Category;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import com.github.mustachejava.DefaultMustacheFactory;
import com.github.mustachejava.Mustache;
import com.github.mustachejava.MustacheFactory;
import com.minsait.onesait.platform.commons.testing.IntegrationTest;
import com.minsait.onesait.platform.config.components.Urls;

@Category(IntegrationTest.class)
@RunWith(SpringRunner.class)
@SpringBootTest
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class ConfigurationServiceIntegrationTest {

	@Autowired
	ConfigurationService service;

	@Test
	@Transactional
	public void endpointsConfiguration_fromYaml() throws IOException {
		final Urls urls = service.getEndpointsUrls("default");
		Assert.assertTrue(urls.getIotbroker().getBase().contains("iot-broker"));
	}

	@Test
	@Transactional
	public void givenDockerYml_compileWithMustache() throws IOException {
		final HashMap<String, Object> scopes = new HashMap<String, Object>();
		scopes.put("name", "Mustache");
		scopes.put("feature", "Perfect!");

		final Writer writer = new OutputStreamWriter(System.out);
		final MustacheFactory mf = new DefaultMustacheFactory();
		final Mustache mustache = mf.compile(new StringReader("{{name}}, Hola que tal soy colosal , {{feature}}"),
				"example");
		mustache.execute(writer, scopes);
		writer.flush();
	}
}
