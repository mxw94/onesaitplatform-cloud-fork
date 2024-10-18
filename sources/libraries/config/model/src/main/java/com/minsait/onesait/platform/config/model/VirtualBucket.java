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
package com.minsait.onesait.platform.config.model;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.util.CollectionUtils;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Configurable
@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "VIRTUAL_BUCKET", uniqueConstraints = @UniqueConstraint(columnNames = { "IDENTIFICATION" }))
@ToString
public class VirtualBucket extends OPResource implements Versionable<VirtualBucket> {

	private static final long serialVersionUID = 1L;

	@Column(name = "DESCRIPTION", length = 512)
	@Getter
	@Setter
	private String description;

	@Column(name = "OBJECTSTORAGECONFIG", length = 512)
	@Getter
	@Setter
	private String objectStorageConfig;

	@Column(name = "BUCKET_NAME", length = 512)
	@Getter
	@Setter
	private String bucket_name;

	@Column(name = "BUCKET_PATH", length = 512)
	@Getter
	@Setter
	private String bucket_path;

	@Column(name = "BUCKET_URL", length = 512)
	@Getter
	@Setter
	private String bucket_url;

	@OneToMany(mappedBy = "virtualBucket", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@Getter
	@Setter
	private Set<VirtualBucketUserAccess> virtualBucketUserAccesses = new HashSet<>();

	@Override
	public String fileName() {
		return getIdentification() + ".yaml";
	}

	@Override
	public void setOwnerUserId(String userId) {
		final User u = new User();
		u.setUserId(userId);
		setUser(u);
	}

	@JsonSetter("virtualBucketUserAccesses")
	public void setVirtualBucketUserAccessesJson(Set<VirtualBucketUserAccess> virtualBucketUserAccesses) {
		virtualBucketUserAccesses.forEach(s -> {
			final VirtualBucketUserAccess vba = s;
			vba.setVirtualBucket(this);
			this.virtualBucketUserAccesses.add(vba);
		});
	}

	@Override
	public Versionable<VirtualBucket> runExclusions(Map<String, Set<String>> excludedIds, Set<String> excludedUsers) {
		Versionable<VirtualBucket> v = Versionable.super.runExclusions(excludedIds, excludedUsers);
		if (v != null) {
			if (!virtualBucketUserAccesses.isEmpty() && !CollectionUtils.isEmpty(excludedUsers)) {
				virtualBucketUserAccesses.removeIf(oua -> excludedUsers.contains(oua.getUser().getUserId()));
				v = this;
			}
		}
		return v;
	}

}
