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
package com.minsait.onesait.platform.center.git.rest;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.zeroturnaround.zip.ZipUtil;

import com.minsait.onesait.platform.center.git.model.Branch;
import com.minsait.onesait.platform.center.git.model.BranchData;
import com.minsait.onesait.platform.center.git.model.Commit;
import com.minsait.onesait.platform.center.git.model.GitPath;
import com.minsait.onesait.platform.center.git.model.Repository;
import com.minsait.onesait.platform.center.git.model.RepositoryUser;
import com.minsait.onesait.platform.center.git.model.RequestFileFromGitDTO;
import com.minsait.onesait.platform.center.git.model.project.GitProjectConfiguration;
import com.minsait.onesait.platform.center.git.service.GithubService;
import com.minsait.onesait.platform.center.git.service.GitlabService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequestMapping("/api/v1/gitlab")
@Tag(name = "Git repository Management")
@ApiResponses({ @ApiResponse(responseCode = "400", description = "Bad request"),
		@ApiResponse(responseCode = "500", description = "Internal server error"),
		@ApiResponse(responseCode = "403", description = "Forbidden") })
public class GitRestController {

	@Autowired
	private GitlabService gitlabService;

	@Autowired
	private GithubService githubService;

	public static final String GITHUB_URL = "github.com";

	public static final String GITHUB_API_URL = "https://api.github.com";

	@Value("${generation.temp.directory:/tmp}")
	private String tempBaseDirectory;

	@Operation(summary = "Create new Repository for project")
	@PostMapping("/repository")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = String.class)), responseCode = "200", description = "OK"))
	public ResponseEntity<?> createNewRepository(@RequestBody Repository repository) {
		try {
			final GitProjectConfiguration gitProjectConfiguration = gitlabService
					.getGitDetails(repository.getRepositoryName());
			if (!gitProjectConfiguration.getUrl().contains(GITHUB_URL)) {
				gitlabService.createNewlabGitProject(repository.getRepositoryName(), repository.getDescription(),
						repository.getPath());
			} else {
				githubService.createNewGitProject(gitProjectConfiguration, repository.getDescription(),
						repository.getPath());

			}
		} catch (final Exception e) {
			log.error("Error creating new repository with name {}", repository.getRepositoryName());
			return new ResponseEntity<>("Error creating new repository. Error: " + e.getMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}

		return new ResponseEntity<>(HttpStatus.OK);
	}

	@Operation(summary = "Get the full directory tree starting from path")
	@PostMapping("/getTree")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = String.class)), responseCode = "200", description = "OK"))
	public ResponseEntity<?> getFullTree(@RequestBody GitPath path) {
		try {
			final GitProjectConfiguration gitProjectConfiguration = gitlabService.getGitDetails(path.getProjectId());
			if (!gitProjectConfiguration.getUrl().contains(GITHUB_URL)) {
				return new ResponseEntity<>(gitlabService
						.getDirectoryTree(gitProjectConfiguration, path.getPath(), path.getBranch()).toString(2),
						HttpStatus.OK);
			} else {
				return new ResponseEntity<>(githubService
						.getDirectoryTree(gitProjectConfiguration, path.getPath(), path.getBranch()).toString(2),
						HttpStatus.OK);
			}
		} catch (final Exception e) {
			return new ResponseEntity<>("Error " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@Operation(summary = "Get the full directory tree starting from path. The list will only include folders")
	@PostMapping("/getTreeFolderOnly")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = String.class)), responseCode = "200", description = "OK"))
	public ResponseEntity<?> getFullTreeFoldersOnly(@RequestBody GitPath path) {
		try {
			final GitProjectConfiguration gitProjectConfiguration = gitlabService.getGitDetails(path.getProjectId());
			if (!gitProjectConfiguration.getUrl().contains(GITHUB_URL)) {
				return new ResponseEntity<>(gitlabService
						.getDirectoryTreeOnlyFolder(gitProjectConfiguration, path.getPath(), path.getBranch())
						.toString(2), HttpStatus.OK);
			} else {
				return new ResponseEntity<>(githubService
						.getDirectoryTreeOnlyFolder(gitProjectConfiguration, path.getPath(), path.getBranch())
						.toString(2), HttpStatus.OK);
			}
		} catch (final Exception e) {
			return new ResponseEntity<>("Error " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@Operation(summary = "Get a list of the contents of a directory(path)")
	@PostMapping("/getDirectory")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = String.class)), responseCode = "200", description = "OK"))
	public ResponseEntity<?> getDirectory(@RequestBody GitPath path) {
		try {
			final GitProjectConfiguration gitProjectConfiguration = gitlabService.getGitDetails(path.getProjectId());
			if (!gitProjectConfiguration.getUrl().contains(GITHUB_URL)) {
				return new ResponseEntity<>(gitlabService
						.getSpecificDirectory(gitProjectConfiguration, path.getPath(), path.getBranch()).toString(2),
						HttpStatus.OK);
			} else {
				return new ResponseEntity<>(githubService
						.getSpecificDirectory(gitProjectConfiguration, path.getPath(), path.getBranch()).toString(2),
						HttpStatus.OK);
			}
		} catch (final Exception e) {
			return new ResponseEntity<>("Error " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@Operation(summary = "Get the list of contents of a directory(path). The result will only list folders ")
	@PostMapping("/getDirectoryFolderOnly")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = String.class)), responseCode = "200", description = "OK"))
	public ResponseEntity<?> getDirectoryFolderOnly(@RequestBody GitPath path) {
		try {

			final GitProjectConfiguration gitProjectConfiguration = gitlabService.getGitDetails(path.getProjectId());
			if (!gitProjectConfiguration.getUrl().contains(GITHUB_URL)) {
				return new ResponseEntity<>(gitlabService
						.getDirectoryOnlyFolder(gitProjectConfiguration, path.getPath(), path.getBranch(), true)
						.toString(2), HttpStatus.OK);
			} else {
				return new ResponseEntity<>(githubService
						.getDirectoryOnlyFolder(gitProjectConfiguration, path.getPath(), path.getBranch()).toString(2),
						HttpStatus.OK);
			}
		} catch (final Exception e) {
			return new ResponseEntity<>("Error " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@Operation(summary = "Add new user to repository")
	@PostMapping("/users")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = String.class)), responseCode = "200", description = "OK"))
	public ResponseEntity<?> addUserToRepository(@RequestBody RepositoryUser repositoryUser) {
		try {
			final GitProjectConfiguration gitProjectConfiguration = gitlabService
					.getGitDetails(repositoryUser.getProjectId());
			if (!gitProjectConfiguration.getUrl().contains(GITHUB_URL)) {
				gitlabService.addUserToProject(gitProjectConfiguration, repositoryUser.getUserId());
			} else {
				githubService.addUserToProject(gitProjectConfiguration, repositoryUser.getUserId());
			}
		} catch (final Exception e) {
			log.error("Error adding user {} to repository {}", repositoryUser.getUserId(),
					repositoryUser.getProjectId());
			return new ResponseEntity<>("Error creating new repository. Error: " + e.getMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}

		return new ResponseEntity<>(HttpStatus.OK);
	}

	@Operation(summary = "Create new branch in repository")
	@PostMapping("/repository/branch")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = String.class)), responseCode = "200", description = "OK"))
	public ResponseEntity<?> addBranchToRepository(@RequestBody Branch branch) {
		try {
			final GitProjectConfiguration gitProjectConfiguration = gitlabService.getGitDetails(branch.getProjectId());
			if (!gitProjectConfiguration.getUrl().contains(GITHUB_URL)) {
				gitlabService.createBranchOnRepository(branch.getBranchName(), branch.getProjectId(), branch.getRef());
			} else {
				githubService.createBranchOnRepository(branch.getBranchName(), branch.getProjectId(), branch.getRef());
			}
		} catch (final Exception e) {
			log.error("Error creating branch {} to repository {}", branch, branch.getProjectId());
			return new ResponseEntity<>("Error creating new branch in repository. Error: " + e.getMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}

		return new ResponseEntity<>(HttpStatus.OK);
	}

	@Operation(summary = "Get project branches")
	@GetMapping("/repository/branches")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = String.class)), responseCode = "200", description = "OK"))
	public ResponseEntity<?> getProjectBranches(@RequestParam String projectId) {
		try {
			final GitProjectConfiguration gitProjectConfiguration = gitlabService.getGitDetails(projectId);

			if (!gitProjectConfiguration.getUrl().contains(GITHUB_URL)) {
				final Mono<List<BranchData>> branches = gitlabService.getProjectBranches(projectId);
				return new ResponseEntity<>(branches.retry(5).block(), HttpStatus.OK);
			} else {
				final List<BranchData> branches = githubService.getProjectBranches(gitProjectConfiguration);
				return new ResponseEntity<>(branches, HttpStatus.OK);
			}
		} catch (final Exception e) {
			log.error("Error retrieving branches from repository {}", projectId, e);
			return new ResponseEntity<>("Error retrieving branches from repository. Error: " + e.getMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@Operation(summary = "Commit and push to repository")
	@PostMapping("/repository/commit")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = String.class)), responseCode = "200", description = "OK"))
	public ResponseEntity<?> commitToRepository(@RequestBody Commit commit) {
		try {
			final GitProjectConfiguration gitProjectConfiguration = gitlabService.getGitDetails(commit.getProjectId());
			if (!gitProjectConfiguration.getUrl().contains(GITHUB_URL)) {
				gitlabService.commitToProject(commit);
			} else {
				githubService.commitToProject(commit, gitProjectConfiguration);
			}
		} catch (final Exception e) {
			log.error("Error posting commit in project {}", commit.getProjectId());
			return new ResponseEntity<>("Error posting commit in project " + e.getMessage(),
					HttpStatus.INTERNAL_SERVER_ERROR);
		}

		return new ResponseEntity<>(HttpStatus.OK);
	}

	@Operation(summary = "Get File content from Gitlab")
	@PostMapping("/repository/{projectId}/gitlab/file")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = String.class)), responseCode = "200", description = "OK"))
	public ResponseEntity<String> getFileContentFromGitlab(@PathVariable("projectId") String projectId,
			@RequestBody RequestFileFromGitDTO dto) {

		try {
			String valuesPath = dto.getPath().trim();

			if (valuesPath.startsWith("/") && valuesPath.length() > 1) {
				valuesPath = valuesPath.substring(1);
			}
			final GitProjectConfiguration gitProjectConfiguration = gitlabService.getGitDetails(projectId);
			if (!gitProjectConfiguration.getUrl().contains(GITHUB_URL)) {
				return new ResponseEntity<String>(gitlabService.getFile(projectId, valuesPath, dto.getBranch()),
						HttpStatus.OK);
			} else {
				return new ResponseEntity<String>(
						githubService.getFile(gitProjectConfiguration, valuesPath, dto.getBranch()), HttpStatus.OK);
			}
		} catch (final Exception e) {
			log.error("Error getting file: {}", dto.getPath(), e);
			return new ResponseEntity<>("Error getting file: " + dto.getPath(), HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

	@Operation(summary = "Get File content from Gitlab")
	@PostMapping("/downloadZip/{projectId}")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = String.class)), responseCode = "200", description = "OK"))
	public ResponseEntity<Resource> cloneDir(@PathVariable("projectId") String projectId,
			@RequestBody RequestFileFromGitDTO dto) {

		File zippedFile = null;
		try {

			gitlabService.cloneDir(projectId, dto.getPath(), dto.getBranch());
			final File file = new File(tempBaseDirectory + "/compressedDirectories");
			if (!file.exists()) {
				file.mkdir();
			}

			log.info("Compressing directory");
			
			String projectPath=""; 
			if(!dto.getPath().equals(".") && !dto.getPath().equals("/")) {
				projectPath=dto.getPath();
			}
			
			ZipUtil.pack(new File(tempBaseDirectory + "/" + projectId + "/" + projectPath),
					new File(tempBaseDirectory + "/compressedDirectories/" + projectId + ".zip"));
			zippedFile = new File(tempBaseDirectory + "/compressedDirectories/" + projectId + ".zip");
			log.info("Building response");

			final Resource resource = new FileSystemResource(zippedFile);
			final HttpHeaders headers = new HttpHeaders();
			headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + projectId + ".zip\"");
			headers.add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_OCTET_STREAM_VALUE);
			headers.add(HttpHeaders.CONTENT_LENGTH, Long.toString(resource.contentLength()));
			headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
			headers.add("Access-Control-Expose-Headers", HttpHeaders.CONTENT_DISPOSITION);
			headers.add("Pragma", "no-cache");
			return new ResponseEntity<Resource>(resource, headers, HttpStatus.OK);

		} catch (final Exception e) {

			log.error("Error getting zip {}", projectId, e);
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@Operation(summary = "Delete Files")
	@PostMapping("/deleteFiles/{projectId}")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = String.class)), responseCode = "200", description = "OK"))
	public ResponseEntity<String> deleteDir(@PathVariable("projectId") String projectId,
			@RequestBody RequestFileFromGitDTO dto) {
		try {
			final String[] pathArray = dto.getPath().split("/");
			final String p = pathArray[0];
			
			String projectPath=""; 
			if(!p.equals(".") && !p.equals("/")) {
				projectPath=dto.getPath();
			}
			
			
			final File path = new File(tempBaseDirectory + "/" + projectId + "/" + projectPath);
			if (path.exists()) {
				final Path dir = Paths.get(tempBaseDirectory + "/" + projectId + "/" + projectPath); // path to the directory
				Files.walk(dir) // Traverse the file tree in depth-first order
						.sorted(Comparator.reverseOrder()).forEach(newPath -> {
							try {
								log.info("Deleting: " + newPath);
								Files.delete(newPath); // delete each file or directory
							} catch (final IOException e) {
								e.printStackTrace();
							}
						});
			}

			final File file = new File(tempBaseDirectory + "/compressedDirectories/" + projectId + ".zip");
			if (file.exists()) {
				file.delete();
			}
			return new ResponseEntity<String>("Deletion Success", HttpStatus.OK);
		} catch (final Exception e) {
			log.error("Error deleting Files", projectId, e);
			return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@Operation(summary = "Check if file exists in branch")
	@PostMapping("/repository/{projectId}/gitlab/existsfile")
	@ApiResponses(@ApiResponse(content = @Content(schema = @Schema(implementation = String.class)), responseCode = "200", description = "OK"))
	public ResponseEntity<?> existsFileInGitlab(@PathVariable("projectId") String projectId,
			@RequestBody RequestFileFromGitDTO dto) {
		try {
			String valuesPath = dto.getPath().trim();
			if (valuesPath.startsWith("/") && valuesPath.length() > 1) {
				valuesPath = valuesPath.substring(1);
			}
			final GitProjectConfiguration gitProjectConfiguration = gitlabService.getGitDetails(projectId);
			boolean exist = false;
			if (!gitProjectConfiguration.getUrl().contains(GITHUB_URL)) {
				exist = gitlabService.existsFile(gitProjectConfiguration, valuesPath, dto.getBranch());
			} else {
				exist = githubService.existsFile(gitProjectConfiguration, valuesPath, dto.getBranch());
			}
			return new ResponseEntity<>(exist, HttpStatus.OK);

		} catch (final Exception e) {
			log.error("Error getting file: {}", projectId, e);
			return new ResponseEntity<>("Error getting file Values", HttpStatus.INTERNAL_SERVER_ERROR);

		}
	}

}
