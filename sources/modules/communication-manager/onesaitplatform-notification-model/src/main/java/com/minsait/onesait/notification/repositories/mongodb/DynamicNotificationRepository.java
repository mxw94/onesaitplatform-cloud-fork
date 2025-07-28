package com.minsait.onesait.notification.repositories.mongodb;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationResults;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Repository;

import com.minsait.onesait.notification.model.mongodb.Notification;
import com.minsait.onesait.notification.model.mongodb.dto.CountResult;

@Repository
public class DynamicNotificationRepository {

	@Autowired
	private MongoTemplate mongoTemplate;

	public CountResult countNotificationsMatching(Map<String, String> matchingFields, String subscriberId,
			Boolean acknowledged, String notificationState, int skip, int limit, long startTimestamp,
			long endTimestamp) {
		final AggregationResults<CountResult> results = mongoTemplate.aggregate(aggregate(matchingFields, subscriberId,
				acknowledged, notificationState, skip, limit, startTimestamp, endTimestamp, true), "Notification",
				CountResult.class);
		return results.getUniqueMappedResult() != null ? results.getUniqueMappedResult()
				: CountResult.builder().totalCount(0).build();

	}

	public List<Notification> findNotificationsMatching(Map<String, String> matchingFields, String subscriberId,
			Boolean acknowledged, String notificationState, int skip, int limit, long startTimestamp,
			long endTimestamp) {
		final AggregationResults<Notification> results = mongoTemplate.aggregate(aggregate(matchingFields, subscriberId,
				acknowledged, notificationState, skip, limit, startTimestamp, endTimestamp, false), "Notification",
				Notification.class);
		return results.getMappedResults();
	}

	private Aggregation aggregate(Map<String, String> matchingFields, String subscriberId, Boolean acknowledged,
			String notificationState, int skip, int limit, long startTimestamp, long endTimestamp,
			boolean isCountQuery) {
		final List<Criteria> criteriaList = matchingFields.entrySet().stream()
				.map(entry -> Criteria.where(entry.getKey()).regex(entry.getValue())).collect(Collectors.toList());
//		final Criteria combinedCriteria = new Criteria().andOperator(criteriaList.toArray(new Criteria[0]));
		if (subscriberId != null) {
			criteriaList.add(Criteria.where("subscriberId").is(subscriberId));
		}
		if (acknowledged != null) {
			criteriaList.add(Criteria.where("acknowledged").is(acknowledged.booleanValue()));
		}
		if (notificationState != null) {
			criteriaList.add(Criteria.where("notificationState").is(notificationState));
		}
		criteriaList.add(Criteria.where("timestamp").lte(endTimestamp).gte(startTimestamp));
		if (isCountQuery) {
			return Aggregation.newAggregation(Aggregation.match(new Criteria().andOperator(criteriaList)),
					Aggregation.count().as("totalCount"));
		} else {
			return Aggregation.newAggregation(Aggregation.match(new Criteria().andOperator(criteriaList)),
					Aggregation.sort(Sort.by("timestamp").ascending()), Aggregation.skip(skip),
					Aggregation.limit(limit));

		}

	}
	
	public List<Notification> findNotificationsMatching(Map<String, Object> matchingFields) {
		final AggregationResults<Notification> results = mongoTemplate.aggregate(aggregate(matchingFields), "Notification",
				Notification.class);
		return results.getMappedResults();
	}
	
	private Aggregation aggregate(Map<String, Object> matchingFields) {
		 List<Criteria> criteriaList = matchingFields.entrySet().stream()
			        .map(entry -> {
			            if (entry.getKey().contains(".")) {
			                return Criteria.where(entry.getKey()).is(entry.getValue());
			            } else {
			                return Criteria.where(entry.getKey()).is(entry.getValue()); 
			            }
			        })
			        .collect(Collectors.toList());
		
			return Aggregation.newAggregation(Aggregation.match(new Criteria().andOperator(criteriaList)),
					Aggregation.sort(Sort.by("timestamp").ascending()));

		

	}



}
