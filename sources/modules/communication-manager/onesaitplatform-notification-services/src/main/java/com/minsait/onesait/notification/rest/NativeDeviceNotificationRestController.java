package com.minsait.onesait.notification.rest;

import java.time.Instant;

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

import com.minsait.onesait.notification.dto.NativeDeviceNotificationDTO;
import com.minsait.onesait.notification.dto.PaginatedNativeDeviceNotificationResponse;
import com.minsait.onesait.notification.dto.RegistrationDTO;
import com.minsait.onesait.notification.services.NativeDeviceNotificationService;
import com.minsait.onesait.notification.utils.NotificationHubUtils;

@RestController
@RequestMapping("/api/notifications/devices")
public class NativeDeviceNotificationRestController {

	@Autowired
	private NativeDeviceNotificationService deviceNotificationService;

	@PostMapping
	public ResponseEntity<NativeDeviceNotificationDTO> notification(
			@RequestBody NativeDeviceNotificationDTO notification) {
		deviceNotificationService.sendNotification(notification);
		return ResponseEntity.ok(notification);
	}

	@PostMapping("registration")
	public ResponseEntity<RegistrationDTO> updateRegistration(@RequestBody RegistrationDTO registration) {
		deviceNotificationService.updateRegistration(registration);
		return ResponseEntity.ok(registration);
	}

//	@PostMapping("sas")
	public ResponseEntity<String> sas() {
		final String sas = NotificationHubUtils.GetSASToken(
				"https://onesaitplatform-hub.servicebus.windows.net/onesaitplatform-hub",
				"DefaultFullSharedAccessSignature", "3oSyWtB4hYEem+VeRgRCGfAkIpayTB8fd1FEW1Ww1Fs=");
		return ResponseEntity.ok(sas);
	}

	@GetMapping("categories/{category}")
	public ResponseEntity<PaginatedNativeDeviceNotificationResponse> byCategory(
			@PathVariable("category") String category,
			@RequestParam(required = false, name = "page", defaultValue = "1") Integer page,
			@RequestParam(required = false, name = "elements", defaultValue = "100") Integer elements,
			@RequestParam(required = false, name = "startTimestamp", defaultValue = "0") Long startTimestamp,
			@RequestParam(required = false, name = "endTimestamp") Long endTimestamp) {
		if (page == 0) {
			page = 1;
		}
		if (endTimestamp == null) {
			endTimestamp = Instant.now().toEpochMilli();
		}
		return ResponseEntity
				.ok(deviceNotificationService.getNotifications(category, page, elements, startTimestamp, endTimestamp));
	}

	@GetMapping("{notificationId}")
	public ResponseEntity<NativeDeviceNotificationDTO> notification(
			@PathVariable("notificationId") String notificationId) {
		return ResponseEntity.ok(deviceNotificationService.getNotification(notificationId));
	}

	@DeleteMapping("unschedule/{notificationId}")
	public ResponseEntity<NativeDeviceNotificationDTO> delete(@PathVariable("notificationId") String notificationId) {
		deviceNotificationService.deleteNotification(notificationId);
		return ResponseEntity.ok().build();
	}

}
