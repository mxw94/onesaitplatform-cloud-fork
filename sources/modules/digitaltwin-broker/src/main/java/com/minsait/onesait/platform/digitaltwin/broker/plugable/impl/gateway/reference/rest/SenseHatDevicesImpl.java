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
package com.minsait.onesait.platform.digitaltwin.broker.plugable.impl.gateway.reference.rest;

import java.util.List;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RestController;

import com.minsait.onesait.platform.config.model.DigitalTwin;
import com.minsait.onesait.platform.config.model.DigitalTwinTemplate;
import com.minsait.onesait.platform.config.repository.DigitalTwinRepository;
import com.minsait.onesait.platform.config.repository.DigitalTwinTemplateRepository;

import lombok.extern.slf4j.Slf4j;

@RestController
@EnableAutoConfiguration
@Slf4j
public class SenseHatDevicesImpl implements SenseHatDevices {

	@Autowired
	private DigitalTwinRepository deviceRepo;

	@Autowired
	private DigitalTwinTemplateRepository typeRepo;

	@Override
	public ResponseEntity<?> getSensehatDevices() {
		try {
			DigitalTwinTemplate type = typeRepo.findByIdentification("sensehat");
			List<DigitalTwin> devices = deviceRepo.findByTemplateId(type);
			JSONArray array = new JSONArray();
			for (DigitalTwin device : devices) {
				JSONObject obj = new JSONObject();
				obj.put("identification", device.getIdentification());
				obj.put("digitalKey", device.getDigitalKey());
				array.put(obj);
			}

			return new ResponseEntity<>(array.toString(), HttpStatus.OK);
		} catch (JSONException e) {
			return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

}
