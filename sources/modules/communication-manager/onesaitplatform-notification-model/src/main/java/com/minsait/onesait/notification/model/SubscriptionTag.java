package com.minsait.onesait.notification.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Data;
import lombok.NoArgsConstructor;

@Embeddable
@Data
@NoArgsConstructor
public class SubscriptionTag {

	@Column(name = "name")
	private String name;

	@Column(name = "wildcard", nullable = false, columnDefinition = "boolean not null default false")
	private Boolean wildcard;

	@Column(name = "value")
	private String value;

}
