package com.minsait.onesait.notification.repositories;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Repository;

import com.minsait.onesait.notification.model.Subscription;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;

@Repository
public class DynamicSubscriptionRepository {

	@PersistenceContext
	private EntityManager entityManager;

	private static final String BASE_QUERY = "SELECT DISTINCT s.* FROM subscriptions s";
	private static final String JOIN_QUERY = " JOIN subscription_tag %s ON s.id = %s.subscription_id ";

	@SuppressWarnings("unchecked")
	public List<Subscription> findByDynamicConditions(Map<String, String> conditions, boolean extrictSubscription) {
		final StringBuilder queryJoinBuilder = new StringBuilder(BASE_QUERY);

		final StringBuilder queryBuilder = new StringBuilder(" WHERE ");

		if (!conditions.isEmpty()) {
			final String conditionString = conditions.keySet().stream().map(key -> {
				final int index = new ArrayList<>(conditions.keySet()).indexOf(key);
				queryJoinBuilder.append(String.format(JOIN_QUERY, "t" + index, "t" + index));
				return String.format("(t%d.name = :name%d AND (t%d.value REGEXP :value%d OR t%d.wildcard))", index,
						index, index, index, index);
			}).collect(Collectors.joining(extrictSubscription ? " AND " : " OR "));
			queryBuilder.append(conditionString);
		}

		final Query query = entityManager.createNativeQuery(queryJoinBuilder.toString() + queryBuilder.toString(),
				Subscription.class);

		int index = 0;
		for (final Map.Entry<String, String> entry : conditions.entrySet()) {
			query.setParameter("name" + index, entry.getKey());
			query.setParameter("value" + index, entry.getValue().equals("*") ? ".*" : entry.getValue());
			index++;
		}

		return query.getResultList();
	}
}
