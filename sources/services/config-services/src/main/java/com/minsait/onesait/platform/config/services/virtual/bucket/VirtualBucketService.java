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
package com.minsait.onesait.platform.config.services.virtual.bucket;

import java.util.List;

import com.minsait.onesait.platform.config.model.VirtualBucket;
import com.minsait.onesait.platform.config.model.VirtualBucketUserAccess;
import com.minsait.onesait.platform.config.services.virtual.bucket.dto.VirtualBucketCreateDTO;

public interface VirtualBucketService {

	public List<VirtualBucket> getAllVirtualBuckets();

	public List<VirtualBucket> getVirtualBucketsByUser(String string);
	
	public VirtualBucket getByIdentification (String identification);
	
	VirtualBucket createVirtualBucket(VirtualBucketCreateDTO bucket, String userId, Boolean isUpdate);
	
	public boolean hasUserManageAccess(String id, String userId);

	void updateVirtualBucket(VirtualBucketCreateDTO bucket, String userI);
	
	public boolean hasUserViewAccess(String id, String userId);

	public VirtualBucket getById(String id);
	
	VirtualBucketUserAccess getVirtualBucketUserAccessById(String userAccessId, String sessionUserId);
	
	public void deleteVirtualBucket(String id, String userId);

	boolean hasUserEditPermission(String id, String userId);
	
	VirtualBucketUserAccess createUserAccess(String accessType, String bucketId, String user, String sessionUserId);

	void deleteVirtualBucketUserAccess(String id, String userId);

	List<VirtualBucketUserAccess> getVirtualBucketUserAccesses(String id, String userId);

	String cleanVirtualBucketAccess(VirtualBucketCreateDTO bucket, String userId);

	String saveUpdateAccess(VirtualBucketCreateDTO bucket, String userId);

	boolean hasUserVirtualBucketAccessByIdentification(String identification, String userId);

}
