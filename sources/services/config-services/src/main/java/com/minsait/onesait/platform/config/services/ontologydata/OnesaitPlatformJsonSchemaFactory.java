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
package com.minsait.onesait.platform.config.services.ontologydata;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hazelcast.core.HazelcastInstance;
import com.hazelcast.topic.ITopic;
import com.hazelcast.topic.Message;
import com.hazelcast.topic.MessageListener;
import com.minsait.onesait.platform.config.components.JsonSchemaRefsOnesaitPlatform;
import com.minsait.onesait.platform.config.model.DataModel;
import com.minsait.onesait.platform.config.repository.DataModelRepository;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationService;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationServiceImpl.NotificationTopics;
import com.networknt.schema.ApplyDefaultsStrategy;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SchemaValidatorsConfig;
import com.networknt.schema.SpecVersion.VersionFlag;

import jakarta.annotation.Nullable;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class OnesaitPlatformJsonSchemaFactory {
	
	static private class FactoryWithCache{
		private final JsonSchemaFactory factory;
		private final ConcurrentHashMap<String, JsonSchema> schemaCache = new ConcurrentHashMap<>();
		
		
		private FactoryWithCache(ObjectMapper objectMapper, DataModelRepository dataModelRepository, ConfigurationService configurationService) {
			factory = createFactory(objectMapper, dataModelRepository, configurationService);
		}
		
		public JsonSchemaFactory getFactory() {
			return factory;
		}
		
		public ConcurrentHashMap<String, JsonSchema> getSchemaCache(){
			return schemaCache;
		}
		
		private JsonSchemaFactory createFactory(ObjectMapper objectMapper, DataModelRepository dataModelRepository, ConfigurationService configurationService) {		
			return JsonSchemaFactory.getInstance(VersionFlag.V202012, builder -> {				
				builder.metaSchemas(OnesaitPlatformJsonSchemaKeywords.getMetadatas());				
				JsonSchemaRefsOnesaitPlatform jsonSchemaRefs = configurationService.getJsonSchemaRefs("jsonSchemaMappings");
				if (jsonSchemaRefs != null) {
					Map<String, String> refs = jsonSchemaRefs.getRefs();
					//id of the schema, schema as string
					Map<String, String> schemas = new HashMap<String, String>();
					
					for (String ref: refs.keySet()) {
						List<DataModel> dataModels = dataModelRepository.findByIdentification(refs.get(ref));
						if (dataModels == null || dataModels.size() == 0) {
							log.warn("The DataModel configured for schema $id {} is {}, but it is not found in the database", ref, refs.get(ref));
						} else {
							schemas.put(ref, dataModels.get(0).getJsonSchema());
						}
					}		
					if (schemas.size() > 0) {
						builder.schemaLoaders(schemaLoaders -> schemaLoaders.schemas(schemas));
					}
				}				
				builder.jsonMapper(objectMapper);
			});
		}
	}

	private volatile static FactoryWithCache factoryWithCache;
	
	private ConfigurationService configurationService;

	private DataModelRepository dataModelRepository;

	private ObjectMapper objectMapper;
	
	public OnesaitPlatformJsonSchemaFactory(ConfigurationService configurationService, 
			DataModelRepository dataModelRepository, ObjectMapper objectMapper) {
		factoryWithCache = getFactory(objectMapper, dataModelRepository, configurationService);
	}
	
	//We use constructor injection to have more flexibility for the initialization.
    @Autowired
	public OnesaitPlatformJsonSchemaFactory(ConfigurationService configurationService, 
			DataModelRepository dataModelRepository, ObjectMapper objectMapper, @Nullable @Qualifier("globalCache")HazelcastInstance hazelcastClient) {
		this.configurationService = configurationService;
		this.dataModelRepository = dataModelRepository;
		this.objectMapper = objectMapper;
		factoryWithCache = getFactory(objectMapper, dataModelRepository, configurationService);
		if (hazelcastClient != null) {
			ITopic<Object> reliableTopic = hazelcastClient.getReliableTopic(NotificationTopics.JsonSchemaRefs.getValue());
			reliableTopic.addMessageListener(new MessageListener<Object>() {
				
				@Override
				public void onMessage(Message<Object> message) {
					synchronized (OnesaitPlatformJsonSchemaFactory.class) {
						factoryWithCache = null;
					}
				}
			});
		}
	}	
	
    public static FactoryWithCache getFactory(ObjectMapper objectMapper, DataModelRepository dataModelRepository, ConfigurationService configurationService) {
		if (factoryWithCache == null) {
            synchronized (FactoryWithCache.class) {
                if (factoryWithCache == null) {
                	factoryWithCache = new FactoryWithCache(objectMapper, dataModelRepository, configurationService);
                }
            }
        }
        return factoryWithCache;
	}
	
	//we do not synchronized this method. The result can be a old factory instance or the new one when createFactory is used.
	public JsonSchemaFactory getJsonSchemaFactory() {
		return getFactory(objectMapper, dataModelRepository, configurationService).getFactory();
	}
	
	//Method used to cache jsonSchemas when processed.
	//The cache should be improved. Currently does not control y a $ref changes.
	//It used the a hash of the schema as key, it should use an id and that this cache was updated when an Entity schema is changed.
	//Anyway, when it was tested, hash function plus searching in the map was much more quicker than the recreation of the schema.
	public JsonSchema getJsonSchema(String ontologySchema) {
		try {
			FactoryWithCache factory = getFactory(objectMapper, dataModelRepository, configurationService);
			final MessageDigest md = MessageDigest.getInstance("SHA-1");
			final String sha1 = new String(md.digest(ontologySchema.getBytes(StandardCharsets.UTF_8)));
	
			JsonSchema jsonSchema = null;
			
			jsonSchema = factory.getSchemaCache().get(sha1);
			if (jsonSchema == null) {
				jsonSchema = getJsonSchemaFactory().getSchema(ontologySchema, createGenericSchemaValidatorConfig());
				jsonSchema.initializeValidators();
				factory.getSchemaCache().put(sha1, jsonSchema);
			}
			
			return jsonSchema;
		} catch (final NoSuchAlgorithmException e) {
			throw new IllegalStateException("No SHA-1 algoritm was found");
		}
	}
	
	public SchemaValidatorsConfig createGenericSchemaValidatorConfig() {
		SchemaValidatorsConfig schemaValidatorsConfig = new SchemaValidatorsConfig();
		schemaValidatorsConfig.setApplyDefaultsStrategy(new ApplyDefaultsStrategy(true, false, true));
		return schemaValidatorsConfig;
	}
}
