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
package com.minsait.onesait.platform.controlpanel.rest.management.datamodel;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mchange.v1.lang.BooleanUtils;
import com.microsoft.sqlserver.jdbc.StringUtils;
import com.minsait.onesait.platform.config.model.DataModel;
import com.minsait.onesait.platform.config.services.datamodel.DataModelService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;

import io.swagger.annotations.ApiParam;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "DataModels Management")
@RestController
@RequestMapping("api/dataModels")
public class DataModelManagementController {
	
	@Autowired
	private DataModelService dataModelService;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private AppWebUtils utils;
	
	private static final String MSG_ERROR_JSON_RESPONSE = "{\"ERROR\":\"%s\"}";
	private static final String MSG_ERROR_JSON_SCHEMA = "Error, The JSON entered is not valid";	
	private static final String MSG_OK_JSON_RESPONSE = "{\"OK\":\"%s\"}";
	private static final String MSG_DATA_MODEL_NOT_EXIST = "DataModel doesn't exist";	
	private static final String MSG_DATA_MODEL_NOT_VALID_TYPET = "DataModel type is not valid";
	private static final String MSG_DATA_MODEL_DELETED = "DataModel has been deleted successfully";
	private static final String MSG_DATA_MODEL_DELETED_ONTOLOGY = "This DataModel is associated with an entity";
	private static final String MSG_DATA_MODEL_MISSING_FIELDS = "Some fields are missing: Name / Description / Type / Labels";
	private static final String MSG_ERROR_IDENTIFICATION_FORMAT = "Identification must use alphanumeric characters and '-', '_'";
	private static final String MSG_ERROR_MIN_CHAR = "The fields Name, Description and Label must have 5 characters or more";
	private static final String MSG_ERROR_PERMISSIONS = "You don't have permissions on this dataModel";
	private static final String MSG_EXIST_DATA_MODEL = "There is such a datamodel with this name";
	
	private final int minCharField = 5;
	
	@Operation(summary="Get all dataModels")
	@GetMapping()
	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=DataModel[].class))))
	public ResponseEntity<Object> getAllDataModels() {
		List<DataModel> dataModelList = new ArrayList<>();
		dataModelService.getAllDataModelsByUser(utils.getUserId()).forEach(dt->{
			if(dt.isPublic() || dt.getUser().getUserId().equals(utils.getUserId()) || utils.isAdministrator()) {
				dataModelList.add(dt);
			}
		});;
		return ResponseEntity.ok(dataModelList);
	}
	
	@Operation(summary="Get DataModel by Id")
	@GetMapping("/findById/{id}")
	@ApiResponses({@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=DataModel.class))), @ApiResponse(responseCode = "404", description = "Not found") })
	public ResponseEntity<Object> getDataModelsById(
			@Parameter(description= "id", required = true) @PathVariable("id") String id){
		DataModel dataModel = dataModelService.getDataModelById(id);
		return dataModel != null ? ResponseEntity.ok(dataModel) : ResponseEntity.notFound().build();
	}
	
	@Operation(summary="Get DataModel by Identification")
	@GetMapping("/{identification}")
	@ApiResponses({@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=DataModel[].class))), @ApiResponse(responseCode = "404", description = "Not found") })
	public ResponseEntity<Object> getDataModelsByIdentification(
			@Parameter(description= "identification", required = true) @PathVariable("identification") String identification){
		List<DataModel> dataModelList= new ArrayList<DataModel>();
		dataModelService.getDataModelByNameAllVersion(identification).forEach(dt->{
			if (dt != null) {
				if(dt.isPublic() || dt.getUser().getUserId().equals(utils.getUserId()) || utils.isAdministrator()) {
					dataModelList.add(dt);
				}
			}
		});
		return !dataModelList.isEmpty() ? ResponseEntity.ok(dataModelList) : ResponseEntity.notFound().build();
	}
	
	@Operation(summary="Get DataModel by Identification and Version")
	@GetMapping("/{identification}/{version}")
	@ApiResponses({@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=DataModel.class))), @ApiResponse(responseCode = "404", description = "Not found") })
	public ResponseEntity<Object> getDataModelsByIdAndVersion(
			@Parameter(description= "identification and version", required = true) @PathVariable("identification") String identification,  @PathVariable("version") int version){
		
		DataModel dataModel = dataModelService.getDataModelByNameAndVersion(identification, version);
		if (dataModel != null) {
			if(dataModel.isPublic() || dataModel.getUser().getUserId().equals(utils.getUserId()) || utils.isAdministrator()) {
				return ResponseEntity.ok(dataModel);
			}else {
				return new ResponseEntity<>(MSG_ERROR_PERMISSIONS, HttpStatus.BAD_REQUEST);
			}
		}else {
			return ResponseEntity.notFound().build();
		}
	}
	
	@Operation(summary="Get DataModel by Label")
	@GetMapping("/label/{label}")
	@ApiResponses({@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=DataModel.class))), @ApiResponse(responseCode = "404", description = "Not found") })
	public ResponseEntity<Object> getDataModelsByIdAndVersion(
			@Parameter(description= "label", required = true) @PathVariable("label") String label){
		
		List<DataModel> dataModelList = new ArrayList<>();
		dataModelService.getDataModelByLabel(label).forEach(dt->{
			if(dt.isPublic() || dt.getUser().getUserId().equals(utils.getUserId()) || utils.isAdministrator()) {
				dataModelList.add(dt);
			}
		});
		return dataModelList.size() > 0 ? ResponseEntity.ok(dataModelList) : ResponseEntity.notFound().build();
	}
	
	@Operation(summary="Get Json Schema DataModel by Identification and Version")
	@GetMapping("/{identification}/{version}/getJsonSchema")
	@ApiResponses({@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=DataModel.class))), @ApiResponse(responseCode = "404", description = "Not found") })
	public ResponseEntity<String> getJsonDataModelsByIdAndVersion(
			@Parameter(description= "identification and version", required = true) @PathVariable("identification") String identification,  @PathVariable("version") int version){
		
		DataModel dataModel = dataModelService.getDataModelByNameAndVersion(identification, version);
		if (dataModel != null) {
			if(dataModel.isPublic() || dataModel.getUser().getUserId().equals(utils.getUserId()) || utils.isAdministrator()) {
				return ResponseEntity.ok(dataModel.getJsonSchema());
			}else {
				return new ResponseEntity<>(MSG_ERROR_PERMISSIONS, HttpStatus.BAD_REQUEST);
			}
		}else {
			return ResponseEntity.notFound().build();
		}
	}
	
	@Operation(summary="Get Json Schema DataModel by Identification")
	@GetMapping("/{identification}/getJsonSchema")
	@ApiResponses({@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=DataModel.class))), @ApiResponse(responseCode = "404", description = "Not found") })
	public ResponseEntity<String> getJsonDataModelsById(
			@Parameter(description= "identification", required = true) @PathVariable("identification") String identification){
		
		DataModel dataModel = dataModelService.getDataModelByNameLastVersion(identification);
		if(dataModel.isPublic() || dataModel.getUser().getUserId().equals(utils.getUserId()) || utils.isAdministrator()) {
			ResponseEntity.ok(dataModel.getJsonSchema());
		}else {
			return new ResponseEntity<>(MSG_ERROR_PERMISSIONS, HttpStatus.BAD_REQUEST);
		}
		return ResponseEntity.notFound().build();
	}
	
	@Operation(summary = "Create DataModels")
	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=DataModelDTO.class))))
	@PostMapping()
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR,ROLE_DEVELOPER,ROLE_DATASCIENTIST')")
	public ResponseEntity<Object> createDataModel(@ApiParam(value="DataModelDTO") @Valid @RequestBody DataModelDTO dto, @RequestParam boolean isPublic) {
		final DataModel dataModel = getDataModelFromDTO(dto);
		if(dataModelService.getDataModelByNameLastVersion(dto.getName()) != null) {
			return new ResponseEntity<>(MSG_EXIST_DATA_MODEL, HttpStatus.BAD_REQUEST);
		}
		if (StringUtils.isEmpty(dto.getName()) || StringUtils.isEmpty(dto.getDescription()) ||
				StringUtils.isEmpty(dto.getLabels()) || StringUtils.isEmpty(dto.getType())) {
			return new ResponseEntity<>(String.format(MSG_ERROR_JSON_RESPONSE, MSG_DATA_MODEL_MISSING_FIELDS), HttpStatus.BAD_REQUEST);
		}
		if (!dto.getName().matches(AppWebUtils.IDENTIFICATION_PATERN)) {
			return new ResponseEntity<>(String.format(MSG_ERROR_JSON_RESPONSE, MSG_ERROR_IDENTIFICATION_FORMAT), HttpStatus.BAD_REQUEST);
		}
		
		if(dto.getName().length() < minCharField || dto.getDescription().length() < minCharField || dto.getLabels().length() < minCharField) {
			return new ResponseEntity<>(String.format(MSG_ERROR_MIN_CHAR, MSG_ERROR_IDENTIFICATION_FORMAT), HttpStatus.BAD_REQUEST);
		}
		
		if(!dataModelService.validateJSON(dataModel)){
			return new ResponseEntity<>(String.format(MSG_ERROR_JSON_SCHEMA, MSG_ERROR_IDENTIFICATION_FORMAT), HttpStatus.BAD_REQUEST);
		}
		dataModel.setUser(userService.getUserByIdentification(utils.getUserId()));
		dataModel.setPublic(isPublic);
		dataModelService.getAllDataModelsTypes().forEach(type -> {
			if(dto.getType().equals(type.toString())) {
				dataModel.setTypeEnum(type);
				dataModel.setType(null);
			}
		});
		if(dataModel.getType() != null) {
			return new ResponseEntity<>(String.format(MSG_DATA_MODEL_NOT_VALID_TYPET, MSG_ERROR_IDENTIFICATION_FORMAT), HttpStatus.BAD_REQUEST);
		}
		dataModel.setType(dto.getType());
		
		try {
			dataModelService.createDataModel(dataModel);
			return new ResponseEntity<>(dto, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(String.format(MSG_ERROR_JSON_RESPONSE, e.getMessage()), HttpStatus.BAD_REQUEST);	
		} 
	}
	
	@Operation(summary = "Up Version DataModel")
	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=DataModelDTO.class))))
	@PutMapping("/update")
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	public ResponseEntity<Object> updateVersionDataModel(@RequestParam boolean versioned, @RequestParam boolean isPublic,
			@ApiParam(value="DataModelDTO") @Valid @RequestBody DataModelDTO dto) {
		
		final DataModel dataModel = dataModelService.getDataModelByNameLastVersion(dto.getName());
		if (dataModel == null) {
			return new ResponseEntity<>(String.format(MSG_ERROR_JSON_RESPONSE, MSG_DATA_MODEL_NOT_EXIST), HttpStatus.NOT_FOUND);
		}
		filterDataModel(dataModel, dto);	
		if(dto.getName().length() < minCharField || dto.getDescription().length() < minCharField || dto.getLabels().length() < minCharField) {
			return new ResponseEntity<>(String.format(MSG_ERROR_MIN_CHAR, MSG_ERROR_IDENTIFICATION_FORMAT), HttpStatus.BAD_REQUEST);
		}
		
		if(!dataModelService.validateJSON(dataModel)){
			return new ResponseEntity<>(String.format(MSG_ERROR_JSON_SCHEMA, MSG_ERROR_IDENTIFICATION_FORMAT), HttpStatus.BAD_REQUEST);
		}
		try {
			dataModel.setPublic(isPublic);
			dataModel.setDescription(dto.getDescription());
			if(versioned) {
				dataModel.setVersion(dataModel.getVersion() + 1);
			}
			if(dataModel.isPublic() || dataModel.getUser().getUserId().equals(utils.getUserId()) || utils.isAdministrator()) {
				dataModelService.updateDataModel(dataModel);
			}else {
				return new ResponseEntity<>(MSG_ERROR_PERMISSIONS, HttpStatus.BAD_REQUEST);

			}
			return new ResponseEntity<>(dto, HttpStatus.OK);
		} catch (Exception e) {
			return new ResponseEntity<>(String.format(MSG_ERROR_JSON_RESPONSE, e.getMessage()), HttpStatus.BAD_REQUEST);	
		} 
	}
	
	@Operation(summary = "Delete DataModel")
	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK", content=@Content(schema=@Schema(implementation=Object.class))))
	@DeleteMapping(value = "/{identification}")
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	public ResponseEntity<Object> deleteCategory(
			@Parameter(description= "identification", required = true) @PathVariable("identification") String identification) {
		
		final DataModel dataModel = dataModelService.getDataModelByNameLastVersion(identification);
		if(utils.isAdministrator() || dataModel.getUser().getUserId().equals(utils.getUserId())){
			if (dataModel == null) {
				return new ResponseEntity<>(String.format(MSG_ERROR_JSON_RESPONSE, MSG_DATA_MODEL_NOT_EXIST), HttpStatus.NOT_FOUND);
			} 
			if(dataModelService.getOntologiesById(dataModel).equals("")) {
			try {
				dataModelService.deleteDataModel(dataModel.getId());
				return new ResponseEntity<>(String.format(MSG_OK_JSON_RESPONSE, MSG_DATA_MODEL_DELETED), HttpStatus.OK);
			} catch (Exception e) {
				return new ResponseEntity<>(String.format(MSG_ERROR_JSON_RESPONSE, e.getMessage()), HttpStatus.INTERNAL_SERVER_ERROR);	
				}
			}else {
				return new ResponseEntity<>(String.format(MSG_ERROR_JSON_RESPONSE, MSG_DATA_MODEL_DELETED_ONTOLOGY), HttpStatus.INTERNAL_SERVER_ERROR);	
			}
		}else {
			return new ResponseEntity<>(MSG_ERROR_PERMISSIONS, HttpStatus.BAD_REQUEST);
		}
	}
	
	
	private DataModel getDataModelFromDTO(DataModelDTO dto) {
		DataModel dataModel = new DataModel();
		dataModel.setIdentification(dto.getName());
		dataModel.setDescription(dto.getDescription());
		dataModel.setType(dto.getType());
		dataModel.setLabels(dto.getLabels());
		dataModel.setVersion(1);
		dataModel.setJsonSchema(dto.getJsonSchema());
		return dataModel;
	}
	
	private DataModel filterDataModel(DataModel dataModel, DataModelDTO dto) {
		if(!dto.getType().equals(dataModel.getType())) {
			dataModel.setType(dto.getType());
		}
		if(!dto.getLabels().equals(dataModel.getLabels())) {
			dataModel.setLabels(dto.getLabels());
		}
		if(!dto.getJsonSchema().equals(dataModel.getJsonSchema())) {
			dataModel.setJsonSchema(dto.getJsonSchema());
		}
		return dataModel;
	}
	
}
