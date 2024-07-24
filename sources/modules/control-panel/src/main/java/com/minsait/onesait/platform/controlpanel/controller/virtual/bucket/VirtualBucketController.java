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
package com.minsait.onesait.platform.controlpanel.controller.virtual.bucket;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.json.JSONException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.commons.kafka.KafkaExectionException;
import com.minsait.onesait.platform.config.model.VirtualBucket;
import com.minsait.onesait.platform.config.model.VirtualBucketUserAccess;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.repository.VirtualBucketUserAccessRepository;
import com.minsait.onesait.platform.config.services.exceptions.BucketServiceException;
import com.minsait.onesait.platform.config.services.exceptions.ClientPlatformServiceException;
import com.minsait.onesait.platform.config.services.internationalization.InternationalizationService;
import com.minsait.onesait.platform.config.services.objectstorage.S3ExternalService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.config.services.virtual.bucket.VirtualBucketService;
import com.minsait.onesait.platform.config.services.virtual.bucket.dto.VirtualBucketAccessDTO;
import com.minsait.onesait.platform.config.services.virtual.bucket.dto.VirtualBucketCreateDTO;
import com.minsait.onesait.platform.controlpanel.controller.ontology.OntologyUserAccessDTO;
import com.minsait.onesait.platform.controlpanel.services.resourcesinuse.ResourcesInUseService;
import com.minsait.onesait.platform.controlpanel.utils.AppWebUtils;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.multitenant.config.model.Tenant;
import com.minsait.onesait.platform.multitenant.config.services.MultitenancyService;

import lombok.extern.slf4j.Slf4j;
/**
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
@RequestMapping("/virtualbuckets")
@Controller
@Slf4j
public class VirtualBucketController{
	
	private static final String USERS = "users";
	private static final String APP_ID = "appId";
	private static final String VIRTUAL_BUCKET_STR = "bucket";
	private static final String I18NS = "i18ns";
	private static final String ERROR_403 = "/error/403";
	private static final String REDIRECT_BUCKETS_CREATE = "redirect:/virtualbuckets/create";
	private static final String REDIRECT_BUCKETS_LIST = "redirect:/virtualbuckets/list";
	private static final String REDIRECT_UPDATE = "redirect:/virtualbuckets/update/";
	
	@Autowired
	private AppWebUtils utils;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private S3ExternalService s3external;
	
	@Autowired 
	private HttpSession httpSession;
	
	@Autowired
	private VirtualBucketService virtualBucketService;
	
	@Autowired
	private VirtualBucketUserAccessRepository virtualBucketUserAccessRepository;
	
	@Autowired
	private MultitenancyService multitenancyService;
	
	@Autowired
	private ResourcesInUseService resourcesInUseService;
	
	@Value("${onesaitplatform.multitenancy.enabled:false}")
	private boolean multitenancyEnabled;
	
	@Autowired
	private InternationalizationService internationalizationService;
	
	@RequestMapping(value = "/list", produces = "text/html")
	public String list(Model uiModel, HttpServletRequest request,
			@RequestParam(required = false, name = "name") String identification,
			@RequestParam(required = false, name = "type") String type) {

		// CLEANING APP_ID FROM SESSION
		httpSession.removeAttribute(APP_ID);

		if (identification != null && identification.equals("")) {
			identification = null;
		}

		populateVirtualBucketsList(uiModel, virtualBucketService.getVirtualBucketsByUser(utils.getUserId()));

		return "virtualbuckets/list";

	}
	
	private void populateVirtualBucketsList(Model model, List<VirtualBucket> virtualBuckets) {

		final List<VirtualBucketCreateDTO> virtualBucketsDTO = new ArrayList<VirtualBucketCreateDTO>();

		if (virtualBuckets != null && !virtualBuckets.isEmpty()) {
			for (final VirtualBucket bucket : virtualBuckets) {
				final VirtualBucketCreateDTO bucketDTO = new VirtualBucketCreateDTO();
				
				bucketDTO.setUser(bucket.getUser());
				bucketDTO.setCreated_at(bucket.getCreatedAt());
				bucketDTO.setUpdated_at(bucket.getUpdatedAt());
				bucketDTO.setDescription(bucket.getDescription());
				bucketDTO.setId(bucket.getId());
				bucketDTO.setIdentification(bucket.getIdentification());
				bucketDTO.setBucket_name(bucket.getBucket_name());
				bucketDTO.setBucket_path(bucket.getBucket_path());
				bucketDTO.setObjectStorageConfig(bucket.getObjectStorageConfig());
				bucketDTO.setBucket_url(bucket.getBucket_url());
				
				virtualBucketsDTO.add(bucketDTO);
			}
		}

		model.addAttribute("buckets", virtualBucketsDTO);
	}
	
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	@GetMapping(value="/create")
	public String create(Model model) {
		
		final VirtualBucketCreateDTO virtualBucket = new VirtualBucketCreateDTO ();
		model.addAttribute("lists3" ,s3external.getBuckets());	
		model.addAttribute(VIRTUAL_BUCKET_STR ,virtualBucket);		
		model.addAttribute(I18NS, internationalizationService.getByUserIdOrPublic(utils.getUserId()));
		
		return "virtualbuckets/create";
		
	}
	
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	@PostMapping(value = { "/create" })
	public String createVirtualBucket(Model model, @Valid VirtualBucketCreateDTO virtualBucket, BindingResult bindingResult,
			RedirectAttributes redirect) {

		VirtualBucket nbucket = null;
		try {
			final String userId = utils.getUserId();
			nbucket = virtualBucketService.createVirtualBucket(virtualBucket, userId, false);
			
			
		} catch (final BucketServiceException | JSONException e) {
			log.error("Cannot create bucket", e);
			utils.addRedirectException(e, redirect);
			return REDIRECT_BUCKETS_CREATE;
		} catch (final Exception e) {
			log.error("Error creating bucket", e);
			utils.addRedirectException(e, redirect);
			return REDIRECT_BUCKETS_CREATE;
		}
		
		return REDIRECT_UPDATE + nbucket.getId();
	}
	
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	@GetMapping(value = "/update/{id}", produces = "text/html")
	public String update(Model model, @PathVariable("id") String id) {
		final VirtualBucket virtualBucket = virtualBucketService.getById(id);

		if (virtualBucket != null) {
			if (!virtualBucketService.hasUserManageAccess(id, utils.getUserId())) {
				return ERROR_403;
			}
			final List<User> users = userService.getAllActiveUsers();
			final VirtualBucketCreateDTO virtualBucketDTO = new VirtualBucketCreateDTO();
			
			virtualBucketDTO.setId(virtualBucket.getId());
			virtualBucketDTO.setDescription(virtualBucket.getDescription());
			virtualBucketDTO.setIdentification(virtualBucket.getIdentification());
			virtualBucketDTO.setBucket_name(virtualBucket.getBucket_name());
			virtualBucketDTO.setBucket_path(virtualBucket.getBucket_path());
			virtualBucketDTO.setObjectStorageConfig(virtualBucket.getObjectStorageConfig());
			virtualBucketDTO.setUser(virtualBucket.getUser());
			virtualBucketDTO.setBucket_url("s3a://" + virtualBucket.getBucket_name() + "/" + virtualBucket.getBucket_path());
			
			final List<VirtualBucketUserAccess> userAccess = virtualBucketUserAccessRepository.findByVirtualBucket(virtualBucket);
			if (userAccess != null && !userAccess.isEmpty()) {
				final ArrayList<VirtualBucketAccessDTO> list = new ArrayList<>();
				for (VirtualBucketUserAccess bua : userAccess) {
						final VirtualBucketAccessDTO buDTO = new VirtualBucketAccessDTO();
						buDTO.setAccesstypes(VirtualBucketUserAccess.Type.VIEW);
						buDTO.setUsers(bua.getUser().getUserId());
						list.add(buDTO);
				}
				final ObjectMapper objectMapper = new ObjectMapper();
				try {
					virtualBucketDTO.setAuthorizations(objectMapper.writeValueAsString(list));
				} catch (final JsonProcessingException e) {
					log.error(e.getMessage());
				}
			}
			
			model.addAttribute("lists3" ,s3external.getBuckets());
			model.addAttribute(VIRTUAL_BUCKET_STR, virtualBucketDTO);
			model.addAttribute(USERS, users);
			
			if (utils.isAdministrator()) {
				model.addAttribute("tenants", multitenancyService.getTenantsForCurrentVertical());
			} else {
				model.addAttribute("tenants", Collections.singletonList(
						multitenancyService.getTenant(MultitenancyContextHolder.getTenantName()).orElse(new Tenant())));
			}

			return "virtualbuckets/create";
		} else {
			return REDIRECT_BUCKETS_LIST;
		}
	}
	
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	@PostMapping(value = "/update/{id}", produces = "text/html")
	public String updateBucket(Model model, @PathVariable("id") String id, @Valid VirtualBucketCreateDTO uBucket,
			BindingResult bindingResult, RedirectAttributes redirect) {

		if (bindingResult.hasErrors()) {
			log.debug("Some virtual buckets properties missing");
			utils.addRedirectMessage("virtualbuckets.validation.error", redirect);
			return REDIRECT_UPDATE + id;
		}

		try {
			virtualBucketService.updateVirtualBucket(uBucket, utils.getUserId());
			virtualBucketService.cleanVirtualBucketAccess(uBucket, id);
			virtualBucketService.saveUpdateAccess(uBucket, id);
		} catch (final ClientPlatformServiceException | JSONException e) {
			log.debug("Cannot update Bucket");
			utils.addRedirectMessage("virtualbuckets.update.error", redirect);
			return REDIRECT_BUCKETS_CREATE;
		} catch (final KafkaExectionException e) {
			log.debug("Cannot update Kafka topics ACL.");
			utils.addRedirectMessage("virtualbuckets.update.error", redirect);
			return REDIRECT_UPDATE + id;
		}
		resourcesInUseService.removeByUser(id, utils.getUserId());
		return REDIRECT_BUCKETS_LIST;
	}
	
	@GetMapping("/show/{id}")
	public String show(Model model, @PathVariable("id") String id, RedirectAttributes redirect) {

		final VirtualBucket virtualBucket = virtualBucketService.getById(id);

		if (virtualBucket != null) {
			if (!virtualBucketService.hasUserViewAccess(id, utils.getUserId())) {
				return ERROR_403;
			}
			final VirtualBucketCreateDTO virtualBucketDTO = new VirtualBucketCreateDTO();
			virtualBucketDTO.setId(virtualBucket.getId());
			virtualBucketDTO.setDescription(virtualBucket.getDescription());
			virtualBucketDTO.setIdentification(virtualBucket.getIdentification());
			virtualBucketDTO.setBucket_name(virtualBucket.getBucket_name());
			virtualBucketDTO.setBucket_path(virtualBucket.getBucket_path());
			virtualBucketDTO.setObjectStorageConfig(virtualBucket.getObjectStorageConfig());
			virtualBucketDTO.setUser(virtualBucket.getUser());
			virtualBucketDTO.setBucket_url(virtualBucket.getBucket_url());
			
			model.addAttribute(VIRTUAL_BUCKET_STR, virtualBucketDTO);
			
			return "virtualbuckets/show";
		} else {
			return REDIRECT_BUCKETS_LIST;
		}
	}
	
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	@DeleteMapping("/{id}")
	@Transactional
	public String delete(Model model, @PathVariable("id") String id, RedirectAttributes redirect) {

		final VirtualBucket virtualBucket = virtualBucketService.getById(id);
		if (virtualBucket != null) {
			try {
				virtualBucketService.deleteVirtualBucket(id, utils.getUserId());
			} catch (final RuntimeException e) {
				utils.addRedirectException(e, redirect);
			} catch (final Exception e) {
				utils.addRedirectMessage("virtualbuckets.delete.error", redirect);
				return REDIRECT_BUCKETS_LIST;
			}
			return REDIRECT_BUCKETS_LIST;
		} else {
			return REDIRECT_BUCKETS_LIST;
		}
	}
	
	@PostMapping(value = "/authorization")
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	public ResponseEntity<OntologyUserAccessDTO> createAuthorization(@RequestParam String accesstype,
			@RequestParam String virtualBucket, @RequestParam String user) {

		try {
			final VirtualBucketUserAccess virtualBucketUserAuthCreated = virtualBucketService.createUserAccess(accesstype, virtualBucket, user,
					utils.getUserId());
			final VirtualBucketUserAuthDTO virtualBucketUserAuthDTO = new VirtualBucketUserAuthDTO(virtualBucketUserAuthCreated);
			//return new ResponseEntity<>(bucketUserAuthDTO, HttpStatus.CREATED);
			return null;

		} catch (final RuntimeException e) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}

	}

	@PostMapping(value = "/authorization/delete")
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	public ResponseEntity<String> deleteAuthorization(@RequestParam String id) {

		try {
			virtualBucketService.deleteVirtualBucketUserAccess(id, utils.getUserId());
			return new ResponseEntity<>("{\"status\" : \"ok\"}", HttpStatus.OK);
		} catch (final RuntimeException e) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}

	@GetMapping(value = "/authorization")
	@PreAuthorize("@securityService.hasAnyRole('ROLE_ADMINISTRATOR')")
	public @ResponseBody ResponseEntity<List<VirtualBucketUserAuthDTO>> getAuthorizations(@RequestParam("id") String id) {

		try {
			final VirtualBucket bucket = virtualBucketService.getById(id);

			final List<VirtualBucketUserAccess> authorizations = virtualBucketService
					.getVirtualBucketUserAccesses(bucket.getId(), utils.getUserId());
			final List<VirtualBucketUserAuthDTO> authorizationsDTO = new ArrayList<>();
			for (final VirtualBucketUserAccess authorization : authorizations) {
				if (authorization.getUser().isActive()) {
					authorizationsDTO.add(new VirtualBucketUserAuthDTO(authorization));
				}
			}
			return new ResponseEntity<>(authorizationsDTO, HttpStatus.OK);
		} catch (final RuntimeException e) {
			return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
		}
	}
	
}