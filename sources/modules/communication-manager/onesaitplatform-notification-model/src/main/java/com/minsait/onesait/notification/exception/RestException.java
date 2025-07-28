package com.minsait.onesait.notification.exception;

import com.fasterxml.jackson.annotation.JsonIncludeProperties;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@JsonIncludeProperties({ "message", "status" })
public class RestException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private String message;

	private int status;

}
