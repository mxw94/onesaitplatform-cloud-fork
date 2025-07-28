package com.minsait.onesait.notification.configuration;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.index.Index;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class MongoIndexInitializer {

	@Autowired
	private MongoTemplate mongoTemplate;

	@PostConstruct
	public void ensureIndexes() {
		log.info("Ensuring MongoDB indexes on Notification collection");
		mongoTemplate.indexOps("Notification")
				.ensureIndex(new Index().on("timestamp", org.springframework.data.domain.Sort.Direction.DESC));
		mongoTemplate.indexOps("Notification")
				.ensureIndex(new Index().on("notificationId", org.springframework.data.domain.Sort.Direction.DESC)
						.on("subscriberId", org.springframework.data.domain.Sort.Direction.DESC).unique());
		mongoTemplate.indexOps("Notification")
				.ensureIndex(new Index().on("notificationId", org.springframework.data.domain.Sort.Direction.DESC));
		mongoTemplate.indexOps("Notification")
				.ensureIndex(new Index().on("subscriberId", org.springframework.data.domain.Sort.Direction.DESC)
						.on("acknowledged", org.springframework.data.domain.Sort.Direction.DESC));
		mongoTemplate.indexOps("Notification")
				.ensureIndex(new Index().on("origin", org.springframework.data.domain.Sort.Direction.DESC)
						.on("destination", org.springframework.data.domain.Sort.Direction.DESC));
		mongoTemplate.indexOps("Notification")
				.ensureIndex(new Index().on("chatId", org.springframework.data.domain.Sort.Direction.DESC));
		mongoTemplate.indexOps("Notification")
				.ensureIndex(new Index().on("categories", org.springframework.data.domain.Sort.Direction.DESC));
		log.info("Ensuring MongoDB indexes on NativeDeviceNotification collection");
		mongoTemplate.indexOps("NativeDeviceNotification").ensureIndex(
				new Index().on("notificationId", org.springframework.data.domain.Sort.Direction.DESC).unique());
		mongoTemplate.indexOps("NativeDeviceNotification")
				.ensureIndex(new Index().on("tags", org.springframework.data.domain.Sort.Direction.DESC));
		mongoTemplate.indexOps("NativeDeviceNotification")
				.ensureIndex(new Index().on("categories", org.springframework.data.domain.Sort.Direction.DESC));

	}
}
