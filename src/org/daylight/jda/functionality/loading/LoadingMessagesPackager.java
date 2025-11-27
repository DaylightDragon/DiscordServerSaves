package org.daylight.jda.functionality.loading;

import java.awt.Color;
import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import org.daylight.jda.data.References;
import org.daylight.jda.functionality.datatypes.Data;
import org.daylight.jda.functionality.datatypes.StoredMessage;
import org.daylight.jda.functionality.datatypes.StoredMessage.MessageActionRow;
import org.daylight.jda.functionality.datatypes.StoredMessage.MessageReaction;
import org.daylight.jda.functionality.datatypes.StoredMessage.MessageReference;
import org.daylight.jda.functionality.datatypes.StoredMessage.MessageSticker;
import org.daylight.jda.utils.logging.slf4j.ConsoleLoggerFactory;
import org.slf4j.Logger;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.MessageType;
import net.dv8tion.jda.api.entities.Message.MentionType;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.MessageEmbed.Field;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.exceptions.ErrorResponseException;
import net.dv8tion.jda.api.requests.restaction.pagination.ReactionPaginationAction;
import net.dv8tion.jda.api.utils.FileUpload;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;

public class LoadingMessagesPackager {
	public static class EmbedWFiles {
		public EmbedBuilder embedBuilder;
		public List<FileUpload> files = new ArrayList<>();
	}
	
	private static final Logger log = ConsoleLoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
	boolean debug = false;
//	private static final int waitEveryMessages = 10;
//	private static int currentMessagesWaitingPoint = 0;
	private static Message lastMessage;
	
	private GuildMessageChannel channel;
	private boolean realAttachments = false;
	private List<EmbedBuilder> readyEmbeds = new ArrayList<>();
	private List<FileUpload> requiredFiles = new ArrayList<>();
	
	public LoadingMessagesPackager(GuildMessageChannel channel, boolean realAttachments) {
		this.channel = channel;
		this.realAttachments = realAttachments;
	}
	
	public boolean flushNeeded() {
		return flushNeeded(0, 0);
	}
	
	public boolean flushNeeded(int nextEmbeds, int nextFiles) {
//		System.out.println(readyEmbeds.size() + " " + requiredFiles.size());
		return readyEmbeds.size() + nextEmbeds >= 10 || requiredFiles.size() + nextFiles >= 10;
	}
	
	public boolean closeToCharacterLimit(int newSize) {
		int size = 0;
		for(EmbedBuilder eb : readyEmbeds) {
			MessageEmbed embed = eb.build();
			if(embed.getTitle() != null) size += embed.getTitle().length();
			if(embed.getDescription() != null) size += embed.getDescription().length();
			if(embed.getFooter() != null) size += embed.getFooter().getText().length();
			for(Field field : embed.getFields()) {
				size += field.getName().length() + field.getValue().length();
			}
		}
		size += newSize + 100;
		return size > 6000;
	}
	
	public boolean flush() {
		if(readyEmbeds.size() > 10 || requiredFiles.size() > 10) throw new IllegalArgumentException(">10 embeds or files");
		
		if(readyEmbeds.size() + requiredFiles.size() > 0) {
			MessageCreateBuilder b = new MessageCreateBuilder();
			for(EmbedBuilder eb : readyEmbeds) {
				MessageEmbed newEmbed = eb.build();
				b.addEmbeds(newEmbed);
				if(debug) {
					System.out.println(newEmbed.getTitle() + "\n" + newEmbed.getDescription());
					if(newEmbed.getImage() != null) System.out.println(newEmbed.getImage().getUrl());
				}
//				System.out.println(eb.getDescriptionBuilder().toString());
			}
			for(FileUpload fu : requiredFiles) {
				b.addFiles(fu);
				if(debug) {
					try {
						int nBytes = fu.getData().available();
						System.out.println(fu.getName() + ", " + ((float) ((float) nBytes / 1024) / 1024) + " mb");
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
			}
			readyEmbeds.clear();
			requiredFiles.clear();
			send(b);
			return true;
		}
		return false;
	}
	
	public void processMessage(StoredMessage sm, Data user, String guildIdFrom, Data dataWAttachments, String channelIdFrom, String saveId, String saveNum, String messageId) {
//		System.out.println(messageId + " " + readyEmbeds.size() + " " + requiredFiles.size());
		if(debug) System.out.println(sm.getId());
		if(flushNeeded()) flush();
		if(closeToCharacterLimit(sm.getContent().getRaw().length())) flush();
		if(!sm.getType().isSystem()) {
			List<Object> attachements = dataWAttachments.getKey("attachments").getListValue();
			List<Object> embeds = dataWAttachments.getKey("embeds").getListValue();
			List<MessageReaction> reactions = sm.getReactions();
			List<MessageSticker> stickers = sm.getStickers();
			List<MessageActionRow> actionRows = sm.getActionRows();
			
			EmbedBuilder embed = new EmbedBuilder();
			if(sm.getType().getName() != null && sm.getType().getName().equalsIgnoreCase("INLINE_REPLY") && sm.getReferencedMessage() != null) {
				embed.appendDescription("> В ответ на:\n");
				if(sm.getReferencedMessage().getContentRaw() != null) {
					embed.appendDescription("> " + getShortenedVersion(sm.getReferencedMessage().getContentRaw() + "", 50));
				} else if(sm.getReferencedMessage().getId() != null) {
					embed.appendDescription("> Сообщение с ID " + sm.getReferencedMessage().getId());
				} else {
					embed.appendDescription("> (Сообщение на найдено)");
				}
				embed.appendDescription("\n\n");
			}
			
			if(sm.getContent().getRaw() != null) embed.appendDescription(sm.getContent().getRaw());
			embed.setAuthor(
					user.getKey("authorFinalName").getStringValue() + "/" + user.getKey("authorMainName").getStringValue() + "/" + sm.getAuthorId(),
					null,
					user.getKey("storedAvatarLinks").getKey("url").getStringValue());
			embed.setUrl(References.defaultEmbedUrl + "/" + messageId);
			if(sm.getTimeCreated() != null) embed.setTimestamp(OffsetDateTime.parse(sm.getTimeCreated(), DateTimeFormatter.ISO_OFFSET_DATE_TIME));
			if(user.getKey("highestColor").nonNull()) embed.setColor(user.getKey("highestColor").getIntValue());
			if(sm.getTimeEdited() != null) {
				embed.appendDescription(" `(изменено)`");
			}
			
			if(debug) System.out.println("Adding usual main embed, empty: " + embed.isEmpty());
			readyEmbeds.add(embed);
			
			if(flushNeeded()) {
				flush();
				EmbedBuilder newEmbed = new EmbedBuilder();
				newEmbed.copyFrom(embed);
				newEmbed.setDescription(null);
				embed = newEmbed;
			}
			
			if(attachements != null) {
				for(int i = 0; i < attachements.size(); i++) {
					EmbedBuilder attachement = new EmbedBuilder();
					attachement.copyFrom(embed);
					Data attachmentData = dataWAttachments.getKey("attachments").getElem(i);
					String ext = attachmentData.getKey("attachmentFileExtension").getStringValue();
					
					File f = new File(References.getChannelAttachmentsDir(saveId, channelIdFrom), saveNum + "/" + messageId + "/" + i + ext);
					if(!f.exists()) continue;
					
					String fileName = "userAttachment_" + messageId + "_" + i + "_" + ext;
					FileUpload upl = FileUpload.fromData(f, fileName);
					if(!realAttachments) attachement.setImage("attachment://" + fileName);
					if(attachmentData.getKey("attachmentIsSpoiler").nonNull()) {
						if(attachmentData.getKey("attachmentIsSpoiler").getBooleanValue()) {
							upl = upl.asSpoiler();
						}
					}
					if(!realAttachments) {
						if(debug) System.out.println("Adding attachment as embed, empty: " + attachement.isEmpty());
						readyEmbeds.add(attachement);
					}
					requiredFiles.add(upl);
					if(flushNeeded()) flush();
				}
			}
			
			if(embeds != null) {
				for(int i = 0; i < embeds.size(); i++) {
					EmbedWFiles realEmbed = dataToEmbed(new Data(embeds.get(i)), saveId, channelIdFrom, saveNum, messageId, i);
					if(flushNeeded(1, realEmbed.files.size())) flush();
					
					if(debug) System.out.println("Adding original embed, empty: " + realEmbed.embedBuilder.isEmpty());
//					if(debug) System.out.println(embeds.get(i));
					readyEmbeds.add(realEmbed.embedBuilder);
					for(FileUpload fu : realEmbed.files) {
						requiredFiles.add(fu);
					}
					if(flushNeeded()) flush();
				}
			}
			
			if(reactions != null) {
				if(reactions.size() > 0) flush();
				for(int i = 0; i < reactions.size(); i++) {
					if(lastMessage != null) lastMessage.addReaction(Emoji.fromFormatted(reactions.get(0).getReactionCode())).queue();
				}
			}
			
			if(stickers != null) {
				if(stickers.size() > 0) flush();
				for(int stickerCounter = 0; stickerCounter < stickers.size(); stickerCounter++) {
					MessageSticker sticker = stickers.get(stickerCounter);
					EmbedBuilder stEmbed = new EmbedBuilder();
					stEmbed.copyFrom(embed);
					if(sticker.isSavebleFormat()) {
						String ext = sticker.getExtention();
						String stickerId = sticker.getId();
						File f = new File(References.getStickersDir(saveId), stickerId + ext);
						String fileName = "sticker" + messageId + "_" + stickerId + "_" + stickerCounter + ext;
						FileUpload upl = FileUpload.fromData(f, fileName);
						stEmbed.setImage("attachment://" + fileName);
						if(debug) System.out.println("Adding sticker embed, empty: " + stEmbed.isEmpty());
						readyEmbeds.add(stEmbed);
						requiredFiles.add(upl);
						if(flushNeeded()) flush();
					} else {
						stEmbed.appendDescription("Стикер \"" + sticker.getName() + "\"");
					}
				}
			}
			
//			if(actionRows != null) {
//				for(int i = 0; i < actionRows.size(); i++) {
//					MessageActionRow actionRow = actionRows.get(i);
//					
//				}
//			}
			
			if(flushNeeded()) flush();
		} else {
			EmbedBuilder mainEmbed = new EmbedBuilder();
			String userId = sm.getAuthorId();
			Data user3 = new Data(References.getUserStoredData(guildIdFrom + "").get(userId));
			mainEmbed.setAuthor("Системное сообщение", null, "https://cdn.discordapp.com/embed/avatars/1.png");
			String username = user3.getKey("authorFinalName").getStringValue();
			String messageType = sm.getType().getName();
			if(messageType.equals(MessageType.GUILD_MEMBER_JOIN.name())) {
				mainEmbed.setColor(new Color(59, 165, 92));
				mainEmbed.setDescription("**" + username + "** (" + userId + ") присоединяется к серверу.");
			} else if(messageType.equals(MessageType.GUILD_BOOST_TIER_1.name())) {
				mainEmbed.setColor(new Color(244, 127, 255));
				mainEmbed.setDescription("**" + username + "** (" + userId + ") бустит сервер! Сервер получает **1-ый уровень!**");
			} else if(messageType.equals(MessageType.GUILD_BOOST_TIER_2.name())) {
				mainEmbed.setColor(new Color(244, 127, 255));
				mainEmbed.setDescription("**" + username + "** (" + userId + ") бустит сервер! Сервер получает **2-ой уровень!**");
			} else if(messageType.equals(MessageType.GUILD_BOOST_TIER_3.name())) {
				mainEmbed.setColor(new Color(244, 127, 255));
				mainEmbed.setDescription("**" + username + "** (" + userId + ") бустит сервер! Сервер получает **3-ий уровень!**");
			} else if(messageType.equals(MessageType.GUILD_MEMBER_BOOST.name())) {
				mainEmbed.setColor(new Color(244, 127, 255));
				mainEmbed.setDescription("**" + username + "** (" + userId + ") бустит сервер!");
			} else if(messageType.equals(MessageType.CHANNEL_PINNED_ADD.name())) {
				mainEmbed.setColor(new Color(255, 255, 255));
				mainEmbed.setDescription("**" + username + "** (" + userId + ") закрепляет сообщение");
				MessageReference ref = sm.getMessageReference();
				if(ref != null) {
					if(ref.getContentRaw() != null) mainEmbed.appendDescription("\"" + getShortenedVersion(ref.getContentRaw() + "", 50) + "\"");
					else if(ref.getMessageId() != null) mainEmbed.setDescription("**" + username + "** (" + userId + ") закрепляет удалённое в данный момент сообщение с ID " + ref.getMessageId());
				}
			} else {
				mainEmbed.setDescription("Тип: **" + messageType + "**, пользователь: **" + username + "** (" + userId + ")");
			}
			if(debug) System.out.println("Adding system original message embed, empty: " + mainEmbed.isEmpty());
			readyEmbeds.add(mainEmbed);
		}
		
		// sticker, reactions, actionRows/buttons
		// system messages, boosts, etc.
		// replies
	}
	
	private static EmbedWFiles dataToEmbed(Data embed, String saveId, String channelId, String saveNum, String messageId, int embedIndex) {
		EmbedWFiles ewf = new EmbedWFiles();
		EmbedBuilder eb = new EmbedBuilder();
		
		if(embed.getKey("siteProvider").getObjectValue()!=null) {
			Data d = embed.getKey("siteProvider").getKey("embedSiteProviderUrl");
			if(d.getObjectValue()!=null && d.getStringValue().equals("https://tenor.co")) {
				String img = embed.getKey("image").getKey("embedImageUrl").getStringValue();
				if(img==null) img = embed.getKey("videoInfo").getKey("embedVideoInfoUrl").getStringValue();
				if(img==null) img = embed.getKey("thumbnail").getKey("embedThumbnailUrl").getStringValue();
				eb.setImage(img);
				
				ewf.embedBuilder = eb;
				return ewf;
			}
		}
		
		String str = embed.getKey("description").getStringValue();
		if(str!=null) eb.setDescription(str);
		str = embed.getKey("title").getStringValue();
		if(str!=null) eb.setTitle(str, embed.getKey("url").getStringValue());
		Data d = embed.getKey("embedColorRaw");
		if(d.getObjectValue()!=null) eb.setColor(d.getIntValue());
		if(embed.getKey("embedTimestamp").getObjectValue()!=null) eb.setTimestamp(OffsetDateTime.parse(embed.getKey("embedTimestamp").getStringValue(), DateTimeFormatter.ISO_OFFSET_DATE_TIME));
		d = embed.getKey("author");
		if(d.getObjectValue()!=null) {
			if(d.getKey("embedAuthorIconUrl").getObjectValue()!=null) {
				String ext = d.getKey("embedAuthorIconExtention").getStringValue();
				String fileName = "authorEmbed" + messageId + "_" + embedIndex + ext;
				ewf.files.add(FileUpload.fromData(new File(References.getChannelEmbedAuthorIconsDir(saveId, channelId), saveNum + "/" + messageId + "/" + embedIndex + ext), fileName));
				eb.setAuthor(d.getKey("embedAuthorName").getStringValue(), d.getKey("embedAuthorUrl").getStringValue(), "attachment://" + fileName);
			}
			else eb.setAuthor(d.getKey("embedAuthorName").getStringValue(), d.getKey("embedAuthorUrl").getStringValue());
		}
		if(embed.getKey("fields").getObjectValue()!=null) {
			for (Object o : embed.getKey("fields").getListValue()) {
				Data field = new Data(o);
				eb.addField(field.getKey("embedFieldName").getStringValue(), field.getKey("embedFieldValue").getStringValue(), field.getKey("embedFieldIsInline").getBooleanValue());
			}
		}
		d = embed.getKey("footer");
		if(d.getObjectValue()!=null) {
			String ext = null;
			if(d.getKey("embedFooterIconUrl").getObjectValue()!=null) {
				ext = d.getKey("embedFooterExtention").getStringValue();
				String fileName = "footerEmbed" + messageId + "_" + embedIndex + ext;
				ewf.files.add(FileUpload.fromData(new File(References.getChannelEmbedFooterIconsDir(saveId, channelId), saveNum + "/" + messageId + "/" + embedIndex + ext), fileName));
				eb.setFooter(d.getKey("embedFooterText").getStringValue(), "attachment://" + fileName);
			} else eb.setFooter(d.getKey("embedFooterText").getStringValue());
		}
		d = embed.getKey("image");
		if(d.getObjectValue()!=null) {
			String ext = d.getKey("embedImageExtention").getStringValue();
			String fileName = "imageEmbed" + messageId + "_" + embedIndex + ext;
			ewf.files.add(FileUpload.fromData(new File(References.getChannelEmbedImagesDir(saveId, channelId), saveNum + "/" + messageId + "/" + embedIndex + ext), fileName));
			eb.setImage("attachment://" + fileName);
		}
		d = embed.getKey("thumbnail");
		if(d.getObjectValue()!=null) {
			String ext = d.getKey("embedThumbnailExtention").getStringValue();
			String fileName = "thumbnailEmbed" + messageId + "_" + embedIndex + ext;
			ewf.files.add(FileUpload.fromData(new File(References.getChannelEmbedThumbnailImagesDir(saveId, channelId), saveNum + "/" + messageId + "/" + embedIndex + ext), fileName));
			eb.setThumbnail("attachment://" + fileName);
		}
		
		if(eb.isEmpty()) {
			String img = embed.getKey("image").getKey("embedImageUrl").getStringValue();
			if(img==null) img = embed.getKey("videoInfo").getKey("embedVideoInfoUrl").getStringValue();
			
			if(img != null) eb.setImage(img);
			else {
				log.warn("Failed to convert a saved embed to actual embed, saveId " + saveId + ", channelId " + channelId + ", messageId " + messageId);
				eb.setTitle("ОШИБКА ПРИ КОНВЕРТИРОВАНИИ ВЛОЖЕНИЯ С СОХРАНЕНИЯ");
			}
		}
		
		ewf.embedBuilder = eb;
		return ewf;
	}
	
	public static String getShortenedVersion(String original, int maxLength) {
		if(original.length() <= maxLength) return original;
		else return original.substring(0, maxLength+1) + "...";
	}
	
	protected void send(MessageCreateBuilder b) {
//		System.out.println("sending " + b.getEmbeds().size());
		if(!b.isEmpty()) {
//			currentMessagesWaitingPoint++;
//			if(currentMessagesWaitingPoint >= waitEveryMessages) {
//				currentMessagesWaitingPoint = 0;
				try {
					lastMessage = channel.sendMessage(b.build()).setAllowedMentions(References.noMentions).complete();
				} catch (ErrorResponseException e) {
					if(e.getErrorCode() == 520) {
						String attachmentNames = "";
						for(FileUpload att : b.getAttachments()) {
							attachmentNames += att.getName() + " ";
						}
						b.closeFiles();
						log.warn("520, Deleted attachments. Names: " + attachmentNames);
						lastMessage = channel.sendMessage(b.build()).setAllowedMentions(References.noMentions).complete();
						channel.sendMessage("Ошибка 520 в прошлом сообщении, вложения удалены").queue();
					}
				}
//			} else {
//				channel.sendMessage(b.build()).setAllowedMentions(References.noMentions).queue();
//			}
		}
	}
}
