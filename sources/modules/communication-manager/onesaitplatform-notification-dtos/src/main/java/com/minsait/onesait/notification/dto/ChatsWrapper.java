package com.minsait.onesait.notification.dto;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import lombok.Data;

@Data
@JsonInclude(content = Include.NON_NULL)
public class ChatsWrapper {

	private String communicator;

	private List<ChatDetails> chatsDetails;

	@Data
	public static class ChatDetails {
		private long lastMessageDate;
		private String chatId;
		private String title;
		private boolean read;
		private String state;

		public String getChatId() {
			return chatId;
		}

		public void setChatId(String chatId) {
			this.chatId = chatId;
		}

		public String getTitle() {
			return title;
		}

		public void setTitle(String title) {
			this.title = title;
		}
	}

}
