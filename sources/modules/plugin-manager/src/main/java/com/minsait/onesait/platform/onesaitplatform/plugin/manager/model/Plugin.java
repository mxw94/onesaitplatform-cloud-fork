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
package com.minsait.onesait.platform.onesaitplatform.plugin.manager.model;


import org.springframework.beans.factory.annotation.Configurable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Configurable
@Entity
@Table(name = "PLUGIN", uniqueConstraints = @UniqueConstraint(columnNames = { "JAR_FILE", "MODULE" }))
@Data
public class Plugin {

	@Id
	@GeneratedValue(generator = "uuid", strategy=GenerationType.UUID)
	@Column(name = "ID", nullable = false)
	private String id;

	@Column(name = "JAR_FILE", length = 512, nullable = false)
	private String jarFile;

	
	@Column(name = "LOADED", nullable = false, columnDefinition = "boolean not null")
	@NotNull
	@Getter
	@Setter
	private boolean loaded = false;

	@Column(name = "PUBLISHER", length = 255, nullable = false)
	private String publisher;

	@Column(name = "MODULE", length = 255, nullable = false)
	@Enumerated(EnumType.STRING)
	private com.minsait.onesait.platform.plugin.Module module;

}
