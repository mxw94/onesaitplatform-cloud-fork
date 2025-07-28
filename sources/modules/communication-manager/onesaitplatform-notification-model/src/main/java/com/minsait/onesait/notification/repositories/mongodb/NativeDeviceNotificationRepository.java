package com.minsait.onesait.notification.repositories.mongodb;

import java.util.List;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.MongoRepository;

import com.minsait.onesait.notification.model.mongodb.NativeDeviceNotification;
import com.minsait.onesait.notification.model.mongodb.dto.CountResult;

public interface NativeDeviceNotificationRepository extends MongoRepository<NativeDeviceNotification, String> {

	@Aggregation(pipeline = { "{ $match: { 'categories': ?0, 'timestamp': { $gte: ?1, $lte: ?2 } } }",
			"{ $count: 'totalCount' }" })
	List<CountResult> countByCategory(String category, long startTimestamp, long endTimestamp);

	@Aggregation(pipeline = { "{ $match: { 'categories': ?0 , 'timestamp': { $gte: ?3, $lte: ?4 }} }",
			"{ $sort: { 'timestamp': 1 } }", "{ $skip: ?1 }", "{ $limit: ?2 }" })
	List<NativeDeviceNotification> findByCategory(String category, int skip, int limit, long startTimestamp,
			long endTimestamp);

	NativeDeviceNotification findByNotificationId(String notificationId);

	void deleteByNotificationId(String notificationId);
}
