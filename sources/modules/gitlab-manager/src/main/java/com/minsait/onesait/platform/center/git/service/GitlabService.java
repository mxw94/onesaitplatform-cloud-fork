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
package com.minsait.onesait.platform.center.git.service;

import java.util.List;

import org.json.JSONArray;

import com.minsait.onesait.platform.center.git.exception.GitException;
import com.minsait.onesait.platform.center.git.model.BranchData;
import com.minsait.onesait.platform.center.git.model.Commit;
import com.minsait.onesait.platform.center.git.model.Directory;
import com.minsait.onesait.platform.center.git.model.project.GitProjectConfiguration;

import reactor.core.publisher.Mono;

public interface GitlabService extends GitService {

	public static final String PROJECT_URL = "/projects";

	public static final String ADD_USER_URL = "/projects/{projectId}/members";

	public static final String ADD_BRANCH = "/projects/{projectId}/repository/branches";

	public static final String REPOSITORY_TREE = "/projects/{projectId}/repository/tree?ref={ref}&path={path}&per_page=80";

	public static final String DO_COMMIT = "/projects/{projectId}/repository/commits";

	public static final String INSTALL = "/projects/{projectId}/repository/files/{path}?ref={ref}";

	public static final String USERS = "/users";

	public static final String USER = "/users?username={username}";

	public static final String BEARER = "Bearer";

	public static final String BASE_API_APPEND = "/api/v4";

	public static final String ACCESS_TOKEN = "projects/{projectId}/access_tokens";

	Mono<List<Directory>> getProjectDirectory(GitProjectConfiguration gitProjectConfiguration, String ref,
			String directory) throws Exception;

	void addUserToProject(GitProjectConfiguration gitProjectConfiguration, String userId) throws Exception;

	Mono<List<BranchData>> getProjectBranches(String projectId) throws Exception;

	void createNewlabGitProject(String projectId, String description, String path) throws Exception;

	void cloneDir(String projectId, String path, String ref) throws GitException;

	@Override
	void createBranchOnRepository(String branch, String projectId, String originCommit) throws Exception;

	@Override
	GitProjectConfiguration getGitDetails(String projectId) throws Exception;

	void commitToProject(Commit commit) throws GitException;

	JSONArray getDirectoryTreeOnlyFolder(GitProjectConfiguration gitProjectConfiguration, String path, String ref)
			throws GitException;

	JSONArray getSpecificDirectory(GitProjectConfiguration gitProjectConfiguration, String path, String ref)
			throws GitException;

	JSONArray getDirectoryTree(GitProjectConfiguration gitProjectConfiguration, String path, String ref)
			throws GitException;

	JSONArray getDirectoryOnlyFolder(GitProjectConfiguration gitProjectConfiguration, String path, String ref,
			boolean repeat) throws GitException;

	String getFile(String projectId, String path, String ref) throws GitException;

	boolean existsFile(GitProjectConfiguration gitProjectConfiguration, String path, String ref) throws GitException;
}
