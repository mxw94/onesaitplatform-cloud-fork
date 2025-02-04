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
package com.minsait.onesait.platform.center.git.cache;

import java.net.URI;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.RequestEntity;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;

import com.minsait.onesait.platform.center.git.model.project.GitProjectConfiguration;
import com.minsait.onesait.platform.center.git.service.GitlabService;

import jakarta.annotation.PostConstruct;

@Component
//@EnableCaching
public class GitRepositoryCache {

	private WebClient webClient;

	@Value("${onesaitplatform.serverless.server:#{null}}")
	private String platformServerlessEndpoint;

	@PostConstruct
	public void init() {
		this.webClient = WebClient.builder().build();
	}

	public static final String GITHUB_URL = "https://github.com";
	public static final String GITHUB_API_URL = "https://api.github.com/repos";

	public GitProjectConfiguration getGitConfigurationGeneric(String projectId) throws Exception {
		if (ThreadlocalStorage.GIT_TOKEN_HEADER.get() != null && ThreadlocalStorage.GIT_URL_HEADER.get() != null) {
			final GitProjectConfiguration git = new GitProjectConfiguration();
			String gitURL = ThreadlocalStorage.GIT_URL_HEADER.get();
			final String gitToken = ThreadlocalStorage.GIT_TOKEN_HEADER.get();
			final String baseURL = getBaseURLFromProjectURL(gitURL);

			if (gitURL.contains(GITHUB_URL)) {
				if (gitURL.toLowerCase().endsWith(".git")) {
					gitURL = gitURL.substring(0, gitURL.lastIndexOf(".git"));
				}
				git.setUrl(gitURL.replace(GITHUB_URL, GITHUB_API_URL));
				git.setAccess_token(gitToken);
			} else {
				git.setGitlabProjectId(getGitlabProjectId(gitURL, baseURL, gitToken));
				git.setUrl(baseURL);
				git.setAccess_token(gitToken);
			}
			return git;
		} else {
			return getGitConfigurationFromOnesaitPlatformServerless(projectId);
		}
	}

//	@Cacheable("gitplatformconfigurationserverless")
	private GitProjectConfiguration getGitConfigurationFromOnesaitPlatformServerless(String appName) throws Exception {
		final String token = ThreadlocalStorage.AUTH_HEADER.get();

		final GitProjectConfiguration git = new GitProjectConfiguration();

		if (this.platformServerlessEndpoint == null) {
			throw new RuntimeException(
					"Serverless Manager not configured. Please, configure property: onesaitplatform.serverless.server");
		} else if (this.platformServerlessEndpoint.endsWith("/")) {
			this.platformServerlessEndpoint = this.platformServerlessEndpoint.substring(0,
					this.platformServerlessEndpoint.length() - 1);
		}
		final String url = UriComponentsBuilder.fromHttpUrl(platformServerlessEndpoint + "/api/applications/" + appName)
				.toUriString();
		final ResponseEntity<String> response = webClient.get().uri(url).header(HttpHeaders.AUTHORIZATION, token)
				.accept(MediaType.ALL).retrieve().toEntity(String.class).block();

		final JSONObject obj = new JSONObject(response.getBody());
		git.setAccess_token(obj.getJSONObject("gitInfo").getString("userToken"));
		String projectUrl = obj.getJSONObject("gitInfo").getString("projectUrl");
		if (projectUrl.contains(GITHUB_URL)) {
			if (projectUrl.toLowerCase().endsWith(".git")) {
				projectUrl = projectUrl.substring(0, projectUrl.lastIndexOf(".git"));
			}
			git.setUrl(projectUrl.replace(GITHUB_URL, GITHUB_API_URL));
		} else {
			git.setUrl(obj.getJSONObject("gitInfo").getString("baseUrl"));

			git.setGitlabProjectId(getGitlabProjectId(projectUrl, git.getUrl(), git.getAccess_token()));
		}

		return git;
	}

	@CacheEvict(value = { "gitlabconfiguration",
			"gitlabplatformconfigurationserverless" }, key = "#projectId", allEntries = true)
	public void evictFromCache(String projectId) {

	}

	private String getGitlabProjectId(String projectUrl, String baseUrl, String token) throws Exception {
		final HttpHeaders headers = new HttpHeaders();
		final RestTemplate rest = new RestTemplate(SSLUtil.getHttpRequestFactoryRuntime(true));
		final String projectToAPIURL = getGitlabURL(projectUrl, baseUrl);
		final String url2 = baseUrl + GitlabService.BASE_API_APPEND + GitlabService.PROJECT_URL + "/" + projectToAPIURL;
		final UriComponentsBuilder builder = UriComponentsBuilder.fromUriString(url2);
		// Indicate that the components are already escaped
		final URI uri = builder.build(true).toUri();
		headers.set("Authorization", "Bearer " + token);
		final ResponseEntity<String> response2 = rest.exchange(RequestEntity.get(uri).headers(headers).build(),
				String.class);
		final JSONObject obj2 = new JSONObject(response2.getBody());
		return Integer.toString(obj2.getInt("id"));
	}

	private String getGitlabURL(String projectURL, String baseURL) {
		final String[] parts = projectURL.substring(baseURL.length()).split("/");
		final StringBuilder builder = new StringBuilder();
		for (final String s : parts) {
			if (builder.toString().length() > 0) {
				builder.append("%2F");
			}
			if (s.toLowerCase().endsWith(".git")) {
				builder.append(s.substring(0, s.lastIndexOf(".git")));
			} else {
				builder.append(s);
			}
		}
		return builder.toString();
	}

	private String getBaseURLFromProjectURL(String projectURL) {
		final URI uri = URI.create(projectURL);
		return uri.getScheme() + "://" + uri.getHost() + (uri.getPort() > -1 ? ":" + uri.getPort() : "") + "/";
	}
}
