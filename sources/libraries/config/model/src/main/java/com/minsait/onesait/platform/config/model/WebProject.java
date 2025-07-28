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
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.minsait.onesait.platform.commons.git.VersioningCommitContextHolder;
import com.minsait.onesait.platform.config.model.base.OPResource;
import com.minsait.onesait.platform.config.model.interfaces.Versionable;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;
import com.minsait.onesait.platform.config.versioning.VersioningUtils;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.multitenant.Tenant2SchemaMapper;
import com.minsait.onesait.platform.multitenant.util.BeanUtil;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Configurable
@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "WEB_PROJECT", uniqueConstraints = @UniqueConstraint(columnNames = { "IDENTIFICATION" }))
public class WebProject extends OPResource implements Versionable<WebProject> {

	private static final long serialVersionUID = 1L;

	@Column(name = "DESCRIPTION", length = 250, nullable = false)
	@NotNull
	@Getter
	@Setter
	private String description;

	@Column(name = "MAIN_FILE", length = 100, nullable = true)
	@Getter
	@Setter
	private String mainFile;

	@Column(name = "NPM", length = 100, nullable = true)
	@Getter
	@Setter
	private Boolean npm;

	@Column(name = "run_command", length = 100, nullable = true)
	@Getter
	@Setter
	private String runCommand;

	@Column(name = "target_directory", length = 100, nullable = true)
	@Getter
	@Setter
	private String targetDirectory;

	@Override
	public String fileName() {
		return getIdentification() + File.separator + getIdentification() + ".yaml";
	}

	@Override
	public String serialize() throws IOException {
		final String v = Versionable.super.serialize();
		final String versionablePath = pathToVersionable(false);
		String contentsPath = BeanUtil.getEnv().getProperty("onesaitplatform.webproject.rootfolder.path",
				"/usr/local/webprojects/");
		final String vertical = Tenant2SchemaMapper
				.extractVerticalNameFromSchema(MultitenancyContextHolder.getVerticalSchema());
		if (!Tenant2SchemaMapper.DEFAULT_VERTICAL_NAME.equals(vertical)) {
			contentsPath = contentsPath + vertical + File.separator;
		}
		try {
			if (new File(contentsPath + getIdentification()).exists()) {
				if (!new File(versionablePath).exists()) {
					new File(versionablePath).mkdirs();
				}
				VersioningUtils.zipFolder(new File(contentsPath + getIdentification()),
						new File(versionablePath + File.separator + getIdentification() + ".zip"), null);
			} else {
				logWarnMessage(
						"Path: " + contentsPath + getIdentification() + " does not exist. Ensure PVC is configured");
				VersioningCommitContextHolder.setErrorMessage(
						"Path: " + contentsPath + getIdentification() + " does not exist. Ensure PVC is configured");
			}
		} catch (final Exception e) {
			VersioningCommitContextHolder.setErrorMessage(
					"Path: " + contentsPath + getIdentification() + " does not exist. Ensure PVC is configured");
			logErrorMessage(
					"Path: " + contentsPath + getIdentification() + " does not exist. Ensure PVC is configured");
		}
		return v;
	}

	@Override
	public WebProject deserialize(String content) throws IOException {
		final WebProject wp = Versionable.super.deserialize(content);
		setIdentification(wp.getIdentification());
		final String versionablePath = pathToVersionable(false);
		String contentsPath = BeanUtil.getEnv().getProperty("onesaitplatform.webproject.rootfolder.path",
				"/usr/local/webprojects/");
		final String vertical = Tenant2SchemaMapper
				.extractVerticalNameFromSchema(MultitenancyContextHolder.getVerticalSchema());
		if (!Tenant2SchemaMapper.DEFAULT_VERTICAL_NAME.equals(vertical)) {
			contentsPath = contentsPath + vertical + File.separator;
		}

		final File zip = new File(versionablePath + File.separator + wp.getIdentification() + ".zip");
		if (zip.exists()) {
			try {
				final File target = new File(contentsPath + wp.getIdentification());
				if (target.exists()) {
					FileUtils.deleteDirectory(target);
				}
				target.mkdirs();
				VersioningUtils.unzipFolder(zip, target);
			} catch (final Exception e) {
				logErrorMessage(e.getMessage());
			}
		}
		return wp;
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
		return list;
	}

	@Override
	public void setOwnerUserId(String userId) {
		final User u = new User();
		u.setUserId(userId);
		setUser(u);
	}

}
