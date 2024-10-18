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

import java.util.Arrays;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;
import com.networknt.schema.AnnotationKeyword;
import com.networknt.schema.Formats;
import com.networknt.schema.JsonMetaSchema;
import com.networknt.schema.JsonMetaSchema.Builder;
import com.networknt.schema.JsonNodePath;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaException;
import com.networknt.schema.JsonValidator;
import com.networknt.schema.Keyword;
import com.networknt.schema.NonValidationKeyword;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.TrueValidator;
import com.networknt.schema.ValidationContext;
import com.networknt.schema.ValidatorTypeCode;

public class OnesaitPlatformJsonSchemaKeywords {

	
	public static final String ENCRYPT_PROPERTY = "encrypted";
	public static final String ENTITY_D_CLASS_PROPERTY = "entitydclass";
	public static final String PROPERTY_D_CLASS_PROPERTY = "propdclass";
	private static final String ADDITIONAL_PROPERTIES = "additionalProperties";
	
	//this is an add hoc MetaSchema for schemas used in Virtual Ontologies before change to 2020-12.
	//the schemas are not valid even for draft-3, mainly becuase failures in the validator used in that time.
	//		id does not enforce to be a valid URI
	//this is kept for compatibility with old virtual ontolgoies definitions.
	//New created Entities definitions use valid json-schemas.
	//The official draft-3 schema uses http://json-schema.org/draft-03/schema#, with # at the end, this does not use it because is the way we used it in virtual entities.
	public static final String jsonSchemav3_adapted_for_VirtualOntology = "{\"$schema\" : \"http://json-schema.org/draft-03/schema\",\"id\" : \"http://json-schema.org/draft-03/schema#\",\"type\" : \"object\",\"properties\" : {\"type\" : {\"type\" : [\"string\", \"array\"],\"items\" : {\"type\" : [\"string\", {\"$ref\" : \"#\"}]},\"uniqueItems\" : true,\"default\" : \"any\"},\"properties\" : {\"type\" : \"object\",\"additionalProperties\" : {\"$ref\" : \"#\"},\"default\" : {}},\"patternProperties\" : {\"type\" : \"object\",\"additionalProperties\" : {\"$ref\" : \"#\"},\"default\" : {}},\"additionalProperties\" : {\"type\" : [{\"$ref\" : \"#\"}, \"boolean\"],\"default\" : {}},\"items\" : {\"type\" : [{\"$ref\" : \"#\"}, \"array\"],\"items\" : {\"$ref\" : \"#\"},\"default\" : {}},\"additionalItems\" : {\"type\" : [{\"$ref\" : \"#\"}, \"boolean\"],\"default\" : {}},\"required\" : {\"type\" : \"boolean\",\"default\" : false},\"dependencies\" : {\"type\" : \"object\",\"additionalProperties\" : {\"type\" : [\"string\", \"array\", {\"$ref\" : \"#\"}],\"items\" : {\"type\" : \"string\"}},\"default\" : {}},\"minimum\" : {\"type\" : \"number\"},\"maximum\" : {\"type\" : \"number\"},\"exclusiveMinimum\" : {\"type\" : \"boolean\",\"default\" : false},\"exclusiveMaximum\" : {\"type\" : \"boolean\",\"default\" : false},\"minItems\" : {\"type\" : \"integer\",\"minimum\" : 0,\"default\" : 0},\"maxItems\" : {\"type\" : \"integer\",\"minimum\" : 0},\"uniqueItems\" : {\"type\" : \"boolean\",\"default\" : false},\"pattern\" : {\"type\" : \"string\",\"format\" : \"regex\"},\"minLength\" : {\"type\" : \"integer\",\"minimum\" : 0,\"default\" : 0},\"maxLength\" : {\"type\" : \"integer\"},\"enum\" : {\"type\" : \"array\",\"minItems\" : 1,\"uniqueItems\" : true},\"default\" : {\"type\" : \"any\"},\"title\" : {\"type\" : \"string\"},\"description\" : {\"type\" : \"string\"},\"format\" : {\"type\" : \"string\"},\"divisibleBy\" : {\"type\" : \"number\",\"minimum\" : 0,\"exclusiveMinimum\" : true,\"default\" : 1},\"disallow\" : {\"type\" : [\"string\", \"array\"],\"items\" : {\"type\" : [\"string\", {\"$ref\" : \"#\"}]},\"uniqueItems\" : true},\"extends\" : {\"type\" : [{\"$ref\" : \"#\"}, \"array\"],\"items\" : {\"$ref\" : \"#\"},\"default\" : {}},\"id\" : {\"type\" : \"string\"},\"$ref\" : {\"type\" : \"string\",\"format\" : \"uri\"},\"$schema\" : {\"type\" : \"string\",\"format\" : \"uri\"}},\"dependencies\" : {\"exclusiveMinimum\" : \"minimum\",\"exclusiveMaximum\" : \"maximum\"},\"default\" : {}}";
	
	//class for custom encrypted keyword in json-schema
    public static class EncryptedKeyword implements Keyword {
    	
		@Override
		public String getValue() {
			return ENCRYPT_PROPERTY;
		}

		@Override
		public JsonValidator newValidator(SchemaLocation schemaLocation, JsonNodePath evaluationPath,
				JsonNode schemaNode, JsonSchema parentSchema, ValidationContext validationContext)
				throws JsonSchemaException, Exception {
			 return new TrueValidator(schemaLocation, evaluationPath, schemaNode, parentSchema, validationContext);
	    }
	}
	
    public static class EntityDClassKeyword implements Keyword {
    	@Override
		public String getValue() {
			return ENTITY_D_CLASS_PROPERTY;
		}

		@Override
		public JsonValidator newValidator(SchemaLocation schemaLocation, JsonNodePath evaluationPath,
				JsonNode schemaNode, JsonSchema parentSchema, ValidationContext validationContext)
				throws JsonSchemaException, Exception {
			 return new TrueValidator(schemaLocation, evaluationPath, schemaNode, parentSchema, validationContext);
	    }
    }
    
    public static class PropertyDClassKeyword implements Keyword {
    	@Override
		public String getValue() {
			return PROPERTY_D_CLASS_PROPERTY;
		}

		@Override
		public JsonValidator newValidator(SchemaLocation schemaLocation, JsonNodePath evaluationPath,
				JsonNode schemaNode, JsonSchema parentSchema, ValidationContext validationContext)
				throws JsonSchemaException, Exception {
			 return new TrueValidator(schemaLocation, evaluationPath, schemaNode, parentSchema, validationContext);
	    }
    }
    
    public static class AdditionalPropertiesV3Keyword implements Keyword {
    	@Override
		public String getValue() {
			return ADDITIONAL_PROPERTIES;
		}

		@Override
		public JsonValidator newValidator(SchemaLocation schemaLocation, JsonNodePath evaluationPath,
				JsonNode schemaNode, JsonSchema parentSchema, ValidationContext validationContext)
				throws JsonSchemaException, Exception {
			 return new TrueValidator(schemaLocation, evaluationPath, schemaNode, parentSchema, validationContext);
	    }
    }
    
    //Create this metaSchema for retro-compatibility with old bad formated schemas in Relational Database Entities.
    //this is not a full valida metaschema. It is would require to implement exclusive_maximum and exclusive_minimum validations for being complete.
    //Those properties are not used in Virtual Ontologies. This MetaSchema is added only for compatiblity with old virtual entities definitions.
    public static final String metaSchemaV3bURI = "http://json-schema.org/draft-03/schema";
    private static final JsonMetaSchema metaSchemaV3;
    static{
    	Builder builder = JsonMetaSchema.builder("http://json-schema.org/draft-03/schema")
    			//.idKeyword("id") //the id that we are using in sql entities, is non-valid id, so the metashema should ignore it
    			.specification(null)
    			.formats(Formats.DEFAULT)
    			//keywords added with similar validations to the supported schemas >= V4
    			.keyword(ValidatorTypeCode.TYPE)
    			.keyword(ValidatorTypeCode.PROPERTIES)
    			.keyword(ValidatorTypeCode.DEPENDENCIES)
    			.keyword(ValidatorTypeCode.ITEMS)
    			.keyword(ValidatorTypeCode.UNIQUE_ITEMS)
    			.keyword(ValidatorTypeCode.ADDITIONAL_PROPERTIES)
    			.keyword(ValidatorTypeCode.REF)
    			.keyword(ValidatorTypeCode.MINIMUM)
    			.keyword(ValidatorTypeCode.FORMAT)
    			.keyword(ValidatorTypeCode.MIN_ITEMS)
    			//keyword not validated because we does not use them in virtual ontologies and change in >= V4
    			.keyword(new NonValidationKeyword(ValidatorTypeCode.EXCLUSIVE_MAXIMUM.getValue()))
    			.keyword(new NonValidationKeyword(ValidatorTypeCode.EXCLUSIVE_MINIMUM.getValue()))
    			// keywords that may validly exist, but have no validation aspect to them (this comes from V4)
    			.keywords(Arrays.asList(
    					new NonValidationKeyword("$schema"),
    					new NonValidationKeyword("id"),
    					new AnnotationKeyword("title"),
    					new AnnotationKeyword("description"),
    					new AnnotationKeyword("default"),
    					new NonValidationKeyword("definitions"),
    					new NonValidationKeyword("additionalItems"),
    					new AnnotationKeyword("exampleSetFlag")
    			));
    	metaSchemaV3 = builder.build();
    }
    		
    //the Draft 4 includes http://json-schema.org/schema# as default value for the lastest specification, that it is deprecated 
    // and must not be used by schemas. To be compatible with old schemas that use that value we add a metaschema with the Draft 4
    // specification and the mentioned uri.
	private static final JsonMetaSchema metaSchemaDefaultV4 = JsonMetaSchema.builder("http://json-schema.org/schema#", JsonMetaSchema.getV4())
			.build();
    
	private static final JsonMetaSchema metaSchemaV4 = JsonMetaSchema.builder(JsonMetaSchema.getV4())
			.keyword(new EncryptedKeyword())
			.keyword(new EntityDClassKeyword())
			.keyword(new PropertyDClassKeyword())
			.build();
	
	private static final JsonMetaSchema metaSchemaV6 = JsonMetaSchema.builder(JsonMetaSchema.getV6())
			.keyword(new EncryptedKeyword())
			.keyword(new EntityDClassKeyword())
			.keyword(new PropertyDClassKeyword())
			.build();
	
	private static final JsonMetaSchema metaSchemaV7 = JsonMetaSchema.builder(JsonMetaSchema.getV7())
			.keyword(new EncryptedKeyword())
			.keyword(new EntityDClassKeyword())
			.keyword(new PropertyDClassKeyword())
			.build();
	
	private static final JsonMetaSchema metaSchemaV201909 = JsonMetaSchema.builder(JsonMetaSchema.getV201909())
			.keyword(new EncryptedKeyword())
			.keyword(new EntityDClassKeyword())
			.keyword(new PropertyDClassKeyword())
			.build();
	
	private static final JsonMetaSchema metaSchemaV202012 = JsonMetaSchema.builder(JsonMetaSchema.getV202012())
			.keyword(new EncryptedKeyword())
			.keyword(new EntityDClassKeyword())
			.keyword(new PropertyDClassKeyword())
			.build();
	
	private static final List<JsonMetaSchema> metadatas = Arrays.asList(metaSchemaV3, metaSchemaDefaultV4, metaSchemaV4, metaSchemaV6, metaSchemaV7, metaSchemaV201909, metaSchemaV202012);
	
	public static List<JsonMetaSchema> getMetadatas() {
		return metadatas;
	}
}
