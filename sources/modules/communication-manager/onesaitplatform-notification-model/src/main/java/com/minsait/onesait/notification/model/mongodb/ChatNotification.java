package com.minsait.onesait.notification.model.mongodb;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(value = Include.NON_NULL)
@EqualsAndHashCode(callSuper = false)
public class ChatNotification extends Notification {

	public enum ChatState {
		OPEN, CLOSED
	}

	private String chatId;

	private String destination;

	private ChatState chatState = ChatState.OPEN;

}
