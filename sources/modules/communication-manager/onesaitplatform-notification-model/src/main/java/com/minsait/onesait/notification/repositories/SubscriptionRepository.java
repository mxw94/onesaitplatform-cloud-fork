package com.minsait.onesait.notification.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.minsait.onesait.notification.model.Subscription;

import jakarta.transaction.Transactional;

public interface SubscriptionRepository
		extends JpaRepository<Subscription, String>, JpaSpecificationExecutor<Subscription> {

	Subscription findByNotificationEndpoint(String notificationEndpoint);

	Subscription findBySubscriberId(String subscriberId);

	@Modifying
	@Transactional
	@Query("delete from Subscription s where s.subscriberId= :subscriberId")
	void deleteBySubscriberId(@Param("subscriberId") String subscriberId);

}
