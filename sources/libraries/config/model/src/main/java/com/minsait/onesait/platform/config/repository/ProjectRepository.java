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
package com.minsait.onesait.platform.config.repository;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.minsait.onesait.platform.config.model.App;
import com.minsait.onesait.platform.config.model.AppRole;
import com.minsait.onesait.platform.config.model.Project;
import com.minsait.onesait.platform.config.model.ProjectList;
import com.minsait.onesait.platform.config.model.ProjectResourceAccess;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.UserProject;
import com.minsait.onesait.platform.config.versioning.VersionableVO;

public interface ProjectRepository extends JpaRepository<Project, String> {

	@SuppressWarnings("unchecked")
	@Override
	Project save(Project project);

	@Override
	void delete(Project project);

	@Query("SELECT o FROM ProjectList AS o order by o.identification asc")
	public List<ProjectList> findAllForList();

	public List<Project> findByUsersIn(List<User> users);

	public Project findByApp(App app);

	public List<Project> findByIdentification(String identification);

	@Query("SELECT o FROM ProjectList AS o Where o.id = :id")
	public List<ProjectList> findByIdForList(@Param("id") String id);

	@Query("SELECT o FROM ProjectList AS o Where o.identification = :identification")
	public List<ProjectList> findByIdentificationForList(@Param("identification") String identification);

	@Query("SELECT o.id FROM Project AS o Where o.user = :user")
	List<String> findIdsByUser(@Param("user") User user);

	@Query("SELECT o FROM Project AS o Where o.webProject.id = :webProjectId")
	public List<Project> findByWebProject(@Param("webProjectId") String webProjectId);

	@Modifying
	@Transactional
	@Query("DELETE FROM ProjectList AS p WHERE p.id NOT IN :ids")
	void deleteByIdNotInCustom(@Param("ids") Collection<String> ids);

	@Modifying
	@Transactional
	@Query(value = "DELETE FROM PROJECT_RESOURCE_ACCESS WHERE PROJECT_RESOURCE_ACCESS.PROJECT_ID NOT IN (?1)", nativeQuery = true)
	void deleteProjectResourceAccessWhereIdNotIn(String ids);

	@Modifying
	@Transactional
	@Query(value = "DELETE FROM PROJECT_RESOURCE_ACCESS WHERE PROJECT_RESOURCE_ACCESS.PROJECT_ID= ?1", nativeQuery = true)
	void deleteProjectResourceAccessWhereIdIs(String id);

	@Modifying
	@Transactional
	@Query(value = "DELETE FROM USER_PROJECT WHERE USER_PROJECT.PROJECT_ID NOT IN (?1)", nativeQuery = true)
	void deleteProjectUsersWhereIdNotIn(String ids);

	@Modifying
	@Transactional
	@Query(value = "DELETE FROM USER_PROJECT WHERE USER_PROJECT.PROJECT_ID= ?1", nativeQuery = true)
	void deleteProjectUsersWhereIdIs(String id);

	@Modifying
	@Transactional
	@Query(value = "UPDATE APP SET PROJECT_ID=NULL WHERE PROJECT_ID NOT IN (?1)", nativeQuery = true)
	void setAppProjectToNullWhereIdNotIn(String ids);

	@Modifying
	@Transactional
	@Query(value = "UPDATE APP SET PROJECT_ID=NULL WHERE PROJECT_ID= ?1", nativeQuery = true)
	void setAppProjectToNullWhereIdIs(String id);

	@Modifying
	@Transactional
	@Query("DELETE FROM ProjectList AS p WHERE p.id= :id")
	void deleteByIdCustom(@Param("id") String id);

	@Modifying
	@Transactional
	default void deleteByIdNotIn(Collection<String> ids) {
		deleteProjectUsersWhereIdNotIn(String.join(",", ids));
		deleteProjectResourceAccessWhereIdNotIn(String.join(",", ids));
		setAppProjectToNullWhereIdNotIn(String.join(",", ids));
		deleteByIdNotInCustom(ids);
	}

	@Modifying
	@Transactional
	@Override
	default void deleteById(String id) {
		deleteProjectUsersWhereIdIs(id);
		deleteProjectResourceAccessWhereIdIs(id);
		setAppProjectToNullWhereIdIs(id);
		deleteByIdCustom(id);
	}

	@Query("SELECT new com.minsait.onesait.platform.config.versioning.VersionableVO(o.identification, o.id, 'Project') FROM Project AS o")
	public List<VersionableVO> findVersionableViews();

	@Query("SELECT pra FROM ProjectResourceAccess pra WHERE pra.project.id= :id")
	public Set<ProjectResourceAccess> doFindProjectResourceAccessesById(@Param("id") String id);

	public default Set<String> findProjectResourceAccessesById(@Param("id") String id) {
		final Set<ProjectResourceAccess> pras = doFindProjectResourceAccessesById(id);
		return pras.stream().map(pra -> pra.getResource().getId()).collect(Collectors.toSet());
	}
	
	@Query("SELECT pu FROM UserProject pu WHERE pu.project.id = :id")
	Set<UserProject> doFindProjectUsersById(@Param("id") String id);

	public default Set<String> findProjectUsersById(@Param("id") String id) {
	    final Set<UserProject> userProjects = doFindProjectUsersById(id);
	    return userProjects.stream().map(userProject -> userProject.getUser().getId().toString()).collect(Collectors.toSet());
	}
	
	@Query("SELECT a FROM AppRole a WHERE a.app.id = :app")
	Set<AppRole> doFindAppRolesByApp(@Param("app") String app);
	
	public default Set<String> findAppUsersByApp(@Param("app") String appId) {
	    Set<AppRole> appRoles = doFindAppRolesByApp(appId);

	    return appRoles.stream()
	        .flatMap(ar -> ar.getAppUsers().stream()) 
	        .map(appUser -> appUser.getUser().getId().toString()) 
	        .collect(Collectors.toSet()); 
	}

	@Query("SELECT a FROM App a WHERE a.project.id = :id")
	Set<App> doFindProjectRealmById(@Param("id") String id);

	public default Set<String> findProjectRealmById(@Param("id") String id) {
	    Set<App> projectRealm = doFindProjectRealmById(id);
	    return projectRealm.stream().map(pr -> pr.getId()).collect(Collectors.toSet());
	}

	@Query("SELECT o FROM ProjectList AS o Where LOWER(o.identification) LIKE CONCAT('%', LOWER(:identification),'%')")
	List<ProjectList> findByIdentificationProject(@Param("identification") String identification, Pageable pageable);
	

	@Query("SELECT DISTINCT o FROM ProjectList AS o LEFT JOIN o.users ou LEFT JOIN o.app a LEFT JOIN a.appRoles ar LEFT JOIN ar.appUsers au LEFT JOIN au.user AS u WHERE "
			+ "(o.user=:user OR ou=:user OR u =:user) AND (LOWER(o.identification) LIKE CONCAT('%', LOWER(:identification),'%'))")
	List<ProjectList> findByUserAndPermissionsProjects(@Param("user") User user, 
			@Param("identification") String identification, Pageable pageable);

	@Query("SELECT COUNT(o) " + "FROM ProjectList AS o " + "WHERE "
			+ "LOWER(o.identification) LIKE CONCAT('%', LOWER(:identification),'%')")

	Integer countByIdentificationProject(@Param("identification") String identification);

	@Query("SELECT COUNT(DISTINCT o) FROM ProjectList AS o "
		     + "LEFT JOIN o.users ou "
		     + "LEFT JOIN o.app a "
		     + "LEFT JOIN a.appRoles ar "
		     + "LEFT JOIN ar.appUsers au "
		     + "LEFT JOIN au.user AS u "
		     + "WHERE (o.user = :user OR ou = :user OR u = :user) "
		     + "AND LOWER(o.identification) LIKE CONCAT('%', LOWER(:identification), '%')")
	Integer countByUserAndPermissionsProjects(@Param("user") User user, @Param("identification") String identification);
	




}