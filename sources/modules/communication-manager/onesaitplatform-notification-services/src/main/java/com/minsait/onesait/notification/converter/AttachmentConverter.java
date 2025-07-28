package com.minsait.onesait.notification.converter;

import java.io.IOException;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;
import org.springframework.web.multipart.MultipartFile;

import com.minsait.onesait.notification.quartz.dto.Attachment;

@Mapper
public interface AttachmentConverter {

	AttachmentConverter INSTANCE = Mappers.getMapper(AttachmentConverter.class);

	@Mapping(target = "fileName", expression = "java(file.getOriginalFilename())")
	@Mapping(target = "content", expression = "java(mapFileToBytes(file))")
	Attachment toAttachment(MultipartFile file);

	List<Attachment> toAttachmentList(List<MultipartFile> files);

	default byte[] mapFileToBytes(MultipartFile file) {
		try {
			return file.getBytes();
		} catch (final IOException e) {
			throw new RuntimeException("Error al leer el contenido del archivo", e);
		}
	}

}
