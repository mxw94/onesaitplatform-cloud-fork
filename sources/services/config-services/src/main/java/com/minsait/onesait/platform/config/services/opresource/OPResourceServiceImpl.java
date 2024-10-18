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
package com.minsait.onesait.platform.config.services.opresource;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import com.minsait.onesait.platform.commons.exception.GenericOPException;
import com.minsait.onesait.platform.config.dto.ProjectUserAccess;
import com.minsait.onesait.platform.config.model.Api;
import com.minsait.onesait.platform.config.model.App;
import com.minsait.onesait.platform.config.model.AppRole;
import com.minsait.onesait.platform.config.model.AppUser;
import com.minsait.onesait.platform.config.model.Configuration;
import com.minsait.onesait.platform.config.model.Ontology;
import com.minsait.onesait.platform.config.model.OntologyUserAccessType;
import com.minsait.onesait.platform.config.model.Project;
import com.minsait.onesait.platform.config.model.ProjectResourceAccess;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessList;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessVersioning;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.base.OPResource.Resources;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.repository.ApiRepository;
import com.minsait.onesait.platform.config.repository.AppRoleRepository;
import com.minsait.onesait.platform.config.repository.AppUserRepository;
import com.minsait.onesait.platform.config.repository.OPResourceRepository;
import com.minsait.onesait.platform.config.repository.ProjectRepository;
import com.minsait.onesait.platform.config.repository.ProjectResourceAccessRepository;
import com.minsait.onesait.platform.config.repository.UserRepository;
import com.minsait.onesait.platform.config.services.app.AppService;
import com.minsait.onesait.platform.config.services.dashboard.DashboardService;
import com.minsait.onesait.platform.config.services.entity.cast.EntitiesCast;
import com.minsait.onesait.platform.config.services.exceptions.OPResourceServiceException;
import com.minsait.onesait.platform.config.services.gadget.GadgetDatasourceService;
import com.minsait.onesait.platform.config.services.gadget.GadgetService;
import com.minsait.onesait.platform.config.services.ontology.OntologyService;
import com.minsait.onesait.platform.config.services.project.ProjectResourceAccessDTO;
import com.minsait.onesait.platform.config.services.project.ProjectResourceDTO;
import com.minsait.onesait.platform.config.services.project.ProjectService;
import com.minsait.onesait.platform.config.services.user.UserService;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class OPResourceServiceImpl implements OPResourceService {

	@Autowired
	private OPResourceRepository resourceRepository;
	@Autowired
	private ProjectResourceAccessRepository resourceAccessRepository;
	@Autowired
	private UserService userService;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	@Lazy
	private ProjectService projectService;
	@Autowired
	private AppUserRepository appUserRepository;
	@Autowired
	private ApiRepository apiRepository;
	@Autowired
	@Lazy
	private AppService appService;
	@Autowired
	private ProjectRepository projectRepository;
	@Autowired
	private AppRoleRepository appRoleRepository;
	@Autowired
	private GadgetService gadgetService;
	@Autowired
	private DashboardService dashboardService;
	@Autowired
	private GadgetDatasourceService datasourceService;
	@Autowired
	private OntologyService ontologyService;

	private static final String ALL_USERS = "ALL";
	private static final String ERROR = "ERROR: ";
	private static final String ERROR_MISSING_DATA = "Missing data in message";
	private static final String ERROR_USERACCESS_PROPR = "Not possible to manage access to user creator of project";
	private static final String ERROR_USERACCESS_ROL = "Not possible to manage access to administrator: role not allowed";
	private static final String ERROR_NOT_VERSION_API = "API version not provided";
	private static final String ERROR_USER_NOT_IN_PROJECT = "User is not in project";
	private static final String ERROR_ACCESS_EXISTS = "Invalid operation, user access already exists";
	private static final String ERROR_ACCESS_NOT_EXISTS = "Invalid operation, user access does not exist";
	private static final String ERROR_RESOURCE_NOT_FOUND = "Invalid input data: Resource not found";
	private static final String ERROR_USER_NOT_FOUND = "Invalid input data: User not found";
	private static final String ERROR_LOGGED_USER_NO_AUTH = "Logged user not authorized to manage access to the resource";
	private static final String ERROR_NO_ROLES = "Invalid input data: No roles associated";
	private static final String ERROR_REALM_NOT_FOUND = "Invalid input data: Realm not found";
	private static final String ERROR_REALM_NOT_IN_PROJECT = "Invalid input data: Realm not in project";
	private static final String ERROR_NOT_RESOURCE_TYPE = "Invalid operation: User is not authorized to use ";
	private static final String ERROR_HAS_ACCESS_ALL = "The resource has configured access through the ALL control, remove this access to assign individual authorizations";

	@Override
	public Collection<OPResource> getResources(String userId, String identification) {
		if (identification == null) {
			identification = "";
		}
		final User user = userService.getUser(userId);
		if (userService.isUserAdministrator(user)) {
			return resourceRepository.findByIdentificationContainingIgnoreCase(identification);
		} else {
			final List<OPResource> resources = resourceRepository
					.findByIdentificationContainingIgnoreCase(identification);
			final Set<OPResource> resourcesFiltered = resources.stream().filter(r -> r.getUser().equals(user))
					.collect(Collectors.toSet());
			resourcesFiltered.addAll(resources.stream().filter(r -> r instanceof Ontology).filter(o -> ((Ontology) o)
					.getOntologyUserAccesses().stream()
					.map(a -> (a.getUser().equals(user)
							&& a.getOntologyUserAccessType().getName().equals(OntologyUserAccessType.Type.ALL.name())))
					.findAny().orElse(false)).collect(Collectors.toSet()));
			return resourcesFiltered;
		}

	}

	@Override
	public Collection<OPResource> getResourcesByType(String userId, String type) {
		final User user = userService.getUser(userId);
		List<OPResource> res;
		if (userService.isUserAdministrator(user)) {
			res = resourceRepository.findAll();
		} else {
			res = resourceRepository.findByUser(userService.getUser(userId));
		}

		return res.stream().filter(r -> r.getClass().getSimpleName().equalsIgnoreCase(type))
				.collect(Collectors.toList());

	}

	@Override
	public List<ProjectResourceDTO> getResourcesByUser(String userId) {
		final User user = userService.getUser(userId);
		List<OPResource> res;
		if (userService.isUserAdministrator(user)) {
			res = resourceRepository.findAll();
		} else {
			res = resourceRepository.findByUser(userService.getUser(userId));
		}
		List<ProjectResourceDTO> finalRes = new ArrayList<>();

		List<OPResource> api = res.stream().filter(r -> r.getClass().getSimpleName().equalsIgnoreCase("API"))
				.collect(Collectors.toList());
		finalRes.addAll(api.stream()
				.map(r -> ProjectResourceDTO.builder().id(r.getId())
						.identification(r.getIdentification() + " - V" + ((Api) r).getNumversion())
						.type(r.getClass().getSimpleName()).build())
				.collect(Collectors.toList()));

		List<OPResource> configuration = res.stream()
				.filter(r -> r.getClass().getSimpleName().equalsIgnoreCase("CONFIGURATION"))
				.collect(Collectors.toList());
		finalRes.addAll(configuration.stream()
				.filter(r -> (((Configuration) r).getType().equals(Configuration.Type.EXTERNAL_CONFIG)))
				.map(r -> ProjectResourceDTO.builder().id(r.getId()).identification(r.getIdentification())
						.type(r.getClass().getSimpleName()).build())
				.collect(Collectors.toList()));

		List<OPResource> others = res.stream()
				.filter(r -> r.getClass().getSimpleName().equalsIgnoreCase("BINARYFILE")
						|| r.getClass().getSimpleName().equalsIgnoreCase("CLIENTPLATFORM")
						|| r.getClass().getSimpleName().equalsIgnoreCase("DATAFLOW")
						|| r.getClass().getSimpleName().equalsIgnoreCase("DASHBOARD")
						|| r.getClass().getSimpleName().equalsIgnoreCase("DIGITALTWIN")
						|| r.getClass().getSimpleName().equalsIgnoreCase("DIGITALTWINTEMPLATE")
						|| r.getClass().getSimpleName().equalsIgnoreCase("MAILBOX")
						|| r.getClass().getSimpleName().equalsIgnoreCase("ONTOLOGY")
						|| r.getClass().getSimpleName().equalsIgnoreCase("ONTOLOGYVIRTUALDATASOURCE")
						|| r.getClass().getSimpleName().equalsIgnoreCase("FLOWDOMAIN")
						|| r.getClass().getSimpleName().equalsIgnoreCase("GADGET")
						|| r.getClass().getSimpleName().equalsIgnoreCase("GADGETDATASOURCE")
						|| r.getClass().getSimpleName().equalsIgnoreCase("GADGETTEMPLATE")
						|| r.getClass().getSimpleName().equalsIgnoreCase("NOTEBOOK")
						|| r.getClass().getSimpleName().equalsIgnoreCase("REPORT")
						|| r.getClass().getSimpleName().equalsIgnoreCase("FORM")
						|| r.getClass().getSimpleName().equalsIgnoreCase("BPMDIAGRAM")
						|| r.getClass().getSimpleName().equalsIgnoreCase("MICROSERVICE"))
				.collect(Collectors.toList());
		finalRes.addAll(others.stream().map(r -> ProjectResourceDTO.builder().id(r.getId())
				.identification(r.getIdentification()).type(r.getClass().getSimpleName()).build())
				.collect(Collectors.toList()));

		return finalRes;
	}

	@Override
	public Collection<Versionable<?>> getResourcesVersionablesByType(User user, Class<?> type) {
		List<OPResource> res;
		if (userService.isUserAdministrator(user)) {
			res = resourceRepository.findAll();
		} else {
			res = resourceRepository.findByUser(user);
		}

		return res.stream().filter(r -> r.getClass().getSimpleName().equalsIgnoreCase(type.getSimpleName()))
				.map(opr -> (Versionable<?>) opr).collect(Collectors.toList());

	}

	@Override
	public Collection<OPResource> getAllResourcesVersionablesVOs() {
		return resourceRepository.findAll().stream().filter(o -> o instanceof Versionable<?>)
				.collect(Collectors.toList());
	}

	@Override
	public void createUpdateAuthorization(ProjectResourceAccess pRA) {
		final ProjectResourceAccess pRADB;
		if (log.isDebugEnabled()) {
			log.debug("createUpdateAuthorization() arguments are: {}", pRA.toString());
		}
		if (pRA.getAppRole() != null) {
			pRADB = pRA.getProject().getProjectResourceAccesses().stream()
					.filter(a -> a.getResource().equals(pRA.getResource())
							&& (a.getAccess_all() || (a.getAppRole() != null && a.getAppRole().equals(pRA.getAppRole())))
							&& a.getProject().equals(pRA.getProject()))
					.findFirst().orElse(null);
		} else {
			pRADB = pRA.getProject().getProjectResourceAccesses().stream()
					.filter(a -> a.getResource().equals(pRA.getResource()) && (a.getAccess_all()
							|| (a.getUser() != null && pRA.getUser() != null && a.getUser().equals(pRA.getUser())))
							&& a.getProject().equals(pRA.getProject()))
					.findFirst().orElse(null);
		}

		if (pRADB != null) {
			if (log.isDebugEnabled()) {
				log.debug("Project already had authorization, will replace it if not ALL: {}", pRADB.toString());
			}

			if (pRADB.getAccess_all() == null) {
				pRADB.setAccess(pRA.getAccess());
				pRADB.setUser(pRA.getUser());
				pRADB.setAppRole(pRA.getAppRole());
				pRADB.setAccess_all(pRA.getAccess_all());
				projectService.updateProject(pRADB.getProject());
			}
			if (!pRADB.getAccess_all()) {
				if (pRA.getUser()!=null) {
					if (pRA.getUser().equals(pRADB.getUser())) {
						if (pRA.getAccess().equals(ProjectResourceAccessParent.ResourceAccessType.MANAGE)) {
							pRADB.setAccess(pRA.getAccess());
						}
					}
				} else {
					if (pRA.getAppRole().equals(pRADB.getAppRole())) {
						if (pRA.getAccess().equals(ProjectResourceAccessParent.ResourceAccessType.MANAGE)) {
							pRADB.setAccess(pRA.getAccess());
						}
					}
				}
			}
		} else {
			if (log.isDebugEnabled()) {
				log.debug("createUpdateAuthorization() persisting new entity: {}", pRA.toString());
			}
			pRA.getProject().getProjectResourceAccesses().add(pRA);
			projectService.updateProject(pRA.getProject());
		}
		if (log.isDebugEnabled()) {
			log.debug("Project {} now has the following accesess:", pRA.getProject().getIdentification());
		}
		if (log.isDebugEnabled()) {
			pRA.getProject().getProjectResourceAccesses().forEach(ra -> log.debug("{}", ra.toString()));
		}

	}

	@Override
	public OPResource getResourceById(String id) {
		return resourceRepository.findById(id).orElse(null);
	}

	@Override
	public OPResource getResourceByIdentificationAndType(String identification, Resources type) {
		List<OPResource> resList = resourceRepository.findByIdentification(identification);
		if (resList.isEmpty()) {
			return null;
		} else {
			if (type.toString().equalsIgnoreCase("DATAFLOW")) {
				resList = resList.stream().filter(r -> r.getClass().getSimpleName().equalsIgnoreCase("PIPELINE"))
						.collect(Collectors.toList());
			}

			else {
				resList = resList.stream().filter(r -> r.getClass().getSimpleName().equalsIgnoreCase(type.toString()))
						.collect(Collectors.toList());
			}

			if (resList.size() == 1) {
				return resList.get(0);
			} else {
				return null;
			}
		}
	}
	
	@Override
	public OPResource getResourceFileByIdentificationAndTypeandId(String identification, Resources type, String idFile) {
		List<OPResource> resList = resourceRepository.findByIdentification(identification);
		if (resList.isEmpty()) {
			return null;
		} else {
			
				resList = resList.stream().filter(r -> r.getClass().getSimpleName().equalsIgnoreCase(type.toString()) && r.getId().equals(idFile))
						.collect(Collectors.toList());
			

			if (resList.size() == 1) {
				return resList.get(0);
			} else {
				return null;
			}
		}
	}

	@Override
	public OPResource getResourceByIdentification(String identification) {
		final List<OPResource> resList = resourceRepository.findByIdentification(identification);
		if (resList.isEmpty()) {
			return null;
		} else {
			if (resList.size() == 1) {
				return resList.get(0);
			} else {
				return null;
			}
		}
	}

	@Override
	@Transactional
	public void removeAuthorization(String id, String projectId, String userId) throws GenericOPException {
		resourceAccessRepository.findById(id).ifPresent(pra -> {
			if (!projectService.isUserAuthorized(projectId, userId)
					&& !isUserAuthorized(userId, pra.getResource().getId())) {
				return;
			}
			resourceAccessRepository.deleteById(id);
		});

	}

	@Override
	public boolean hasAccess(String userId, String resourceId, ResourceAccessType access) {
		boolean hasAccess = false;
		switch (access) {
		case MANAGE:
			hasAccess = !resourceAccessRepository.findByUserIdAndResourceIdOrALLAndAccessManage(userId, resourceId)
					.isEmpty();
			break;
		case VIEW:
		default:
			hasAccess = !resourceAccessRepository.findByUserIdAndResourceIdOrALLAndAccessView(userId, resourceId)
					.isEmpty();
		}
		return hasAccess;
	}

	@Override
	public ResourceAccessType getResourceAccess(String userId, String resourceId) {
		final List<ProjectResourceAccessList> accesses = resourceAccessRepository.findByUserIdAndResourceId(userId,
				resourceId);

		ResourceAccessType resourceAccessType = null;
		User user = userService.getUser(userId);

		if (accesses.isEmpty()) {
			return null;
		} else {
			for (ProjectResourceAccessList access : accesses) {
				if (resourceAccessType == null || !resourceAccessType.equals(ResourceAccessType.MANAGE)) {
					if (access.getAccessAll()) {
						Optional<ProjectResourceAccess> praopt = resourceAccessRepository.findById(access.getId());
						final ProjectResourceAccess pra = praopt.get();
						if (pra.getProject().getUsers() != null && pra.getProject().getUsers().contains(user)) {
							resourceAccessType = access.getAccess();
						} else if (pra.getProject().getApp() != null) {
							for (AppRole appRole : pra.getProject().getApp().getAppRoles()) {
								for (AppUser appUser : appRole.getAppUsers()) {
									if (appUser.getUser().equals(user)) {
										resourceAccessType = access.getAccess();
									}
								}
							}
						}
					} else {
						resourceAccessType = access.getAccess();
					}
				}
			}
		}
		return resourceAccessType;
	}

	@Override
	@Transactional
	public Map<String, ResourceAccessType> getResourcesAccessMapByUserAndResourceIdList(User user,
			List<String> resourceIdList) {
		final Map<String, ResourceAccessType> midrat = new HashMap<>();
		final List<ProjectUserAccess> accesses = resourceAccessRepository.findUserAccessByUserAndResourceIds(user,
				resourceIdList);
		for (final ProjectUserAccess pra : accesses) {
			midrat.put(pra.getEntity_id(), pra.getAccessType());
		}
		return midrat;
	}

	@Override
	public void insertAuthorizations(Set<ProjectResourceAccess> accesses) {
		log.debug("insertAuthorizations()");
		if (log.isDebugEnabled()) {
			accesses.forEach(ra -> log.debug("{}", ra.toString()));
		}
		final Project project = accesses.iterator().next().getProject();
		final Set<ProjectResourceAccess> repeated = accesses.stream()
				.filter(pra -> project.getProjectResourceAccesses().contains(pra)).collect(Collectors.toSet());
		repeated.forEach(pra -> pra.getProject().getProjectResourceAccesses().remove(pra));
		project.getProjectResourceAccesses().addAll(accesses);
		if (log.isDebugEnabled()) {
			log.debug("Persisting project {} ,now has the following accesess:", project.getIdentification());
		}
		project.getProjectResourceAccesses().forEach(ra -> log.debug("{}", ra.toString()));
		projectService.updateProject(project);

	}

	@Override
	public List<String> createAuthorizations(String projectName, List<String> userIds, List<String> resources,
			List<String> versions, List<String> resourceTypes, List<String> resourceAccessTypes, String currentUser, String idFile) {
		final List<String> created = new ArrayList<>();

		if (!(userIds.size() == resources.size() && resourceTypes.size() == resourceAccessTypes.size())) {
			return created;
		}

		for (int i = 0; i < userIds.size(); i++) {
			try {
				final String userId = userIds.get(i);
				final String resource = resources.get(i);
				final String resourceType = resourceTypes.get(i);
				final String resourceAccessType = resourceAccessTypes.get(i);
				final String version = versions.get(i);
				createResourceAccess(projectName, userId, resource, version, resourceType, resourceAccessType,
						currentUser, idFile);
				created.add("OK");
			} catch (final DataIntegrityViolationException e) {
				created.add(ERROR_ACCESS_EXISTS);
			} catch (final OPResourceServiceException e) {
				created.add(e.getMessage());
			} catch (final NullPointerException e) {
				created.add(ERROR_MISSING_DATA);
			} catch (final Exception e) {
				created.add(e.getMessage());
			}
		}

		return created;
	}

	@Override
	public List<String> createRealmAuthorizations(String projectName, List<String> realmIds, List<String> roleIds,
			List<String> resources, List<String> versions, List<String> resourceTypes, List<String> resourceAccessTypes,
			String currentUser, String idFile) {
		final List<String> created = new ArrayList<>();

		if (!(realmIds.size() == resources.size() && resourceTypes.size() == roleIds.size())) {
			return created;
		}

		for (int i = 0; i < realmIds.size(); i++) {
			try {
				final String realmId = realmIds.get(i);
				final String roleId = roleIds.get(i);
				final String resource = resources.get(i);
				final String resourceType = resourceTypes.get(i);
				final String resourceAccessType = resourceAccessTypes.get(i);
				final String version = versions.get(i);
				createResourceAccessRealm(projectName, realmId, roleId, resource, version, resourceType,
						resourceAccessType, currentUser, idFile);
				created.add("OK");
			} catch (final DataIntegrityViolationException e) {
				created.add(ERROR_ACCESS_EXISTS);
			} catch (final OPResourceServiceException e) {
				created.add(e.getMessage());
			} catch (final NullPointerException e) {
				created.add(ERROR_ACCESS_NOT_EXISTS);
			} catch (final Exception e) {
				created.add(e.getMessage());
			}
		}

		return created;
	}

	@Override
	public List<String> deleteAuthorizations(String projectName, List<String> userIds, List<String> resources,
			List<String> versions, List<String> resourceTypes, List<String> resourceAccessTypes, String currentUser, String idFile) {
		final List<String> deleted = new ArrayList<>();

		if (!(userIds.size() == resources.size() && resourceTypes.size() == resourceAccessTypes.size())) {
			return deleted;
		}

		for (int i = 0; i < userIds.size(); i++) {
			try {
				final String userId = userIds.get(i);
				final String resource = resources.get(i);
				final String resourceType = resourceTypes.get(i);
				final String resourceAccessType = resourceAccessTypes.get(i);
				final String version = versions.get(i);
				deleteResourceAccess(projectName, userId, resource, version, resourceType, resourceAccessType,
						currentUser, idFile);
				deleted.add("OK");
			} catch (final DataIntegrityViolationException e) {
				deleted.add(ERROR_ACCESS_EXISTS);
			} catch (final OPResourceServiceException e) {
				deleted.add(e.getMessage());
			} catch (final NullPointerException e) {
				deleted.add(ERROR_ACCESS_NOT_EXISTS);
			} catch (final Exception e) {
				deleted.add(e.getMessage());
			}
		}

		return deleted;
	}

	@Override
	public List<String> deleteRealmAuthorizations(String projectName, List<String> realmIds, List<String> roleIds,
			List<String> resources, List<String> versions, List<String> resourceTypes, List<String> resourceAccessTypes,
			String userId, String idFile) {
		final List<String> deleted = new ArrayList<>();

		if (!(realmIds.size() == resources.size() && resourceTypes.size() == roleIds.size())) {
			return deleted;
		}

		for (int i = 0; i < realmIds.size(); i++) {
			try {
				final String realmId = realmIds.get(i);
				final String roleId = roleIds.get(i);
				final String resource = resources.get(i);
				final String resourceType = resourceTypes.get(i);
				final String resourceAccessType = resourceAccessTypes.get(i);
				final String version = versions.get(i);

				deleteResourceAccessRealm(projectName, realmId, roleId, resource, version, resourceType,
						resourceAccessType, userId, idFile);

				deleted.add("OK");
			} catch (final DataIntegrityViolationException e) {
				deleted.add(ERROR_ACCESS_EXISTS);
			} catch (final OPResourceServiceException e) {
				deleted.add(e.getMessage());
			} catch (final NullPointerException e) {
				deleted.add(ERROR_ACCESS_NOT_EXISTS);
			} catch (final Exception e) {
				deleted.add(e.getMessage());
			}
		}

		return deleted;
	}

	@Override
	public boolean isResourceSharedInAnyProject(OPResource resource) {
		return resourceAccessRepository.countByResource(resource) > 0;
	}

	@Override
	public List<ProjectResourceAccess> getProjectsByResource(OPResource resource) {
		return resourceAccessRepository.findByResource(resource);
	}

	@Override
	public Collection<OPResource> getResourcesForUserAndType(User user, String type) {
		final List<AppUser> appUsers = appUserRepository.findByUser(user);
		final Set<OPResource> resources = new HashSet<>();
		if (!CollectionUtils.isEmpty(appUsers)) {
			appUsers.forEach(au -> resources.addAll(resourceAccessRepository.findByAppRole(au.getRole()).stream()
					.map(ProjectResourceAccess::getResource).filter(r -> r.getClass().getSimpleName().equals(type))
					.collect(Collectors.toSet())));
		}
		resources.addAll(resourceAccessRepository.findByUserIdentification(user.getUserId()).stream()
				.map(ProjectResourceAccess::getResource).filter(r -> r.getClass().getSimpleName().equals(type))
				.collect(Collectors.toSet()));
		return resources;
	}

	private Collection<OPResource> getResourcesForUserAndType(User user, String type, ResourceAccessType accessType) {
		final Set<OPResource> resources = new HashSet<>();
		resources.addAll(resourceAccessRepository.findByUserIdVersioning(user.getUserId()).stream()
				.filter(pra -> accessType.equals(pra.getAccess())).map(ProjectResourceAccessVersioning::getResource)
				.filter(r -> r.getClass().getSimpleName().equals(type)).collect(Collectors.toSet()));
		return resources;
	}

	@Override
	@Transactional
	public Collection<Versionable<?>> getResourcesVersionablesForUserAndType(User user, Class<?> type) {
		final long start = System.currentTimeMillis();
		final List<OPResource> res = resourceRepository.findByUser(user).stream().filter(r -> r.getClass().equals(type))
				.collect(Collectors.toList());
		if (log.isDebugEnabled()) {
			log.debug("First collect took time: {} ms", System.currentTimeMillis() - start);
		}
		final Collection<OPResource> projectResources = getResourcesForUserAndType(user, type.getSimpleName(),
				ResourceAccessType.MANAGE);
		if (log.isDebugEnabled()) {
			log.debug("After second collect took total time: {} ms", System.currentTimeMillis() - start);
		}
		return Stream.of(res, projectResources).flatMap(Collection::stream).map(opr -> (Versionable<?>) opr)
				.collect(Collectors.toList());

	}

	@Override
	public boolean isUserAuthorized(String userId, String resourceId) {
		final User user = userService.getUser(userId);

		final OPResource resource = resourceRepository.findById(resourceId).orElse(null);
		return userService.isUserAdministrator(user) || resource != null && resource.getUser().equals(user)
				|| hasAccess(userId, resourceId, ResourceAccessType.MANAGE);

	}

	void createResourceAccess(String projectName, String userId, String resourceId, String version, String resourceType,
			String resourceAccessType, String currentUserId, String idFile) throws GenericOPException {
		ProjectResourceAccess projectResourceAccess = null;

		if (!projectName.equals("") && !userId.equals("") && !resourceId.equals("") && !resourceType.equals("")) {

			final User user = userRepository.findByUserId(userId);

			if (user == null && !userId.equals("ALL")) {
				log.error(ERROR_USER_NOT_FOUND);
				throw new OPResourceServiceException(ERROR_USER_NOT_FOUND);
			}

			final Project project = projectService.getByName(projectName);
			// final ProjectList project = projectService.getByNameForList(projectName);

			if (resourceType.equals(Resources.API.toString()) && version == null) {
				log.error(ERROR_NOT_VERSION_API);
				throw new OPResourceServiceException(ERROR_NOT_VERSION_API);
			}

			final OPResource resource;
			Resources resourceTypeEnum = Resources.valueOf(resourceType);
			if (resourceTypeEnum == Resources.BINARYFILE) {
			    resource = getResourceFileByIdentificationAndTypeandId(resourceId, resourceTypeEnum, idFile);
			} else if (resourceTypeEnum != Resources.API) {
			    resource = getResourceByIdentificationAndType(resourceId, resourceTypeEnum);
			} else {
			    resource = apiRepository.findByIdentificationAndNumversion(resourceId, Integer.parseInt(version));
			}

			if (resource == null) {
				log.error(ERROR_RESOURCE_NOT_FOUND);
				throw new OPResourceServiceException(ERROR_RESOURCE_NOT_FOUND);
			}

			if (!isUserAuthorized(currentUserId, resource.getId())) {
				log.error(ERROR_LOGGED_USER_NO_AUTH);
				throw new OPResourceServiceException(ERROR_LOGGED_USER_NO_AUTH);
			}

			if (userId.equals("ALL")) {
				// primero eliminar si tiene algun acceso con un único usuario o varios, para
				// que no haya info redundante en la tabla
				List<ProjectResourceAccess> authorizations = project.getProjectResourceAccesses().stream()
						.filter(pra -> pra.getProject().equals(project) && pra.getResource().equals(resource)
								&& pra.getAccess().toString().equals(resourceAccessType))
						.collect(Collectors.toList());
				for (ProjectResourceAccess auth : authorizations) {
					if (auth.getUser() != null)
						deleteResourceAccess(auth.getProject().getIdentification(), userId,
								resource.getIdentification(), version, resourceType, resourceAccessType, currentUserId, idFile);
				}
				createResourceAccessSave(project, null, resource, version, resourceType, resourceAccessType,
						currentUserId);
			} else {
				// comprobar si existe un authorization con accessAll previo, error, elimine los
				// accesos individuales previamente
				List<ProjectResourceAccess> authorizations = project.getProjectResourceAccesses().stream()
						.filter(pra -> pra.getProject().equals(project) && pra.getResource().equals(resource)
								&& pra.getAccess().toString().equals(resourceAccessType) && pra.getAccess_all() != null
								&& pra.getAccess_all().equals(true))
						.collect(Collectors.toList());
				if (!authorizations.isEmpty()) {
					log.error(ERROR_HAS_ACCESS_ALL);
					throw new OPResourceServiceException(ERROR_HAS_ACCESS_ALL);
				} else {
					createResourceAccessSave(project, user, resource, version, resourceType, resourceAccessType,
							currentUserId);
				}
			}
		} else {
			log.error(ERROR_MISSING_DATA);
			throw new OPResourceServiceException(ERROR_MISSING_DATA);
		}
	}

	private void createResourceAccessSave(Project project, User user, OPResource resource, String version,
			String resourceType, String resourceAccessType, String currentUserId) {
		ProjectResourceAccess projectResourceAccess = null;

		final ProjectResourceAccess pRA = checkResourceAccessByUser(project, user, resource, version, resourceType,
				resourceAccessType, currentUserId);

		if (pRA == null) {
			projectResourceAccess = new ProjectResourceAccess();
			projectResourceAccess.setProject(project);
			if (user == null) {
				projectResourceAccess.setAccess_all(true);
			} else {
				projectResourceAccess.setAccess_all(false);
				projectResourceAccess.setUser(user);
			}
			projectResourceAccess.setResource(resource);
			projectResourceAccess.setAccess(ResourceAccessType.valueOf(resourceAccessType));
			resourceAccessRepository.save(projectResourceAccess);
		} else if (pRA.getAccess().name().equals(resourceAccessType)) {
			log.error(ERROR_ACCESS_EXISTS);
			throw new OPResourceServiceException(ERROR_ACCESS_EXISTS);
		} else {
			pRA.setAccess(ResourceAccessType.valueOf(resourceAccessType));
			resourceAccessRepository.save(pRA);
		}

		JSONArray elementsJson = new JSONArray();
		switch (resourceType) {
		case "GADGETDATASOURCE":
			elementsJson = new JSONArray(datasourceService.getElementsAssociated(resource.getId()));
			break;
		case "GADGET":
			elementsJson = new JSONArray(gadgetService.getElementsAssociated(resource.getId()));
			break;
		case "DASHBOARD":
			elementsJson = new JSONArray(dashboardService.getElementsAssociated(resource.getId()));
			break;
		case "ONTOLOGY":
			elementsJson = new JSONArray(ontologyService.getElementsAssociated(resource.getId()));
			break;
		default:
			break;
		}

		for (int i = 0; i < elementsJson.length(); i++) {
			final JSONObject elementJson = elementsJson.getJSONObject(i);

			final ProjectResourceAccess projectRA = new ProjectResourceAccess();
			projectRA.setProject(project);
			if (user == null) {
				projectRA.setAccess_all(true);
			} else {
				projectRA.setAccess_all(false);
				projectRA.setUser(user);
			}
			final OPResource res = getResourceById(elementJson.get("id").toString());
			projectRA.setResource(res);
			projectRA.setAccess(ResourceAccessType.VIEW);
			if (user == null) {
				ProjectResourceAccessList listPRA = resourceAccessRepository
						.findByResourceAndProjectAndAccessALL(res.getId(), project.getId());
				if (listPRA == null) {
					resourceAccessRepository.save(projectRA);
					// si se añade un auth con access all, se eliminan los que se hayan creado con
					// roles para el mismo tipo de acceso
					List<ProjectResourceAccess> authorizations = project
							.getProjectResourceAccesses().stream().filter(pra -> pra.getProject().equals(project)
									&& pra.getResource().equals(res) && pra.getAccess().equals(ResourceAccessType.VIEW))
							.collect(Collectors.toList());
					for (ProjectResourceAccess access : authorizations) {
						if (access.getAccess_all() == null || access.getAccess_all() != true) {
							resourceAccessRepository.delete(access);
						}
					}
				}
			} else {
				ProjectResourceAccessList withAccessAll = resourceAccessRepository
						.findByResourceAndProjectAndAccessALL(res.getId(), project.getId());

				if (withAccessAll == null) {
					final ProjectResourceAccess prevPRA = resourceAccessRepository
							.findByResourceListAndProjectAndUserId(res.getId(), project.getId(), user.getUserId());
					if (prevPRA == null) {
						resourceAccessRepository.save(projectRA);
					}
				}
			}
		}
	}

	void deleteResourceAccess(String projectName, String userId, String resourceId, String version, String resourceType,
			String resourceAccessType, String currentUserId, String idFile) throws GenericOPException {

		if (!projectName.equals("") && !userId.equals("") && !resourceId.equals("") && !resourceType.equals("")) {

			final User user = userRepository.findByUserId(userId);
			final Project project = projectService.getByName(projectName);

			if (resourceType.equals(Resources.API.toString()) && version == null) {
				log.error(ERROR_NOT_VERSION_API);
				throw new OPResourceServiceException(ERROR_NOT_VERSION_API);
			}

			final OPResource resource;
			Resources resourceTypeEnum = Resources.valueOf(resourceType);
			if (resourceTypeEnum == Resources.BINARYFILE) {
			    resource = getResourceFileByIdentificationAndTypeandId(resourceId, resourceTypeEnum, idFile);
			} else if (resourceTypeEnum != Resources.API) {
			    resource = getResourceByIdentificationAndType(resourceId, resourceTypeEnum);
			} else {
			    resource = apiRepository.findByIdentificationAndNumversion(resourceId, Integer.parseInt(version));
			}

			if (resource == null) {
				log.error(ERROR_RESOURCE_NOT_FOUND);
				throw new OPResourceServiceException(ERROR_RESOURCE_NOT_FOUND);
			}

			if (userId.equals("ALL")) {
				resourceAccessRepository.deleteByProjectIdAndResourceId(project.getId(), resource.getId());
			} else {
				final ProjectResourceAccess pRA = checkResourceAccessByUser(project, user, resource, version,
						resourceType, resourceAccessType, currentUserId);

				if (pRA == null) {
					log.error(ERROR_ACCESS_NOT_EXISTS);
					throw new OPResourceServiceException(ERROR_ACCESS_NOT_EXISTS);
				}
				deleteUserAccess(pRA.getId());
			}

		} else {
			log.error(ERROR_MISSING_DATA);
			throw new OPResourceServiceException(ERROR_MISSING_DATA);
		}
	}

	private ProjectResourceAccess checkResourceAccessByUser(Project project, User user, OPResource resource,
			String version, String resourceType, String resourceAccessType, String currentUserId) {

		if (user != null && userService.isUserAdministrator(user)) {
			log.error(ERROR_USERACCESS_ROL);
			throw new OPResourceServiceException(ERROR_USERACCESS_ROL);
		}
		if (user != null && !projectService.isUserInProjectWithoutOwner(user.getUserId(), project.getId())) {
			log.error(ERROR_USER_NOT_IN_PROJECT);
			throw new OPResourceServiceException(ERROR_USER_NOT_IN_PROJECT);
		}

		if (user != null && (!userService.isUserAnalytics(user) && resourceType.equals(Resources.DATAFLOW.toString())
				|| resourceType.equals(Resources.NOTEBOOK.toString()))) {
			log.error(ERROR_NOT_RESOURCE_TYPE + resourceType);
			throw new OPResourceServiceException(ERROR_NOT_RESOURCE_TYPE + resourceType);
		}

		if (user != null
				&& (userService.isUserUser(user) && resourceAccessType.equals(ResourceAccessType.MANAGE.toString()))) {
			log.error(ERROR_NOT_RESOURCE_TYPE + resourceType);
			throw new OPResourceServiceException(
					ERROR_NOT_RESOURCE_TYPE + resourceType + " (" + resourceAccessType + ")");
		}

		if (user != null) {
			return resourceAccessRepository.findByResourceListAndProjectAndUserId(resource.getId(), project.getId(),
					user.getUserId());
		} else {
			return null;
		}
	}

	private void createResourceAccessRealm(String projectName, String realmId, String roleId, String resourceId,
			String version, String resourceType, String resourceAccessType, String currentUserId, String idFile)
			throws GenericOPException {

		if (!projectName.equals("") && !realmId.equals("") && !resourceId.equals("") && !resourceType.equals("")
				&& !roleId.equals("")) {
			final Project project = projectService.getByName(projectName);
			final App realm = appService.getAppByIdentification(realmId);

			if (realm == null) {
				log.error(ERROR_REALM_NOT_FOUND);
				throw new OPResourceServiceException(ERROR_REALM_NOT_FOUND);
			}
			if (realm.getAppRoles().isEmpty()) {
				log.error(ERROR_NO_ROLES);
				throw new OPResourceServiceException(ERROR_NO_ROLES);
			}

			if (!project.getApp().equals(realm)) {
				log.error(ERROR_REALM_NOT_IN_PROJECT);
				throw new OPResourceServiceException(ERROR_REALM_NOT_IN_PROJECT);
			}

			if (resourceType.equals(Resources.API.toString()) && version == null) {
				log.error(ERROR_NOT_VERSION_API);
				throw new OPResourceServiceException(ERROR_NOT_VERSION_API);
			}

			final OPResource resource;
			Resources resourceTypeEnum = Resources.valueOf(resourceType);
			if (resourceTypeEnum == Resources.BINARYFILE) {
			    resource = getResourceFileByIdentificationAndTypeandId(resourceId, resourceTypeEnum, idFile);
			} else if (resourceTypeEnum != Resources.API) {
			    resource = getResourceByIdentificationAndType(resourceId, resourceTypeEnum);
			} else {
			    resource = apiRepository.findByIdentificationAndNumversion(resourceId, Integer.parseInt(version));
			}
			
			if (resource == null) {
				log.error(ERROR_RESOURCE_NOT_FOUND);
				throw new OPResourceServiceException(ERROR_RESOURCE_NOT_FOUND);
			}

			if (!isUserAuthorized(currentUserId, resource.getId())) {
				log.error(ERROR_LOGGED_USER_NO_AUTH);
				throw new OPResourceServiceException(ERROR_LOGGED_USER_NO_AUTH);
			}

			if (roleId.equals("ALL")) {
				// primero eliminar si tiene algun acceso con un único rol o varios, para que no
				// haya info redundante en la tabla
				List<ProjectResourceAccess> authorizations = project.getProjectResourceAccesses().stream()
						.filter(pra -> pra.getProject().equals(project) && pra.getResource().equals(resource)
								&& pra.getAccess().toString().equals(resourceAccessType))
						.collect(Collectors.toList());
				for (ProjectResourceAccess auth : authorizations) {
					if (auth.getAppRole() != null)
						deleteResourceAccessRealm(auth.getProject().getIdentification(), realmId,
								auth.getAppRole().getName(), resource.getIdentification(), version, resourceType,
								resourceAccessType, currentUserId, idFile);
				}

				createResourceAccessRealmSave(project, null, resource, version, resourceType, resourceAccessType,
						currentUserId);
			} else {
				// comprobar si existe un authorization con accessAll previo, error, elimine los
				// accesos individuales previamente
				List<ProjectResourceAccess> authorizations = project.getProjectResourceAccesses().stream()
						.filter(pra -> pra.getProject().equals(project) && pra.getResource().equals(resource)
								&& pra.getAccess().toString().equals(resourceAccessType) && pra.getAccess_all() != null
								&& pra.getAccess_all().equals(true))
						.collect(Collectors.toList());
				if (!authorizations.isEmpty()) {
					log.error(ERROR_HAS_ACCESS_ALL);
					throw new OPResourceServiceException(ERROR_HAS_ACCESS_ALL);
				} else {
					final AppRole rol = appRoleRepository.findAll().stream()
							.filter(r -> r.getApp().getIdentification().equals(realmId))
							.filter(r -> r.getName().equals(roleId)).collect(Collectors.toList()).get(0);
					createResourceAccessRealmSave(project, rol, resource, version, resourceType, resourceAccessType,
							currentUserId);
				}
			}
		} else {
			log.error(ERROR_MISSING_DATA);
			throw new OPResourceServiceException(ERROR_MISSING_DATA);
		}

	}

	private void createResourceAccessRealmSave(Project project, AppRole rol, OPResource resource, String version,
			String resourceType, String resourceAccessType, String currentUserId) {
		ProjectResourceAccess projectResourceAccess = null;
		final ProjectResourceAccess pRA = checkResourceAccessByRealm(project, rol, resource, version, resourceType,
				resourceAccessType, currentUserId);

		if (pRA == null) {
			projectResourceAccess = new ProjectResourceAccess();
			projectResourceAccess.setProject(project);
			if (rol == null) {
				projectResourceAccess.setAccess_all(true);
			} else {
				projectResourceAccess.setAccess_all(false);
				projectResourceAccess.setAppRole(rol);
			}
			projectResourceAccess.setResource(resource);
			projectResourceAccess.setAccess(ResourceAccessType.valueOf(resourceAccessType));
			resourceAccessRepository.save(projectResourceAccess);
		} else if (pRA.getAccess().name().equals(resourceAccessType)) {
			log.error(ERROR_ACCESS_EXISTS);
			throw new OPResourceServiceException(ERROR_ACCESS_EXISTS);
		} else {
			pRA.setAccess(ResourceAccessType.valueOf(resourceAccessType));
			resourceAccessRepository.save(pRA);
		}

		JSONArray elementsJson = new JSONArray();
		switch (resourceType) {
		case "GADGETDATASOURCE":
			elementsJson = new JSONArray(datasourceService.getElementsAssociated(resource.getId()));
			break;
		case "GADGET":
			elementsJson = new JSONArray(gadgetService.getElementsAssociated(resource.getId()));
			break;
		case "DASHBOARD":
			elementsJson = new JSONArray(dashboardService.getElementsAssociated(resource.getId()));
			break;
		case "ONTOLOGY":
			elementsJson = new JSONArray(ontologyService.getElementsAssociated(resource.getId()));
			break;
		default:
			break;
		}

		for (int i = 0; i < elementsJson.length(); i++) {
			final JSONObject elementJson = elementsJson.getJSONObject(i);

			final ProjectResourceAccess projectRA = new ProjectResourceAccess();
			projectRA.setProject(project);
			if (rol == null) {
				projectRA.setAccess_all(true);
			} else {
				projectRA.setAccess_all(false);
				projectRA.setAppRole(rol);
			}
			final OPResource res = getResourceById(elementJson.get("id").toString());
			projectRA.setResource(res);
			projectRA.setAccess(ResourceAccessType.VIEW);
			if (rol == null) {
				ProjectResourceAccessList listPRA = resourceAccessRepository
						.findByResourceAndProjectAndAccessALL(res.getId(), project.getId());
				if (listPRA == null) {
					resourceAccessRepository.save(projectRA);
					// si se añade un auth con access all, se eliminan los que se hayan creado con
					// roles para el mismo tipo de acceso
					List<ProjectResourceAccess> authorizations = project
							.getProjectResourceAccesses().stream().filter(pra -> pra.getProject().equals(project)
									&& pra.getResource().equals(res) && pra.getAccess().equals(ResourceAccessType.VIEW))
							.collect(Collectors.toList());
					for (ProjectResourceAccess access : authorizations) {
						if (access.getAccess_all() == null || access.getAccess_all() != true) {
							resourceAccessRepository.delete(access);
						}
					}
				}
			} else {
				ProjectResourceAccessList withAccessAll = resourceAccessRepository
						.findByResourceAndProjectAndAccessALL(res.getId(), project.getId());

				if (withAccessAll == null) {
					final ProjectResourceAccess prevPRA = resourceAccessRepository
							.findByResourceAndProjectAndAppRole(res, project, rol);
					if (prevPRA == null) {
						resourceAccessRepository.save(projectRA);
					}
				}
			}
		}
	}

	private void deleteResourceAccessRealm(String projectName, String realmId, String roleId, String resourceId,
			String version, String resourceType, String resourceAccessType, String currentUserId, String idFile)
			throws GenericOPException {

		if (!projectName.equals("") && !realmId.equals("") && !resourceId.equals("") && !resourceType.equals("")
				&& !roleId.equals("")) {
			final Project project = projectService.getByName(projectName);
			final App realm = appService.getAppByIdentification(realmId);

			if (realm == null) {
				log.error(ERROR_REALM_NOT_FOUND);
				throw new OPResourceServiceException(ERROR_REALM_NOT_FOUND);
			}

			if (realm.getAppRoles().isEmpty()) {
				log.error(ERROR_NO_ROLES);
				throw new OPResourceServiceException(ERROR_NO_ROLES);
			}

			if (!project.getApp().equals(realm)) {
				log.error(ERROR_REALM_NOT_IN_PROJECT);
				throw new OPResourceServiceException(ERROR_REALM_NOT_IN_PROJECT);
			}

			if (resourceType.equals(Resources.API.toString()) && version == null) {
				log.error(ERROR_NOT_VERSION_API);
				throw new OPResourceServiceException(ERROR_NOT_VERSION_API);
			}

			final OPResource resource;
			Resources resourceTypeEnum = Resources.valueOf(resourceType);
			if (resourceTypeEnum == Resources.BINARYFILE) {
			    resource = getResourceFileByIdentificationAndTypeandId(resourceId, resourceTypeEnum, idFile);
			} else if (resourceTypeEnum != Resources.API) {
			    resource = getResourceByIdentificationAndType(resourceId, resourceTypeEnum);
			} else {
			    resource = apiRepository.findByIdentificationAndNumversion(resourceId, Integer.parseInt(version));
			}

			if (resource == null) {
				log.error(ERROR_RESOURCE_NOT_FOUND);
				throw new OPResourceServiceException(ERROR_RESOURCE_NOT_FOUND);
			}

			final ProjectResourceAccess pRA;

			if (roleId.equals("ALL")) {
				pRA = checkResourceAccessByRealm(project, null, resource, version, resourceType, resourceAccessType,
						currentUserId);
			} else {
				final AppRole rol = appRoleRepository.findAll().stream()
						.filter(r -> r.getApp().getIdentification().equals(realmId))
						.filter(r -> r.getName().equals(roleId)).collect(Collectors.toList()).get(0);

				pRA = checkResourceAccessByRealm(project, rol, resource, version, resourceType, resourceAccessType,
						currentUserId);
			}
			if (pRA == null) {
				log.error(ERROR_ACCESS_NOT_EXISTS);
				throw new OPResourceServiceException(ERROR_ACCESS_NOT_EXISTS);
			}

			project.getProjectResourceAccesses().removeIf(p -> p.equals(pRA));
			if (project.getProjectResourceAccesses().contains(pRA)) {
				resourceAccessRepository.deleteById(pRA.getId());
			}
			if (resourceAccessRepository.findById(pRA.getId()) != null) {
				resourceAccessRepository.deleteById(pRA.getId());
			}
		} else {
			log.error(ERROR_MISSING_DATA);
			throw new OPResourceServiceException(ERROR_MISSING_DATA);
		}

	}

	private ProjectResourceAccess checkResourceAccessByRealm(Project project, AppRole rol, OPResource resource,
			String version, String resourceType, String resourceAccessType, String currentUserId) {

		if (rol == null) {
			return EntitiesCast.castProjectResourceAccessList(resourceAccessRepository.findByResourceAndProjectAndAccessALL(resource.getId(), project.getId()));
		}

		return resourceAccessRepository.findByResourceAndProjectAndAppRole(resource, project, rol);
	}

	@Override
	public void deleteUserAccess(ProjectResourceAccess projectUserAcc, Project project) {
		project.getProjectResourceAccesses().remove(projectUserAcc);
		projectRepository.save(project);
	}

	@Override
	public void deleteUserAccess(String projectResourceAccessId) {
		resourceAccessRepository.deleteById(projectResourceAccessId);
	}

	@Override
	public List<ProjectResourceAccess> getAccessesForUser(String userId) {
		return resourceAccessRepository.findByUserIdAccess(userId);
	}

	@Override
	@Transactional
	public <T extends OPResource> List<T> getResourcesForUser(String userId, Class<T> clazz) {
		final List<ProjectResourceAccessList> pras = resourceAccessRepository.findByUserId(userId);
		clazz.getClass();

		return pras.stream().filter(pra -> {
			return clazz.isInstance(pra.getResource());
		}).map(pra -> (T) pra.getResource()).collect(Collectors.toList());
	}

	public void insertAuthorization(Project project, @Valid ProjectResourceAccessDTO authorization) {
		final Set<ProjectResourceAccess> accesses = new HashSet<>();
		if (project.getApp() != null) {
			if (authorization.getAuthorizing().equals(ALL_USERS)) {
				// Remove ALL Previous project resource authorizations

				List<ProjectResourceAccess> accesstoRemove = project.getProjectResourceAccesses().stream()
						.filter(pra -> pra.getResource().getId().equals(authorization.getResource()))
						.collect(Collectors.toList());
				resourceAccessRepository.deleteAll(accesstoRemove);
				project.getProjectResourceAccesses().removeAll(accesstoRemove);

				accesses.add(new ProjectResourceAccess(null, authorization.getAccess(),
						getResourceById(authorization.getResource()), project, null, true));
				insertAuthorizations(accesses);
			} else {
				createUpdateAuthorization(new ProjectResourceAccess(null, authorization.getAccess(),
						getResourceById(authorization.getResource()), project,
						appService.findRole(authorization.getAuthorizing()), false));
			}
		} else {
			if (authorization.getAuthorizing().equals(ALL_USERS)) {
				// Delete ALL Previous project resource authorizations
				List<ProjectResourceAccess> accesstoRemove = project.getProjectResourceAccesses().stream()
						.filter(pra -> pra.getResource().getId().equals(authorization.getResource()))
						.collect(Collectors.toList());
				resourceAccessRepository.deleteAll(accesstoRemove);
				project.getProjectResourceAccesses().removeAll(accesstoRemove);

				accesses.add(new ProjectResourceAccess(null, authorization.getAccess(),
						getResourceById(authorization.getResource()), project, null, true));
				insertAuthorizations(accesses);

			} else {
				// ADD RESOURCE ACCESS TO USER
				if (!getResourceById(authorization.getResource()).getUser()
						.equals(userService.getUser(authorization.getAuthorizing()))) {
					createUpdateAuthorization(new ProjectResourceAccess(
							userService.getUser(authorization.getAuthorizing()), authorization.getAccess(),
							getResourceById(authorization.getResource()), project, null, false));
				} else {
					createUpdateAuthorization(new ProjectResourceAccess(
							userService.getUser(authorization.getAuthorizing()), ResourceAccessType.MANAGE,
							getResourceById(authorization.getResource()), project, null, false));
				}

				// ADD RESOURCE ACCESS TO APP OWNER
				if (!userService.getUser(authorization.getAuthorizing()).equals(project.getUser())) {
					if (!getResourceById(authorization.getResource()).getUser().equals(project.getUser())) {
						ResourceAccessType access = getResourceAccess(project.getUser().getUserId(),
								authorization.getResource());
						if (access == null) {
							createUpdateAuthorization(new ProjectResourceAccess(
									userService.getUser(project.getUser().getUserId()), ResourceAccessType.VIEW,
									getResourceById(authorization.getResource()), project, null, false));
						}
					}
				}
			}
		}
	}

	@Override
	public ProjectResourceAccessList getAutorizationALL(@NotNull String resourceId, @NotNull String projectId) {
		return (resourceAccessRepository.findByResourceAndProjectAndAccessALL(resourceId, projectId));
	}

}
