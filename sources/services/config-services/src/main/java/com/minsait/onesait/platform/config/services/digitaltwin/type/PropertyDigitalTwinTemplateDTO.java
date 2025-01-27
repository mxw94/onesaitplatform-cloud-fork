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
package com.minsait.onesait.platform.config.services.digitaltwin.type;

import lombok.Getter;
import lombok.Setter;

public class PropertyDigitalTwinTemplateDTO {

	public enum Type {
		STRING, BOOLEAN, OBJECT, ONTOLOGY, DOUBLE, DATE, INTEGER
	}

	public PropertyDigitalTwinTemplateDTO(String id, String type, String name, String unit, Boolean writeOnly,
			Boolean readOnly, String description) {
		super();
		this.id = id;
		this.type = Type.valueOf(type);
		this.name = name;
		this.unit = unit;
		this.writeOnly = writeOnly;
		this.readOnly = readOnly;
		this.description = description;
	}

	@Getter
	@Setter
	private String id;

	@Getter
	private Type type;

	@Getter
	@Setter
	private String name;

	@Getter
	@Setter
	private String unit;

	@Getter
	@Setter
	private Boolean readOnly;

	@Getter
	@Setter
	private Boolean writeOnly;

	@Getter
	@Setter
	private String description;

	public void setType(String type) {
		this.type = Type.valueOf(type);
	}

}
