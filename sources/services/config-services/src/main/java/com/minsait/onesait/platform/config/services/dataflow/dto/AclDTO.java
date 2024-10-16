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
package com.minsait.onesait.platform.config.services.dataflow.dto;

import java.util.List;

import lombok.Getter;
import lombok.Setter;

public class AclDTO {

	@Getter
	@Setter
	private String resourceId;
	@Getter
	@Setter
	private String resourceOwner;
	@Getter
	@Setter
	private long resourceCreatedTime;
	@Getter
	@Setter
	private String resourceType = "PIPELINE";
	@Getter
	@Setter
	private String lastModifiedBy;
	@Getter
	@Setter
	private long lastModifiedOn;
	@Getter
	@Setter
	private List<Permission> permissions;

}
