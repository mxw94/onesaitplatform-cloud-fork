package com.minsait.onesait.notification.services;

import java.util.List;

import com.minsait.onesait.notification.dto.CommunicationDTO;

public interface CommunicationService {

	public CommunicationDTO createOrUpdate(CommunicationDTO communicationDTO);

	public List<CommunicationDTO> list();

	public CommunicationDTO get(String communicationType);

	public void delete(String communicationType);

}
