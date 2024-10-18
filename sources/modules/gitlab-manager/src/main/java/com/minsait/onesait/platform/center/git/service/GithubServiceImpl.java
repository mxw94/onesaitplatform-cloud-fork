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
package com.minsait.onesait.platform.center.git.service;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import com.minsait.onesait.platform.center.git.cache.GitRepositoryCache;
import com.minsait.onesait.platform.center.git.exception.GitException;
import com.minsait.onesait.platform.center.git.model.Actions;
import com.minsait.onesait.platform.center.git.model.BranchData;
import com.minsait.onesait.platform.center.git.model.Commit;
import com.minsait.onesait.platform.center.git.model.CommitGitHub;
import com.minsait.onesait.platform.center.git.model.ContentsGitHub;
import com.minsait.onesait.platform.center.git.model.DataBranchGitHub;
import com.minsait.onesait.platform.center.git.model.DataCommitGitHub;
import com.minsait.onesait.platform.center.git.model.DeleteFileGitHub;
import com.minsait.onesait.platform.center.git.model.ForceGitHub;
import com.minsait.onesait.platform.center.git.model.GitHubData;
import com.minsait.onesait.platform.center.git.model.GitHubTree;
import com.minsait.onesait.platform.center.git.model.UpdateFileGitHub;
import com.minsait.onesait.platform.center.git.model.project.GitProjectConfiguration;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Service("GithubService")
public class GithubServiceImpl implements GithubService {

	@Value("${gitlab.backend_type:center}")
	private String backend_type;

	@Value("${generation.temp.directory:/tmp}")
	private String tempBaseDirectory;

	private WebClient webClientGit;

	@Autowired
	private GitRepositoryCache gitRepositoryCache;

	@PostConstruct
	public void init() {
		this.webClientGit = WebClient.builder().build();
	}

	@Override
	public GitProjectConfiguration getGitDetails(String projectId) throws Exception {
		return this.gitRepositoryCache.getGitConfigurationGeneric(projectId);
	}

	@Override
	public void createBranchOnRepository(String branch, String projectId, String originCommit) throws Exception {
		throw new GitException("Unsupported functionality for github");
	}

	@Override
	public void createNewGitProject(GitProjectConfiguration gitProjectConfiguration, String description, String path)
			throws Exception {
		throw new GitException("Unsupported functionality for github");
	}

	@Override
	public void addUserToProject(GitProjectConfiguration gitProjectConfiguration, String userId) throws Exception {
		throw new GitException("Unsupported functionality for github");
	}

	@Override
	public void cloneDir(String projectId, String path, String ref) throws GitException {
		throw new GitException("Unsupported functionality for github");
	}

	@Override
	public void generateToken(String projectId) throws Exception {
		throw new GitException("Unsupported functionality for github");
	}

	@Override
	public List<BranchData> getProjectBranches(GitProjectConfiguration gitProjectConfiguration) throws Exception {
		final String url = UriComponentsBuilder.fromHttpUrl(gitProjectConfiguration.getUrl()).toUriString();
		final Mono<List<DataBranchGitHub>> branches = webClientGit.get().uri(url.concat("/git/refs/"))
				.header(HttpHeaders.AUTHORIZATION, TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
				.accept(MediaType.ALL).retrieve().bodyToMono(new ParameterizedTypeReference<List<DataBranchGitHub>>() {
				});

		final List<DataBranchGitHub> listDataGitBranch = branches.retry(5).block();
		final List<BranchData> listBranch = new ArrayList<>();

		for (final DataBranchGitHub dataBranch : listDataGitBranch) {
			final BranchData branch = new BranchData();
			final int lastIndex = dataBranch.getRef().lastIndexOf("/");
			if (lastIndex != -1) {
				branch.setName(dataBranch.getRef().substring(lastIndex + 1));
				final Mono<List<DataBranchGitHub>> commits = webClientGit.get()
						.uri(url.concat("/git/refs?=").concat(dataBranch.getRef().substring(lastIndex + 1))
								.concat("/commits"))
						.header(HttpHeaders.AUTHORIZATION,
								TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
						.accept(MediaType.ALL).retrieve()
						.bodyToMono(new ParameterizedTypeReference<List<DataBranchGitHub>>() {
						});
				final List<DataBranchGitHub> listDataCommit = commits.retry(5).block();
				for (final DataBranchGitHub commit : listDataCommit) {
					final Mono<CommitGitHub> commitObj = webClientGit.get().uri(commit.getObject().getUrl())
							.header(HttpHeaders.AUTHORIZATION,
									TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
							.accept(MediaType.ALL).retrieve()
							.bodyToMono(new ParameterizedTypeReference<CommitGitHub>() {
							});
					final Commit commitRes = new Commit();
					commitRes.setMessage(commitObj.retry().block().getMessage());
					commitRes.setProjectId(gitProjectConfiguration.getGitlabProjectId());
					commitRes.setBranch(dataBranch.getRef().substring(lastIndex + 1));
					branch.setCommit(commitRes);
				}
			}
			listBranch.add(branch);
		}
		return listBranch;

	}

	public Mono<List<DataBranchGitHub>> getProjectBranchesCommit(GitProjectConfiguration gitProjectConfiguration)
			throws Exception {
		final String url = UriComponentsBuilder.fromHttpUrl(gitProjectConfiguration.getUrl().concat("/git/refs/"))
				.toUriString();
		return webClientGit.get().uri(url)
				.header(HttpHeaders.AUTHORIZATION, TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
				.accept(MediaType.ALL).retrieve().bodyToMono(new ParameterizedTypeReference<List<DataBranchGitHub>>() {
				});
	}

	@Override
	public void commitToProject(Commit commit, GitProjectConfiguration gitProjectConfiguration) throws GitException {
		try {

			String url = UriComponentsBuilder
					.fromHttpUrl(gitProjectConfiguration.getUrl().concat("/git/refs/").concat(commit.getBranch()))
					.toUriString();
			final Mono<List<DataBranchGitHub>> branches = getProjectBranchesCommit(gitProjectConfiguration);
			final List<DataBranchGitHub> listDataGitBranch = branches.retry(5).block();
			String shaRefBranch = "";
			String urlRefBranch = "";
			for (final DataBranchGitHub dataBranch : listDataGitBranch) {
				final String ref = dataBranch.getRef();
				if (ref.contains(commit.getBranch())) {
					shaRefBranch = dataBranch.getObject().getSha();
				}
				urlRefBranch = dataBranch.getObject().getUrl();
			}

			final Mono<CommitGitHub> branchesCon = webClientGit.get().uri(urlRefBranch)
					.header(HttpHeaders.AUTHORIZATION, TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
					.accept(MediaType.ALL).retrieve().bodyToMono(new ParameterizedTypeReference<CommitGitHub>() {
					});

			url = UriComponentsBuilder.fromHttpUrl(gitProjectConfiguration.getUrl().concat(GIT)).toUriString();
			JSONObject obj = new JSONObject();
			if (commit.getActions()[0].getContent() == null) {
				obj.put("content", "");
			} else {
				obj.put("content", commit.getActions()[0].getContent());
				obj.put("encoding", "utf-8|base64");
			}

			final ResponseEntity<GitHubTree> data = webClientGit.post().uri(url.concat(BLOBS))
					.header(HttpHeaders.AUTHORIZATION, TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
					.accept(MediaType.ALL).contentType(MediaType.APPLICATION_JSON)
					.body(BodyInserters.fromValue(obj.toString())).retrieve().toEntity(GitHubTree.class).block();

			final String shaBranchTree = branchesCon.retry().block().getSha();

			if (commit.getActions()[0].getAction().equals(Actions.Action.create)) {
				final JSONArray list = new JSONArray();
				final JSONObject objInt = new JSONObject();

				if (commit.getActions()[0].getContent() == null) {
					objInt.put("path", commit.getActions()[0].getFile_path().concat("/").concat(".gitkeep"));
					commit.getActions()[0].setContent("  ");
				} else {
					objInt.put("path", commit.getActions()[0].getFile_path());
				}

				objInt.put("mode", MODE_BLOB);
				objInt.put("type", TYPE_BLOB);
				objInt.put("sha", data.getBody().getSha());
				list.put(objInt);

				obj = new JSONObject();
				obj.put("base_tree", shaRefBranch);

				obj.put("tree", list);
				final ResponseEntity<DataCommitGitHub> dataTress = webClientGit.post().uri(url.concat(TREES))
						.header(HttpHeaders.AUTHORIZATION,
								TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
						.accept(MediaType.ALL).contentType(MediaType.APPLICATION_JSON)
						.body(BodyInserters.fromValue(obj.toString())).retrieve().toEntity(DataCommitGitHub.class)
						.block();

				obj = new JSONObject();
				obj.put("message", commit.getMessage());
				obj.put("tree", dataTress.getBody().getSha());

				final ResponseEntity<CommitGitHub> dataCommit = webClientGit.post().uri(url.concat(COMMITS))
						.header(HttpHeaders.AUTHORIZATION,
								TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
						.accept(MediaType.ALL).contentType(MediaType.APPLICATION_JSON)
						.body(BodyInserters.fromValue(obj.toString())).retrieve().toEntity(CommitGitHub.class).block();

				obj = new JSONObject();
				obj.put("sha", dataCommit.getBody().getSha());
				obj.put("force", true);

				final ResponseEntity<ForceGitHub> dataForce = webClientGit.patch()
						.uri(url.concat(REFS).concat(commit.getBranch()))
						.header(HttpHeaders.AUTHORIZATION,
								TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
						.accept(MediaType.ALL).contentType(MediaType.APPLICATION_JSON)
						.body(BodyInserters.fromValue(obj.toString())).retrieve().toEntity(ForceGitHub.class).block();

			} else if (commit.getActions()[0].getAction().equals(Actions.Action.update)) {

				final ResponseEntity<DataCommitGitHub> dataFiles = webClientGit.get()
						.uri(url.concat(TREES).concat("/").concat(shaBranchTree).concat("?recursive=true"))
						.header(HttpHeaders.AUTHORIZATION,
								TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
						.retrieve().toEntity(DataCommitGitHub.class).block();

				String sha = "";
				for (final GitHubData fileUpdate : dataFiles.getBody().getTree()) {
					if (fileUpdate.getPath().equals(commit.getActions()[0].getFile_path())) {
						sha = fileUpdate.getSha();
					}
				}

				final UpdateFileGitHub updateFile = new UpdateFileGitHub();
				updateFile.setSha(sha);
				updateFile.setMessage(commit.getMessage());
				updateFile
						.setContent(Base64.getEncoder().encodeToString(commit.getActions()[0].getContent().getBytes()));
				updateFile.setEncoding("utf-8|base64");
				webClientGit.method(HttpMethod.PUT)
						.uri(gitProjectConfiguration.getUrl().concat(CONTENTS)
								.concat(commit.getActions()[0].getFile_path()))
						.header(HttpHeaders.AUTHORIZATION,
								TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
						.body(BodyInserters.fromValue(updateFile)).retrieve().bodyToMono(Void.class)
						.subscribe(response -> System.out.println("file update"));

			} else if (commit.getActions()[0].getAction().equals(Actions.Action.delete)) {

				final ResponseEntity<DataCommitGitHub> dataTress = webClientGit.get()
						.uri(url.concat(TREES).concat("/").concat(shaBranchTree).concat("?recursive=true"))
						.header(HttpHeaders.AUTHORIZATION,
								TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
						.retrieve().toEntity(DataCommitGitHub.class).block();

				for (final GitHubData dataTree : dataTress.getBody().getTree()) {
					final String path = dataTree.getPath();
					if (dataTree.getPath().equals(commit.getActions()[0].getFile_path())) {
						final DeleteFileGitHub delete = new DeleteFileGitHub();
						delete.setSha(dataTree.getSha());
						delete.setMessage(commit.getMessage());
						deleteFile(path, delete, gitProjectConfiguration);
					}
				}
			} else if (commit.getActions()[0].getAction().equals(Actions.Action.move)) {

				final ResponseEntity<DataCommitGitHub> dataFiles = webClientGit.get()
						.uri(url.concat(TREES).concat("/").concat(shaBranchTree).concat("?recursive=true"))
						.header(HttpHeaders.AUTHORIZATION,
								TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
						.retrieve().toEntity(DataCommitGitHub.class).block();

				final JSONArray list = new JSONArray();
				final JSONObject objInt = new JSONObject();
				String nameAnt = "";
				String shaAnt = "";
				for (final GitHubData fileMove : dataFiles.getBody().getTree()) {
					if (fileMove.getPath().equals(commit.getActions()[0].getPrevious_path())) {
						objInt.put("mode", fileMove.getMode());
						nameAnt = fileMove.getPath();
						shaAnt = fileMove.getSha();
						objInt.put("path", commit.getActions()[0].getFile_path());
						objInt.put("sha", fileMove.getSha());
						objInt.put("size", fileMove.getSize());
						objInt.put("type", fileMove.getType());
					}
				}

				list.put(objInt);
				obj = new JSONObject();
				obj.put("base_tree", shaRefBranch);
				obj.put("tree", list);
				final ResponseEntity<DataCommitGitHub> dataTres = webClientGit.post().uri(url.concat(TREES))
						.header(HttpHeaders.AUTHORIZATION,
								TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
						.accept(MediaType.ALL).contentType(MediaType.APPLICATION_JSON)
						.body(BodyInserters.fromValue(obj.toString())).retrieve().toEntity(DataCommitGitHub.class)
						.block();

				obj = new JSONObject();
				obj.put("message", commit.getMessage());
				obj.put("tree", dataTres.getBody().getSha());

				final ResponseEntity<CommitGitHub> dataCommit = webClientGit.post().uri(url.concat(COMMITS))
						.header(HttpHeaders.AUTHORIZATION,
								TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
						.accept(MediaType.ALL).contentType(MediaType.APPLICATION_JSON)
						.body(BodyInserters.fromValue(obj.toString())).retrieve().toEntity(CommitGitHub.class).block();

				obj = new JSONObject();
				obj.put("sha", dataCommit.getBody().getSha());
				obj.put("force", true);

				final ResponseEntity<ForceGitHub> dataForce = webClientGit.patch()
						.uri(url.concat(REFS).concat(commit.getBranch()))
						.header(HttpHeaders.AUTHORIZATION,
								TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
						.accept(MediaType.ALL).contentType(MediaType.APPLICATION_JSON)
						.body(BodyInserters.fromValue(obj.toString())).retrieve().toEntity(ForceGitHub.class).block();

				final DeleteFileGitHub delete = new DeleteFileGitHub();
				delete.setSha(shaAnt);
				delete.setMessage(commit.getMessage());

				deleteFile(nameAnt, delete, gitProjectConfiguration);
			}

		} catch (final Exception e) {
			log.error("Error commiting to project", e);
			throw new GitException("Error commiting to project", e);
		}
	}

	private void deleteFile(String fileDel, DeleteFileGitHub delete, GitProjectConfiguration gitProjectConfiguration) {

		webClientGit.method(HttpMethod.DELETE).uri(gitProjectConfiguration.getUrl().concat(CONTENTS).concat(fileDel))
				.header(HttpHeaders.AUTHORIZATION, TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
				.body(BodyInserters.fromValue(delete)).retrieve().bodyToMono(Void.class)
				.subscribe(response -> System.out.println("file delete"));
	}

	@Override
	public String getFile(GitProjectConfiguration gitProjectConfiguration, String path, String branch)
			throws GitException {
		try {
			final HashMap<String, String> map = new HashMap<>();
			map.put("projectId", gitProjectConfiguration.getGitlabProjectId());
			map.put("path", URLEncoder.encode(path, StandardCharsets.UTF_8.toString()));
			map.put("ref", branch);
			final String url = UriComponentsBuilder.fromHttpUrl(gitProjectConfiguration.getUrl().concat(CONTENTS)
					.concat(URLEncoder.encode(path, StandardCharsets.UTF_8.toString()).replace("+", "%20"))
					.concat("?ref=").concat(branch)).build(false).toUriString();
			final RestTemplate rest = new RestTemplate();
			final HttpHeaders headers = new HttpHeaders();
			headers.set("Authorization", TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()));
			final ResponseEntity<String> response = rest
					.exchange(RequestEntity.get(new URI(url)).headers(headers).build(), String.class);
			final JSONObject json = new JSONObject(response.getBody());

			final byte[] decodedBytes = Base64.getMimeDecoder().decode(json.getString("content"));
			final String decodedString = new String(decodedBytes);
			return decodedString;
		} catch (final HttpClientErrorException e) {
			log.error("Error recovering file. Http code {}", e.getRawStatusCode(), e);
			if (e.getStatusCode() == HttpStatus.NOT_FOUND) {
				return "";
			} else {
				throw new GitException("Error recovering fie", e);
			}
		} catch (final Exception e) {
			log.error("Error recovering file");
			throw new GitException("Error recovering fie", e);
		}
	}

	@Override
	public boolean existsFile(GitProjectConfiguration gitProjectConfiguration, String path, String branch)
			throws GitException {
		try {

			String url = UriComponentsBuilder
					.fromHttpUrl(gitProjectConfiguration.getUrl().concat("/git/refs/").concat(branch)).toUriString();
			final Mono<List<DataBranchGitHub>> branches = getProjectBranchesCommit(gitProjectConfiguration);
			final List<DataBranchGitHub> listDataGitBranch = branches.retry(5).block();
			String shaRefBranch = "";
			String urlRefBranch = "";
			for (final DataBranchGitHub dataBranch : listDataGitBranch) {
				final String ref = dataBranch.getRef();
				if (ref.contains(branch)) {
					shaRefBranch = dataBranch.getObject().getSha();
				}
				urlRefBranch = dataBranch.getObject().getUrl();
			}

			final Mono<CommitGitHub> branchesCon = webClientGit.get().uri(urlRefBranch)
					.header(HttpHeaders.AUTHORIZATION, TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
					.accept(MediaType.ALL).retrieve().bodyToMono(new ParameterizedTypeReference<CommitGitHub>() {
					});

			url = UriComponentsBuilder.fromHttpUrl(gitProjectConfiguration.getUrl().concat(GIT)).toUriString();
			final String shaBranchTree = branchesCon.retry().block().getSha();
			final ResponseEntity<DataCommitGitHub> dataFiles = webClientGit.get()
					.uri(url.concat(TREES).concat("/").concat(shaBranchTree).concat("?recursive=true"))
					.header(HttpHeaders.AUTHORIZATION, TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
					.retrieve().toEntity(DataCommitGitHub.class).block();

			for (final GitHubData fileUpdate : dataFiles.getBody().getTree()) {
				if (fileUpdate.getPath().equals(path)) {
					return true;
				}
			}

			return false;
		} catch (final Exception e) {
			log.error("Error", e);
			throw new GitException("Error checking if file exists", e);
		}

	}

	public Mono<List<ContentsGitHub>> getProjectDirectory(GitProjectConfiguration gitProjectConfiguration,
			String branch, String path) throws Exception {

		String url = UriComponentsBuilder
				.fromHttpUrl(gitProjectConfiguration.getUrl().concat("/contents?ref=").concat(branch)).toUriString();
		if (!path.equals("/")) {
			url = UriComponentsBuilder.fromHttpUrl(
					gitProjectConfiguration.getUrl().concat(CONTENTS).concat(path).concat("?ref=").concat(branch))
					.toUriString();
		}
		return webClientGit.get().uri(url)
				.header(HttpHeaders.AUTHORIZATION, TOKEN.concat(" " + gitProjectConfiguration.getAccess_token()))
				.accept(MediaType.ALL).retrieve().bodyToMono(new ParameterizedTypeReference<List<ContentsGitHub>>() {
				});
	}

	@Override
	public JSONArray getDirectoryOnlyFolder(GitProjectConfiguration gitProjectConfiguration, String path, String branch)
			throws GitException {

		final JSONArray tree = new JSONArray();
		try {
			final Mono<List<ContentsGitHub>> mono = getProjectDirectory(gitProjectConfiguration, branch, path);
			final List<ContentsGitHub> directories = mono.retry(2).block();
			for (final ContentsGitHub d : directories) {
				if (d.getType().equalsIgnoreCase("dir")) {
					final JSONObject obj = new JSONObject();
					obj.put("type", "folder");
					obj.put("name", d.getName());
					obj.put("path", d.getPath());
					obj.put("childrenNumber",
							getProjectDirectory(gitProjectConfiguration, branch, d.getPath()).block().size());
					tree.put(obj);
				}
			}
		} catch (final Exception e) {
			log.error("Error", e);
		}
		return tree;
	}

	@Override
	public JSONArray getSpecificDirectory(GitProjectConfiguration gitProjectConfiguration, String path, String branch)
			throws GitException {
		final JSONArray tree = new JSONArray();
		try {
			final Mono<List<ContentsGitHub>> mono = getProjectDirectory(gitProjectConfiguration, branch, path);
			final List<ContentsGitHub> directories = mono.retry(2).block();
			for (final ContentsGitHub d : directories) {
				final JSONObject obj = new JSONObject();
				obj.put("type", d.getType().equalsIgnoreCase("dir") ? "folder" : d.getType());
				obj.put("name", d.getName());
				obj.put("path", d.getPath());
				if (d.getType().equalsIgnoreCase("dir")) {
					obj.put("childrenNumber",
							getProjectDirectory(gitProjectConfiguration, branch, d.getPath()).block().size());
				}
				tree.put(obj);
			}
		} catch (final Exception e) {
			log.error("Error", e);
		}
		return tree;

	}

	@Override
	public JSONArray getDirectoryTree(GitProjectConfiguration gitProjectConfiguration, String path, String branch)
			throws GitException {
		final JSONArray tree = new JSONArray();
		try {
			final Mono<List<ContentsGitHub>> mono = getProjectDirectory(gitProjectConfiguration, branch, path);
			final List<ContentsGitHub> directories = mono.retry(2).block();
			for (final ContentsGitHub d : directories) {
				final JSONObject obj = new JSONObject();
				obj.put("type", d.getType().equalsIgnoreCase("dir") ? "folder" : d.getType());
				obj.put("name", d.getName());
				obj.put("path", d.getPath());
				if (d.getType().equalsIgnoreCase("dir")) {
					obj.put("children", getDirectoryTree(gitProjectConfiguration, d.getPath(), branch));
				}
				tree.put(obj);
			}
		} catch (final Exception e) {
			log.error("Error", e);
		}
		return tree;

	}

	@Override
	public JSONArray getDirectoryTreeOnlyFolder(GitProjectConfiguration gitProjectConfiguration, String path,
			String branch) throws GitException {
		final JSONArray tree = new JSONArray();
		try {
			final Mono<List<ContentsGitHub>> mono = getProjectDirectory(gitProjectConfiguration, branch, path);
			final List<ContentsGitHub> directories = mono.retry(2).block();
			for (final ContentsGitHub d : directories) {
				if (d.getType().equalsIgnoreCase("dir")) {
					final JSONObject obj = new JSONObject();
					obj.put("type", "folder");
					obj.put("name", d.getName());
					obj.put("path", d.getPath());
					obj.put("children", getDirectoryTreeOnlyFolder(gitProjectConfiguration, d.getPath(), branch));
					tree.put(obj);
				}
			}
		} catch (final Exception e) {
			log.error("Error", e);
		}
		return tree;
	}

}
