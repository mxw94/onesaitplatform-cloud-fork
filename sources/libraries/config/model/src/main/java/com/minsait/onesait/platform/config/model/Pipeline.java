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
package com.minsait.onesait.platform.config.model;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.apache.commons.io.FileUtils;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.dataformat.yaml.YAMLMapper;
import com.minsait.onesait.platform.commons.git.VersioningCommitContextHolder;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;
import com.minsait.onesait.platform.config.versioning.VersioningUtils;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.multitenant.Tenant2SchemaMapper;
import com.minsait.onesait.platform.multitenant.util.BeanUtil;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "pipeline", uniqueConstraints = @UniqueConstraint(columnNames = { "IDENTIFICATION" }))
@ToString
public class Pipeline extends OPResource implements Versionable<Pipeline> {

	private static final long serialVersionUID = 1L;

	public enum PipelineType {
		DATA_COLLECTOR, MICROSERVICE, DATA_COLLECTOR_EDGE
	}

	public enum PipelineStatus {
		EDITED, RUN_ERROR, STOPPED, FINISHED, RUNNING, START_ERROR, RUNNING_ERROR, DISCONNECTED, DISCONNECTING,
		CONNECTING, STOP_ERROR, INSTANCE_ERROR, CONNECT_ERROR, FINISHING, RETRY, STARTING, STARTING_ERROR, STOPPING,
		STOPPING_ERROR
	}

	@Column(name = "IDSTREAMSETS", length = 100, nullable = false)
	@Getter
	@Setter
	private String idstreamsets;

	@Column(name = "PUBLIC", nullable = false, columnDefinition = "boolean not null default false")
//	@JdbcTypeCode(SqlTypes.BOOLEAN)
//	@ColumnDefault("false")
//	@NotNull
	@Getter
	@Setter
	private boolean isPublic;

	@JsonIgnore
	@ManyToOne
	@JoinColumn(name = "ID_INSTANCE", nullable = false, referencedColumnName = "ID")
	@Getter
	@Setter
	private DataflowInstance instance;

	@Transient
	@Getter
	@Setter
	private PipelineUserAccessType.Type accessType;

	@Transient
	@Getter
	@Setter
	private PipelineType type;

	@Transient
	@Getter
	@Setter
	private PipelineStatus status;

	@OneToMany(mappedBy = "pipeline", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
	@Getter
	@Setter
	private Set<PipelineUserAccess> pipelineAccesses = new HashSet<>();

	@JsonSetter("pipelineAccesses")
	public void setAccessesJson(Set<PipelineUserAccess> accesses) {
		accesses.forEach(a -> {
			a.setPipeline(this);
			pipelineAccesses.add(a);
		});
	}

//	@Override
//	public int hashCode() {
//		final int prime = 31;
//		int result = 1;
//		result = prime * result + super.getIdentification() != null ? super.getIdentification().hashCode() : 0;
//		result = prime * result + super.getUser().hashCode();
//		result = prime * result + idstreamsets.hashCode();
//		return result;
//	}
//
//	@Override
//	public boolean equals(Object obj) {
//		if (this == obj) {
//			return true;
//		}
//		if (obj == null) {
//			return false;
//		}
//		if (getClass() != obj.getClass()) {
//			return false;
//		}
//		final Pipeline other = (Pipeline) obj;
//		if (super.getIdentification() == null) {
//			if (other.getIdentification() != null) {
//				return false;
//			}
//		} else if (!super.getIdentification().equals(other.getIdentification())) {
//			return false;
//		}
//		if (super.getUser() == null) {
//			if (other.getUser() != null) {
//				return false;
//			}
//		} else if (!super.getUser().equals(other.getUser())) {
//			return false;
//		}
//		if (idstreamsets == null) {
//			if (other.idstreamsets != null) {
//				return false;
//			}
//		} else if (!idstreamsets.equals(other.idstreamsets)) {
//			return false;
//		}
//		return true;
//	}

	@JsonSetter("instance")
	public void setInstanceJson(String id) {
		if (StringUtils.hasText(id)) {
			final DataflowInstance o = new DataflowInstance();
			o.setId(id);
			instance = o;
		}
	}

	@Override
	public String fileName() {
		return getIdentification() + File.separator + getIdentification() + ".yaml";
	}

	@Override
	public String serialize() throws IOException {
		final YAMLMapper mapper = new YAMLMapper();
		final ObjectNode node = new YAMLMapper().valueToTree(this);
		node.put("instance", instance == null ? null : instance.getId());
		try {
			final String versionablePath = pathToVersionable(false);
			String contentsPath = BeanUtil.getEnv().getProperty("DATAFLOWS_DATA", "/usr/local/dataflows/");

			String contentsPathRunInfo = BeanUtil.getEnv().getProperty("DATAFLOWS_DATA", "/usr/local/dataflows/");

			final String vertical = Tenant2SchemaMapper
					.extractVerticalNameFromSchema(MultitenancyContextHolder.getVerticalSchema());
			if (!Tenant2SchemaMapper.DEFAULT_VERTICAL_NAME.equals(vertical)) {
				contentsPath = contentsPath + vertical + File.separator + "pipelines" + File.separator;
				contentsPathRunInfo = contentsPathRunInfo + vertical + File.separator + "runInfo" + File.separator;
			} else {
				contentsPath = contentsPath + "pipelines" + File.separator;
				contentsPathRunInfo = contentsPathRunInfo + "runInfo" + File.separator;
			}
			try {
				if (new File(contentsPath + getIdstreamsets()).exists()) {
					if (!new File(versionablePath).exists()) {
						new File(versionablePath).mkdirs();
					}
					VersioningUtils.zipFolder(new File(contentsPath + getIdstreamsets()),
							new File(versionablePath + File.separator + getIdentification() + ".zip"), null);
				} else {
					VersioningCommitContextHolder.setErrorMessage(
							"Path: " + contentsPath + getIdstreamsets() + " does not exist. Ensure PVC is configured");
					logWarnMessage(
							"Path: " + contentsPath + getIdstreamsets() + " does not exist. Ensure PVC is configured");
				}
			} catch (final Exception e) {
				VersioningCommitContextHolder.setErrorMessage(
						"Path: " + contentsPath + getIdstreamsets() + " does not exist. Ensure PVC is configured");
				logErrorMessage(
						"Path: " + contentsPath + getIdstreamsets() + " does not exist. Ensure PVC is configured");
			}
			try {
				if (new File(contentsPathRunInfo + getIdstreamsets()).exists()) {
					if (!new File(versionablePath).exists()) {
						new File(versionablePath).mkdirs();
					}
					VersioningUtils.zipFolder(new File(contentsPathRunInfo + getIdstreamsets()),
							new File(versionablePath + File.separator + getIdentification() + "_runInfo.zip"),
							List.of("pipelineStateHistory", "snapshots"));
				} else {
					VersioningCommitContextHolder.setErrorMessage("Path: " + contentsPathRunInfo + getIdstreamsets()
							+ " does not exist. Ensure PVC is configured");
					logWarnMessage("Path: " + contentsPathRunInfo + getIdstreamsets()
							+ " does not exist. Ensure PVC is configured");
				}
			} catch (final Exception e) {
				VersioningCommitContextHolder.setErrorMessage("Path: " + contentsPathRunInfo + getIdstreamsets()
						+ " does not exist. Ensure PVC is configured");
				logErrorMessage("Path: " + contentsPathRunInfo + getIdstreamsets()
						+ " does not exist. Ensure PVC is configured");
			}

			return mapper.writeValueAsString(node);
		} catch (final JsonProcessingException e) {
			e.printStackTrace();
			return null;
		}
	}

	@Override
	public Pipeline deserialize(String content) throws IOException {
		final Pipeline p = Versionable.super.deserialize(content);
		setIdentification(p.getIdentification());
		final String versionablePath = pathToVersionable(false);
		String contentsPath = BeanUtil.getEnv().getProperty("DATAFLOWS_DATA", "/usr/local/dataflows/");
		String contentsPathRunInfo = BeanUtil.getEnv().getProperty("DATAFLOWS_DATA", "/usr/local/dataflows/");
		final String vertical = Tenant2SchemaMapper
				.extractVerticalNameFromSchema(MultitenancyContextHolder.getVerticalSchema());
		if (!Tenant2SchemaMapper.DEFAULT_VERTICAL_NAME.equals(vertical)) {
			contentsPath = contentsPath + vertical + File.separator + "pipelines" + File.separator;
			contentsPathRunInfo = contentsPathRunInfo + vertical + File.separator + "runInfo" + File.separator;
		} else {
			contentsPath = contentsPath + "pipelines" + File.separator;
			contentsPathRunInfo = contentsPathRunInfo + "runInfo" + File.separator;
		}
		final File zip = new File(versionablePath + File.separator + p.getIdentification() + ".zip");
		if (zip.exists()) {
			try {
				final File target = new File(contentsPath + p.getIdstreamsets());
				if (target.exists()) {
					FileUtils.deleteDirectory(target);
				}
				target.mkdirs();
				VersioningUtils.unzipFolder(zip, target);
			} catch (final Exception e) {
				logErrorMessage(e.getMessage());
			}
		}
		final File zipRunInfo = new File(versionablePath + File.separator + p.getIdentification() + "_runInfo.zip");
		if (zipRunInfo.exists()) {
			try {
				final File target = new File(contentsPathRunInfo + p.getIdstreamsets());
				if (target.exists()) {
					FileUtils.deleteDirectory(target);
				}
				target.mkdirs();
				VersioningUtils.unzipFolder(zipRunInfo, target);
			} catch (final Exception e) {
				logErrorMessage(e.getMessage());
			}
		}

		return p;
	}

	@Override
	public String pathToVersionable(boolean toYamlFile) {
		final String path = Versionable.super.pathToVersionable(toYamlFile);
		if (toYamlFile) {
			return path;
		} else {
			return path + File.separator + getIdentification();
		}
	}

	@Override
	public List<String> zipFileNames() {
		final ArrayList<String> list = new ArrayList<>();
		list.add(pathToVersionable(false) + File.separator + getIdentification() + ".zip");
		list.add(pathToVersionable(false) + File.separator + getIdentification() + "_runInfo.zip");
		return list;
	}

	@Override
	public Versionable<Pipeline> runExclusions(Map<String, Set<String>> excludedIds, Set<String> excludedUsers) {
		Versionable<Pipeline> p = Versionable.super.runExclusions(excludedIds, excludedUsers);
		if (p != null && !CollectionUtils.isEmpty(excludedIds)
				&& !CollectionUtils.isEmpty(excludedIds.get(DataflowInstance.class.getSimpleName()))
				&& excludedIds.get(DataflowInstance.class.getSimpleName()).contains(instance.getId())) {
			addIdToExclusions(this.getClass().getSimpleName(), getId(), excludedIds);
			p = null;
		}
		return p;
	}

	@Override
	public void setOwnerUserId(String userId) {
		final User u = new User();
		u.setUserId(userId);
		setUser(u);
	}

}
