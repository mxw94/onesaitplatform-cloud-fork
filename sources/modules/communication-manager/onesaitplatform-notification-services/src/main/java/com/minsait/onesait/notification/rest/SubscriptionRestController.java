package com.minsait.onesait.notification.rest;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.minsait.onesait.notification.dto.SubscriptionDTO;
import com.minsait.onesait.notification.services.SubscriptionService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/subscriptions")
@Slf4j
public class SubscriptionRestController {

	@Autowired
	private SubscriptionService subscriptionService;

	@PostMapping
	public ResponseEntity<SubscriptionDTO> subscribe(@RequestBody SubscriptionDTO subscriptionDTO) {
		final SubscriptionDTO subscription = subscriptionService.subscribe(subscriptionDTO);
		return ResponseEntity.ok(subscription);
	}

	@GetMapping("subscriber/{subscriberId}")
	public ResponseEntity<SubscriptionDTO> findBySubscriber(@PathVariable("subscriberId") String subscriberId) {
		return ResponseEntity.ok(subscriptionService.get(subscriberId));
	}

	@PostMapping("match")
	public ResponseEntity<List<SubscriptionDTO>> findSubscriptionsByFieldsMatching(
			@RequestParam(required = true, name = "extrictMatch") Boolean extrictMatch,
			@RequestBody Map<String, String> matchFields) {
		return ResponseEntity.ok(subscriptionService.getSubscriptionsByFieldsMatching(matchFields, false));
	}

	@GetMapping
	public ResponseEntity<List<SubscriptionDTO>> findSubscriptions() {
		return ResponseEntity.ok(subscriptionService.getAll());
	}

	@DeleteMapping("subscriber/{subscriberId}")
	public ResponseEntity<SubscriptionDTO> deleteBySubscriber(@PathVariable("subscriberId") String subscriberId) {
		return ResponseEntity.ok(subscriptionService.get(subscriberId));
	}

}
