package org.daylight.jda.functionality.datatypes;

import java.util.ArrayList;
import java.util.List;

public class StoredMessage {
	private String id;
	private String authorId;
	private String applicationId = null;
	private String timeCreated;
	private String timeEdited = null;
	private MessageType type = null;
	private MessageReference messageReference = null;
	private ReferencedMessage referencedMessage = null;
	private MessageContent content = null;
	private List<MessageSticker> stickers = new ArrayList<>();
	private List<MessageReaction> reactions = new ArrayList<>();
	private List<MessageActionRow> actionRows = new ArrayList<>();
	
	public static class MessageReference {
		private String messageReferenceGuildId = null;
		private String messageReferenceChannelId = null;
		private String messageReferenceMessageId = null;
		private String messageReferenceMessageContentRaw = null;
		
		public MessageReference(Data d) {
			messageReferenceGuildId = d.getKey("messageReferenceGuildId").getStringValue();
			messageReferenceChannelId = d.getKey("messageReferenceChannelId").getStringValue();
			messageReferenceMessageId = d.getKey("messageReferenceMessageId").getStringValue();
			messageReferenceMessageContentRaw = d.getKey("messageReferenceMessageContentRaw").getStringValue();
		}
		
		public String getGuildId() {
			return messageReferenceGuildId;
		}

		public String getChannelId() {
			return messageReferenceChannelId;
		}

		public String getMessageId() {
			return messageReferenceMessageId;
		}

		public String getContentRaw() {
			return messageReferenceMessageContentRaw;
		}
	}
	
	public static class ReferencedMessage {
		private String referencedMessageId = null;
		private String referencedMessageContentRaw = null;
		
		public ReferencedMessage(Data d) {
			referencedMessageId = d.getKey("referencedMessageId").getStringValue();
			referencedMessageContentRaw = d.getKey("referencedMessageContentRaw").getStringValue();
		}
		
		public String getId() {
			return referencedMessageId;
		}

		public String getContentRaw() {
			return referencedMessageContentRaw;
		}
	}
	
	public static class MessageContent {
		private String contentRaw;
		private String contentStripped;
		private String contentDisplay;
		
		public MessageContent(Data d) {
			contentRaw = d.getKey("contentRaw").getStringValue();
			contentStripped = d.getKey("contentStripped").getStringValue();
			contentDisplay = d.getKey("contentDisplay").getStringValue();
		}
		
		public String getRaw() {
			return contentRaw;
		}

		public String getStripped() {
			return contentStripped;
		}

		public String getDisplay() {
			return contentDisplay;
		}
	}
	
	public static class MessageSticker {
		private String stickerId;
		private String stickerName;
		private String stickerFormatType;
		private boolean stickerSavebleFormat;
		private String stickerIconUrl;
		private String stickerExtention;
		
		public MessageSticker(Data d) {
			stickerId = d.getKey("stickerId").getStringValue();
			stickerName = d.getKey("stickerName").getStringValue();
			stickerFormatType = d.getKey("stickerFormatType").getStringValue();
			stickerSavebleFormat = d.getKey("stickerSavebleFormat").getBooleanValue();
			stickerIconUrl = d.getKey("stickerIconUrl").getStringValue();
			stickerExtention = d.getKey("stickerExtention").getStringValue();
		}

		public String getId() {
			return stickerId;
		}

		public String getName() {
			return stickerName;
		}

		public String getFormatType() {
			return stickerFormatType;
		}

		public boolean isSavebleFormat() {
			return stickerSavebleFormat;
		}

		public String getIconUrl() {
			return stickerIconUrl;
		}

		public String getExtention() {
			return stickerExtention;
		}
	}
	
	public static class MessageReaction {
		private String reactionEmojiReactionCode;
		
		public MessageReaction(Data d) {
			reactionEmojiReactionCode = d.getKey("reactionEmojiReactionCode").getStringValue();
		}

		public String getReactionCode() {
			return reactionEmojiReactionCode;
		}
	}
	
	public static class MessageButton {
		private String label;
		private String url;
		private String emojiReactionCode = null;
		private String type;
		private String style;
		private int maxPerRow;
		
		public MessageButton(Data d) {
			label = d.getKey("label").getStringValue();
			url = d.getKey("url").getStringValue();
			emojiReactionCode = d.getKey("emojiReactionCode").getStringValue();
			type = d.getKey("type").getStringValue();
			style = d.getKey("style").getStringValue();
			maxPerRow = d.getKey("maxPerRow").getIntValue();
		}

		public String getLabel() {
			return label;
		}

		public String getUrl() {
			return url;
		}

		public String getEmojiReactionCode() {
			return emojiReactionCode;
		}

		public String getType() {
			return type;
		}

		public String getStyle() {
			return style;
		}

		public int getMaxPerRow() {
			return maxPerRow;
		}
	}
	
	public static class MessageActionRow {
		private String type;
		private List<MessageButton> buttons = new ArrayList<>();
		
		public MessageActionRow(Data d) {
			type = d.getKey("type").getStringValue();
			if(d.getKey("buttons").nonNull()) {
				for(Object o : d.getKey("buttons").getListValue()) {
					buttons.add(new MessageButton(new Data(o)));
				}
			}
		}

		public String getType() {
			return type;
		}

		public List<MessageButton> getButtons() {
			return buttons;
		}
	}
	
	public static class MessageType {
		private String name;
		private boolean isSystem = false;
		private boolean canDelete;
		
		public MessageType(Data d) {
			if(d.getKey("type").getKey("name").nonNull()) {
				name = d.getKey("type").getKey("name").getStringValue();
				isSystem = d.getKey("type").getKey("isSystem").getBooleanValue();
				canDelete = d.getKey("type").getKey("canDelete").getBooleanValue();
			} else {
				name = d.getKey("type").getStringValue();
				if(d.getKey("typeClass").nonNull()) isSystem = d.getKey("typeClass").getStringValue().equalsIgnoreCase("SystemMessage");
				canDelete = true;
			}
		}

		public String getName() {
			return name;
		}

		public boolean isSystem() {
			return isSystem;
		}

		public boolean isCanDelete() {
			return canDelete;
		}
	}
	
	public StoredMessage(Data m) {
		id = m.getKey("id").getStringValue();
		authorId = m.getKey("authorId").getStringValue();
		content = new MessageContent(m);
		applicationId = m.getKey("applicationId").getStringValue();
		timeCreated = m.getKey("timeCreated").getStringValue();
		timeEdited = m.getKey("timeEdited").getStringValue();
		type = new MessageType(m);
		if(m.getKey("referencedMessage").nonNull()) {
			referencedMessage = new ReferencedMessage(m.getKey("referencedMessage"));
		}
		if(m.getKey("messageReference").nonNull()) {
			messageReference = new MessageReference(m.getKey("messageReference"));
		}
		if(m.getKey("stickers").nonNull()) {
			for(Object o : m.getKey("stickers").getListValue()) {
				stickers.add(new MessageSticker(new Data(o)));
			}
		}
		if(m.getKey("reactions").nonNull()) {
			for(Object o : m.getKey("reactions").getListValue()) {
				reactions.add(new MessageReaction(new Data(o)));
			}
		}
		if(m.getKey("actionRows").nonNull()) {
			for(Object o : m.getKey("actionRows").getListValue()) {
				actionRows.add(new MessageActionRow(new Data(o)));
			}
		} else if(m.getKey("buttons").nonNull()) {
			Data ar = new Data();
			ar.putPair("type", "UNKNOWN");
			ar.putPair("buttons", m.getKey("buttons").getListValue());
			actionRows.add(new MessageActionRow(new Data(ar)));
		}
	}

	public String getId() {
		return id;
	}

	public String getAuthorId() {
		return authorId;
	}

	public String getApplicationId() {
		return applicationId;
	}

	public MessageType getType() {
		return type;
	}

	public String getTimeCreated() {
		return timeCreated;
	}

	public String getTimeEdited() {
		return timeEdited;
	}

	public MessageReference getMessageReference() {
		return messageReference;
	}

	public ReferencedMessage getReferencedMessage() {
		return referencedMessage;
	}

	public MessageContent getContent() {
		return content;
	}

	public List<MessageSticker> getStickers() {
		return stickers;
	}

	public List<MessageReaction> getReactions() {
		return reactions;
	}

	public List<MessageActionRow> getActionRows() {
		return actionRows;
	}
}
