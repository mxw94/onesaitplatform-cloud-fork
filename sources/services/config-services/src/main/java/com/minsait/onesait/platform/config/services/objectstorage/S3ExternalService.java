/*
 * Copyright Indra Soluciones Tecnologías de la Información, S.L.U.
 * 2013-2023 SPAIN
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
package com.minsait.onesait.platform.config.services.objectstorage;

import javax.annotation.PostConstruct;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.minsait.onesait.platform.commons.ActiveProfileDetector;
import com.minsait.onesait.platform.config.components.GlobalConfiguration;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationService;

import java.util.LinkedList;
import java.util.List;
import io.minio.MinioClient;
import io.minio.messages.Bucket;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Lazy
public class S3ExternalService {

	private MinioClient minioClient;

	@Autowired
	private ConfigurationService configurationService;

	@Autowired
	private ActiveProfileDetector profileDetector;
	
	@PostConstruct
	public void init() {
		try {
			
		GlobalConfiguration config = configurationService.getGlobalConfiguration(profileDetector.getActiveProfile());
		
		if ((config.getEnv().getExternals3() != null) && (config.getEnv().getExternals3().get("s3-endpoint") != null) && (config.getEnv().getExternals3().get("access-key") != null) && (config.getEnv().getExternals3().get("secret-key") != null)) {
		
			minioClient = MinioClient.builder()
				.endpoint((String) config.getEnv().getExternals3().get("s3-endpoint"))
				.credentials((String) config.getEnv().getExternals3().get("access-key"), (String) config.getEnv().getExternals3().get("secret-key"))
				.build();
		}
		
		}catch (Exception e) {
			log.error("Error initializing MinioClient for ExternalS3", e);
		}
	}

	public boolean isAlive() {
		return minioClient != null;
	}

	public List<String> getBuckets() {
		try {
			List <String> list = new LinkedList<>();
			for (Bucket bu: minioClient.listBuckets()) {
				list.add(bu.name());
			};
			return list;
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			return null;
		}
	}
}
