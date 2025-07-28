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
package com.minsait.onesait.platform.controlpanel.rest.management.project;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.minsait.onesait.platform.config.services.project.ProjectResourceAccessDTO;
import com.minsait.onesait.platform.config.model.App;
import com.minsait.onesait.platform.config.model.AppRole;
import com.minsait.onesait.platform.config.model.Project;
import com.minsait.onesait.platform.config.model.ProjectList;
import com.minsait.onesait.platform.config.model.ProjectResourceAccess;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.base.OPResource.Resources;
import com.minsait.onesait.platform.config.services.app.AppService;
import com.minsait.onesait.platform.config.services.form.FormDTO;
import com.minsait.onesait.platform.config.services.form.FormService;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.config.services.project.ProjectDTO;
import com.minsait.onesait.platform.config.services.project.ProjectResourceRestRealmDTO;
import com.minsait.onesait.platform.config.services.project.ProjectResourceRestUserDTO;
import com.minsait.onesait.platform.config.services.project.ProjectService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.config.services.webproject.WebProjectDTO;
import com.minsait.onesait.platform.config.services.webproject.WebProjectService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;

@Tag(name = "Projects Management")
@RestController
@RequestMapping("api/projects")
@Slf4j
public class ProjectManagementController {

	@Autowired
	private ProjectService projectService;
	@Autowired
	private FormService formService;
	@Autowired
	private OPResourceService resourceService;
	@Autowired
	private AppService appService;
	@Autowired
	private UserService userService;
	@Autowired
	private AppWebUtils utils;
	@Autowired
	private HttpSession httpSession;
	@Autowired
	private WebProjectService webProjectService;

	private static final String ERROR_USER_NOT_FOUND = "Invalid input data: User not found";
	private static final String ERROR_REALM_NOT_FOUND = "Invalid input data: Realm not found";
	private static final String ERROR_USER_IN_PROJECT = "Invalid input data: User is already in the project";
	private static final String ERROR_USER_NOT_IN_PROJECT = "Invalid input data: User is not in the project";
	private static final String ERROR_REALM_IN_PROJECT = "Invalid input data: There is realm already asigned to project";
	private static final String ERROR_REALM_NOT_IN_PROJECT = "Invalid input data: There is no realm asigned to project";
	private static final String ERROR_USERACCESS_ROL = "Not possible to give access to administrator: role not allowed";
	private static final String ERROR_RESOURCES_IN_PROJECT = "There are resources still attached to users in the project";
	private static final String ERROR_403 = "error/403";
	private static final String APP_WIZARD_ID = "appWizardId";

	@Operation(summary = "List projects")
	@GetMapping(value = "/")
	public ResponseEntity<?> listProjects() {
		try {

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			final JSONArray responseInfo = new JSONArray();

			final List<Project> projects = projectService.getProjectsForUser(userId);

			for (Project currentProject : projects) {
				final JSONObject jsonAccess = new JSONObject();
				jsonAccess.put("name", currentProject.getIdentification());
				jsonAccess.put("description", currentProject.getDescription());
				jsonAccess.put("type", currentProject.getType());
				if (currentProject.getApp() != null) {
					jsonAccess.put("realm", currentProject.getApp().getIdentification());
				} else {
					jsonAccess.put("realm", "");
				}
				responseInfo.put(jsonAccess);
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Operation(summary = "Get project by identification")
	@GetMapping(value = "/{project}")
	public ResponseEntity<?> getByIdentification(
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {
		try {

			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			final JSONArray responseInfo = new JSONArray();

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			final Project currentProject = projectService.getByName(projectId);
			final Set<ProjectResourceAccess> userAccesses = projectService.getAllResourcesAccesses(project.getId());

			final JSONArray resources = projectService.resourceAccessestoJson(userAccesses, project);
			final JSONArray users = projectService.projectUserstoJson(project);

			final JSONObject jsonAccess = new JSONObject();
			jsonAccess.put("name", currentProject.getIdentification());
			jsonAccess.put("description", currentProject.getDescription());
			jsonAccess.put("type", currentProject.getType());
			if (currentProject.getApp() != null) {
				jsonAccess.put("realm", currentProject.getApp().getIdentification());
			} else {
				jsonAccess.put("realm", "");
			}
			jsonAccess.put("resources", resources);
			jsonAccess.put("users", users);

			responseInfo.put(jsonAccess);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Deprecated
	@Operation(summary = "Create project")
	@PostMapping(value = "/create")
	public ResponseEntity<?> createProject(@Valid @RequestBody ProjectRestDTO projectDTO) {

		try {

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (userService.isUserAdministrator(user)) {
				return new ResponseEntity<>(String.format("User with role ADMINISTRATOR cannot create projects"),
						HttpStatus.UNAUTHORIZED);
			}

			final Project existingProject = projectService.getByName(projectDTO.getIdentification());

			if (existingProject != null) {
				return new ResponseEntity<>(
						String.format("Project with id %s already exists", projectDTO.getIdentification()),
						HttpStatus.BAD_REQUEST);
			}

			if (projectDTO.getIdentification().equals("") || projectDTO.getDescription().equals("")) {
				return new ResponseEntity<>(String.format("Missing input data"), HttpStatus.BAD_REQUEST);
			}

			if (!projectDTO.getIdentification().matches(AppWebUtils.IDENTIFICATION_PATERN)) {
				return new ResponseEntity<>("Identification Error: Use alphanumeric characters and '-', '_'",
						HttpStatus.BAD_REQUEST);
			}

			final ProjectDTO projDTO = new ProjectDTO();
			projDTO.setDescription(projectDTO.getDescription());
			projDTO.setIdentification(projectDTO.getIdentification());
			projDTO.setType(projectDTO.getType());
			projDTO.setUser(user.getUserId());
			projectService.createProject(projDTO);

			return new ResponseEntity<>("OK", HttpStatus.OK);

		} catch (

		final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Operation(summary = "Create project")
	@PostMapping(value = "/")
	public ResponseEntity<?> newProject(@Valid @RequestBody ProjectRestDTO projectDTO,
			@RequestParam(name = "viaWizard", required = false) Boolean viaWizard) {

		try {

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (userService.isUserAdministrator(user)) {
				return new ResponseEntity<>(String.format("User with role ADMINISTRATOR cannot create projects"),
						HttpStatus.UNAUTHORIZED);
			}

			final Project existingProject = projectService.getByName(projectDTO.getIdentification());

			if (existingProject != null) {
				return new ResponseEntity<>(
						String.format("Project with id %s already exists", projectDTO.getIdentification()),
						HttpStatus.BAD_REQUEST);
			}

			if (projectDTO.getIdentification().equals("") || projectDTO.getDescription().equals("")) {
				return new ResponseEntity<>(String.format("Missing input data"), HttpStatus.BAD_REQUEST);
			}

			final ProjectDTO projDTO = new ProjectDTO();
			projDTO.setDescription(projectDTO.getDescription());
			projDTO.setIdentification(projectDTO.getIdentification());
			projDTO.setType(projectDTO.getType());
			projDTO.setUser(user.getUserId());
			final Project project = projectService.createProject(projDTO);
			if (viaWizard != null && viaWizard) {
				httpSession.setAttribute(APP_WIZARD_ID, project.getId());
			}
			return new ResponseEntity<>("OK", HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Operation(summary = "Create project")
	@PostMapping(value = "/withimage", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> newProjectWithImage(@RequestParam("identification") @Valid String identification,
			@RequestParam("type") @NotNull Project.ProjectType type, @RequestParam("description") String description,
			@RequestPart(value = "image", required = false) MultipartFile image) throws IOException {
		final String userId = utils.getUserId();
		final User user = userService.getUser(userId);
		if (user == null) {
			return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
		}

		if (userService.isUserAdministrator(user)) {
			return new ResponseEntity<>(String.format("User with role ADMINISTRATOR cannot create projects"),
					HttpStatus.UNAUTHORIZED);
		}

		try {
			if (identification == null || identification.isEmpty()) {
				return new ResponseEntity<>(String.format("Identification is null", userId), HttpStatus.BAD_REQUEST);
			}

			if (type == null) {
				return new ResponseEntity<>(String.format("Type is null", userId), HttpStatus.BAD_REQUEST);
			}

			if (description == null || description.isEmpty()) {
				return new ResponseEntity<>(String.format("Description is null", userId), HttpStatus.BAD_REQUEST);
			}
			final ProjectRestDTO projectDTO = new ProjectRestDTO();
			projectDTO.setDescription(description);
			projectDTO.setIdentification(identification);
			projectDTO.setType(type);
			if (image == null) {
				projectDTO.setImage(null);
			} else {
				projectDTO.setImage(image);
			}
			final Project existingProject = projectService.getByName(projectDTO.getIdentification());

			if (existingProject != null) {
				return new ResponseEntity<>(
						String.format("Project with id %s already exists", projectDTO.getIdentification()),
						HttpStatus.BAD_REQUEST);
			}

			if (projectDTO.getIdentification().equals("") || projectDTO.getDescription().equals("")) {
				return new ResponseEntity<>(String.format("Missing input data"), HttpStatus.BAD_REQUEST);
			}

			final ProjectDTO projDTO = new ProjectDTO();
			projDTO.setDescription(projectDTO.getDescription());
			projDTO.setIdentification(projectDTO.getIdentification());
			projDTO.setType(projectDTO.getType());
			projDTO.setUser(user.getUserId());
			if (projectDTO.getImage() != null) {
				projDTO.setImage(projectDTO.getImage().getSize() != 0 ? projectDTO.getImage() : null);
			}
			projectService.createProject(projDTO);
			final Project projectDb = projectService.getByName(identification);
			projectService.addUserToProject(projectDb.getUser().getUserId(), projectDb.getId());
			return new ResponseEntity<>("OK", HttpStatus.OK);

		} catch (

		final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Operation(summary = "Update project with Image")
	@PostMapping(value = "/update/withimage/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public ResponseEntity<?> updateProjectWithImage(@RequestParam("id") @Valid String id,
			@RequestParam("type") @NotNull Project.ProjectType type, @RequestParam("description") String description,
			@RequestPart(value = "image", required = false) MultipartFile image) throws IOException {
		if (!projectService.isUserAuthorized(id, utils.getUserId())) {
			return new ResponseEntity<>(ERROR_403, HttpStatus.FORBIDDEN);
		}
		projectService.updateProjectWithImage(id, type, description, image);
		return new ResponseEntity<>("OK", HttpStatus.OK);
	}

	@Operation(summary = "Delete project")
	@DeleteMapping(value = "/{project}")
	public ResponseEntity<?> deleteProject(
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			projectService.deleteProject(project.getId());

			return new ResponseEntity<>("OK", HttpStatus.OK);

		} catch (

		final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Deprecated
	@Operation(summary = "Get all resources from a project")
	@GetMapping(value = "/{project}/getAllResources")
	public ResponseEntity<?> getAllResources(
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			final Set<ProjectResourceAccess> userAccesses = projectService.getAllResourcesAccesses(project.getId());

			final JSONArray responseInfo = projectService.resourceAccessestoJson(userAccesses, project);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Operation(summary = "Get all resources from a project")
	@GetMapping(value = "/{project}/resources")
	public ResponseEntity<?> allResources(
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			final Set<ProjectResourceAccess> userAccesses = new HashSet<ProjectResourceAccess>(
					projectService.getResourcesAccessesForUserAdminOrOwner(project.getId(), userId));

			final JSONArray responseInfo = projectService.resourceAccessestoJson(userAccesses, project);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Deprecated
	@Operation(summary = "Get all users from a project")
	@GetMapping(value = "/{project}/getAllUsers")
	public ResponseEntity<?> getAllUsers(
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			final JSONArray responseInfo = projectService.projectUserstoJson(project);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Operation(summary = "Get all users from a project")
	@GetMapping(value = "/{project}/users")
	public ResponseEntity<?> allUsers(
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			final JSONArray responseInfo = projectService.projectUserstoJson(project);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Operation(summary = "Get all users App Developers from a project")
	@GetMapping(value = "/{project}/usersAppDevelopers")
	public ResponseEntity<?> allUsersAppDeveloper(
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			final JSONArray responseInfo = projectService.projectUsersAppDevelopertoJson(project);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Operation(summary = "Get all forms from a project")
	@PostMapping(value = "/{project}/forms")
	public ResponseEntity<?> getAllForms(
			@Parameter(description = "Project Id", required = true) @PathVariable("project") String projectId,
			@Valid @RequestBody List<String> formIds) {

		try {

			final Project project = projectService.getById(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}
			final List<FormDTO> forms = new ArrayList<>();

			for (final String formId : formIds) {
				final FormDTO form = formService.getFormById(formId);
				if (form != null) {
					forms.add(form);
				}
			}

			final JSONArray responseInfo = new JSONArray(forms);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Deprecated
	@Operation(summary = "Get resources from project and user")
	@GetMapping(value = "/{project}/getResources/{user}")
	public ResponseEntity<?> getResourcesForProjectAndUser(
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId,
			@Parameter(description = "User Id", required = true) @PathVariable("user") String userId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String loggedUserId = utils.getUserId();
			final User loggedUser = userService.getUser(loggedUserId);
			if (loggedUser == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", loggedUserId),
						HttpStatus.BAD_REQUEST);
			}

			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!(loggedUserId.equals(userId) || projectService.isUserAuthorized(project.getId(), loggedUserId))) {
				return new ResponseEntity<>(String.format("User is not authorized in project", userId),
						HttpStatus.UNAUTHORIZED);
			}

			if (!projectService.isUserInProject(userId, project.getId())) {
				return new ResponseEntity<>(String.format("User with id %s is not in project", userId),
						HttpStatus.UNAUTHORIZED);
			}

			final Set<ProjectResourceAccess> userAccesses = projectService.getResourcesAccessesForUser(project.getId(),
					userId);

			final JSONArray responseInfo = projectService.resourceAccessestoJson(userAccesses, project);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Operation(summary = "Get resources from project and user")
	@GetMapping(value = "/{project}/resources/{user}")
	public ResponseEntity<?> resourcesFromProjectAndUser(
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId,
			@Parameter(description = "User Id", required = true) @PathVariable("user") String userId,
			HttpServletResponse response) {

		try {
			utils.cleanInvalidSpringCookie(response);
			final ProjectList project = projectService.getByNameForList(projectId);
			
			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}
			
			final String loggedUserId = utils.getUserId();
			final User loggedUser = userService.getUser(loggedUserId);
			if (loggedUser == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", loggedUserId),
						HttpStatus.BAD_REQUEST);
			}
			
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}
			
			if (!projectService.isUserInProject(userId, project.getId())) {
				return new ResponseEntity<>(String.format("User with id %s is not in project", userId),
						HttpStatus.UNAUTHORIZED);
			}
			
			if (!(loggedUserId.equals(userId) || projectService.isUserAuthorized(project.getId(), loggedUserId))) {
				return new ResponseEntity<>(
						String.format("User %s is not allowed to perform the operation", loggedUserId),
						HttpStatus.UNAUTHORIZED);
			}
			
			Set<ProjectResourceAccess> userAccesses = null;

			if (projectService.isUserAuthorized(project.getId(), userId)) {
				userAccesses = new HashSet<>(
						projectService.getResourcesAccessesForUserAdminOrOwner(project.getId(), userId));
			} else {
				userAccesses = projectService.getResourcesAccessesForUser(project.getId(), userId);
			}
			
			userAccesses.forEach(userAccess -> userAccess.setUser(user));
			userAccesses.forEach(userAccess -> userAccess.setAccess_all(null));
			
			project.setApp(null);

			final JSONArray responseInfo = projectService.resourceAccessestoJson(userAccesses, project);
			
			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Deprecated
	@Operation(summary = "Get resources from project and appRole")
	@GetMapping(value = "/{project}/getResourcesRole/{appRole}")
	public ResponseEntity<?> getResourcesForProjectAndAppRole(
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId,
			@Parameter(description = "AppRole Id", required = true) @PathVariable("appRole") String appRoleName) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User loggedUser = userService.getUser(userId);

			if (loggedUser == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (project.getApp() == null) {
				return new ResponseEntity<>(String.format("Project has no realm associated"), HttpStatus.BAD_REQUEST);
			}

			final App app = project.getApp();
			final AppRole appRole = appService.getByRoleNameAndApp(appRoleName, app);
			if (appRole == null) {
				return new ResponseEntity<>(String.format("Role not found with id %s", appRoleName),
						HttpStatus.BAD_REQUEST);
			}

			final Set<ProjectResourceAccess> appRoleAccesses = projectService
					.getResourcesAccessesForAppRole(project.getId(), appRole.getId());

			final JSONArray responseInfo = projectService.resourceAccessestoJson(appRoleAccesses, project);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Operation(summary = "Get resources from project and appRole")
	@GetMapping(value = "/{project}/resources/role/{appRole}")
	public ResponseEntity<?> resourcesFromProjectAndAppRole(
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId,
			@Parameter(description = "AppRole Id", required = true) @PathVariable("appRole") String appRoleName,
			HttpServletResponse response) {

		try {
			utils.cleanInvalidSpringCookie(response);
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User loggedUser = userService.getUser(userId);

			if (loggedUser == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (project.getApp() == null) {
				return new ResponseEntity<>(String.format("Project has no realm associated"), HttpStatus.BAD_REQUEST);
			}

			final App app = project.getApp();
			final AppRole appRole = appService.getByRoleNameAndApp(appRoleName, app);
			if (appRole == null) {
				return new ResponseEntity<>(String.format("Role not found with id %s", appRoleName),
						HttpStatus.BAD_REQUEST);
			}

			Set<ProjectResourceAccess> appRoleAccesses = null;

			if (projectService.isUserAuthorized(project.getId(), loggedUser.getUserId())) {
				appRoleAccesses = projectService.getResourcesAccessesForAppRole(project.getId(), appRole.getId());
			} else {
				if (appRole.getAppUsers().stream().filter(appUser -> appUser.getUser().equals(loggedUser)).findAny()
						.isPresent()) {
					appRoleAccesses = projectService.getResourcesAccessesForAppRole(project.getId(), appRole.getId());
				} else {
					return new ResponseEntity<>(
							String.format("User %s is not allowed to perform the operation", userId),
							HttpStatus.UNAUTHORIZED);
				}
			}

			appRoleAccesses.forEach(appRoleAccess -> appRoleAccess.setAppRole(appRole));
			appRoleAccesses.forEach(appRoleAccess -> appRoleAccess.setAccess_all(null));

			final JSONArray responseInfo = projectService.resourceAccessestoJson(appRoleAccesses, project);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Deprecated
	@Operation(summary = "Associate resources to a project by user")
	@PostMapping(value = "/{project}/associateResourcesByUser")
	public ResponseEntity<?> associateResourceByUser(
			@Valid @RequestBody List<ProjectResourceRestUserDTO> projectResources,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)
					&& !projectService.isUserInProject(userId, project.getId())) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			if (project.getApp() != null) {
				return new ResponseEntity<>(String.format("There is a realm already associated with this project"),
						HttpStatus.BAD_REQUEST);
			}

			final JSONObject responseInfo = new JSONObject();
			final List<String> userIds = new ArrayList<>();
			final List<String> resources = new ArrayList<>();
			final List<String> versions = new ArrayList<>();
			final List<String> resourceTypes = new ArrayList<>();
			final List<String> resourceAccessTypes = new ArrayList<>();
			Integer version;
			String idFile = null;

			if (projectResources.get(0).getResourceType().equals(Resources.BINARYFILE)) {
				idFile = projectResources.get(0).getId();
			}
			projectResources.sort(Comparator.comparing(ProjectResourceRestUserDTO::getResourceType).reversed());
			for (final ProjectResourceRestUserDTO projectResource : projectResources) {
				userIds.add(projectResource.getUserId());
				resources.add(projectResource.getResource());
				resourceTypes.add(projectResource.getResourceType().toString());
				version = projectResource.getVersion();
				if (version == null) {
					versions.add(null);
				} else {
					versions.add(version.toString());
				}
				resourceAccessTypes.add(projectResource.getAccessType().toString());
			}

			final List<String> created = resourceService.createAuthorizations(projectId, userIds, resources, versions,
					resourceTypes, resourceAccessTypes, userId, idFile);

			final Iterator<String> i1 = resources.iterator();
			final Iterator<String> i2 = resourceTypes.iterator();
			final Iterator<String> i3 = userIds.iterator();
			final Iterator<String> i4 = resourceAccessTypes.iterator();
			final Iterator<String> i5 = created.iterator();
			while (i1.hasNext() && i2.hasNext() && i3.hasNext()) {
				responseInfo.put(i1.next() + " (" + i2.next() + ")" + " for " + i3.next() + " (" + i4.next() + ")",
						i5.next());
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (

		final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Operation(summary = "Associate resources to a project by user")
	@PostMapping(value = "/{project}/resources/user")
	public ResponseEntity<?> addResourceByUser(@Valid @RequestBody List<ProjectResourceRestUserDTO> projectResources,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final ProjectList project = projectService.getByNameForList(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			if (project.getApp() != null) {
				return new ResponseEntity<>(String.format("There is a realm already associated with this project"),
						HttpStatus.BAD_REQUEST);
			}

			final JSONObject responseInfo = new JSONObject();
			final List<String> userIds = new ArrayList<>();
			final List<String> resources = new ArrayList<>();
			final List<String> versions = new ArrayList<>();
			final List<String> resourceTypes = new ArrayList<>();
			final List<String> resourceAccessTypes = new ArrayList<>();
			Integer version;
			String idFile = null;

			if (projectResources.get(0).getResourceType().equals(Resources.BINARYFILE)) {
				idFile = projectResources.get(0).getId();
			}
			projectResources.sort(Comparator.comparing(ProjectResourceRestUserDTO::getResourceType).reversed());
			for (final ProjectResourceRestUserDTO projectResource : projectResources) {
				userIds.add(projectResource.getUserId());
				resources.add(projectResource.getResource());
				resourceTypes.add(projectResource.getResourceType().toString());
				version = projectResource.getVersion();
				if (version == null) {
					versions.add(null);
				} else {
					versions.add(version.toString());
				}
				resourceAccessTypes.add(projectResource.getAccessType().toString());
			}

			final List<String> created = resourceService.createAuthorizations(projectId, userIds, resources, versions,
					resourceTypes, resourceAccessTypes, userId, idFile);

			final Iterator<String> i1 = resources.iterator();
			final Iterator<String> i2 = resourceTypes.iterator();
			final Iterator<String> i3 = userIds.iterator();
			final Iterator<String> i4 = resourceAccessTypes.iterator();
			final Iterator<String> i5 = created.iterator();
			while (i1.hasNext() && i2.hasNext() && i3.hasNext()) {
				responseInfo.put(i1.next() + " (" + i2.next() + ")" + " for " + i3.next() + " (" + i4.next() + ")",
						i5.next());
			}
			
			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (

		final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Deprecated
	@Operation(summary = "Disassociate resources to a project by user")
	@DeleteMapping(value = "/{project}/disassociateResourcesByUser")
	public ResponseEntity<?> disassociateResourceByUser(
			@Valid @RequestBody List<ProjectResourceRestUserDTO> projectResources,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			if (project.getApp() != null) {
				return new ResponseEntity<>(String.format("There is a realm already associated with this project"),
						HttpStatus.BAD_REQUEST);
			}

			final JSONObject responseInfo = new JSONObject();
			final List<String> userIds = new ArrayList<>();
			final List<String> resources = new ArrayList<>();
			final List<String> versions = new ArrayList<>();
			final List<String> resourceTypes = new ArrayList<>();
			final List<String> resourceAccessTypes = new ArrayList<>();
			Integer version;
			String idFile = null;

			if (projectResources.get(0).getResourceType().equals(Resources.BINARYFILE)) {
				idFile = projectResources.get(0).getId();
			}
			for (final ProjectResourceRestUserDTO projectResource : projectResources) {
				userIds.add(projectResource.getUserId());
				resources.add(projectResource.getResource());
				resourceTypes.add(projectResource.getResourceType().toString());
				version = projectResource.getVersion();
				if (version == null) {
					versions.add(null);
				} else {
					versions.add(version.toString());
				}
				resourceAccessTypes.add(projectResource.getAccessType().toString());
			}

			final List<String> deleted = resourceService.deleteAuthorizations(projectId, userIds, resources, versions,
					resourceTypes, resourceAccessTypes, userId, idFile);

			final Iterator<String> i1 = resources.iterator();
			final Iterator<String> i2 = resourceTypes.iterator();
			final Iterator<String> i3 = userIds.iterator();
			final Iterator<String> i4 = resourceAccessTypes.iterator();
			final Iterator<String> i5 = deleted.iterator();
			while (i1.hasNext() && i2.hasNext() && i3.hasNext()) {
				responseInfo.put(i1.next() + " (" + i2.next() + ")" + " for " + i3.next() + " (" + i4.next() + ")",
						i5.next());
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Operation(summary = "Disassociate resources to a project by user")
	@DeleteMapping(value = "/{project}/resources/user")
	public ResponseEntity<?> suppressResourceByUser(
			@Valid @RequestBody List<ProjectResourceRestUserDTO> projectResources,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {

			final ProjectList project = projectService.getByNameForList(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			if (project.getApp() != null) {
				return new ResponseEntity<>(String.format("There is a realm already associated with this project"),
						HttpStatus.BAD_REQUEST);
			}

			final JSONObject responseInfo = new JSONObject();
			final List<String> userIds = new ArrayList<>();
			final List<String> resources = new ArrayList<>();
			final List<String> versions = new ArrayList<>();
			final List<String> resourceTypes = new ArrayList<>();
			final List<String> resourceAccessTypes = new ArrayList<>();
			Integer version;
			String idFile = null;

			if (projectResources.get(0).getResourceType().equals(Resources.BINARYFILE)) {
				idFile = projectResources.get(0).getId();
			}
			for (final ProjectResourceRestUserDTO projectResource : projectResources) {
				userIds.add(projectResource.getUserId());
				resources.add(projectResource.getResource());
				resourceTypes.add(projectResource.getResourceType().toString());
				version = projectResource.getVersion();
				if (version == null) {
					versions.add(null);
				} else {
					versions.add(version.toString());
				}
				resourceAccessTypes.add(projectResource.getAccessType().toString());
			}

			final List<String> deleted = resourceService.deleteAuthorizations(projectId, userIds, resources, versions,
					resourceTypes, resourceAccessTypes, userId, idFile);

			final Iterator<String> i1 = resources.iterator();
			final Iterator<String> i2 = resourceTypes.iterator();
			final Iterator<String> i3 = userIds.iterator();
			final Iterator<String> i4 = resourceAccessTypes.iterator();
			final Iterator<String> i5 = deleted.iterator();
			while (i1.hasNext() && i2.hasNext() && i3.hasNext()) {
				responseInfo.put(i1.next() + " (" + i2.next() + ")" + " for " + i3.next() + " (" + i4.next() + ")",
						i5.next());
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Deprecated
	@Operation(summary = "Associate resources to a project by realm")
	@PostMapping(value = "/{project}/associateResourcesByRealm")
	public ResponseEntity<?> associateResourceByRealm(
			@Valid @RequestBody List<ProjectResourceRestRealmDTO> projectResources,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)
					&& !projectService.isUserInProject(userId, project.getId())) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			if (project.getApp() == null) {
				return new ResponseEntity<>(String.format("There is no realm associated with this project"),
						HttpStatus.BAD_REQUEST);
			}

			final JSONObject responseInfo = new JSONObject();
			final List<String> realmIds = new ArrayList<>();
			final List<String> roleIds = new ArrayList<>();
			final List<String> resources = new ArrayList<>();
			final List<String> versions = new ArrayList<>();
			final List<String> resourceTypes = new ArrayList<>();
			final List<String> resourceAccessTypes = new ArrayList<>();
			Integer version;
			String idFile = null;

			if (projectResources.get(0).getResourceType().equals(Resources.BINARYFILE)) {
				idFile = projectResources.get(0).getId();
			}

			projectResources.sort(Comparator.comparing(ProjectResourceRestRealmDTO::getResourceType).reversed());
			for (final ProjectResourceRestRealmDTO projectResource : projectResources) {
				realmIds.add(projectResource.getRealm());
				roleIds.add(projectResource.getRole());
				resources.add(projectResource.getResource());
				resourceTypes.add(projectResource.getResourceType().toString());
				version = projectResource.getVersion();
				if (version == null) {
					versions.add(null);
				} else {
					versions.add(version.toString());
				}
				resourceAccessTypes.add(projectResource.getAccessType().toString());
			}

			final List<String> created = resourceService.createRealmAuthorizations(projectId, realmIds, roleIds,
					resources, versions, resourceTypes, resourceAccessTypes, userId, idFile);

			final Iterator<String> i1 = resources.iterator();
			final Iterator<String> i2 = resourceTypes.iterator();
			final Iterator<String> i3 = realmIds.iterator();
			final Iterator<String> i4 = roleIds.iterator();
			final Iterator<String> i5 = resourceAccessTypes.iterator();
			final Iterator<String> i6 = created.iterator();
			while (i1.hasNext() && i2.hasNext() && i3.hasNext()) {
				responseInfo.put(i1.next() + " (" + i2.next() + ")" + " for " + i3.next() + " - ROLE " + i4.next()
						+ " (" + i5.next() + ")", i6.next());
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Operation(summary = "Associate resources to a project by realm")
	@PostMapping(value = "/{project}/resources/realm")
	public ResponseEntity<?> addResourceByRealm(@Valid @RequestBody List<ProjectResourceRestRealmDTO> projectResources,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			if (project.getApp() == null) {
				return new ResponseEntity<>(String.format("There is no realm associated with this project"),
						HttpStatus.BAD_REQUEST);
			}

			final JSONObject responseInfo = new JSONObject();
			final List<String> realmIds = new ArrayList<>();
			final List<String> roleIds = new ArrayList<>();
			final List<String> resources = new ArrayList<>();
			final List<String> versions = new ArrayList<>();
			final List<String> resourceTypes = new ArrayList<>();
			final List<String> resourceAccessTypes = new ArrayList<>();
			String id;
			Integer version;
			String idFile = null;

			if (projectResources.get(0).getResourceType().equals(Resources.BINARYFILE)) {
				idFile = projectResources.get(0).getId();
			}

			projectResources.sort(Comparator.comparing(ProjectResourceRestRealmDTO::getResourceType).reversed());
			for (final ProjectResourceRestRealmDTO projectResource : projectResources) {
				final String resourceType = projectResource.getResourceType().toString();
				realmIds.add(projectResource.getRealm());
				roleIds.add(projectResource.getRole());
				resources.add(projectResource.getResource());
				resourceTypes.add(resourceType);
				version = projectResource.getVersion();
				id = idFile;
				if (version == null) {
					versions.add(null);
				} else {
					versions.add(version.toString());
				}
				resourceAccessTypes.add(projectResource.getAccessType().toString());
			}

			final List<String> created = resourceService.createRealmAuthorizations(projectId, realmIds, roleIds,
					resources, versions, resourceTypes, resourceAccessTypes, userId, idFile);

			final Iterator<String> i1 = resources.iterator();
			final Iterator<String> i2 = resourceTypes.iterator();
			final Iterator<String> i3 = realmIds.iterator();
			final Iterator<String> i4 = roleIds.iterator();
			final Iterator<String> i5 = resourceAccessTypes.iterator();
			final Iterator<String> i6 = created.iterator();
			while (i1.hasNext() && i2.hasNext() && i3.hasNext()) {
				responseInfo.put(i1.next() + " (" + i2.next() + ")" + " for " + i3.next() + " - ROLE " + i4.next()
						+ " (" + i5.next() + ")", i6.next());
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Operation(summary = "Add a web project to an existing project")
	@PostMapping("addwebproject")
	public ResponseEntity<?> addWebProject(
			@Parameter(description = "ID of the web project to add", required = true) @RequestParam("webProject") String webProjectId,
			@Parameter(description = "ID of the project to which the web project will be added", required = true) @RequestParam("project") String projectId) {

		final Project project = projectService.getByName(projectId);
		final WebProjectDTO wp = webProjectService.getWebProjectByName(webProjectId, utils.getUserId());
		if (project == null) {
			return new ResponseEntity<>("Project not found", HttpStatus.NOT_FOUND);
		}

		if (!projectService.isUserAuthorized(project.getId(), utils.getUserId())) {
			return new ResponseEntity<>("User is not authorized", HttpStatus.FORBIDDEN);
		}

		projectService.addWebProject(wp.getId(), project.getId(), utils.getUserId());
		return new ResponseEntity<>("Web project added successfully", HttpStatus.OK);
	}

	@Deprecated
	@Operation(summary = "Disassociate resource to a project by realm")
	@DeleteMapping(value = "/{project}/disassociateResourcesByRealm")
	public ResponseEntity<?> disassociateResourceByRealm(
			@Valid @RequestBody List<ProjectResourceRestRealmDTO> projectResources,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			if (project.getApp() == null) {
				return new ResponseEntity<>(String.format("There is no realm associated with this project"),
						HttpStatus.BAD_REQUEST);
			}

			final JSONObject responseInfo = new JSONObject();
			final List<String> realmIds = new ArrayList<>();
			final List<String> roleIds = new ArrayList<>();
			final List<String> resources = new ArrayList<>();
			final List<String> versions = new ArrayList<>();
			final List<String> resourceTypes = new ArrayList<>();
			final List<String> resourceAccessTypes = new ArrayList<>();
			String id;
			Integer version;
			String idFile = null;

			if (projectResources.get(0).getResourceType().equals(Resources.BINARYFILE)) {
				idFile = projectResources.get(0).getId();
			}
			for (final ProjectResourceRestRealmDTO projectResource : projectResources) {
				realmIds.add(projectResource.getRealm());
				roleIds.add(projectResource.getRole());
				resources.add(projectResource.getResource());
				resourceTypes.add(projectResource.getResourceType().toString());
				version = projectResource.getVersion();
				id = idFile;
				if (version == null) {
					versions.add(null);
				} else {
					versions.add(version.toString());
				}
				resourceAccessTypes.add(projectResource.getAccessType().toString());
			}

			final List<String> deleted = resourceService.deleteRealmAuthorizations(projectId, realmIds, roleIds,
					resources, versions, resourceTypes, resourceAccessTypes, userId, idFile);

			final Iterator<String> i1 = resources.iterator();
			final Iterator<String> i2 = resourceTypes.iterator();
			final Iterator<String> i3 = realmIds.iterator();
			final Iterator<String> i4 = roleIds.iterator();
			final Iterator<String> i5 = resourceAccessTypes.iterator();
			final Iterator<String> i6 = deleted.iterator();
			while (i1.hasNext() && i2.hasNext() && i3.hasNext()) {
				responseInfo.put(i1.next() + " (" + i2.next() + ")" + " for " + i3.next() + " - ROLE " + i4.next()
						+ " (" + i5.next() + ")", i6.next());
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (

		final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Operation(summary = "Disassociate resource to a project by realm")
	@DeleteMapping(value = "/{project}/resources/realm")
	public ResponseEntity<?> suppressResourceByRealm(
			@Valid @RequestBody List<ProjectResourceRestRealmDTO> projectResources,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			if (project.getApp() == null) {
				return new ResponseEntity<>(String.format("There is no realm associated with this project"),
						HttpStatus.BAD_REQUEST);
			}

			final JSONObject responseInfo = new JSONObject();
			final List<String> realmIds = new ArrayList<>();
			final List<String> roleIds = new ArrayList<>();
			final List<String> resources = new ArrayList<>();
			final List<String> versions = new ArrayList<>();
			final List<String> resourceTypes = new ArrayList<>();
			final List<String> resourceAccessTypes = new ArrayList<>();
			String id;
			Integer version;
			String idFile = null;

			if (projectResources.get(0).getResourceType().equals(Resources.BINARYFILE)) {
				idFile = projectResources.get(0).getId();
			}
			for (final ProjectResourceRestRealmDTO projectResource : projectResources) {
				realmIds.add(projectResource.getRealm());
				roleIds.add(projectResource.getRole());
				resources.add(projectResource.getResource());
				resourceTypes.add(projectResource.getResourceType().toString());
				version = projectResource.getVersion();
				id = idFile;
				if (version == null) {
					versions.add(null);
				} else {
					versions.add(version.toString());
				}
				resourceAccessTypes.add(projectResource.getAccessType().toString());
			}

			final List<String> deleted = resourceService.deleteRealmAuthorizations(projectId, realmIds, roleIds,
					resources, versions, resourceTypes, resourceAccessTypes, userId, idFile);

			final Iterator<String> i1 = resources.iterator();
			final Iterator<String> i2 = resourceTypes.iterator();
			final Iterator<String> i3 = realmIds.iterator();
			final Iterator<String> i4 = roleIds.iterator();
			final Iterator<String> i5 = resourceAccessTypes.iterator();
			final Iterator<String> i6 = deleted.iterator();
			while (i1.hasNext() && i2.hasNext() && i3.hasNext()) {
				responseInfo.put(i1.next() + " (" + i2.next() + ")" + " for " + i3.next() + " - ROLE " + i4.next()
						+ " (" + i5.next() + ")", i6.next());
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (

		final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Deprecated
	@Operation(summary = "Associate user to a project")
	@PostMapping(value = "/{project}/associateUser")
	public ResponseEntity<?> associateUserToProject(@Valid @RequestBody List<String> users,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			if (project.getApp() != null) {
				return new ResponseEntity<>(String.format("There is a realm already associated with this project"),
						HttpStatus.BAD_REQUEST);
			}

			final List<String> created = new ArrayList<>();

			for (final String userName : users) {
				final User userTo = userService.getUser(userName);
				if (userTo == null) {
					created.add(ERROR_USER_NOT_FOUND);
				} else if (userTo.isAdmin()) {
					created.add(ERROR_USERACCESS_ROL);
				} else if (projectService.isUserInProjectWithoutOwner(userName, project.getId())) {
					created.add(ERROR_USER_IN_PROJECT);
				} else {
					projectService.addUserToProject(userName, project.getId());
					created.add("OK");
				}

			}

			final JSONObject responseInfo = new JSONObject();
			final Iterator<String> i1 = created.iterator();
			final Iterator<String> i2 = users.iterator();
			while (i1.hasNext() && i2.hasNext()) {
				responseInfo.put(i2.next(), i1.next());
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (

		final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Operation(summary = "Associate user to a project")
	@PostMapping(value = "/{project}/user")
	public ResponseEntity<?> addUserToProject(@Valid @RequestBody List<String> users,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			if (project.getApp() != null) {
				return new ResponseEntity<>(String.format("There is a realm already associated with this project"),
						HttpStatus.BAD_REQUEST);
			}

			final List<String> created = new ArrayList<>();

			for (final String userName : users) {
				final User userTo = userService.getUser(userName);
				if (userTo == null) {
					created.add(ERROR_USER_NOT_FOUND);
				} else if (userTo.isAdmin()) {
					created.add(ERROR_USERACCESS_ROL);
				} else if (projectService.isUserInProjectWithoutOwner(userName, project.getId())) {
					created.add(ERROR_USER_IN_PROJECT);
				} else {
					projectService.addUserToProject(userName, project.getId());
					created.add("OK");
				}

			}

			final JSONObject responseInfo = new JSONObject();
			final Iterator<String> i1 = created.iterator();
			final Iterator<String> i2 = users.iterator();
			while (i1.hasNext() && i2.hasNext()) {
				responseInfo.put(i2.next(), i1.next());
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (

		final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Operation(summary = "Associate user App Developers to a project")
	@PostMapping(value = "/{project}/userAppDeveloper")
	public ResponseEntity<?> addUserAppDeveloperToProject(@Valid @RequestBody List<String> users,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			final List<String> created = new ArrayList<>();

			for (final String userName : users) {
				final User userTo = userService.getUser(userName);
				if (userTo == null) {
					created.add(ERROR_USER_NOT_FOUND);
				} else if (userTo.isAdmin()) {
					created.add(ERROR_USERACCESS_ROL);
				} else if (projectService.isUserAppDeveloperInProjectWithoutOwner(userName, project.getId())) {
					created.add(ERROR_USER_IN_PROJECT);
				} else {
					projectService.addUserAppDeveloperToProject(userName, project.getId());
					created.add("OK");
				}

			}

			final JSONObject responseInfo = new JSONObject();
			final Iterator<String> i1 = created.iterator();
			final Iterator<String> i2 = users.iterator();
			while (i1.hasNext() && i2.hasNext()) {
				responseInfo.put(i2.next(), i1.next());
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (

		final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Deprecated
	@Operation(summary = "Disassociate user to a project")
	@DeleteMapping(value = "/{project}/disassociateUser")
	public ResponseEntity<?> disassociateUserToProject(@Valid @RequestBody List<String> users,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			if (project.getApp() != null) {
				return new ResponseEntity<>(String.format("There is a realm already associated with this project"),
						HttpStatus.BAD_REQUEST);
			}

			final List<String> deleted = new ArrayList<>();

			for (final String userName : users) {
				final User userTo = userService.getUser(userName);
				if (userTo == null) {
					deleted.add(ERROR_USER_NOT_FOUND);
				} else if (!projectService.isUserInProjectWithoutOwner(userName, project.getId())) {
					deleted.add(ERROR_USER_NOT_IN_PROJECT);
				} else {
					projectService.removeUserFromProject(userName, project.getId());
					deleted.add("OK");
				}

			}

			final JSONObject responseInfo = new JSONObject();
			final Iterator<String> i1 = deleted.iterator();
			final Iterator<String> i2 = users.iterator();
			while (i1.hasNext() && i2.hasNext()) {
				responseInfo.put(i2.next(), i1.next());
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (

		final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Operation(summary = "Disassociate user to a project")
	@DeleteMapping(value = "/{project}/user")
	public ResponseEntity<?> suppressUserToProject(@Valid @RequestBody List<String> users,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			if (project.getApp() != null) {
				return new ResponseEntity<>(String.format("There is a realm already associated with this project"),
						HttpStatus.BAD_REQUEST);
			}

			final List<String> deleted = new ArrayList<>();

			for (final String userName : users) {
				final User userTo = userService.getUser(userName);
				if (userTo == null) {
					deleted.add(ERROR_USER_NOT_FOUND);
				} else if (!projectService.isUserInProjectWithoutOwner(userName, project.getId())) {
					deleted.add(ERROR_USER_NOT_IN_PROJECT);
				} else {
					projectService.removeUserFromProject(userName, project.getId());
					deleted.add("OK");
				}

			}

			final JSONObject responseInfo = new JSONObject();
			final Iterator<String> i1 = deleted.iterator();
			final Iterator<String> i2 = users.iterator();
			while (i1.hasNext() && i2.hasNext()) {
				responseInfo.put(i2.next(), i1.next());
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (

		final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Operation(summary = "Disassociate user app developer to a project")
	@DeleteMapping(value = "/{project}/userAppDeveloper")
	public ResponseEntity<?> removeUserAppDeveloperToProject(@Valid @RequestBody List<String> users,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			final List<String> deleted = new ArrayList<>();

			for (final String userName : users) {
				final User userTo = userService.getUser(userName);
				if (userTo == null) {
					deleted.add(ERROR_USER_NOT_FOUND);
				} else if (!projectService.isUserAppDeveloperInProjectWithoutOwner(userName, project.getId())) {
					deleted.add(ERROR_USER_NOT_IN_PROJECT);
				} else {
					projectService.removeUserAppDeveloperFromProject(userName, project.getId());
					deleted.add("OK");
				}

			}

			final JSONObject responseInfo = new JSONObject();
			final Iterator<String> i1 = deleted.iterator();
			final Iterator<String> i2 = users.iterator();
			while (i1.hasNext() && i2.hasNext()) {
				responseInfo.put(i2.next(), i1.next());
			}

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (

		final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Deprecated
	@Operation(summary = "Associate realm to a project")
	@PostMapping(value = "/{project}/associateRealm/{realm}")
	public ResponseEntity<?> associateRealmToProject(
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId,
			@Parameter(description = "Realm Name", required = true) @PathVariable("realm") String realmId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			String created = "";

			final App realm = appService.getAppByIdentification(realmId);
			if (realm == null) {
				created = ERROR_REALM_NOT_FOUND;
			} else if (project.getApp() != null) {
				created = ERROR_REALM_IN_PROJECT;
			} else if (!project.getProjectResourceAccesses().isEmpty()) {
				created = ERROR_RESOURCES_IN_PROJECT;
			} else {
				projectService.setRealm(realmId, project.getId());
				created = "OK";
			}

			final JSONObject responseInfo = new JSONObject();
			responseInfo.put(realmId, created);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Operation(summary = "Associate realm to a project")
	@PostMapping(value = "/{project}/realm/{realm}")
	public ResponseEntity<?> addRealmToProject(
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId,
			@Parameter(description = "Realm Name", required = true) @PathVariable("realm") String realmId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			String created = "";

			final App realm = appService.getAppByIdentification(realmId);
			if (realm == null) {
				created = ERROR_REALM_NOT_FOUND;
			} else if (project.getApp() != null) {
				created = ERROR_REALM_IN_PROJECT;
			} else if (!project.getProjectResourceAccesses().isEmpty()) {
				created = ERROR_RESOURCES_IN_PROJECT;
			} else {
				projectService.setRealm(realmId, project.getId());
				created = "OK";
			}

			final JSONObject responseInfo = new JSONObject();
			responseInfo.put(realmId, created);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}
	}

	@Deprecated
	@Operation(summary = "Disassociate realm to a project")
	@DeleteMapping(value = "/{project}/disassociateRealm/{realm}")
	public ResponseEntity<?> disassociateRealmToProject(
			@Parameter(description = "Realm", required = true) @PathVariable("realm") String realmId,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			String deleted = "";

			final App realm = appService.getAppByIdentification(realmId);
			if (realm == null) {
				deleted = ERROR_REALM_NOT_FOUND;
			} else if (project.getApp() == null) {
				deleted = ERROR_REALM_NOT_IN_PROJECT;
			} else {
				projectService.unsetRealm(realmId, project.getId());
				deleted = "OK";
			}

			final JSONObject responseInfo = new JSONObject();
			responseInfo.put(realmId, deleted);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Operation(summary = "Disassociate realm to a project")
	@DeleteMapping(value = "/{project}/realm/{realm}")
	public ResponseEntity<?> suppressRealmToProject(
			@Parameter(description = "Realm", required = true) @PathVariable("realm") String realmId,
			@Parameter(description = "Project Name", required = true) @PathVariable("project") String projectId) {

		try {
			final Project project = projectService.getByName(projectId);

			if (project == null) {
				return new ResponseEntity<>(String.format("Project not found with id %s", projectId),
						HttpStatus.BAD_REQUEST);
			}

			final String userId = utils.getUserId();
			final User user = userService.getUser(userId);
			if (user == null) {
				return new ResponseEntity<>(String.format("User not found with id %s", userId), HttpStatus.BAD_REQUEST);
			}

			if (!projectService.isUserAuthorized(project.getId(), userId)) {
				return new ResponseEntity<>(String.format("User with id %s is not authorized", userId),
						HttpStatus.UNAUTHORIZED);
			}

			String deleted = "";

			final App realm = appService.getAppByIdentification(realmId);
			if (realm == null) {
				deleted = ERROR_REALM_NOT_FOUND;
			} else if (project.getApp() == null) {
				deleted = ERROR_REALM_NOT_IN_PROJECT;
			} else {
				projectService.unsetRealm(realmId, project.getId());
				deleted = "OK";
			}

			final JSONObject responseInfo = new JSONObject();
			responseInfo.put(realmId, deleted);

			return new ResponseEntity<>(responseInfo.toString(), HttpStatus.OK);

		} catch (final Exception exception) {
			return new ResponseEntity<>(exception.getMessage(), HttpStatus.BAD_REQUEST);
		}

	}

	@Operation(summary = "List resources types")
	@GetMapping(value = "/resourcesTypes")
	public ResponseEntity<?> listResources() {
		return new ResponseEntity<>(Resources.values(), HttpStatus.OK);
	}

}