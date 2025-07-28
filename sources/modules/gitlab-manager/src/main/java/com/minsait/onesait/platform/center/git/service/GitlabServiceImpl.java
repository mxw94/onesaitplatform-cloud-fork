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

import java.io.File;
import java.io.FileOutputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;
import org.springframework.web.util.UriComponentsBuilder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.center.git.cache.GitRepositoryCache;
import com.minsait.onesait.platform.center.git.exception.GitException;
import com.minsait.onesait.platform.center.git.model.Actions;
import com.minsait.onesait.platform.center.git.model.AddedUserToProject;
import com.minsait.onesait.platform.center.git.model.BranchData;
import com.minsait.onesait.platform.center.git.model.Commit;
import com.minsait.onesait.platform.center.git.model.Directory;
import com.minsait.onesait.platform.center.git.model.NewBranch;
import com.minsait.onesait.platform.center.git.model.Project;
import com.minsait.onesait.platform.center.git.model.project.GitProjectConfiguration;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@Service("GitlabService")
public class GitlabServiceImpl implements GitlabService {

	@Value("${gitlab.backend_type:center}")
	private String backend_type;

	@Value("${generation.temp.directory:/tmp}")
	private String tempBaseDirectory;

	@Value("${gitlab.maxretries}")
	private int maxRetries;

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
	public void createNewlabGitProject(String projectId, String description, String path) throws Exception {

		final GitProjectConfiguration gitProjectConfiguration = getGitDetails(projectId);
		final LinkedMultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
		map.add("name", projectId);
		if (description != null) {
			map.add("description", description);
		}
		map.add("path", path);
		final String url = UriComponentsBuilder
				.fromHttpUrl(gitProjectConfiguration.getUrl() + BASE_API_APPEND + PROJECT_URL)
				.buildAndExpand(gitProjectConfiguration.getGitlabProjectId()).toUriString();
		final ResponseEntity<Project> created = webClientGit.post().uri(url)
				.header(HttpHeaders.AUTHORIZATION, BEARER + " " + gitProjectConfiguration.getAccess_token())
				.accept(MediaType.ALL).contentType(MediaType.APPLICATION_JSON)
				.body(BodyInserters.fromMultipartData(map)).retrieve().toEntity(Project.class).block();
	}

	@Override
	public void addUserToProject(GitProjectConfiguration gitProjectConfiguration, String userId) throws Exception {

		final LinkedMultiValueMap<String, String> map = new LinkedMultiValueMap<String, String>();
		map.add("user_id", userId);
		map.add("access_level", "30");
		final String url = UriComponentsBuilder
				.fromHttpUrl(gitProjectConfiguration.getUrl() + BASE_API_APPEND + ADD_USER_URL)
				.buildAndExpand(gitProjectConfiguration.getGitlabProjectId()).toUriString();
		webClientGit.post().uri(url)
				.header(HttpHeaders.AUTHORIZATION, BEARER + " " + gitProjectConfiguration.getAccess_token())
				.accept(MediaType.ALL).contentType(MediaType.APPLICATION_JSON)
				.body(BodyInserters.fromMultipartData(map)).retrieve().toEntity(AddedUserToProject.class).block();
	}

	@Override
	public void createBranchOnRepository(String branch, String projectId, String originCommit) throws Exception {

		final GitProjectConfiguration gitProjectConfiguration = getGitDetails(projectId);
		final LinkedMultiValueMap<String, String> map = new LinkedMultiValueMap<>();
		map.add("branch", branch);
		map.add("ref", originCommit);
		final String url = UriComponentsBuilder
				.fromHttpUrl(gitProjectConfiguration.getUrl() + BASE_API_APPEND + ADD_BRANCH)
				.buildAndExpand(gitProjectConfiguration.getGitlabProjectId()).toUriString();
		webClientGit.post().uri(url)
				.header(HttpHeaders.AUTHORIZATION, BEARER + " " + gitProjectConfiguration.getAccess_token())
				.accept(MediaType.ALL).contentType(MediaType.APPLICATION_JSON)
				.body(BodyInserters.fromMultipartData(map)).retrieve().toEntity(NewBranch.class).block();

	}

	@Override
	public Mono<List<Directory>> getProjectDirectory(GitProjectConfiguration gitProjectConfiguration, String ref,
			String directory) throws Exception {

		final HashMap<String, String> map = new HashMap<>();
		map.put("projectId", gitProjectConfiguration.getGitlabProjectId());
		map.put("ref", ref);
		map.put("path", directory != null ? directory : "/");
		final String url = UriComponentsBuilder
				.fromUriString(gitProjectConfiguration.getUrl() + BASE_API_APPEND + REPOSITORY_TREE).buildAndExpand(map)
				.toUriString();
		return webClientGit.get().uri(url)
				.header(HttpHeaders.AUTHORIZATION, BEARER + " " + gitProjectConfiguration.getAccess_token())
				.accept(MediaType.ALL).retrieve().bodyToMono(new ParameterizedTypeReference<List<Directory>>() {
				});
	}

	@Override
	public Mono<List<BranchData>> getProjectBranches(String projectId) throws Exception {

		final GitProjectConfiguration gitProjectConfiguration = getGitDetails(projectId);
		final String url = UriComponentsBuilder
				.fromHttpUrl(gitProjectConfiguration.getUrl() + BASE_API_APPEND + ADD_BRANCH)
				.buildAndExpand(gitProjectConfiguration.getGitlabProjectId()).toUriString();
		return webClientGit.get().uri(url)
				.header(HttpHeaders.AUTHORIZATION, BEARER + " " + gitProjectConfiguration.getAccess_token())
				.accept(MediaType.ALL).retrieve().bodyToMono(new ParameterizedTypeReference<List<BranchData>>() {
				});
	}

	@Override
	public void commitToProject(Commit commit) throws GitException {
	    try {
	        final GitProjectConfiguration gitProjectConfiguration = getGitDetails(commit.getProjectId());
	        final ObjectMapper om = new ObjectMapper();
	        final HashMap<String, Object> map = new HashMap<>();

	        map.put("branch", commit.getBranch());
	        map.put("commit_message", commit.getMessage());

	        List<Map<String, Object>> actions = new ArrayList<>();

	        for (Actions action : commit.getActions()) {
	            if ("delete".equalsIgnoreCase(action.getAction().name()) && isFolder(action.getFile_path(), gitProjectConfiguration, commit.getBranch())) {
	                deleteFilesRecursively(action.getFile_path(), gitProjectConfiguration, commit.getBranch(), actions);
	            } else {
	                Map<String, Object> normalAction = new HashMap<>();
	                normalAction.put("action", action.getAction());
	                normalAction.put("file_path", action.getFile_path());

	                if (action.getPrevious_path() != null) {
	                    normalAction.put("previous_path", action.getPrevious_path());
	                }
	                if (action.getContent() != null) {
	                    normalAction.put("content", action.getContent());
	                }
	                if (action.getEncoding() != null) {
	                    normalAction.put("encoding", action.getEncoding());
	                }

	                actions.add(normalAction);
	            }
	        }

	        map.put("actions", actions);

	        final String body = om.writeValueAsString(map);

	        final String url = UriComponentsBuilder
	                .fromHttpUrl(gitProjectConfiguration.getUrl() + BASE_API_APPEND + DO_COMMIT)
	                .buildAndExpand(gitProjectConfiguration.getGitlabProjectId()).toUriString();

	        webClientGit.post().uri(url)
	                .header(HttpHeaders.AUTHORIZATION, BEARER + " " + gitProjectConfiguration.getAccess_token())
	                .accept(MediaType.ALL).contentType(MediaType.APPLICATION_JSON)
	                .body(BodyInserters.fromValue(body))
	                .retrieve().toEntity(Commit.class).block();

	    } catch (final Exception e) {
	        log.error("Error committing to project", e);
	        throw new GitException("Error committing to project", e);
	    }
	}

	private void deleteFilesRecursively(String folderPath, GitProjectConfiguration config, String branch, List<Map<String, Object>> actions) {
	    List<Directory> itemsInFolder = getDirectoriesFromFolder(folderPath, config, branch);

	    for (Directory item : itemsInFolder) {
	        if ("tree".equalsIgnoreCase(item.getType())) {
	            deleteFilesRecursively(item.getPath(), config, branch, actions);
	        } else {
	            Map<String, Object> deleteAction = new HashMap<>();
	            deleteAction.put("action", "delete");
	            deleteAction.put("file_path", item.getPath());
	            actions.add(deleteAction);
	        }
	    }
	}

	private List<Directory> getDirectoriesFromFolder(String folderPath, GitProjectConfiguration config, String branch) {
	    try {
	        Mono<List<Directory>> mono = getProjectDirectory(config, branch, folderPath);
	        return mono.block() != null ? mono.block() : new ArrayList<>();
	    } catch (Exception e) {
	        log.error("Error retrieving contents from folder {}: {}", folderPath, e.getMessage());
	        return new ArrayList<>();
	    }
	}

	private boolean isFolder(String path, GitProjectConfiguration config, String branch) {
	    try {
	        Mono<List<Directory>> mono = getProjectDirectory(config, branch, path);
	        List<Directory> directories = mono.block();
	        return directories != null && !directories.isEmpty();
	    } catch (Exception e) {
	        log.warn("Error checking if {} is a folder: {}", path, e.getMessage());
	        return false;
	    }
	}

	@Override
	public void cloneDir(String projectId, String path, String ref) throws GitException {
		int retryCount = 0;
		boolean success = false;

		while (retryCount < maxRetries && !success) {
			try {
				final GitProjectConfiguration gitProjectConfiguration = getGitDetails(projectId);
				final Mono<List<Directory>> mono = getProjectDirectory(gitProjectConfiguration, ref, path);
				final List<Directory> directories = mono.block();

				final HashMap<String, String> map = new HashMap<>();
				map.put("projectId", gitProjectConfiguration.getGitlabProjectId());
				map.put("ref", ref);

				final String gitUrl = gitProjectConfiguration.getUrl() + BASE_API_APPEND + INSTALL;

				final RestTemplate rest = new RestTemplate();

				final HttpHeaders headers = new HttpHeaders();
				headers.set("Authorization", BEARER + " " + gitProjectConfiguration.getAccess_token());

				for (final Directory d : directories) {
					final String directory = d.getPath();
					if (!d.getType().equalsIgnoreCase("tree")) {

						map.put("path", URLEncoder.encode(directory, StandardCharsets.UTF_8.toString()));

						final String url = UriComponentsBuilder.fromHttpUrl(gitUrl).build(false).expand(map).toUriString();

						log.info("Rest request to gitlab");
						try {
							final ResponseEntity<String> response = rest
									.exchange(RequestEntity.get(new URI(url)).headers(headers).build(), String.class);

							if (response.getStatusCode() == HttpStatus.FORBIDDEN) {
								throw new HttpClientErrorException(HttpStatus.FORBIDDEN);
							}

							log.info("cloned file {}", url);

							final JSONObject json = new JSONObject(response.getBody());
							final byte[] decodedBytes = Base64.getDecoder().decode(json.getString("content"));
							log.info("Decoded file");

							String temppath;
							if (!tempBaseDirectory.endsWith(File.separator)) {
								temppath = tempBaseDirectory + File.separator + projectId + File.separator + json.getString("file_path");
							} else {
								temppath = tempBaseDirectory + projectId + File.separator + json.getString("file_path");
							}
							final File file = new File(temppath.replace("/" + d.getName(), ""));
							if (!file.exists()) {
								file.mkdirs();
							}
							final FileOutputStream outputStream = new FileOutputStream(temppath);
							outputStream.write(decodedBytes);
							outputStream.close();
							log.info("writed file");
						} catch (HttpClientErrorException e) {
							if (e.getStatusCode() == HttpStatus.FORBIDDEN) {
								retryCount++;
								log.error("Attempt {} encountered a 403 Forbidden error: {}", retryCount, e.getMessage());
								handleRetry(retryCount, e);
							} else {
								throw e;
							}
						} catch (WebClientRequestException e) {
							retryCount++;
							log.error("Attempt {} encountered a connectivity issue: {}", retryCount, e.getMessage());
							handleRetry(retryCount, e);
						}
					} else {
						File file;
						if (!tempBaseDirectory.endsWith(File.separator)) {
							file = new File(tempBaseDirectory + File.separator + projectId + File.separator + directory);
						} else {
							file = new File(tempBaseDirectory + projectId + File.separator + directory);
						}
						if (!file.exists()) {
							file.mkdirs();
						}
						cloneDir(projectId, directory, ref);
					}
				}
				success = true;
			} catch (HttpClientErrorException e) {
				if (e.getStatusCode() == HttpStatus.FORBIDDEN) {
					retryCount++;
					log.error("Attempt {} encountered a 403 Forbidden error: {}", retryCount, e.getMessage());
					handleRetry(retryCount, e);
				} else {
					throw new GitException("Error cloning directory", e);
				}
			} catch (WebClientRequestException e) {
				retryCount++;
				log.error("Attempt {} encountered a connectivity issue: {}", retryCount, e.getMessage());
				handleRetry(retryCount, e);
			} catch (final Exception e) {
				log.error("Error cloning directory", e);
				throw new GitException("Error cloning directory", e);
			}
		}
	}

	private void handleRetry(int retryCount, Exception e) throws GitException {
		if (retryCount >= maxRetries) {
			throw new GitException("Error cloning directory after " + maxRetries + " attempts", e);
		}
		try {
			Thread.sleep(2000);
		} catch (InterruptedException interruptedException) {
			Thread.currentThread().interrupt();
			throw new GitException("Thread was interrupted during retry wait", interruptedException);
		}
	}

	@Override
	public JSONArray getDirectoryTree(GitProjectConfiguration gitProjectConfiguration, String path, String ref)
			throws GitException {
		final JSONArray tree = new JSONArray();
		try {
			if (path.startsWith("/") && path.length() > 1) {
				path = path.substring(1, path.length());
			}
			final Mono<List<Directory>> mono = getProjectDirectory(gitProjectConfiguration, ref, path);
			final List<Directory> directories = mono.retry(2).block();
			for (final Directory d : directories) {
				final String directory = d.getPath();
				if (!d.getType().equalsIgnoreCase("tree")) {
					final JSONObject obj = new JSONObject();
					obj.put("type", "file");
					obj.put("name", d.getName());
					obj.put("path", d.getPath());
					tree.put(obj);
				} else {
					final JSONObject obj = new JSONObject();
					obj.put("type", "folder");
					obj.put("name", d.getName());
					obj.put("path", d.getPath());
					obj.put("children", getDirectoryTree(gitProjectConfiguration, directory, ref));
					tree.put(obj);
				}
			}
		} catch (final Exception e) {
			log.error("Error", e);
		}
		return tree;

	}

	@Override
	public JSONArray getSpecificDirectory(GitProjectConfiguration gitProjectConfiguration, String path, String ref)
			throws GitException {
		final JSONArray tree = new JSONArray();
		try {
			if (path.startsWith("/") && path.length() > 1) {
				path = path.substring(1, path.length());
			}
			final Mono<List<Directory>> mono = getProjectDirectory(gitProjectConfiguration, ref, path);
			final List<Directory> directories = mono.retry(2).block();
			for (final Directory d : directories) {
				if (!d.getType().equalsIgnoreCase("tree")) {
					final JSONObject obj = new JSONObject();
					obj.put("type", "file");
					obj.put("name", d.getName());
					obj.put("path", d.getPath());
					tree.put(obj);
				} else {
					final JSONObject obj = new JSONObject();
					obj.put("type", "folder");
					obj.put("name", d.getName());
					obj.put("path", d.getPath());
					obj.put("childrenNumber",
							getProjectDirectory(gitProjectConfiguration, ref, d.getPath()).block().size());
					tree.put(obj);
				}
			}
		} catch (final Exception e) {
			log.error("Error", e);
		}
		return tree;

	}

	@Override
	public JSONArray getDirectoryTreeOnlyFolder(GitProjectConfiguration gitProjectConfiguration, String path,
			String ref) throws GitException {
		final JSONArray tree = new JSONArray();
		try {
			if (path.startsWith("/") && path.length() > 1) {
				path = path.substring(1, path.length());
			}
			final Mono<List<Directory>> mono = getProjectDirectory(gitProjectConfiguration, ref, path);
			final List<Directory> directories = mono.retry(2).block();
			for (final Directory d : directories) {
				final String directory = d.getPath();
				if (d.getType().equalsIgnoreCase("tree")) {
					final JSONObject obj = new JSONObject();
					obj.put("type", "folder");
					obj.put("name", d.getName());
					obj.put("path", d.getPath());
					obj.put("children", getDirectoryTreeOnlyFolder(gitProjectConfiguration, directory, ref));
					tree.put(obj);
				}
			}
		} catch (final Exception e) {
			log.error("Error", e);
		}
		return tree;

	}

	@Override
	public JSONArray getDirectoryOnlyFolder(GitProjectConfiguration gitProjectConfiguration, String path, String ref,
			boolean repeat) throws GitException {
		final JSONArray tree = new JSONArray();
		try {
			if (path.startsWith("/") && path.length() > 1) {
				path = path.substring(1, path.length());
			}
			final Mono<List<Directory>> mono = getProjectDirectory(gitProjectConfiguration, ref, path);
			final List<Directory> directories = mono.retry(2).block();
			for (final Directory d : directories) {
				if (d.getType().equalsIgnoreCase("tree")) {
					final JSONObject obj = new JSONObject();
					obj.put("type", "folder");
					obj.put("name", d.getName());
					obj.put("path", d.getPath());
					if (repeat) {
						obj.put("childrenNumber",
								getDirectoryOnlyFolder(gitProjectConfiguration, d.getPath(), ref, false).length());
					}
					tree.put(obj);
				}
			}
		} catch (final Exception e) {
			log.error("Error", e);
		}
		return tree;
	}

	@Override
	public String getFile(String projectId, String path, String ref) throws GitException {
		try {
			final GitProjectConfiguration gitProjectConfiguration = getGitDetails(projectId);
			final HashMap<String, String> map = new HashMap<>();
			map.put("projectId", gitProjectConfiguration.getGitlabProjectId());
			map.put("path", URLEncoder.encode(path, StandardCharsets.UTF_8.toString()));
			map.put("ref", ref);
			final String url = UriComponentsBuilder
					.fromHttpUrl(gitProjectConfiguration.getUrl() + BASE_API_APPEND + INSTALL).build(false).expand(map)
					.toUriString();
			final RestTemplate rest = new RestTemplate();
			final HttpHeaders headers = new HttpHeaders();
			headers.set("Authorization", BEARER + " " + gitProjectConfiguration.getAccess_token());
			final ResponseEntity<String> response = rest
					.exchange(RequestEntity.get(new URI(url)).headers(headers).build(), String.class);
			final JSONObject json = new JSONObject(response.getBody());
			final byte[] decodedBytes = Base64.getDecoder().decode(json.getString("content"));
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
	public boolean existsFile(GitProjectConfiguration gitProjectConfiguration, String path, String ref)
			throws GitException {
		try {
			if (path.startsWith("/") && path.length() > 1) {
				path = path.substring(1, path.length());
			}

			String filename;
			if (path.contains("/")) {
				filename = path.substring(path.lastIndexOf('/') + 1);
				path = path.substring(0, path.lastIndexOf('/') + 1);

			} else {
				filename = path;
				path = "/";
			}

			if (filename.equals("")) {
				filename = path.substring(0, path.indexOf('/'));
				path = "/";
			}

			final Mono<List<Directory>> mono = getProjectDirectory(gitProjectConfiguration, ref, path);
			final List<Directory> directories = mono.retry(2).block();
			for (final Directory d : directories) {
				if (d.getName().equalsIgnoreCase(filename)) {
					return true;
				}
			}
			return false;
		} catch (final Exception e) {
			log.error("Error", e);
			throw new GitException("Error checking if file exists", e);
		}
	}

}
