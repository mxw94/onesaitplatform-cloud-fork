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
import com.minsait.onesait.platform.center.git.model.project.GitProjectConfiguration;

public interface GithubService extends GitService {

	public static final String BLOBS = "/blobs";

	public static final String GIT = "/git";

	public static final String TREES = "/trees";

	public static final String COMMITS = "/commits";

	public static final String CONTENTS = "/contents/";

	public static final String REFS = "/refs/heads/";

	public static final String TOKEN = "Token";

	public static final String MODE_BLOB = "100644";

	public static final String TYPE_BLOB = "blob";

	List<BranchData> getProjectBranches(GitProjectConfiguration gitProjectConfiguration) throws Exception;

	void commitToProject(Commit commit, GitProjectConfiguration gitProjectConfiguration) throws GitException;

	boolean existsFile(GitProjectConfiguration gitProjectConfiguration, String valuesPath, String branch)
			throws GitException;

	String getFile(GitProjectConfiguration gitProjectConfiguration, String path, String branch) throws GitException;

	JSONArray getDirectoryOnlyFolder(GitProjectConfiguration gitProjectConfiguration, String path, String branch)
			throws GitException;

	JSONArray getSpecificDirectory(GitProjectConfiguration gitProjectConfiguration, String path, String branch)
			throws GitException;

	JSONArray getDirectoryTreeOnlyFolder(GitProjectConfiguration gitProjectConfiguration, String path, String branch)
			throws GitException;

	JSONArray getDirectoryTree(GitProjectConfiguration gitProjectConfiguration, String path, String branch)
			throws GitException;

	void createNewGitProject(GitProjectConfiguration gitProjectConfiguration, String description, String path)
			throws Exception;

	void addUserToProject(GitProjectConfiguration gitProjectConfiguration, String userId) throws Exception;

	void cloneDir(String projectId, String path, String ref) throws GitException;

	void generateToken(String projectId) throws GitException, Exception;

}
