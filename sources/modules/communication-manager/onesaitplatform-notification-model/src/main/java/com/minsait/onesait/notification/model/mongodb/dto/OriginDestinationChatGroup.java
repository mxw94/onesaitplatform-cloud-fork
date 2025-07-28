package com.minsait.onesait.notification.model.mongodb.dto;

import java.util.List;

import lombok.Data;

@Data
public class OriginDestinationChatGroup {

	private OriginDestination id;
	private List<ChatDetail> chatDetails;

	@Data
	public static class OriginDestination {
		private String origin;
		private String destination;
	}

	@Data
	public static class ChatDetail {
		private String chatId;
		private long lastMessageDate;
		private String title;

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
