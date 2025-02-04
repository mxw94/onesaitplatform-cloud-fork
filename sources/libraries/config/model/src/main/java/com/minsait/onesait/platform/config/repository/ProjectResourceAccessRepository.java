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
package com.minsait.onesait.platform.config.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.minsait.onesait.platform.config.dto.ProjectUserAccess;
import com.minsait.onesait.platform.config.model.AppRole;
import com.minsait.onesait.platform.config.model.Project;
import com.minsait.onesait.platform.config.model.ProjectResourceAccess;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessList;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessVersioning;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.base.OPResource;

public interface ProjectResourceAccessRepository extends JpaRepository<ProjectResourceAccess, String> {

	@Query("SELECT pra FROM ProjectResourceAccess pra WHERE pra.resource.id= :#{#resource.id} AND pra.project.id= :#{#project.id} AND pra.appRole.id= :#{#role.id}")
	public ProjectResourceAccess findByResourceAndProjectAndAppRole(@Param("resource") OPResource resource,
			@Param("project") Project project, @Param("role") AppRole role);

	@Query("SELECT COUNT(pra) FROM ProjectResourceAccess pra WHERE pra.resource.id= :#{#resource.id}")
	public int countByResource(@Param("resource") OPResource resource);

	@Query("SELECT p FROM Project p INNER JOIN p.projectResourceAccesses pra WHERE pra.resource.id= :resourceId")
	public List<Project> findProjectsWithResourceId(@Param("resourceId") String resourceId);

	@Query("SELECT pra FROM ProjectResourceAccess pra WHERE pra.resource.id= :#{#resource.id}")
	public List<ProjectResourceAccess> findByResource(@Param("resource") OPResource resource);

	// TO-DO Performance
	@Query("SELECT pra FROM ProjectResourceAccess pra WHERE (pra.user.userId= :userIdentification OR pra.access_all = TRUE OR pra "
			+ "IN (SELECT prar FROM ProjectResourceAccess prar JOIN prar.appRole.appUsers au WHERE au.user.userId= :userIdentification ))")
	public List<ProjectResourceAccess> findByUserIdentification(@Param("userIdentification") String userIdentification);

	@Query("SELECT pra FROM ProjectResourceAccessList pra WHERE pra.project.id= :projectId AND pra.resource.id= :resourceId AND pra.accessAll = TRUE")
	public ProjectResourceAccessList findByResourceAndProjectAndAccessALL(@Param("resourceId") String resourceId,
			@Param("projectId") String projectId);

	@Query("SELECT new com.minsait.onesait.platform.config.dto.ProjectUserAccess(pra) FROM ProjectResourceAccess as pra WHERE (pra.user = :user OR pra.access_all=TRUE OR pra IN (SELECT prar FROM ProjectResourceAccess prar JOIN prar.appRole.appUsers au WHERE au.user= :user )) and pra.resource.id in :resourceIdList")
	public List<ProjectUserAccess> findUserAccessByUserAndResourceIds(@Param("user") User user,
			@Param("resourceIdList") List<String> resourceIdList);

	public List<ProjectResourceAccess> findByAppRole(AppRole role);

	// TO-DO Performance
	@Query("SELECT pra FROM ProjectResourceAccess pra WHERE (pra.user.userId= :userId OR pra "
			+ "IN (SELECT prar FROM ProjectResourceAccess prar JOIN prar.appRole.appUsers au WHERE (au.user.userId= :userId OR prar.access_all = TRUE)) )"
			+ " AND (pra.resource.id= :resourceId AND pra.access= :accessType)")
	public List<ProjectResourceAccess> findByUserIdAndResourceIdAndAccessType(@Param("userId") String userId,
			@Param("resourceId") String resourceId, @Param("accessType") ResourceAccessType accessType);

	// TO-DO Performance
	@Query("SELECT pra FROM ProjectResourceAccessList pra WHERE ((pra.user.userId= :userId AND pra.resource.id= :resourceId) OR "
			+ "(pra IN (SELECT prar FROM ProjectResourceAccessList prar JOIN prar.appRole.appUsers au WHERE (au.user.userId= :userId) AND prar.resource.id= :resourceId)) OR "
			+ "(pra IN (SELECT prara FROM ProjectResourceAccessList prara JOIN prara.project.app.appRoles prarar JOIN prarar.appUsers aua WHERE (aua.user.userId= :userId AND prara.resource.id= :resourceId AND prara.accessAll = TRUE))) OR "
			+ "(pra IN (SELECT praprdev FROM ProjectResourceAccessList praprdev JOIN praprdev.project.usersAppDeveloper prudev WHERE (prudev.userId=:userId OR praprdev.accessAll = TRUE) AND praprdev.resource.id= :resourceId)) OR "
			+ "(pra IN (SELECT prapr FROM ProjectResourceAccessList prapr JOIN prapr.project.users pru WHERE (pru.userId=:userId OR prapr.accessAll = TRUE) AND prapr.resource.id= :resourceId)))")
	public List<ProjectResourceAccessList> findByUserIdAndResourceId(@Param("userId") String userId,
			@Param("resourceId") String resourceId);

	@Query(nativeQuery = true, value = "select pra.resource_id"
			+ " from project_resource_access as pra where  pra.user_id= ?1"
			+ "  OR pra.id IN (select pr.id from project_resource_access as pr JOIN user_project as up on up.project_id=pr.project_id WHERE up.user_id= ?1 OR pr.access_all is TRUE)"
			+ "  OR pra.id IN (select pr1.id from project_resource_access as pr1 JOIN project p ON p.id=pr1.project_id JOIN app_role_type ar ON ar.app=p.app_id JOIN app_role_user ru ON ar.id = ru.role WHERE ru.user_id= ?1 OR pr1.access_all is TRUE)"
			+ "  OR pra.id IN (select pr2.id from project_resource_access as pr2 JOIN user_app_developer_project uadp ON uadp.project_id=pr2.project_id WHERE uadp.user_id= ?1 OR pr2.access_all is TRUE)")
	public List<String> findByUserId(@Param("userId") String userId);

	// TO-DO merge with Jose Maria developers
	@Query(nativeQuery = true, value = "select pra.access from project_resource_access as pra where (pra.resource_id = ?2 AND pra.user_id= ?1)"
			+ "  OR pra.id IN (select pr.id from project_resource_access as pr JOIN user_project as up on up.project_id=pr.project_id WHERE pr.resource_id= ?2 AND (up.user_id= ?1 OR pr.access_all is TRUE))"
			+ "  OR pra.id IN (select pr1.id from project_resource_access as pr1 JOIN project p ON p.id=pr1.project_id JOIN app_role_type ar ON ar.app=p.app_id JOIN app_role_user ru ON ar.id = ru.role WHERE (ru.user_id= ?1 OR pr1.access_all is TRUE) AND pr1.resource_id= ?2)"
			+ "  OR pra.id IN (select pr2.id from project_resource_access as pr2 JOIN user_app_developer_project uadp ON uadp.project_id=pr2.project_id WHERE (uadp.user_id= ?1 OR pr2.access_all is TRUE) AND pr2.resource_id= ?2)")
	public List<String> findAccessByUserIdAndResourceId(String userId, String resourceId);

	@Query(nativeQuery = true, value = "select pra.resource_id"
			+ " from project_resource_access as pra where  (pra.user_id= ?1 AND pra.access= ?2)"
			+ "  OR pra.id IN (select pr.id from project_resource_access as pr JOIN user_project as up on up.project_id=pr.project_id WHERE (up.user_id= ?1 OR pr.access_all is TRUE) AND pr.access=?2)"
			+ "  OR pra.id IN (select pr1.id from project_resource_access as pr1 JOIN project p ON p.id=pr1.project_id JOIN app_role_type ar ON ar.app=p.app_id JOIN app_role_user ru ON ar.id = ru.role WHERE (ru.user_id= ?1 OR pr1.access_all is TRUE) AND pr1.access= ?2)"
			+ "  OR pra.id IN (select pr2.id from project_resource_access as pr2 JOIN user_app_developer_project uadp ON uadp.project_id=pr2.project_id WHERE (uadp.user_id= ?1 OR pr2.access_all is TRUE) AND pr2.access= ?2)")
	public List<String> findByUserIdAndAccessType(String userId, String accessType);

	@Query(nativeQuery = true, value = "select pra.id"
			+ " from project_resource_access as pra where  (pra.user_id= ?1 AND pra.project_id= ?2) "
			+ "  OR pra.id IN (select pr.id from project_resource_access as pr JOIN user_project as up on up.project_id=pr.project_id WHERE (up.user_id= ?1 OR pr.access_all is TRUE) AND pr.project_id= ?2)"
			+ "  OR pra.id IN (select pr1.id from project_resource_access as pr1 JOIN project p ON p.id=pr1.project_id JOIN app_role_type ar ON ar.app=p.app_id JOIN app_role_user ru ON ar.id = ru.role WHERE (ru.user_id= ?1 OR pr1.access_all is TRUE) AND pr1.project_id= ?2)"
			+ "  OR pra.id IN (select pr2.id from project_resource_access as pr2 JOIN user_app_developer_project uadp ON uadp.project_id=pr2.project_id WHERE (uadp.user_id= ?1 OR pr2.access_all is TRUE) AND pr2.project_id= ?2)")
	public List<String> findAccessesByUserIdAndProjectId(String userId, String projectId);

	// TO-DO Performance
	@Query("SELECT pra FROM ProjectResourceAccess pra WHERE ((pra.user.userId= :userId) OR "
			+ "(pra IN (SELECT prar FROM ProjectResourceAccess prar JOIN prar.appRole.appUsers au WHERE (au.user.userId= :userId))) OR "
			+ "(pra IN (SELECT prara FROM ProjectResourceAccess prara JOIN prara.project.app.appRoles prarar JOIN prarar.appUsers aua WHERE (aua.user.userId= :userId AND prara.access_all = TRUE))) OR "
			+ "(pra IN (SELECT praprdev FROM ProjectResourceAccess praprdev JOIN praprdev.project.usersAppDeveloper prudev WHERE (prudev.userId=:userId OR praprdev.access_all = TRUE))) OR "
			+ "(pra IN (SELECT prapr FROM ProjectResourceAccess prapr JOIN prapr.project.users pru WHERE (pru.userId=:userId OR prapr.access_all = TRUE))))")
	public List<ProjectResourceAccess> findByUserIdAccess(@Param("userId") String userId);

	@Query("SELECT pra FROM ProjectResourceAccessVersioning pra WHERE "
	        + "(pra.user.userId = :userId OR "
	        + "pra IN (SELECT praprdev FROM ProjectResourceAccessVersioning praprdev "
	        + "JOIN praprdev.project.usersAppDeveloper prudev "
	        + "WHERE prudev.userId = :userId))")

	public List<ProjectResourceAccessVersioning> findByUserIdVersioning(@Param("userId") String userId);

	@Query("SELECT pra FROM ProjectResourceAccess pra WHERE pra.project.id= :projectId AND pra.resource.id= :resourceId AND (pra.user.userId= :userId OR pra.access_all=TRUE)")
	public ProjectResourceAccess findByResourceListAndProjectAndUserId(@Param("resourceId") String resourceId,
			@Param("projectId") String projectId, @Param("userId") String userId);

	@Query("SELECT pra FROM ProjectResourceAccess pra WHERE pra.project.id= :projectId AND pra.resource.id= :resourceId")
	public ProjectResourceAccess findByResourcetAndProject(@Param("resourceId") String resourceId, @Param("projectId") String projectId);

	// TO-DO merge with Jose Maria developers
	@Query(nativeQuery = true, value = "select count(*) from project_resource_access as pra where (pra.resource_id = ?2 AND pra.user_id= ?1)"
			+ "  OR pra.id IN (select pr.id from project_resource_access as pr JOIN user_project as up on up.project_id=pr.project_id WHERE pr.resource_id= ?2 AND (up.user_id= ?1 OR pr.access_all is TRUE))"
			+ "  OR pra.id IN (select pr1.id from project_resource_access as pr1 JOIN project p ON p.id=pr1.project_id JOIN app_role_type ar ON ar.app=p.app_id JOIN app_role_user ru ON ar.id = ru.role WHERE (ru.user_id= ?1 OR pr1.access_all is TRUE) AND pr1.resource_id= ?2)"
			+ "  OR pra.id IN (select pr2.id from project_resource_access as pr2 JOIN user_app_developer_project uadp ON uadp.project_id=pr2.project_id WHERE (uadp.user_id= ?1 OR pr2.access_all is TRUE) AND pr2.resource_id= ?2)")
	public long findByUserIdAndResourceIdOrALLAndAccessView(String userId, String resourceId);

	// TO-DO merge with Jose Maria developers
	@Query(nativeQuery = true, value = "select count(*) from project_resource_access as pra where (pra.resource_id = ?2 AND pra.user_id= ?1 AND pra.access='MANAGE')"
			+ "  OR pra.id IN (select pr.id from project_resource_access as pr JOIN user_project as up on up.project_id=pr.project_id WHERE pr.resource_id=?2 AND (up.user_id= ?1 OR pr.access_all=true) AND pr.access='MANAGE')"
			+ "  OR pra.id IN (select pr1.id from project_resource_access as pr1 JOIN project p ON p.id=pr1.project_id JOIN app_role_type ar ON ar.app=p.app_id JOIN app_role_user ru ON ar.id = ru.role WHERE (ru.user_id=?1 OR pr1.access_all=true) AND pr1.resource_id=?2 AND pr1.access='MANAGE')"
			+ "  OR pra.id IN (select pr2.id from project_resource_access as pr2 JOIN user_app_developer_project uadp ON uadp.project_id=pr2.project_id WHERE (uadp.user_id= ?1 OR pr2.access_all is TRUE) AND pr2.resource_id= ?2 AND pr2.access='MANAGE')")
	public long findByUserIdAndResourceIdOrALLAndAccessManage(String userId, String resourceId);

	@Override
	@Transactional
	@Modifying
	@Query("delete from ProjectResourceAccess p where p.id = :id")
	void deleteById(@Param("id") String id);

	@Transactional
	@Modifying
	@Query("delete from ProjectResourceAccess p where p.project.id = :id")
	void deleteByProjectId(@Param("id") String id);

	@Transactional
	@Modifying
	@Query("DELETE FROM ProjectResourceAccess pra WHERE pra.project.id = :projectId AND  pra.resource.id= :resourceId")
	void deleteByProjectIdAndResourceId(@Param("projectId") String projectId, @Param("resourceId") String resourceId);

	@Query("SELECT pra FROM ProjectResourceAccessList pra WHERE pra.resource.id= :id")
	public ProjectResourceAccessList getResource_id(@Param("id") String id);

	@Query("SELECT pra FROM ProjectResourceAccessList pra JOIN pra.project.usersAppDeveloper uadp WHERE uadp.userId = :userId AND pra.resource.id = :resourceId")
	public List<ProjectResourceAccessList> findProjectResourceAccessByUserIdAndResourceId( @Param("userId") String userId, @Param("resourceId") String resourceId);


}
