package com.minsait.onesait.notification.services.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minsait.onesait.notification.converter.CommunicationConverter;
import com.minsait.onesait.notification.dto.CommunicationDTO;
import com.minsait.onesait.notification.exception.RestException;
import com.minsait.onesait.notification.model.Communication;
import com.minsait.onesait.notification.repositories.CommunicationRepository;
import com.minsait.onesait.notification.services.CommunicationService;

@Service
public class CommunicationServiceImpl implements CommunicationService {

	@Autowired
	private CommunicationRepository communicationRepository;

	@Override
	public CommunicationDTO createOrUpdate(CommunicationDTO communicationDTO) {
		Communication comm = communicationRepository.findByTypeIgnoreCase(communicationDTO.getType());
		if (comm != null) {
			communicationDTO.setId(comm.getId());
		}
		comm = communicationRepository.save(CommunicationConverter.INSTANCE.toEntity(communicationDTO));
		return CommunicationConverter.INSTANCE.toDTO(comm);
	}

	@Override
	public List<CommunicationDTO> list() {
		return communicationRepository.findAll().stream().map(c -> CommunicationConverter.INSTANCE.toDTO(c)).toList();
	}

	@Override
	public CommunicationDTO get(String communicationType) {
		final Communication comm = communicationRepository.findByTypeIgnoreCase(communicationType);
		if (comm == null) {
			throw new RestException("No communication found of type " + communicationType, 404);
		}
		return CommunicationConverter.INSTANCE.toDTO(comm);
	}

	@Override
	public void delete(String communicationType) {
		communicationRepository.deleteByType(communicationType);
	}

}
