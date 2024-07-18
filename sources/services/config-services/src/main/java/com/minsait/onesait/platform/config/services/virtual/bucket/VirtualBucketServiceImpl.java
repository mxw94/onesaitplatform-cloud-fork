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
package com.minsait.onesait.platform.config.services.virtual.bucket;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.config.model.VirtualBucket;
import com.minsait.onesait.platform.config.model.VirtualBucketUserAccess;
import com.minsait.onesait.platform.config.model.DashboardUserAccess;
import com.minsait.onesait.platform.config.model.DashboardUserAccessType;
import com.minsait.onesait.platform.config.model.ProjectResourceAccessParent.ResourceAccessType;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.repository.VirtualBucketRepository;
import com.minsait.onesait.platform.config.repository.VirtualBucketUserAccessRepository;
import com.minsait.onesait.platform.config.repository.UserRepository;
import com.minsait.onesait.platform.config.services.exceptions.BucketServiceException;
import com.minsait.onesait.platform.config.services.exceptions.OPResourceServiceException;
import com.minsait.onesait.platform.config.services.opresource.OPResourceService;
import com.minsait.onesait.platform.config.services.user.UserService;
import com.minsait.onesait.platform.config.services.virtual.bucket.dto.VirtualBucketAccessDTO;
import com.minsait.onesait.platform.config.services.virtual.bucket.dto.VirtualBucketCreateDTO;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class VirtualBucketServiceImpl implements VirtualBucketService {
	@Autowired
	private VirtualBucketUserAccessRepository virtualBucketUserAccessRepository;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private VirtualBucketRepository virtualBucketRepository;
	@Autowired
	private UserService userService;
	@Autowired
	@Lazy
	private OPResourceService resourceService;

	protected ObjectMapper objectMapper;

	@PostConstruct
	public void init() {
		objectMapper = new ObjectMapper();
		objectMapper.configure(JsonParser.Feature.ALLOW_SINGLE_QUOTES, true);
	}

	@Override
	public List<VirtualBucket> getAllVirtualBuckets() {
		return virtualBucketRepository.findAll();
	}

	@Override
	public List<VirtualBucket> getVirtualBucketsByUser(String userId) {
		List <VirtualBucket> buckets = new ArrayList<VirtualBucket>();
		
		final List <VirtualBucketUserAccess> userAuthorizations = virtualBucketUserAccessRepository.findByUser(userRepository.findById(userId).orElse(null));
		for (VirtualBucketUserAccess bu: userAuthorizations) {				
			//Permisos del mismo bucket
			buckets.add(bu.getVirtualBucket());
		}
		for (VirtualBucket b: virtualBucketRepository.findAll()) {
			if ((resourceService.hasAccess(userId, b.getId(), ResourceAccessType.VIEW) || (resourceService.hasAccess(userId, b.getId(), ResourceAccessType.MANAGE)) && (!buckets.contains(b)))) {
				//Permisos por proyectos
				buckets.add(b);
			}
		};
		if (userId.equals("administrator")){
			buckets = virtualBucketRepository.findAll();
		}
		return buckets;
	}

	@Override
	@Transactional
	public VirtualBucket createVirtualBucket(VirtualBucketCreateDTO bucket, String userId, Boolean isUpdate) {

		if (virtualBucketRepository.findByIdentification(bucket.getIdentification()) != null) {
			// metricsManagerLogControlPanelClientsPlatformCreation(userId, "KO");

		}

		try {
			final VirtualBucket nbucket = new VirtualBucket();
			nbucket.setIdentification(bucket.getIdentification());
			nbucket.setDescription(bucket.getDescription());
			nbucket.setBucket_name(bucket.getBucket_name());
			nbucket.setBucket_path(bucket.getBucket_path());
			nbucket.setCreatedAt(bucket.getCreated_at());
			nbucket.setUpdatedAt(bucket.getUpdated_at());
			nbucket.setObjectStorageConfig(bucket.getObjectStorageConfig());
			nbucket.setBucket_url("s3a://" + bucket.getBucket_name() + "/" + bucket.getBucket_path());
			nbucket.setUser(userService.getUser(userId));

			virtualBucketRepository.save(nbucket);

			return nbucket;

		} catch (final Exception e) {
			throw e;
		}

	}

	@Override
	public boolean hasUserManageAccess(String id, String userId) {
		final User user = userService.getUser(userId);
		final Optional<VirtualBucket> opt = virtualBucketRepository.findById(id);
		if (opt.isPresent()) {
			final VirtualBucket bucket = opt.get();
			if (user.equals(bucket.getUser()) || userService.isUserAdministrator(user)) {
				return true;
			} else {
				return resourceService.hasAccess(userId, id, ResourceAccessType.MANAGE);
			}
		} else {
			return false;
		}
	}

	@Override
	@Transactional
	public void updateVirtualBucket(VirtualBucketCreateDTO bucket, String userId) {
		final VirtualBucket nbucket = virtualBucketRepository.findByIdentification(bucket.getIdentification());
		nbucket.setDescription(bucket.getDescription());
		nbucket.setBucket_name(bucket.getBucket_name());
		nbucket.setBucket_path(bucket.getBucket_path());
		nbucket.setBucket_url("s3a://" + bucket.getBucket_name() + "/" + bucket.getBucket_path());

		virtualBucketRepository.save(nbucket);
	}

	@Transactional
	@Override
	public String cleanVirtualBucketAccess(VirtualBucketCreateDTO bucket, String userId) {
		final Optional<VirtualBucket> d = virtualBucketRepository.findById(bucket.getId());
		d.get().getVirtualBucketUserAccesses().clear();
		virtualBucketRepository.save(d.get());
		return bucket.getId();
	}

	@Transactional
	@Override
	public String saveUpdateAccess(VirtualBucketCreateDTO bucket, String userId) {
		final Optional<VirtualBucket> b = virtualBucketRepository.findById(bucket.getId());

		try {
			if (bucket.getAuthorizations() != null) {
				objectMapper = new ObjectMapper();
				objectMapper.configure(JsonParser.Feature.ALLOW_SINGLE_QUOTES, true);

				final List<VirtualBucketAccessDTO> access = objectMapper.readValue(bucket.getAuthorizations(),
						objectMapper.getTypeFactory().constructCollectionType(List.class, VirtualBucketAccessDTO.class));
				for (final VirtualBucketAccessDTO bucketAccessDTO : access) {
					final VirtualBucketUserAccess bua = new VirtualBucketUserAccess();
					bua.setVirtualBucket(b.get());

					bua.setBucketUserAccessType(VirtualBucketUserAccess.Type.VIEW);
					bua.setUser(userRepository.findByUserId(bucketAccessDTO.getUsers()));
					b.get().getVirtualBucketUserAccesses().add(bua);
				}

				virtualBucketRepository.save(b.get());
			}
		} catch (final IOException e) {

		}
		return bucket.getId();

	}

	@Override
	public boolean hasUserViewAccess(String id, String userId) {
		final User user = userService.getUser(userId);
		final Optional<VirtualBucket> opt = virtualBucketRepository.findById(id);
		if (opt.isPresent()) {
			final VirtualBucket virtualBucket = opt.get();
			if (user.equals(virtualBucket.getUser()) || userService.isUserAdministrator(user)) {
				return true;
			} else {
				final List <VirtualBucketUserAccess> userAuthorizations = virtualBucketUserAccessRepository.findByUser(userRepository.findById(userId).orElse(null));
				if (userAuthorizations != null) {
					for (VirtualBucketUserAccess bu: userAuthorizations) {				
						if (bu.getVirtualBucket().getId().equals(id)) {
							return true;
						}else {
							return resourceService.hasAccess(userId, id, ResourceAccessType.VIEW);
						}
					}
				}
				return resourceService.hasAccess(userId, id, ResourceAccessType.VIEW);
			}
		} else {
			return false;
		}
	}

	@Modifying
	public VirtualBucketUserAccess createUserAccess(String typeName, String bucketId, String userId, String sessionUserId) {

		final Optional<VirtualBucket> opt = virtualBucketRepository.findById(bucketId);
		final VirtualBucket bucket = opt.get();

		final User userToBeAutorized = userService.getUser(userId);
		final VirtualBucketUserAccess bucketUserAccess = new VirtualBucketUserAccess();

		if (bucket != null && typeName != null && userToBeAutorized != null) {
			bucketUserAccess.setVirtualBucket(bucket);
			bucketUserAccess.setUser(userToBeAutorized);
			bucketUserAccess.setBucketUserAccessType(VirtualBucketUserAccess.Type.valueOf(typeName));

			bucket.getVirtualBucketUserAccesses().add(bucketUserAccess);
			return virtualBucketRepository.save(bucket).getVirtualBucketUserAccesses().stream()
					.filter(oua -> oua.getVirtualBucket().equals(bucket) && oua.getUser().equals(userToBeAutorized)
							&& oua.getBucketUserAccessType().equals(typeName))
					.findFirst().orElse(bucketUserAccess);
		}
		return bucketUserAccess;
	}

	@Override
	public VirtualBucket getById(String id) {
		return virtualBucketRepository.findById(id).orElse(null);
	}

	@Override
	public boolean hasUserEditPermission(String id, String userId) {
		return userService.isUserAdministrator(userService.getUser(userId));
	}

	@Transactional
	@Override
	public void deleteVirtualBucket(String bucketId, String userId) {
		final VirtualBucket bucket = virtualBucketRepository.findById(bucketId).orElse(null);

		if (bucket != null && hasUserEditPermission(bucketId, userId)) {
			if (resourceService.isResourceSharedInAnyProject(bucket)) {
				throw new OPResourceServiceException(
						"This Bucket is shared within a Project, revoke access from project prior to deleting");
			}

			virtualBucketRepository.delete(bucket);

		} else {
			throw new BucketServiceException("Cannot delete bucket that does not exist");
		}

	}

	@Override
	public void deleteVirtualBucketUserAccess(String userAccessId, String sessionUserId) {
		final User sessionUser = userService.getUser(sessionUserId);
		final Optional<VirtualBucketUserAccess> opt = Optional.empty();

		final VirtualBucketUserAccess userAccess = opt.get();

		final Set<VirtualBucketUserAccess> accesses = userAccess.getVirtualBucket().getVirtualBucketUserAccesses().stream()
				.filter(a -> !a.getId().equals(userAccess.getId())).collect(Collectors.toSet());
		virtualBucketRepository.findById(userAccess.getVirtualBucket().getId()).ifPresent(bucket -> {
			bucket.getVirtualBucketUserAccesses().clear();
			bucket.getVirtualBucketUserAccesses().add((VirtualBucketUserAccess) accesses);
			virtualBucketRepository.save(bucket);
		});
	}

	@Override
	public VirtualBucketUserAccess getVirtualBucketUserAccessById(String userAccessId, String sessionUserId) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public List<VirtualBucketUserAccess> getVirtualBucketUserAccesses(String id, String userId) {
		VirtualBucket bucket = virtualBucketRepository.findById(id).orElse(null);

		if (bucket != null) {
			return virtualBucketUserAccessRepository.findByVirtualBucket(bucket);
		} else {
			return null;
		}
	}

	@Override
	public boolean hasUserVirtualBucketAccessByIdentification(String identification, String userId) {
		final VirtualBucket bucket = virtualBucketRepository.findByIdentification(identification);
		final User user = userService.getUser(userId);
		if (bucket != null) {
			if (user.equals(bucket.getUser()) || userService.isUserAdministrator(user)) {
				return true;
			} else if (resourceService.hasAccess(userId, bucket.getId(), ResourceAccessType.VIEW) ||
						resourceService.hasAccess(userId, bucket.getId(), ResourceAccessType.MANAGE)) {
					return true;
				}
		} 
		
		return false;
	}

	@Override
	public VirtualBucket getByIdentification(String identification) {
		return virtualBucketRepository.findByIdentification(identification);
	}
}
