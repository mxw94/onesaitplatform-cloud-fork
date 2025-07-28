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
package com.minsait.onesait.platform.controlpanel.rest.management.themes;

import java.util.List;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minsait.onesait.platform.commons.exception.GenericOPException;
import com.minsait.onesait.platform.config.services.themes.ThemesService;
import com.minsait.onesait.platform.config.services.themes.dto.ThemesDTO;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;

@RestController
@Tag(name = "Themes Management")
@RequestMapping("api/themes")
@ApiResponses({ @ApiResponse(responseCode = "400", description = "Bad request"),
		@ApiResponse(responseCode = "500", description = "Internal server error"),
		@ApiResponse(responseCode = "403", description = "Forbidden"),
		@ApiResponse(responseCode = "404", description = "Not found") })

@Slf4j
public class ThemesRestController {

	@Autowired
    private ThemesService themesService;
	
	@GetMapping("/names")
	@Operation(summary = "List Themes Names")
	public ResponseEntity<List<String>> listTagNames() {
		final List<String> tags = themesService.listThemes();
		return ResponseEntity.ok().body(tags);
	}

	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
	@Operation(summary = "Get theme CSS ")
	@GetMapping(value = "/css/{id}")

	public ResponseEntity<String> getcss(@PathVariable("id") String id) {

		final ThemesDTO f = themesService.getThemeByIdentification(id);
		if (f == null) {
			return ResponseEntity.notFound().build();
		}
		JSONObject obj = f.getJson();

		return ResponseEntity.ok(obj.getString("CSS"));
	}

	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
	@Operation(summary = "Get theme ThemesDTO")
	@GetMapping(value = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)

	public ResponseEntity<String> getTheme(@PathVariable("id") String id) {

		final ThemesDTO f = themesService.getThemeByIdentification(id);
		if (f == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.ok(f.getJson().toString());
	}
	
    @ApiResponses(@ApiResponse(responseCode = "201", description = "Created"))
    @Operation(summary = "Create a new theme")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> createTheme(@RequestBody ThemesDTO theme) {
        try {
			themesService.createTheme(theme);
		} catch (GenericOPException e) {
			log.error("Error creating theme", e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
		}

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
    @Operation(summary = "Activate a theme")
    @PutMapping("/activate/{id}")
    public ResponseEntity<Void> activateTheme(@PathVariable("id") String id) {
    	final ThemesDTO f = themesService.getThemeByIdentification(id);
		if (f == null) {
			return ResponseEntity.notFound().build();
		}
        themesService.setActive(id);
        return ResponseEntity.ok().build();
    }

    @ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
    @Operation(summary = "Deactivate a theme")
    @PutMapping("/deactivate/{id}")
    public ResponseEntity<Void> deactivateTheme(@PathVariable("id") String id) {
    	final ThemesDTO f = themesService.getThemeByIdentification(id);
		if (f == null) {
			return ResponseEntity.notFound().build();
		}
        themesService.deactivate(id);
        return ResponseEntity.ok().build();
    }

    @ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
    @Operation(summary = "Set default theme")
    @PutMapping("/default")
    public ResponseEntity<Void> setDefaultTheme() {
        themesService.setDefault();
        return ResponseEntity.ok().build();
    }
    
	@ApiResponses(@ApiResponse(responseCode = "200", description = "OK"))
	@Operation(summary = "Get active theme ")
	@GetMapping( produces = MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<String> getActiveTheme() {
		return new ResponseEntity<>(themesService.getThemeJson(), HttpStatus.OK);
	}
	

}
