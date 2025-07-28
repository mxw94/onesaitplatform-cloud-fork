package com.minsait.onesait.notification.converter;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import com.minsait.onesait.notification.dto.CommunicationDTO;
import com.minsait.onesait.notification.model.Communication;
import org.mapstruct.Mapping;

@Mapper
public interface CommunicationConverter {

	CommunicationConverter INSTANCE = Mappers.getMapper(CommunicationConverter.class);

	@Mapping(target = "createdAt", ignore = true)
	@Mapping(target = "updatedAt", ignore = true)
	Communication toEntity(CommunicationDTO communicationDTO);

	CommunicationDTO toDTO(Communication communication);
}
