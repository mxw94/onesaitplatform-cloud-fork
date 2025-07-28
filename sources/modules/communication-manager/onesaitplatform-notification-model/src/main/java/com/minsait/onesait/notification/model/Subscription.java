package com.minsait.onesait.notification.model;

import java.util.Date;
import java.util.List;

import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.persistence.UniqueConstraint;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Data
@Table(name = "subscriptions", uniqueConstraints = @UniqueConstraint(columnNames = { "subscriber_id" }))
public class Subscription {

	@Id
	@GeneratedValue(strategy = GenerationType.UUID)
	@Column(name = "id", length = 50)
	@Getter
	@Setter
	private String id;

	@Column(name = "created_at", nullable = false, updatable = false)
	@Temporal(TemporalType.TIMESTAMP)
	@CreatedDate
	@Getter
	@Setter
	private Date createdAt;

	@Column(name = "updated_at", nullable = false)
	@Temporal(TemporalType.TIMESTAMP)
	@LastModifiedDate
	@Getter
	@Setter
	private Date updatedAt;

	@Column(name = "subscriber_id")
	private String subscriberId;

	@Column(name = "notification_endpoint")
	private String notificationEndpoint;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "subscription_tag", joinColumns = @JoinColumn(name = "subscription_id"))
	private List<SubscriptionTag> tags;

}
