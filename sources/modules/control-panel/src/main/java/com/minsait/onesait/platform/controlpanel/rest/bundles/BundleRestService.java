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
package com.minsait.onesait.platform.controlpanel.rest.bundles;

import com.google.common.net.HttpHeaders;
import com.minsait.onesait.platform.business.services.bundles.BundleBusinessService;
import com.minsait.onesait.platform.business.services.bundles.BundleDTO;
import com.minsait.onesait.platform.business.services.versioning.VersioningBusinessService;
import com.minsait.onesait.platform.config.versioning.RestoreReport;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;

import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("api/bundles")
@Tag(name = "Bundles Management")
@Slf4j
public class BundleRestService {

	@Autowired
	private BundleBusinessService bundleBusinessService;

	@Autowired
	private VersioningBusinessService versioningBusinessService;

	@Autowired
	private AppWebUtils utils;

	private static final String EXECUTION_ID = "executionId";

	@GetMapping
	@Operation(summary = "Get all bundles")
	@ApiResponse(responseCode = "200", description = "OK", content = @Content(schema = @Schema(implementation = BundleDTO[].class)))
	public ResponseEntity<List<BundleDTO>> getBundles() {

		return ResponseEntity.ok(bundleBusinessService.getBundles());

	}


	@GetMapping("/{bundleId}")
	@ApiOperation(value = "Get bundle by ID", response = BundleDTO.class)
	public ResponseEntity<BundleDTO> getBundleById(@PathVariable String bundleId) {
		return ResponseEntity.ok(bundleBusinessService.getBundle(bundleId));
	}


	@GetMapping(value = "download/{bundleId}")
	public ResponseEntity<ByteArrayResource> download(@PathVariable String bundleId) {
		try {
			final File output = bundleBusinessService.downloadBundle(bundleId);
			final ByteArrayResource resource = new ByteArrayResource(Files.readAllBytes(output.toPath()));
			return ResponseEntity.ok()
					.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=".concat(output.getName()))
					.contentLength(resource.contentLength())
					.contentType(MediaType.parseMediaType("application/octet-stream")).body(resource);
		} catch (final Exception e) {
			return ResponseEntity.internalServerError().build();
		}
	}

	@PostMapping(value = "install/{bundleId}")
	@ApiOperation(value = "Install a bundle by its ID", response = String.class)
	public ResponseEntity<String> install(@PathVariable String bundleId) {
		try {
			final RestoreReport report = new RestoreReport();
			report.setExecutionId(UUID.randomUUID().toString());
			report.setUserId(utils.getUserId());
			// MULTITENANT SET
			report.setVerticalSchema(MultitenancyContextHolder.getVerticalSchema());
			report.setTenantName(MultitenancyContextHolder.getTenantName());
			bundleBusinessService.installBundle(bundleId, report);
			return new ResponseEntity<>(report.getExecutionId(), HttpStatus.OK);
		} catch (final Exception e) {
			log.error("Could not create git project ", e);
			return new ResponseEntity<>("Could not load bundle: " + e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR);
		}
	}

	@GetMapping("install/status/{executionId}")
	@ApiOperation(value = "Get the execution report by ID", response = RestoreReport.class)
	public ResponseEntity<RestoreReport> getExecutionReport(@PathVariable String executionId) {
		final RestoreReport report = versioningBusinessService.getReport(executionId);
		if (report != null && report.isFinished()) {
			return ResponseEntity.ok().body(report);
		} else {
			return new ResponseEntity<>(HttpStatus.NO_CONTENT);
		}
	}


}
