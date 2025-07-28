package com.minsait.onesait.notification.repositories.mongodb;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.Aggregation;
import org.springframework.data.mongodb.repository.DeleteQuery;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.Update;

import com.minsait.onesait.notification.model.mongodb.ChatNotification;
import com.minsait.onesait.notification.model.mongodb.DeviceNotification;
import com.minsait.onesait.notification.model.mongodb.Notification;
import com.minsait.onesait.notification.model.mongodb.dto.CountResult;
import com.minsait.onesait.notification.model.mongodb.dto.OriginDestinationChatGroup;

public interface NotificationRepository extends MongoRepository<Notification, String> {

	@Aggregation(pipeline = { "{ $match: { 'notificationId': ?0, 'subscriberId': { $exists: false } } }" })
	Notification findByNotificationIdAndNoSubscriber(String notificationId);

	List<Notification> findByNotificationId(String notificationId);

	@Aggregation(pipeline = { "{ $match: { 'categories': ?0, 'timestamp': { $gte: ?1, $lte: ?2 } } }",
			"{ $count: 'totalCount' }" })
	List<CountResult> countByCategory(String category, long startTimestamp, long endTimestamp);

	@Aggregation(pipeline = { "{ $match: { 'categories': ?0 , 'timestamp': { $gte: ?3, $lte: ?4 }} }",
			"{ $sort: { 'timestamp': 1 } }", "{ $skip: ?1 }", "{ $limit: ?2 }" })
	List<Notification> findByCategory(String category, int skip, int limit, long startTimestamp, long endTimestamp);

	@Query("{ 'notificationId': ?0 , 'subscriberId': ?1}")
	Notification findByNotificationIdAndSubscriberId(String notificationId, String subscriberId);

	@Query("{'type': 'DEVICE'}")
	List<DeviceNotification> findDeviceNotifications();

	@Query("{ 'notificationId': ?0 }")
	@Update("{ '$set': { 'acknowledged': true, 'notificationState': 'DELIVERED' } }")
	void updateAckByNotificationId(String notificationId);

	@Query("{ 'notificationId': ?0 , 'subscriberId': ?1}")
	@Update("{ '$set': { 'acknowledged': true, 'notificationState': 'DELIVERED' } }")
	void updateAckByNotificationIdAndSubscriberId(String notificationId, String subscriberId);

	@Query("{ 'notificationId': ?0 }")
	@Update("{ '$set': { 'notificationState': ?1 } }")
	void updateNotificationStateByNotificationId(String notificationId, String state);

	@Query("{ 'notificationId': ?0, 'subscriberId': ?1 }")
	@Update("{ '$set': { 'notificationState': ?2 } }")
	void updateNotificationStateByNotificationIdAndSubscriberId(String notificationId, String subscriberId,
			String state);

	@DeleteQuery("{ 'notificationId': ?0 }")
	void deleteByNotificationId(String notificationId);

	/* SUBSCRIBERS OPERATIONS */

	@Aggregation(pipeline = { "{ $match: { 'subscriberId': ?0 , 'timestamp': { $gte: ?3, $lte: ?4 }} }",
			"{ $sort: { 'timestamp': 1 } }", "{ $skip: ?1 }", "{ $limit: ?2 }" })
	List<Notification> findBySubscriberId(String subscriberId, int skip, int limit, long startTimestamp,
			long endTimestamp);

	@Aggregation(pipeline = { "{ $match: { 'subscriberId': ?0, 'timestamp': { $gte: ?1, $lte: ?2 } } }",
			"{ $count: 'totalCount' }" })
	List<CountResult> countBySubscriberId(String subscriberId, long startTimestamp, long endTimestamp);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0, 'communicationType': ?3, 'timestamp': { $gte: ?1, $lte: ?2 } } }",
			"{ $count: 'totalCount' }" })
	List<CountResult> countBySubscriberIdAndCommunicationType(String subscriberId, long startTimestamp,
			long endTimestamp, String communicationType);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0 , 'communicationType': ?5, 'timestamp': { $gte: ?3, $lte: ?4 }} }",
			"{ $sort: { 'timestamp': 1 } }", "{ $skip: ?1 }", "{ $limit: ?2 }" })
	List<Notification> findBySubscriberIdAndCommunicationType(String subscriberId, int skip, int limit,
			long startTimestamp, long endTimestamp, String communicationType);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0 , 'acknowledged' : ?1, 'timestamp': { $gte: ?4, $lte: ?5 } } }",
			"{ $sort: { 'timestamp': 1 } }", "{ $skip: ?2 }", "{ $limit: ?3 }" })
	List<Notification> findBySubscriberIdAndAcknowledged(String subscriberId, boolean acknowledged, int skip, int limit,
			long startTimestamp, long endTimestamp);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0 , 'acknowledged' : ?1, 'timestamp': { $gte: ?2, $lte: ?3 } } }",
			"{ $count: 'totalCount' }" })
	List<CountResult> countBySubscriberIdAndAcknowledged(String subscriberId, boolean acknowledged, long startTimestamp,
			long endTimestamp);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0 , 'acknowledged' : ?1, 'communicationType': ?4, 'timestamp': { $gte: ?2, $lte: ?3 } } }",
			"{ $count: 'totalCount' }" })
	List<CountResult> countBySubscriberIdAndAcknowledgedAndCommunicationType(String subscriberId, boolean acknowledged,
			long startTimestamp, long endTimestamp, String communicationType);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0 , 'acknowledged' : ?1, 'communicationType': ?6, 'timestamp': { $gte: ?4, $lte: ?5 } } }",
			"{ $sort: { 'timestamp': 1 } }", "{ $skip: ?2 }", "{ $limit: ?3 }" })
	List<Notification> findBySubscriberIdAndAcknowledgedAndCommunicationType(String subscriberId, boolean acknowledged,
			int skip, int limit, long startTimestamp, long endTimestamp, String communicationType);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0 , 'acknowledged' : ?1 , 'notificationState' : ?2, 'timestamp': { $gte: ?5, $lte: ?6 }} }",
			"{ $sort: { 'timestamp': 1 } }", "{ $skip: ?3 }", "{ $limit: ?4 }" })
	List<Notification> findBySubscriberIdAndAcknowledgedAndNotificationState(String subscriberId, boolean acknowledged,
			String notificationState, int skip, int limit, long startTimestamp, long endTimestamp);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0 , 'acknowledged' : ?1 , 'notificationState' : ?2, 'timestamp': { $gte: ?3, $lte: ?4 }} }",
			"{ $count: 'totalCount' }" })
	List<CountResult> countBySubscriberIdAndAcknowledgedAndNotificationState(String subscriberId, boolean acknowledged,
			String notificationState, long startTimestamp, long endTimestamp);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0 , 'acknowledged' : ?1 , 'notificationState' : ?2, 'communicationType': ?5, 'timestamp': { $gte: ?3, $lte: ?4 }} }",
			"{ $count: 'totalCount' }" })
	List<CountResult> countBySubscriberIdAndAcknowledgedAndNotificationStateAndCommunicationType(String subscriberId,
			boolean acknowledged, String notificationState, long startTimestamp, long endTimestamp,
			String communicationType);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0 , 'acknowledged' : ?1 , 'notificationState' : ?2, 'communicationType': ?7, 'timestamp': { $gte: ?5, $lte: ?6 }} }",
			"{ $sort: { 'timestamp': 1 } }", "{ $skip: ?3 }", "{ $limit: ?4 }" })
	List<Notification> findBySubscriberIdAndAcknowledgedAndNotificationStateAndCommunicationType(String subscriberId,
			boolean acknowledged, String notificationState, int skip, int limit, long startTimestamp, long endTimestamp,
			String communicationType);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0 , 'notificationState' : ?1, 'timestamp': { $gte: ?4, $lte: ?5 }} }",
			"{ $sort: { 'timestamp': 1 } }", "{ $skip: ?2 }", "{ $limit: ?3 }" })
	List<Notification> findBySubscriberIdAndNotificationState(String subscriberId, String notificationState, int skip,
			int limit, long startTimestamp, long endTimestamp);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0 , 'notificationState' : ?1, 'timestamp': { $gte: ?2, $lte: ?3 }} }",
			"{ $count: 'totalCount' }" })
	List<CountResult> countBySubscriberIdAndNotificationState(String subscriberId, String notificationState,
			long startTimestamp, long endTimestamp);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0 , 'notificationState' : ?1, 'communicationType': ?4 ,'timestamp': { $gte: ?2, $lte: ?3 }} }",
			"{ $count: 'totalCount' }" })
	List<CountResult> countBySubscriberIdAndNotificationStateAndCommunicationType(String subscriberId,
			String notificationState, long startTimestamp, long endTimestamp, String communicationType);

	@Aggregation(pipeline = {
			"{ $match: { 'subscriberId': ?0 , 'notificationState' : ?1, 'communicationType': ?6 , 'timestamp': { $gte: ?4, $lte: ?5 }} }",
			"{ $sort: { 'timestamp': 1 } }", "{ $skip: ?2 }", "{ $limit: ?3 }" })
	List<Notification> findBySubscriberIdAndNotificationStateAndCommunicationType(String subscriberId,
			String notificationState, int skip, int limit, long startTimestamp, long endTimestamp,
			String communicationType);

	/* CHAT OPERATIONS */

	@Aggregation(pipeline = { "{ $match: { 'chatId': ?0 } }", "{ $sort: { 'timestamp': ?3 } }", "{ $skip: ?1 }",
			"{ $limit: ?2 }" })
	List<ChatNotification> findByChatId(String chatId, int skip, int limit, int order);

	@Aggregation(pipeline = { "{ $match: { 'chatId': ?0 } }", "{ $sort: { 'timestamp': 1 } }", "{ $limit: 1 }" })
	ChatNotification findFirstByChatId(String chatId);

	@Aggregation(pipeline = { "{ $match: { 'chatId': ?0 } }", "{ $count: 'totalCount' }" })
	List<CountResult> countByChatId(String chatId);

	@Aggregation(pipeline = { "{ $match: { 'chatId': ?0 , 'destination': ?1} }", "{ $sort: { 'timestamp': -1 } }",
			"{ $limit: 1 }" })
	Optional<ChatNotification> findLastByChatIdAndDestination(String chatId, String destination);

	@Aggregation(pipeline = { "{ $match: { 'chatId': ?0 } }", "{ $sort: { 'timestamp': -1 } }", "{ $limit: 1 }" })
	Optional<ChatNotification> findLastByChatId(String chatId);

	@Query("{'type': 'CHAT'}")
	List<ChatNotification> findAllChatNotifications();

	@Aggregation(pipeline = { "{ $match: { $or: [ { 'origin': ?0 }, { 'destination': ?0 } ] } }",
			"{ $group: { _id: { origin: '$origin', destination: '$destination' }, "
					+ "chatDetails: { $push: { chatId: '$chatId', title: '$title' } } } }" })
	List<OriginDestinationChatGroup> findChatIdsGroupedByOriginAndDestination(String value);

	@Query("{ 'chatId': ?0 }")
	@Update("{ '$set': { 'chatState': ?1 } }")
	void updateChatStateByChatId(String chatId, String chatState);
	
	
	@Aggregation(pipeline = {
	    "{ $match: { $and: [ " +
	    "{ $or: [ { 'origin': ?0 }, { 'destination': ?0 } ] }, " +
	    "{ 'type': 'CHAT' } ] } }",
	    "{ $group: { _id: { origin: '$origin', destination: '$destination' }, " +
	    "chatDetails: { $push: { chatId: '$chatId', title: '$title', state: '$state', communicator: '$communicator' } } } }"
	})
	List<OriginDestinationChatGroup> findByIdentifierOnly(String identifier);


	@Aggregation(pipeline = {
	    "{ $match: { $and: [ " +
	    "{ $or: [ { 'origin': ?0 }, { 'destination': ?0 } ] }, " +
	    "{ 'title': { $regex: ?1, $options: 'i' } }, " +
	    "{ 'type': 'CHAT' } ] } }",
	    "{ $group: { _id: { origin: '$origin', destination: '$destination' }, " +
	    "chatDetails: { $push: { chatId: '$chatId', title: '$title', state: '$state', communicator: '$communicator' } } } }"
	})
	List<OriginDestinationChatGroup> findByIdentifierAndTitle(String identifier, String searchTitle);

	
	@Aggregation(pipeline = {
	    "{ $match: { $and: [ " +
	    "{ $or: [ { 'origin': ?0 }, { 'destination': ?0 } ] }, " +
	    "{ 'chatState': ?1 }, " +
	    "{ 'title': { $regex: ?2, $options: 'i' } }, " +
	    "{ 'type': 'CHAT' } ] } }",
	    "{ $group: { _id: { origin: '$origin', destination: '$destination' }, " +
	    "chatDetails: { $push: { chatId: '$chatId', title: '$title', state: '$state' } } } }"
	})
	List<OriginDestinationChatGroup> findByIdentifierStateAndTitle(String identifier, String state, String searchTitle);

	


	@Aggregation(pipeline = {
	    "{ $match: { $and: [ " +
	        "{ $or: [ { 'origin': ?0 }, { 'destination': ?0 } ] }, " +  
	        "{ $and: [ { $or: [ { 'origin': ?2 }, { 'destination': ?2 } ] } ] }, " +
	        "{ 'chatState': ?1 }, " +  
	        "{ 'type': 'CHAT' } ] } }", 
	    "{ $group: { _id: { origin: '$origin', destination: '$destination' }, " +
	        "chatDetails: { $push: { chatId: '$chatId', title: '$title', state: '$state', communicator: '$communicator' } } } }"
	})
	List<OriginDestinationChatGroup> findByIdentifierStateCommunicator(String identifier, String state, String communicator);



	@Aggregation(pipeline = {
		"{ $match: { $and: [ " +
		"{ $or: [ { 'origin': ?0 }, { 'destination': ?0 } ] }, " +  
		"{ $and: [ { $or: [ { 'origin': ?2 }, { 'destination': ?2 } ] } ] }, " +
	    "{ 'chatState': ?1 }, " +
	    "{ 'title': { $regex: ?3, $options: 'i' } }, " +
	    "{ 'type': 'CHAT' } ] } }",
	    "{ $group: { _id: { origin: '$origin', destination: '$destination' }, " +
	    "chatDetails: { $push: { chatId: '$chatId', title: '$title', state: '$state', communicator: '$communicator' } } } }"
	})
	List<OriginDestinationChatGroup> findByAllFilters(String identifier, String state, String communicator, String searchTitle);

	
	@Aggregation(pipeline = {
	    "{ $match: { $and: [ " +
	    "{ $or: [ { 'origin': ?0 }, { 'destination': ?0 } ] }, " +
	    "{ 'chatState': ?1 }, " +
	    "{ 'type': 'CHAT' } ] } }",
	    "{ $group: { _id: { origin: '$origin', destination: '$destination' }, " +
	    "chatDetails: { $push: { chatId: '$chatId', title: '$title' } } } }"
	})
	List<OriginDestinationChatGroup> findByIdentifierAndState(String identifier, String state);

	
	@Aggregation(pipeline = {
		"{ $match: { $and: [ " +
		"{ $or: [ { 'origin': ?0 }, { 'destination': ?0 } ] }, " +  
		"{ $and: [ { $or: [ { 'origin': ?1 }, { 'destination': ?1 } ] } ] }, " +
	    "{ 'type': 'CHAT' } ] } }",
	    "{ $group: { _id: { origin: '$origin', destination: '$destination' }, " +
	    "chatDetails: { $push: { chatId: '$chatId', title: '$title' } } } }"
	})
	List<OriginDestinationChatGroup> findByIdentifierAndCommunicator(String identifier, String communicator);

	
	
	@Aggregation(pipeline = {
		"{ $match: { $and: [ " +
		"{ $or: [ { 'origin': ?0 }, { 'destination': ?0 } ] }, " +  
		"{ $and: [ { $or: [ { 'origin': ?1 }, { 'destination': ?1 } ] } ] }, " +
	    "{ 'title': { $regex: ?2, $options: 'i' } }, " +  
	    "{ 'type': 'CHAT' } ] } }",  
	    "{ $group: { _id: { origin: '$origin', destination: '$destination' }, " +
	        "chatDetails: { $push: { chatId: '$chatId', title: '$title', state: '$state', communicator: '$communicator' } } } }"
	})
	List<OriginDestinationChatGroup> findByIdentifierCommunicatorAndTitle(String identifier, String communicator, String searchTitle);

	
	@Query("{ 'notificationId': { $in: ?0 } , 'subscriberId': ?1}")
	@Update("{ '$set': { 'acknowledged': true, 'notificationState': 'DELIVERED' } }")
	void updateAckByListNotificationIdsAndSubscriberId(List<String> notificationIds, String subscriberId);

	@Query("{ 'notificationId': { $in: ?0 } }")
	@Update("{ '$set': { 'acknowledged': true, 'notificationState': 'DELIVERED' } }")
	void updateAckByListNotificationIds(List<String> notificationIds);
	
	@Query("{ 'notificationId': { $in: ?0 } , 'subscriberId': ?1}")
	List<Notification> findByListNotificationIdsAndSubscriberId(List<String> notificationIds, String subscriberId);

	@Aggregation(pipeline = { "{ $match: { 'notificationId': { $in: ?0 }, 'subscriberId': { $exists: false } } }" })
	List<Notification>  findByListNotificationIdsAndNoSubscriber(List<String> notificationIds);
	
	@Query("{ 'origin': ?0 }")
	List<Notification> findByListNotificationByOrigin(String origin);
	
	@Query("{ 'chatId': ?0 }")
	@Update("{ '$set': { 'acknowledged': true } }")
	void updateAckByChatId(String chatId);
	
	@Aggregation(pipeline = {
	    "{ $match: { " +
	    "'acknowledged': ?0, " +
	    "'type': 'CHAT' } }",
	    "{ $group: { _id: { origin: '$origin', destination: '$destination' }, " +
	    "chatDetails: { $push: { chatId: '$chatId', title: '$title' } } } }"
	})
	List<OriginDestinationChatGroup> findByAcknowledged(Boolean acknowledged);



}
