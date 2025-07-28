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
package com.minsait.onesait.platform.controlpanel.controller.datamodel;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.minsait.onesait.platform.config.model.DataModel;
import com.minsait.onesait.platform.config.model.Project;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.services.datamodel.DataModelService;
import com.minsait.onesait.platform.config.services.exceptions.DataModelServiceException;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.config.services.project.ProjectService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@Controller
@RequestMapping("/datamodels")
//@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR','ROLE_DEVELOPER', 'ROLE_DATASCIENTIST')")
@Slf4j
public class DataModelController {

	@Autowired
	private DataModelService dataModelService;

	@Autowired
	private UserService userService;

	@Autowired
	private AppWebUtils utils;
	
	@Autowired 
	private HttpSession httpSession;
	
	@Autowired
	private ProjectService projectService;
	
	@Autowired
	private OPResourceService opResourceService;

	private static final String DATAMOD_CREATE = "datamodels/create";
	private static final String REDIRECT_DATAMOD_LIST = "redirect:/datamodels/list";
	private static final String APP_ID = "appId";
	private static final String APP_WIZARD_ID = "appWizardId";
	private static final String REDIRECT_PROJECT_WIZARD = "redirect:/projects/createwizard/";
	private static final String REDIRECT_PROJECT_SHOW = "redirect:/projects/update/";

	@GetMapping(value = "/list", produces = "text/html")
	public String list(Model model, @RequestParam(required = false) String dataModelId,
			@RequestParam(required = false) String name, @RequestParam(required = false) String description) {
		//CLEANING APP_ID FROM SESSION
		httpSession.removeAttribute(APP_ID);
		httpSession.removeAttribute(APP_WIZARD_ID);
		
		if ("".equals(dataModelId)) {
			dataModelId = null;
		} else if(dataModelId != null) {
			dataModelId = "%" + dataModelId + "%";
		}

		if ("".equals(name)) {
			name = null;
		} else if(name != null) {
			name = "%" + name + "%";
		}

		if ("".equals(description)) {
			description = null;
		} else if(description != null) {
			description = "%" + description + "%";
		}

		if ((dataModelId == null) && (name == null) && (description == null)) {
			log.debug("No params for filtering, loading all Data Models");
			this.dataModelService.getAllDataModels();
			List<DataModel> dataModels = new ArrayList<>();
			this.dataModelService.getAllDataModels().forEach(dt ->{
				if(dt.isPublic() || dt.getUser().getUserId().equals(utils.getUserId()) || utils.isAdministrator()) {
					dataModels.add(dt);
				}
			});
			model.addAttribute("dataModels", dataModels);

		} else {
			log.debug("Params detected, filtering Data Models...");
			
			model.addAttribute("dataModels", this.dataModelService.getDataModelsByCriteria(dataModelId, name, description, utils.getUserId()));
		}

		return "datamodels/list";
	}

	private void populateFormData(Model model) {
		model.addAttribute("dataModelTypes", this.dataModelService.getAllDataModelsTypes());
	}

	@GetMapping(value = "/show/{id}", produces = "text/html")
	public String show(Model model, @PathVariable("id") String id, RedirectAttributes redirect) {
		try {
			DataModel dataModel = null;
			model.addAttribute("currentUser", utils.getUserId());
			if (id != null) {
				dataModel = this.dataModelService.getDataModelById(id);
			}
			if (dataModel == null)
				return "error/404";
			model.addAttribute("dataModel", dataModel);
			final Object projectId = httpSession.getAttribute(APP_ID);
			if (projectId != null) {
				model.addAttribute("access", false);
				model.addAttribute(APP_ID, projectId.toString());
				Project prj = projectService.getById(projectId.toString());
				if(prj != null) {
					final boolean[] showView= {false};
					prj.getUsersAppDeveloper().forEach(item ->{
						if(utils.getUserId().equals(item.getUserId())){
							 showView[0] = true;
							 
						}
					});
					prj.getProjectResourceAccesses().forEach(resource->{
						if(resource.getResource().getId().equals(id)){
							if(utils.getRole().equals("ROLE_ADMINISTRATOR") || utils.getUserId().equals(resource.getResource().getUser().getUserId()) || utils.getUserId().equals(prj.getUser().getUserId()) || showView[0] || (resource.getAccess() == ResourceAccessType.MANAGE && resource.getAccess_all())) {
								model.addAttribute("access", true);
							}else if((utils.getRole().equals("ROLE_ADMINISTRATOR") || utils.getUserId().equals(resource.getResource().getUser().getUserId()) || utils.getUserId().equals(prj.getUser().getUserId()) || showView[0]) || (resource.getAccess() == ResourceAccessType.MANAGE &&  resource.getUser().getUserId().equals(utils.getUserId()))){
								model.addAttribute("access", true);
							}
						}
					});
				}
			}
			final Object projectWizardId = httpSession.getAttribute(APP_WIZARD_ID);
			if (projectWizardId != null) {
				model.addAttribute(APP_WIZARD_ID, projectWizardId.toString());
			}
			return "datamodels/show";
		} catch (Exception e) {
			log.error("Error in DataModel controller: " + e.getMessage());
			return "datamodels/list";
		}
	}

	@GetMapping(value = "/create", produces = "text/html")
	public String create(Model model, @Valid DataModel dataModel, BindingResult bindingResult) {

		this.populateFormData(model);
		DataModel dataModelCreate = new DataModel();
		dataModelCreate.setVersion(1);
		dataModelCreate.setPublic(utils.isAdministrator() ? true : false);
		model.addAttribute("datamodel", dataModelCreate);
		model.addAttribute("currentUser", utils.getUserId());
		final Object projectId = httpSession.getAttribute(APP_ID);
		if (projectId != null) {
			model.addAttribute(APP_ID, projectId.toString());
		}
		final Object projectWizardId = httpSession.getAttribute(APP_WIZARD_ID);
		if (projectWizardId != null) {
			model.addAttribute(APP_WIZARD_ID, projectWizardId.toString());
		}
		return DATAMOD_CREATE;
	}

	@PostMapping(value = "/create", produces = "text/html")
	public String createDataModel(Model model, @ModelAttribute DataModel datamodel, BindingResult bindingResult,
			RedirectAttributes redirect, HttpServletRequest request) {
		try {

			if (dataModelService.dataModelExists(datamodel)) {
				log.error("This DataModel already exist");
				utils.addRedirectMessage("datamodel.error.exist", redirect);
				return REDIRECT_DATAMOD_LIST;
			}
			if(!dataModelService.validateJSON(datamodel)){
				utils.addRedirectMessage(" Error, The JSON entered is not valid ", redirect);
				return "redirect:/datamodels/create";
				
			}
			datamodel.setUser(userService.getUserByIdentification(utils.getUserId()));
			dataModelService.createDataModel(datamodel);
			log.error("DataModel created correctly");
			
			final Object projectId = httpSession.getAttribute(APP_ID);
			if (projectId != null) {
				httpSession.setAttribute("resourceTypeAdded", OPResource.Resources.DATAMODEL.toString());
				httpSession.setAttribute("resourceIdentificationAdded", datamodel.getIdentification());
				httpSession.removeAttribute(APP_ID);
				return REDIRECT_PROJECT_SHOW + projectId.toString();
			}
			
			final Object projectWizardId = httpSession.getAttribute(APP_WIZARD_ID);
			if (projectWizardId != null) {
				httpSession.setAttribute("resourceTypeAdded", OPResource.Resources.DATAMODEL.toString());
				httpSession.setAttribute("resourceIdentificationAdded", datamodel.getIdentification());
				httpSession.setAttribute("resourceAppWizardId", projectWizardId.toString());
				httpSession.removeAttribute(APP_WIZARD_ID);
				return REDIRECT_PROJECT_WIZARD;
			}
			return REDIRECT_DATAMOD_LIST;

		} catch (Exception e) {
			log.error("Cannot create datamodel: " + e.getMessage());
			utils.addRedirectMessage("datamodel.error.created", redirect);
			return "redirect:/datamodels/create";
		}
	}

	@GetMapping(value = "/update/{id}")
	public String update(@PathVariable String id, Model model, HttpServletRequest request) {

		try {
			this.populateFormData(model);
			DataModel datamodel = this.dataModelService.getDataModelById(id);
			
			if (datamodel != null) {
				log.debug("Update Data Model");
				model.addAttribute("datamodel", datamodel);
				model.addAttribute("currentUser", utils.getUserId());
				return DATAMOD_CREATE;
			} else {
				return DATAMOD_CREATE;
			}
		} catch (Exception e) {
			log.error("Cannot update datamodel: " + e.getMessage());
			return DATAMOD_CREATE;
		}
	}

	@PutMapping(value = "/update/{id}", produces = "text/html")
	public String updateDataModel(@PathVariable String id, Model model, @ModelAttribute DataModel datamodel,
			RedirectAttributes redirect, HttpServletRequest request) {
		if(!dataModelService.validateJSON(datamodel)){
			utils.addRedirectMessage(" Error, The JSON entered is not valid ", redirect);
			return "redirect:/datamodels/update/" + id;
		}
		if (datamodel != null) {
			datamodel.setUser(userService.getUserByIdentification(utils.getUserId()));
			if (!this.utils.getUserId().equals(datamodel.getUser().getUserId()) && !utils.isAdministrator())
				return "error/403";
			try {
				this.dataModelService.updateDataModel(datamodel);
			} catch (DataModelServiceException e) {
				log.debug("Could not update the Data Model");
				utils.addRedirectMessage("datamodel.error.update", redirect);
				return DATAMOD_CREATE;
			}
		} else {
			return "redirect:/datamodels/update/" + id;
		}
		model.addAttribute("Datamodel", datamodel);
		log.debug("Data Mode has been update succesfully");
		return "redirect:/datamodels/show/" + datamodel.getId();
	}

	@DeleteMapping("/delete/{id}")
	public ResponseEntity<String> deleteDataModel(Model model, @PathVariable("id") String id, RedirectAttributes redirect) {
		DataModel dataModel = dataModelService.getDataModelById(id);
		String ontologies = dataModelService.getOntologiesById(dataModel);
		if(opResourceService.isResourceSharedInAnyProject(dataModel)) {
			return new ResponseEntity<>("messageNotDeleteDataModelApp", HttpStatus.INTERNAL_SERVER_ERROR);
		}
		if(ontologies == "") {
			if (dataModel != null) {
				try {
					if(this.dataModelService.deleteDataModel(id)) {
						return new ResponseEntity<>("messageDeletedSuccessfully", HttpStatus.OK);
					}
					return new ResponseEntity<>("messageNotLastVersion", HttpStatus.INTERNAL_SERVER_ERROR);
				} catch (DataModelServiceException e) {
					return new ResponseEntity<>("messageNotDeleteDataModel", HttpStatus.INTERNAL_SERVER_ERROR);
				}
			} else {
				return new ResponseEntity<>("messageNotExistDataModel", HttpStatus.INTERNAL_SERVER_ERROR);
			}
		}else {
			return new ResponseEntity<>(ontologies, HttpStatus.BAD_REQUEST);
		}
	}
}
