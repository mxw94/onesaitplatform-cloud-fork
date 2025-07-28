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
package com.minsait.onesait.platform.config.services.project;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import com.google.common.collect.Lists;
import com.minsait.onesait.platform.commons.git.GitlabConfiguration;
import com.minsait.onesait.platform.commons.metrics.MetricsManager;
import com.minsait.onesait.platform.config.model.App;
import com.minsait.onesait.platform.config.model.AppRole;
import com.minsait.onesait.platform.config.model.AppRoleList;
import com.minsait.onesait.platform.config.model.AppUser;
import com.minsait.onesait.platform.config.model.AppUserList;
import com.minsait.onesait.platform.config.model.DataModel;
import com.minsait.onesait.platform.config.model.Project;
import com.minsait.onesait.platform.config.model.ProjectList;
import com.minsait.onesait.platform.config.model.ProjectResourceAccess;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessList;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.base.AuditableEntity;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.base.OPResource.Resources;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.repository.AppRoleRepository;
import com.minsait.onesait.platform.config.repository.AppUserRepository;
import com.minsait.onesait.platform.config.repository.ProjectRepository;
import com.minsait.onesait.platform.config.repository.ProjectResourceAccessRepository;
import com.minsait.onesait.platform.config.repository.UserRepository;
import com.minsait.onesait.platform.config.services.app.AppService;
import com.minsait.onesait.platform.config.services.configuration.ConfigurationService;
import com.minsait.onesait.platform.config.services.datamodel.DataModelService;
import com.minsait.onesait.platform.config.services.entity.cast.EntitiesCast;
import com.minsait.onesait.platform.config.services.exceptions.AppServiceException;
import com.minsait.onesait.platform.config.services.exceptions.ProjectServiceException;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.config.services.webproject.WebProjectDTO;
import com.minsait.onesait.platform.config.services.webproject.WebProjectService;
import com.minsait.onesait.platform.config.versioning.RestoreReport;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ProjectServiceImpl implements ProjectService {

	@Autowired
	private ProjectRepository projectRepository;
	@Autowired
	private ProjectResourceAccessRepository projectResourceAccessRepository;
	@Autowired
	private AppUserRepository appUserRepository;
	@Autowired
	private AppService appService;
	@Autowired
	private UserService userService;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private WebProjectService webProjectService;
	@Autowired(required = false)
	private MetricsManager metricsManager;
	@Autowired
	private AppRoleRepository appRoleRepository;
	@Autowired
	private ConfigurationService configurationService;
	@Autowired
	private DataModelService dataModelService;

	@Override
	public Project createProject(ProjectDTO project) {

		if (!projectRepository.findByIdentification(project.getIdentification()).isEmpty()) {
			throw new ProjectServiceException(
					"Project with identification: " + project.getIdentification() + " exists");
		}

		Project p = new Project();
		p.setIdentification(project.getIdentification());
		p.setDescription(project.getDescription());
		p.setType(project.getType());
		p.setUser(userService.getUser(project.getUser()));
		try {
			if (project.getImage() != null) {
				p.setImage(project.getImage().getSize() != 0 ? project.getImage().getBytes() : null);
			}
		} catch (final IOException e1) {
			// log.error("Could not read image");
		}
		p = projectRepository.save(p);

		if (null != metricsManager) {
			metricsManager.logControlPanelProjectsCreation(project.getUser(), "OK");
		}
		return p;
	}

	@Override
	@Transactional
	public void deleteProject(String projectId) {
		projectRepository.findById(projectId).ifPresent(project -> {
			final App app = project.getApp();
			if (app != null) {
				project.setApp(null);
				app.setProjects(null);
				appService.updateApp(app);
			}
			if (!project.getUsers().isEmpty()) {
				removeUsersFromProject(project);
				project.getUsers().clear();
			}
			projectRepository.delete(project);
		});

	}
	
	public Resources[] sortResources(Resources[] resources) {
        return Arrays.stream(resources)
            .sorted(Comparator.comparing((Resources r) -> {
                if (r == Resources.ONTOLOGY) {
                    return "ENTITY";
                }
                if (r == Resources.ONTOLOGYVIRTUALDATASOURCE) {
                    return "JDBC DATABASE CONNECTION"; 
                }
                return r.name(); 
            }))
            .toArray(Resources[]::new);
    }

	@Override
	public byte[] getImgBytes(String id) {
		final Project p = projectRepository.findById(id).orElse(new Project());

		return p.getImage();
	}

	@Override
	public List<Project> getAllProjects() {
		final List<Project> lproject = new LinkedList<>();
		for (final ProjectList plist : projectRepository.findAllForList()) {
			lproject.add(EntitiesCast.castProjectList(plist, true));
		}
		return lproject;
	}

	@Override
	public Project getById(String id) {
		return projectRepository.findById(id).orElse(null);
	}

	@Override
	public ProjectList getByIdForList(String id) {
		final List<ProjectList> projects = projectRepository.findByIdForList(id);
		if (!projects.isEmpty()) {
			return projects.get(0);
		} else {
			return null;
		}
	}

	@Override
	public Project getByName(String identification) {
		final List<Project> projects = projectRepository.findByIdentification(identification);
		if (!projects.isEmpty()) {
			return projects.get(0);
		} else {
			return null;
		}
	}

	@Override
	public ProjectList getByNameForList(String identification) {
		final List<ProjectList> projects = projectRepository.findByIdentificationForList(identification);
		if (!projects.isEmpty()) {
			return projects.get(0);
		} else {
			return null;
		}
	}

	@Override
	@Transactional
	public Project updateProject(Project project) {
		return projectRepository.save(project);
	}

	@Override
	public void updateWithParameters(ProjectDTO project) {
		projectRepository.findById(project.getId()).ifPresent(projectDb -> {
			projectDb.setDescription(project.getDescription());
			projectDb.setType(project.getType());

			try {
				if (!project.getHasImage()) {
					if (project.getImage() != null && !project.getImage().isEmpty()) {
						projectDb.setImage(project.getImage().getBytes());
					} else {
						projectDb.setImage(null);
					}
				}
			} catch (final IOException e) {
				e.printStackTrace();
			}
			projectRepository.save(projectDb);
		});

	}

	@Override
	public void updateProjectWithImage(String id, Project.ProjectType type, String description, MultipartFile image) {
		projectRepository.findById(id).ifPresent(projectDb -> {
			projectDb.setDescription(description);
			projectDb.setType(type);
			if (image != null) {
				try {
					if (!image.isEmpty()) {
						projectDb.setImage(image.getBytes());
					} else {
						projectDb.setImage(null);
					}
				} catch (final IOException e) {
					e.printStackTrace();
				}
			}
			projectRepository.save(projectDb);
		});

	}

	@Override
	@Transactional
	public List<ProjectUserDTO> getProjectMembers(String projectId) {
		final List<?> users = getProjectUsers(projectId);
		return getMembersDTO(users);

	}

	@Override
	@Transactional
	public List<ProjectUserDTO> getProjectMembersAppDeveloper(String projectId) {
		final List<String> appUsers = projectRepository.findUserAppDevelopersIdByProject(projectId);
		if (!appUsers.isEmpty()) {
			final List<User> users = userRepository.findAllById(appUsers);
			return getMembersDTO(users);
		} else {
			return new ArrayList<>();
		}
	}

	private List<?> getProjectUsers(String projectId) {
		final String appId = projectRepository.getAppIdFromProject(projectId);
		if (appId != null) {
			final List<AppUserList> users = new ArrayList<>();
			final List<String> appUsersId = projectRepository.findAppUsersByProjectId(projectId);
			if (appUsersId.isEmpty()) {
				appUsersId.add("0");
			}
			users.addAll(appUserRepository.findUsersList(appUsersId));
			return users;
		} else {
			return projectRepository.findUsers(projectId);
		}
	}

	private List<?> getProjectUsersAppDeveloper(Project project) {
		return Lists.newArrayList(project.getUsersAppDeveloper());
	}

	private List<ProjectUserDTO> getMembersDTO(List<?> members) {
		return members.stream().map(o -> {
			if (o instanceof AppUserList) {
				return ProjectUserDTO.builder().userId(((AppUserList) o).getUser().getUserId())
						.roleName(((AppUserList) o).getRole().getName())
						.fullName(((AppUserList) o).getUser().getFullName())
						.realm(((AppUserList) o).getRole().getApp().getIdentification()).build();
			} else if (o instanceof User) {
				return ProjectUserDTO.builder().userId(((User) o).getUserId()).roleName(((User) o).getRole().getId())
						.fullName(((User) o).getFullName()).build();
			} else {
				return null;
			}
		}).filter(Objects::nonNull).collect(Collectors.toList());
	}

	@Override
	public List<App> getAvailableRealmsForUser(String userId) {
		return appService.getAppsByUser(userId, null).stream().collect(Collectors.toList());
	}

	@Override
	@Transactional
	public List<Project> getProjectsForUser(String userId) {

		final List<ProjectList> projectsList = projectRepository.findAllForList();
		final List<Project> projects = new LinkedList<>();

		final User user = userService.getUserNoCache(userId);
		if (user.isAdmin()) {
			for (final ProjectList pl : projectsList) {
				projects.add(EntitiesCast.castProjectList(pl, true));
			}
			return projects;
		} else {
			for (final ProjectList pl : projectsList) {
				projects.add(EntitiesCast.castProjectList(pl, false));
			}
		}
		final List<Project> filteredProjects = projects.stream().filter(
				p -> p.getUser().equals(user) || p.getUsers().contains(user) || p.getUsersAppDeveloper().contains(user))
				.collect(Collectors.toList());

		projects.forEach(p -> addAppRelatedProjects(p, filteredProjects, user));

		return filteredProjects;
	}

	private void addAppRelatedProjects(Project p, List<Project> filteredProjects, User user) {
		if (p.getApp() != null) {
			final App app = p.getApp();
			if (!CollectionUtils.isEmpty(app.getChildApps())) {
				app.getChildApps().forEach(a -> a.getAppRoles().forEach(r -> {
					final List<User> users = r.getAppUsers().stream().map(AppUser::getUser)
							.collect(Collectors.toList());
					if (users.contains(user) && !filteredProjects.contains(p)) {
						filteredProjects.add(p);
					}

				}));
			}
			app.getAppRoles().forEach(r -> {
				final List<User> users = r.getAppUsers().stream().map(AppUser::getUser).collect(Collectors.toList());
				if (users.contains(user) && !filteredProjects.contains(p)) {
					filteredProjects.add(p);
				}
			});
		}
	}

	@Override
	public List<ProjectTableDTO> findProjectIdentification(String filter, String columName, String order, String user,
			int page, int limit) {
		List<ProjectList> projectForList = new ArrayList<>();

		int offset = page;
		if (page != 0) {
			offset = (page / limit);
		}

		if (filter == null) {
			filter = "";
		}
		final User sessionUser = userRepository.findByUserId(user);

		try {
			if (sessionUser.isAdmin()) {

				projectForList = projectRepository.findByIdentificationProject(filter,
						PageRequest.of(offset, limit, Sort.by(Direction.fromString(order.toUpperCase()), columName)));

			} else {
				projectForList = projectRepository.findByUserAndPermissionsProjects(sessionUser, filter,
						PageRequest.of(offset, limit, Sort.by(Direction.fromString(order.toUpperCase()), columName)));
			}
		} catch (final Exception e) {
			// log.error(e.getMessage());
		}

		return projectForList.stream().map(temp -> {

			final ProjectTableDTO obj = new ProjectTableDTO();
			if (temp.getApp() != null) {
				obj.setRealm(temp.getApp().getIdentification());
			} else {
				obj.setRealm("");
			}
			obj.setId(temp.getId());
			obj.setIdentification(temp.getIdentification());
			obj.setDescription(temp.getDescription());
			if (temp.getApp() != null) {
				final Set<String> allUserRealm = temp.getApp().getAppRoles().stream()
						.flatMap(ar -> ar.getAppUsers().stream().map(au -> {
							final User userRealm = au.getUser();
							return userRealm != null ? userRealm.getUserId() : null;
						})).filter(Objects::nonNull).collect(Collectors.toSet());

				obj.setUsersRealm(allUserRealm);
			}
			obj.setType(temp.getType());
			obj.setUser(temp.getUser());
			obj.setUsers(temp.getUsers().stream().map(User::getUserId).collect(Collectors.toSet()));
			obj.setWebProject(temp.getWebProject());
			obj.setUpdatedAt(temp.getUpdatedAt());
			obj.setUsersAppDeveloper(
					temp.getUsersAppDeveloper().stream().map(User::getUserId).collect(Collectors.toSet()));
			obj.setCreatedAt(temp.getCreatedAt());
			obj.setImage(getImgBytes(temp.getId()));
			obj.setResources(Collections.emptyList());
			return obj;
		}).collect(Collectors.toList());

	}

	@Override
	public Integer countProjectIdentification(String identification, String user) {
		Integer numProjects = 0;

		if (identification == null) {
			identification = "";
		}
		final User sessionUser = userRepository.findByUserId(user);
		try {
			if (sessionUser.isAdmin()) {
				numProjects = projectRepository.countByIdentificationProject(identification);

			} else {
				numProjects = projectRepository.countByUserAndPermissionsProjects(sessionUser, identification);
			}
		} catch (final Exception e) {
			// log.error(e.getMessage());
		}
		return numProjects;

	}

	@Override
	@Transactional
	public void addUserToProject(String userId, String projectId) {
		final User user = userService.getUserNoCache(userId);
		final Project project = projectRepository.findById(projectId).orElse(null);
		if (user != null && project != null && project.getApp() == null && !project.getUsers().contains(user)) {
			project.getUsers().add(user);
			user.getProjects().add(project);
			projectRepository.save(project);
			userService.saveExistingUser(user);
			userService.evictFromCache(user);
		}
	}

	@Override
	@Transactional
	public void addUserAppDeveloperToProject(String userId, String projectId) {
		final User user = userService.getUserNoCache(userId);
		final Project project = projectRepository.findById(projectId).orElse(null);
		if (user != null && project != null && !project.getUsersAppDeveloper().contains(user)) {
			project.getUsersAppDeveloper().add(user);
			user.getProjectsUserAppDeveloper().add(project);
			projectRepository.save(project);
			userService.saveExistingUser(user);
			userService.evictFromCache(user);
		}
	}

	@Override
	@Transactional
	public void removeUserFromProject(String userId, String projectId) {
		final User user = userService.getUserNoCache(userId);
		final Project project = projectRepository.findById(projectId).orElse(null);
		if (user != null && project != null && project.getApp() == null && !project.getUser().equals(user)) {
			project.getUsers().remove(user);
			user.getProjects().removeIf(p -> p.getId().equals(project.getId()));
			project.getProjectResourceAccesses().removeIf(pra -> pra.getUser() != null && pra.getUser().equals(user));
			projectRepository.save(project);
			userService.saveExistingUser(user);
			userService.evictFromCache(user);
		}
	}

	@Override
	@Transactional
	public void removeUserAppDeveloperFromProject(String userId, String projectId) {
		final User user = userService.getUserNoCache(userId);
		final Project project = projectRepository.findById(projectId).orElse(null);
		if (user != null && project != null && project.getUsersAppDeveloper().contains(user)) {
			project.getUsersAppDeveloper().remove(user);
			user.getProjectsUserAppDeveloper().removeIf(p -> p.getId().equals(project.getId()));
			project.getProjectResourceAccesses().removeIf(pra -> pra.getUser() != null && pra.getUser().equals(user));
			projectRepository.save(project);
			userService.saveExistingUser(user);
			userService.evictFromCache(user);
		}
	}

	private void removeUsersFromProject(Project project) {
		if (project != null && project.getApp() == null && !project.getUsers().isEmpty()) {
			project.getUsers().stream().forEach(u -> {
				u.getProjects().remove(project);
				userService.saveExistingUser(u);
			});
		}
	}

	@Override
	@Transactional
	public void setRealm(String realmId, String projectId) {
		final App app = appService.getAppByIdentification(realmId);

		if (app == null) {
			throw new AppServiceException("Realm not found");
		}

		projectRepository.findById(projectId).ifPresent(project -> {
			if (!project.getUsers().isEmpty()) {
				removeUsersFromProject(project);
				project.getUsers().clear();
			}

			projectResourceAccessRepository.deleteByProjectId(projectId);

			project.setApp(app);
			app.getProjects().add(project);

			projectRepository.save(project);
			appService.updateApp(app);
		});
	}

	@Override
	@Transactional
	public void unsetRealm(String realmId, String projectId) {
		final App app = appService.getAppByIdentification(realmId);
		if (app != null) {
			projectRepository.findById(projectId).ifPresent(project -> {
				project.setApp(null);
				app.setProjects(null);
				project.getProjectResourceAccesses().clear();
				projectRepository.save(project);
				projectResourceAccessRepository.deleteByProjectId(projectId);
				addUserToProject(project.getUser().getUserId(), projectId);
				appService.updateApp(app);
			});

		}

	}

	@Override
	public void addWebProject(String webProjectId, String projectId, String userId) {
		final Project project = projectRepository.findById(projectId).orElse(null);
		final WebProjectDTO webProject = webProjectService.getWebProjectById(webProjectId, userId);
		if (webProject != null && project != null) {
			project.setWebProject(WebProjectDTO.convert(webProject, userService.getUser(userId)));
			projectRepository.save(project);
		}

	}

	@Override
	public void removeWebProject(String projectId) {
		final Project project = projectRepository.findById(projectId).orElse(null);
		if (project != null) {
			project.setWebProject(null);
			projectRepository.save(project);
		}

	}

	@Override
	@Transactional
	public boolean isUserInProject(String userId, String projectId) {
		return projectRepository.countUserInProject(userId, projectId) > 0;
	}

	@Override
	public boolean isUserDeveloperInProject(String userId, String projectId) {
		final Optional<Project> opt = projectRepository.findById(projectId);
		if (!opt.isPresent()) {
			throw new ProjectServiceException("Project not found");
		}
		final Project project = opt.get();
		final User user = userService.getUserNoCache(userId);
		return project.getUsersAppDeveloper().contains(user) || project.getUser().equals(user);
	}

	@Transactional
	@Override
	public Set<User> getUsersInProject(String projectId) {
		final Project project = projectRepository.findById(projectId).orElse(null);
		if (project != null) {

			return project.getUsers().stream().collect(Collectors.toSet());
		} else {
			return new HashSet<>();
		}
	}

	@Transactional
	@Override
	public Set<User> getUsersAppDeveloperInProject(String projectId) {
		final Project project = projectRepository.findById(projectId).orElse(null);
		if (project != null) {

			return project.getUsersAppDeveloper().stream().collect(Collectors.toSet());
		} else {
			return new HashSet<>();
		}
	}

	@Override
	public Map<AppRole, Set<AppUser>> getAllRoleUsersInProject(Set<AppRole> projectRoles) {
		final Map<AppRole, Set<AppUser>> projectUserRoles = new HashMap<>();
		for (final AppRole rol : projectRoles) {
			projectUserRoles.put(rol, rol.getAppUsers());
		}
		return projectUserRoles;
	}

	@Override
	public List<ProjectResourceAccess> getResourcesAccessesForUserAdminOrOwner(String projectId, String userId) {
		final Set<ProjectResourceAccess> pr = getById(projectId).getProjectResourceAccesses();
		final Collection<List<ProjectResourceAccess>> prfil = pr.stream()
				.collect(Collectors.groupingBy(ProjectResourceAccess::getResource)).values();
		final List<ProjectResourceAccess> pra = new ArrayList<>();
		for (final List<ProjectResourceAccess> elem : prfil) {
			Boolean found = false;
			if (elem.size() > 1) {
				for (final ProjectResourceAccess praelem : elem) {
					if (praelem.getUser() != null && praelem.getUser().getUserId().equals(userId)) {
						pra.add(praelem);
						found = true;
					}
				}
			}
			if (!found) {
				pra.add(elem.get(0));
			}
		}
		return pra;
	}

	@Override
	public Set<ProjectResourceAccess> getResourcesAccessesForUser(String projectId, String userId) {
		final List<String> praIds = projectResourceAccessRepository.findAccessesByUserIdAndProjectId(userId, projectId);
		return new HashSet<>(projectResourceAccessRepository.findAllById(praIds));
	}

	@Override
	public Set<ProjectResourceAccess> getResourcesAccessesForUser(Project project, String userId) {
		final List<String> praIds = projectResourceAccessRepository.findAccessesByUserIdAndProjectId(userId,
				project.getId());
		return project.getProjectResourceAccesses().stream().filter(pra -> praIds.contains(pra.getId()))
				.collect(Collectors.toSet());
	}

	@Override
	public Set<ProjectResourceAccess> getResourcesAccessesForAppRole(String projectId, String name) {
		final AppRole appRole = appService.findRole(name);
		final Optional<Project> opt = projectRepository.findById(projectId);
		if (!opt.isPresent()) {
			throw new ProjectServiceException("Project not found");
		}
		final Project project = opt.get();
		if (project.getApp() != null) {
			return project.getProjectResourceAccesses().stream()
					.filter(pra -> (pra.getAppRole() == null && pra.getAccess_all())
							|| (pra.getAppRole().getName().equals(appRole.getName())))
					.collect(Collectors.toSet());
		} else {
			return new HashSet<>();
		}
	}

	@Override
	public Set<ProjectResourceAccess> getAllResourcesAccesses(String projectId) {
		final Project project = projectRepository.findById(projectId).orElse(null);
		if (project != null) {
			return project.getProjectResourceAccesses().stream().collect(Collectors.toSet());

		} else

		{
			return new HashSet<>();
		}
	}

	@Override
	public Set<OPResource> getResourcesForProjectAndUser(String projectId, String userId) {
		final User user = userService.getUserNoCache(userId);
		final Optional<Project> opt = projectRepository.findById(projectId);
		if (!opt.isPresent()) {
			throw new ProjectServiceException("Project not found");
		}
		final Project project = opt.get();
		if (user.equals(project.getUser()) || user.isAdmin()) {
			return project.getProjectResourceAccesses().stream().map(ProjectResourceAccess::getResource)
					.collect(Collectors.toSet());
		} else {
			return getResourcesAccessesForUser(projectId, userId).stream().map(ProjectResourceAccess::getResource)
					.collect(Collectors.toSet());
		}
	}

	@Override
	@Transactional
	public Set<OPResource> getResourcesForUser(String userId) {
		final Set<OPResource> resources = new HashSet<>();
		final List<ProjectResourceAccess> accesses = projectResourceAccessRepository.findByUserIdAccess(userId);
		accesses.stream().forEach(a -> resources.add(a.getResource()));
		return resources;

	}

	@Override
	@Transactional
	public <T> Set<T> getResourcesForUserOfType(String userId, Class<T> clazz) {
		return getResourcesForUser(userId).stream().filter(clazz::isInstance).map(clazz::cast)
				.collect(Collectors.toSet());
	}

	@Override
	@Transactional
	public Set<AppRole> getProjectRoles(String projectId) {
		final Set<AppRole> roles = new HashSet<>();
		final Optional<Project> opt = projectRepository.findById(projectId);
		if (!opt.isPresent()) {
			throw new ProjectServiceException("Project not found");
		}
		final Project project = opt.get();
		roles.addAll(project.getApp().getAppRoles());
		project.getApp().getAppRoles().forEach(a -> roles.addAll(a.getChildRoles()));
		return roles;
	}

	@Override
	@Transactional
	public Set<AppRoleList> getProjectRoles(ProjectList project) {
		final Set<AppRoleList> roles = new HashSet<>();
		roles.addAll(project.getApp().getAppRoles());
		final List<String> childRoles = appRoleRepository.findChildRoleIdsFromProject(project.getId());
		if (childRoles.isEmpty()) {
			childRoles.add("0");
		}
		roles.addAll(appRoleRepository.findRolesFromIds(childRoles));
		return roles;
	}

	@Override
	public boolean isUserAuthorized(String projectId, String userId) {
		final String u = projectRepository.findUserIdByProjectId(projectId);
		if (u == null) {
			throw new ProjectServiceException("Project not found");
		}
		final User user = userService.getUserNoCache(userId);
		return u.equals(userId) || user.isAdmin()
				|| projectRepository.findUserAppDevelopersIdByProject(projectId).contains(userId);
	}

	@Override
	@Transactional
	public void deleteResourceFromProjects(String resourceId) {
		List<Project> projects = new ArrayList<>();
		try {
			projects = getProjectsWithResource(resourceId);
		} catch (final Exception e) {
		}
		projects.forEach(
				p -> p.getProjectResourceAccesses().removeIf(pra -> pra.getResource().getId().equals(resourceId)));
		projectRepository.saveAll(projects);

	}

	@Override
	public List<Project> getProjectsWithResource(String resourceId) {
		return projectResourceAccessRepository.findProjectsWithResourceId(resourceId);
	}

	@Transactional
	@Override
	public boolean isUserInProjectWithoutOwner(String userId, String projectId) {
		final User user = userService.getUserNoCache(userId);

		final Optional<Project> opt = projectRepository.findById(projectId);
		if (!opt.isPresent()) {
			throw new ProjectServiceException("Project not found");
		}
		final Project project = opt.get();
		if (project.getApp() != null) {

			return project.getApp().getAppRoles().stream()
					.map(ar -> ar.getAppUsers().stream().map(au -> au.getUser().equals(user))
							.filter(Boolean::booleanValue).findFirst().orElse(false))
					.filter(Boolean::booleanValue).findFirst().orElse(false);
		} else {
			return project.getUsers().contains(user);
		}
	}

	@Transactional
	@Override
	public boolean isUserAppDeveloperInProjectWithoutOwner(String userId, String projectId) {
		final User user = userService.getUserNoCache(userId);

		final Optional<Project> opt = projectRepository.findById(projectId);
		if (!opt.isPresent()) {
			throw new ProjectServiceException("Project not found");
		}
		final Project project = opt.get();

		return project.getUsersAppDeveloper().contains(user);

	}

	@Override
	public List<ProjectList> getProjectByUser(String userId) {

		final List<ProjectList> projectsList = projectRepository.findAllForList();

		final User user = userService.getUserNoCache(userId);
		final List<ProjectList> filteredProjects = projectsList.stream().filter(p -> p.getUser().equals(user))
				.collect(Collectors.toList());
		return filteredProjects;
	}

	@Override
	public List<Project> findWebprojectProjects(String id) {
		return projectRepository.findByWebProject(id);
	}

	@Override
	public JSONArray resourceAccessestoJson(Set<ProjectResourceAccess> userAccesses, Project project) {
		final JSONArray responseInfo = new JSONArray();
		for (final ProjectResourceAccess currentUserAccess : userAccesses) {
			final JSONObject jsonAccess = new JSONObject();
			jsonAccess.put("accessType", currentUserAccess.getAccess().name());
			jsonAccess.put("id", currentUserAccess.getResource().getId());
			jsonAccess.put("resource", currentUserAccess.getResource().getIdentification());
			jsonAccess.put("resourceType", currentUserAccess.getResource().getClass().getSimpleName().toUpperCase());
			if (currentUserAccess.getResource() instanceof com.minsait.onesait.platform.config.model.Api) {
				jsonAccess.put("version",
						((com.minsait.onesait.platform.config.model.Api) currentUserAccess.getResource())
								.getNumversion());
			}
			if (currentUserAccess.getAccess_all() == null || !currentUserAccess.getAccess_all()) {
				if (project.getApp() == null) {
					jsonAccess.put("userId", currentUserAccess.getUser().getUserId());
				} else {
					jsonAccess.put("realm", currentUserAccess.getAppRole().getApp().getIdentification());
					jsonAccess.put("role", currentUserAccess.getAppRole().getName());
				}
				responseInfo.put(jsonAccess);
			} else {
				if (project.getApp() == null) {
					for (final User user : project.getUsers()) {
						final JSONObject json = new JSONObject(jsonAccess.toString());
						json.put("userId", user.getUserId());
						responseInfo.put(json);
					}
				} else {
					jsonAccess.put("realm", project.getApp().getIdentification());
					for (final AppRole rol : project.getApp().getAppRoles()) {
						final JSONObject json = new JSONObject(jsonAccess.toString());
						json.put("role", rol.getName());
						responseInfo.put(json);
					}
				}
			}

		}
		return responseInfo;
	}
	
	@Override
	public JSONArray resourceAccessestoJson(Set<ProjectResourceAccess> userAccesses, ProjectList project) {
		final JSONArray responseInfo = new JSONArray();
		for (final ProjectResourceAccess currentUserAccess : userAccesses) {
			final JSONObject jsonAccess = new JSONObject();
			jsonAccess.put("accessType", currentUserAccess.getAccess().name());
			jsonAccess.put("id", currentUserAccess.getResource().getId());
			jsonAccess.put("resource", currentUserAccess.getResource().getIdentification());
			jsonAccess.put("resourceType", currentUserAccess.getResource().getClass().getSimpleName().toUpperCase());
			if (currentUserAccess.getResource() instanceof com.minsait.onesait.platform.config.model.Api) {
				jsonAccess.put("version",
						((com.minsait.onesait.platform.config.model.Api) currentUserAccess.getResource())
								.getNumversion());
			}
			if (currentUserAccess.getAccess_all() == null || !currentUserAccess.getAccess_all()) {
				if (project.getApp() == null) {
					jsonAccess.put("userId", currentUserAccess.getUser().getUserId());
				} else {
					jsonAccess.put("realm", currentUserAccess.getAppRole().getApp().getIdentification());
					jsonAccess.put("role", currentUserAccess.getAppRole().getName());
				}
				responseInfo.put(jsonAccess);
			} else {
				if (project.getApp() == null) {
					for (final User user : project.getUsers()) {
						final JSONObject json = new JSONObject(jsonAccess.toString());
						json.put("userId", user.getUserId());
						responseInfo.put(json);
					}
				} else {
					jsonAccess.put("realm", project.getApp().getIdentification());
					for (final AppRoleList rol : project.getApp().getAppRoles()) {
						final JSONObject json = new JSONObject(jsonAccess.toString());
						json.put("role", rol.getName());
						responseInfo.put(json);
					}
				}
			}

		}
		return responseInfo;
	}

	@Override
	public JSONArray projectUserstoJson(Project project) {
		final JSONArray responseInfo = new JSONArray();
		if (project.getApp() == null) {
			final Set<User> projectUsers = getUsersInProject(project.getId());

			for (final User currentUser : projectUsers) {
				final JSONObject jsonAccess = new JSONObject();
				jsonAccess.put("userId", currentUser.getUserId());
				responseInfo.put(jsonAccess);
			}
		} else {
			final Set<AppRole> roles = getProjectRoles(project.getId());
			if (!roles.isEmpty()) {
				final Map<AppRole, Set<AppUser>> projectUserRoles = getAllRoleUsersInProject(roles);

				for (final Map.Entry<AppRole, Set<AppUser>> entry : projectUserRoles.entrySet()) {
					for (final AppUser currentUser : entry.getValue()) {
						final JSONObject jsonAccess = new JSONObject();
						jsonAccess.put("roleId", entry.getKey().getName());
						jsonAccess.put("userId", currentUser.getUser().getUserId());
						responseInfo.put(jsonAccess);
					}
				}
			}
		}
		return responseInfo;
	}

	@Override
	public JSONArray projectUsersAppDevelopertoJson(Project project) {
		final JSONArray responseInfo = new JSONArray();

		final Set<User> projectUsers = getUsersAppDeveloperInProject(project.getId());

		for (final User currentUser : projectUsers) {
			final JSONObject jsonAccess = new JSONObject();
			jsonAccess.put("userId", currentUser.getUserId());
			responseInfo.put(jsonAccess);
		}

		return responseInfo;
	}

	@Override
	public List<String> getProjectNames() {
		return projectRepository.findProjectNames();
	}

	@Override
	public String getProjectName(String projectId) {
		return projectRepository.findProjectName(projectId);
	}

	@Override
	public RestoreReport setProjectVersioningResources(RestoreReport report, GitlabConfiguration gitConfig,
			String projectId) {
		final Map<String, Set<String>> inclusions = new HashMap<>();
		inclusions.put(Project.class.getSimpleName(), Set.of(projectId));
		addAllResources(projectId, inclusions);
		final String appId = projectRepository.getAppIdFromProject(projectId);
		if (appId != null) {
			inclusions.put(App.class.getSimpleName(), Set.of(appId));
			final List<String> appUsersId = projectRepository.findAppUsersByProjectId(projectId);
			if (appUsersId.isEmpty()) {
				appUsersId.add("0");
			}
			inclusions.put(User.class.getSimpleName(),
					new HashSet<>(appUserRepository.findUsersIdsByIdsList(appUsersId)));
		} else {
			inclusions.put(User.class.getSimpleName(), new HashSet<>(projectRepository.findUserIds(projectId)));
		}
		if (inclusions.get(User.class.getSimpleName()) == null) {
			inclusions.put(User.class.getSimpleName(), Set.of(projectRepository.findUserIdOwner(projectId)));
		} else {
			inclusions.get(User.class.getSimpleName()).add(projectRepository.findUserIdOwner(projectId));
		}
		report.setIncludeResources(inclusions);
		return report;

	}

	// TO-DO añadir datamodels y otras relaciones no presentes
	private void addAllResources(String projectId, Map<String, Set<String>> inclusions) {
		final List<ProjectResourceAccessList> resources = projectRepository.getProjectResourceAccesses(projectId);
		resources.stream().map(ProjectResourceAccessList::getResource).forEach(r -> {
			final String className = r.getClass().getSimpleName();
			if (inclusions.get(className) == null) {
				inclusions.put(className, new HashSet<>());
			}
			inclusions.get(className).add(r.getId());
		});
	}

	@SuppressWarnings("unchecked")
	@Override
	public Collection<Versionable<AuditableEntity>> getVersionablesInProject(String projectId, String clazz) {
		final List<ProjectResourceAccessList> resources = projectRepository.getProjectResourceAccesses(projectId);
		return resources.stream().map(ProjectResourceAccessList::getResource)
				.filter(r -> r.getClass().getName().equals(clazz)).map(r -> (Versionable<AuditableEntity>) r).toList();
	}

}
