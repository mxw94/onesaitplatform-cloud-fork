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
package com.minsait.onesait.platform.controlpanel.services.dataflow;

import java.util.HashSet;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.google.common.collect.ImmutableList;
import com.minsait.onesait.platform.config.model.UserToken;
import com.minsait.onesait.platform.config.services.exceptions.ApiManagerServiceException;
import com.minsait.onesait.platform.config.services.user.UserServiceImpl;
import com.minsait.onesait.platform.config.services.usertoken.UserTokenService;
import com.minsait.onesait.platform.controlpanel.rest.management.api.model.ApiResponseErrorDTO;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.security.ri.ConfigDBDetailsService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;

@RestController
@RequestMapping("/streamsets/auth")
public class DataflowUserManagementController {
	
	@Autowired
	private UserTokenService userTokenService;
	@Autowired
	private ConfigDBDetailsService detailsService;
	@Autowired
	private UserServiceImpl userService;

	@Operation(summary = "Get users access to api by identification or id")
	@GetMapping(value = "/{apiToken}", produces = "application/json")
	public ResponseEntity<SSOPrincipalJson> getAuthorizations(
			@Parameter(description = "Api token", required = true) @PathVariable("apiToken") String apiToken) {

		ResponseEntity<SSOPrincipalJson> response;
		try {
			// Multitenant context loading
			detailsService.loadUserByUserToken(apiToken);
			final UserToken userToken = userTokenService.getTokenByToken(apiToken);
			if (userToken != null) {
				final SSOPrincipalJson principal = new SSOPrincipalJson();
				principal.setTokenStr(userToken.getToken());
				principal.setEmail(userToken.getUser().getEmail());
				principal.setPrincipalId(userToken.getUser().getUserId());
				principal.setPrincipalName(userToken.getUser().getFullName());
				principal.setRoles(new HashSet<>());
				principal.setGroups(new HashSet<>());
				principal.setVertical(MultitenancyContextHolder.getVerticalSchema());
				principal.setTenant(MultitenancyContextHolder.getTenantName());
				principal.getGroups().add("onesaitPlatform");
				if(userService.isUserAdministrator(userToken.getUser())) {
					principal.getRoles().addAll(ImmutableList.of("datacollector:admin", "user"));
				}else {
					principal.getRoles().addAll(ImmutableList.of("manager", "creator","user"));
				}
				response = new ResponseEntity<>(principal, HttpStatus.OK);
			} else {
				response = new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
			}
		} catch (final ApiManagerServiceException e) {
			final ApiResponseErrorDTO errorDTO = new ApiResponseErrorDTO(e);
			response = new ResponseEntity<>(null, errorDTO.defaultHttpStatus());
		} catch (final Exception e) {
			response = new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
		}

		return response;

	}
}
