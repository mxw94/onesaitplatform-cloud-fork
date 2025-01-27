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

import org.eclipse.persistence.annotations.CascadeOnDelete;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.minsait.onesait.platform.config.model.base.AuditableEntityWithUUID;
import com.minsait.onesait.platform.config.model.listener.AuditEntityListener;
import com.minsait.onesait.platform.config.model.listener.VersioningListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Configurable
@Entity
@EntityListeners({ AuditingEntityListener.class, VersioningListener.class, AuditEntityListener.class })
@Table(name = "ONTOLOGY_TIMESERIES_WINDOW")
public class OntologyTimeSeriesWindow extends AuditableEntityWithUUID {

	public enum WindowType {

		MINUTES, HOURS, DAYS, MONTHS, YEARS
	}

	public enum FrecuencyUnit {

		NONE, SECONDS, MINUTES, HOURS, DAYS, MONTHS, NODUPS
	}

	public enum AggregationFunction {
		MAX, MIN, AVG, FIRST, LAST, SUM
	}

	public enum RetentionUnit {

		HOURS, DAYS, WEEKS, MONTHS, YEARS
	}

	/**
	 *
	 */
	private static final long serialVersionUID = 1L;

	@ManyToOne
//	@OnDelete(action = OnDeleteAction.CASCADE)
	@CascadeOnDelete
	@JoinColumn(name = "ONTOLOGY_TIMESERIES_ID", referencedColumnName = "ID", nullable = false)
	@Getter
	@Setter
	@JsonIgnore
	private OntologyTimeSeries ontologyTimeSeries;

	@Column(name = "WINDOW_TYPE", length = 20)
	@Getter
	@Setter
	@NotNull
	@Enumerated(EnumType.STRING)
	private WindowType windowType;

	@Column(name = "FRECUENCY")
	@Getter
	@Setter
	@NotNull
	private Integer frecuency;

	@Column(name = "FRECUENCY_UNIT", length = 20)
	@Getter
	@Setter
	@NotNull
	@Enumerated(EnumType.STRING)
	private FrecuencyUnit frecuencyUnit;

	@Column(name = "AGGREGATION_FUNCTION", length = 20)
	@Getter
	@Setter
	@NotNull
	@Enumerated(EnumType.STRING)
	private AggregationFunction aggregationFunction;

	@Column(name = "RETENTION_BEFORE")
	@Getter
	@Setter
	private Integer retentionBefore;

	@Column(name = "RETENTION_UNIT", length = 20)
	@Getter
	@Setter
	@Enumerated(EnumType.STRING)
	private RetentionUnit retentionUnit;

	@Column(name = "BDH", nullable = false, columnDefinition = "boolean not null default false")
//	@JdbcTypeCode(SqlTypes.BOOLEAN)
//	@ColumnDefault("false")
	@NotNull
	@Getter
	@Setter
	private boolean bdh;

}
