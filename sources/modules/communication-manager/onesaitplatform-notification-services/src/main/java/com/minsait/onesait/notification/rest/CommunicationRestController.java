package com.minsait.onesait.notification.rest;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.minsait.onesait.notification.dto.CommunicationDTO;
import com.minsait.onesait.notification.services.CommunicationService;

@RestController
@RequestMapping("/api/communication")
public class CommunicationRestController {

	@Autowired
	private CommunicationService communicationService;

	@PostMapping
	public ResponseEntity<CommunicationDTO> create(@RequestBody CommunicationDTO communicationDTO) {
		communicationDTO = communicationService.createOrUpdate(communicationDTO);
		return new ResponseEntity<CommunicationDTO>(communicationDTO, HttpStatus.CREATED);
	}

	@GetMapping
	public ResponseEntity<List<CommunicationDTO>> communications() {
		return ResponseEntity.ok(communicationService.list());
	}

	@GetMapping("type/{communicationType}")
	public ResponseEntity<CommunicationDTO> communication(@PathVariable("communicationType") String communicationType) {
		return ResponseEntity.ok(communicationService.get(communicationType));
	}

	@DeleteMapping("type/{communicationType}")
	public ResponseEntity<Void> delete(@PathVariable("communicationType") String communicationType) {
		communicationService.delete(communicationType);
		return ResponseEntity.ok().build();
	}
}
