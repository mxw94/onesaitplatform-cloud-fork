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
package com.minsait.onesait.platform.config.services.datamodel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hazelcast.internal.json.Json;
import com.minsait.onesait.platform.config.model.DataModel;
import com.minsait.onesait.platform.config.model.DataModel.MainType;
import com.minsait.onesait.platform.config.model.Ontology;
import com.minsait.onesait.platform.config.repository.DataModelRepository;
import com.minsait.onesait.platform.config.repository.OntologyRepository;

@Service
public class DataModelServiceImpl implements DataModelService {

	@Autowired
	private OntologyRepository ontologyRepository;
	@Autowired
	private DataModelRepository dataModelRepository;

	@Override
	public boolean deleteDataModel(String id) {
		DataModel dataModel= getDataModelById(id);
		if(dataModel.getVersion() < dataModelRepository.findByIdentificationDataModelLastVersion(dataModel.getIdentification()).getVersion()) {
			return false;
		}
		dataModelRepository.deleteById(id);
		return true;
	}

	@Override
	public DataModel createDataModel(DataModel dataModel) {
		return dataModelRepository.save(dataModel);
	}

	@Override
	public List<MainType> getAllDataModelsTypes() {
		return Arrays.asList(DataModel.MainType.values());
	}

	@Override
	public List<DataModel> getAllDataModels() {
		return dataModelRepository.findAll();
	}
	
	@Override
	public List<DataModel> getAllDataModelsByUser(String userId) {
		return dataModelRepository.getAllDataModelsByUser(userId);
	}

	@Override
	public List<DataModel> getDataModelsByCriteria(String id, String name, String description, String userId) {
		List<DataModel> dataModels = new ArrayList<>();
		dataModelRepository.findByIdOrIdentificationOrDescription(id, name, description).forEach(item ->{
			if(item.isPublic() || item.getUser().getUserId().equals(userId) || userId.equals("administrator")) {
				dataModels.add(item);
			}
		});
		return dataModels;
	}

	@Override
	public DataModel getDataModelById(String dataModelId) {
		return dataModelRepository.findById(dataModelId).orElse(null);
	}
	
	@Override
	public List<DataModel> getDataModelByIdAllVersions(String dataModelId) {
		return dataModelRepository.findByIdAllVersions(dataModelId);
	}
	
	@Override
	public String getOntologiesById(DataModel datamodel) {
		List<Ontology> ontologies = ontologyRepository.findIdenficationByDataModel(datamodel);
		if(ontologies.size() == 0) {	
			return "";
		}else {
			List<String> identificationList = new ArrayList<>();
			for (Ontology ontology : ontologies) {
				identificationList.add(ontology.getIdentification());
		    }
			String OntologiesIdentifications = String.join(";", identificationList);
			return OntologiesIdentifications;
		}
	}
	@Override
	public DataModel getDataModelByNameLastVersion(String dataModelName) {
		return dataModelRepository.findByIdentificationDataModelLastVersion(dataModelName);
	}
	
	@Override
	public DataModel getDataModelByName(String dataModelName) {
		return dataModelRepository.findByIdentification(dataModelName).get(0);
	}
	
	@Override
	public List<DataModel> getDataModelByNameAllVersion(String dataModelName) {
		return dataModelRepository.findByIdentification(dataModelName);
	}
	
	@Override
	public DataModel getDataModelByNameAndVersion(String dataModelName, int version) {
		return dataModelRepository.findByIdentificationAndVersion(dataModelName, version);
	}
	
	@Override
	public List<DataModel> getDataModelByLabel(String label) {
		return dataModelRepository.findBylabels(label);
	}
	
	@Override
	public boolean dataModelExists(DataModel datamodel) {
		return dataModelRepository.findDatamodelsByIdentification(datamodel.getIdentification()) != null;
	}

	@Override
	public void updateDataModel(DataModel datamodel) {
		final DataModel oldDataModel = dataModelRepository.findById(datamodel.getId()).orElse(null);
		if(oldDataModel.getVersion() < datamodel.getVersion()) {
			datamodel.setId(null);
			DataModel dmUpVersion = dataModelRepository.findByIdentificationDataModelLastVersion(datamodel.getIdentification());
			if(dmUpVersion.getVersion() >= datamodel.getVersion()) {
				datamodel.setVersion(dmUpVersion.getVersion() + 1);
			}
			createDataModel(datamodel);
		}else {
		if (oldDataModel != null) {
			oldDataModel.setIdentification(datamodel.getIdentification());
			oldDataModel.setLabels(datamodel.getLabels());
			oldDataModel.setType(datamodel.getType());
			oldDataModel.setDescription(datamodel.getDescription());
			oldDataModel.setVersion(datamodel.getVersion());
			oldDataModel.setPublic(datamodel.isPublic());
			oldDataModel.setJsonSchema(datamodel.getJsonSchema());
			dataModelRepository.save(oldDataModel);
			}
		}
	}
	@Override
	public boolean validateJSON(DataModel datamodel) {
		 try{
	            Json.parse(datamodel.getJsonSchema());
	            return true;
	        } catch(final Exception e){
	            return false;
	        }
		}
	

}
