package com.minsait.onesait.notification.quartz.dto;

import java.io.Serializable;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Attachment implements Serializable {

	private static final long serialVersionUID = 1L;

	private String fileName;

	private byte[] content;

}
