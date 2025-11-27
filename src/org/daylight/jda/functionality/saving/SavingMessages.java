package org.daylight.jda.functionality.saving;

import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.dv8tion.jda.api.components.Component;
import net.dv8tion.jda.api.components.MessageTopLevelComponent;
import net.dv8tion.jda.api.components.MessageTopLevelComponentUnion;
import net.dv8tion.jda.api.components.actionrow.ActionRow;
import net.dv8tion.jda.api.components.buttons.Button;
import org.daylight.jda.data.SavingProcess;
import org.daylight.jda.functionality.datatypes.Data;
import org.daylight.jda.utils.DataUtils;
import org.daylight.jda.utils.GeneralUtils;
import org.daylight.jda.utils.MediaDownloader;
import org.daylight.jda.utils.YamlOperations;
import org.daylight.jda.utils.logging.slf4j.ConsoleLoggerFactory;
import org.slf4j.Logger;

import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.Message.Attachment;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.MessageEmbed.Field;
import net.dv8tion.jda.api.entities.MessageHistory;
import net.dv8tion.jda.api.entities.MessageReaction;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.entities.sticker.Sticker.StickerFormat;
import net.dv8tion.jda.api.entities.sticker.StickerItem;
import net.dv8tion.jda.api.exceptions.ErrorResponseException;
//import net.dv8tion.jda.api.interactions.components.ActionRow;
//import net.dv8tion.jda.api.interactions.components.buttons.Button;
import static org.daylight.jda.data.References.*;

public class SavingMessages {
	private static final Logger log = ConsoleLoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
	public static final int maxMessagesInFile = 200; // actual: 1000
	private static final boolean printRetrievingActions = false;
	
	public static void saveRequested(GuildMessageChannel c, String guildId, String saveId, int filesSavedAlready, SavingProcess sp, boolean dontUpdateAvatars) {
		saveRequested(c, guildId, saveId, filesSavedAlready, -1, -1, sp, dontUpdateAvatars);
	}
	
	public static void saveRequested(GuildMessageChannel c, String guildId, String saveId, int filesSavedAlready, long startId, long endId, SavingProcess sp, boolean dontUpdateAvatars) {
		if(c.getLatestMessageIdLong() == 0) return;
//		if(saveChannel instanceof ThreadChannel) ((ThreadChannel) saveChannel).join().complete(); // no idea if needed btw
		if(printRetrievingActions) System.out.println("Saving: " + c.getName() + ", currently " + filesSavedAlready);
		MessageHistory history = null;
		
		if(startId!=-1) history = MessageHistory.getHistoryAfter(c, (startId-1) + "").complete();
		else history = getRelativeHistory(c, saveId, filesSavedAlready); // skipToIdAndNewer(c, prevLastId);
		
		File thisChannelFolder = getChannelMessagesDir(saveId, c.getId());
		//System.out.println("history: " + history);
		
		if(history == null) return;
		
		List<Message> currentMessages = new ArrayList<>();
		
		int outputCounter = 0;
		long delay = 1000;
		boolean forceSaveNow = false;
		List<Message> retrievedNew = history.getRetrievedHistory();
		while (true) {
			outputCounter = 0;
			if(printRetrievingActions) System.out.println("going through loop of " + retrievedNew.size() + " new retrieved messages");
			for(int i = retrievedNew.size() - 1; i >= 0; i--) {
				currentMessages.add(retrievedNew.get(i));
				if(endId!=-1) {
					if(retrievedNew.get(i).getIdLong() >= endId) {
						forceSaveNow = true;
						break;
					}
				}
			}
			
			if(printRetrievingActions) System.out.println("processing " + retrievedNew.size() + " messages");
			
			if(forceSaveNow || currentMessages.size() >= maxMessagesInFile || retrievedNew.isEmpty()) {
				if(printRetrievingActions) System.out.println("saving the messages");
				
				List<Object> currentPartData = new ArrayList<>();
				int bounds = Math.min(maxMessagesInFile, currentMessages.size());
				if(printRetrievingActions) System.out.println("going through loop of " + bounds + " iterations");
				for(int i = 0; i < bounds; i++) {
					currentPartData.add(messageToData(currentMessages.get(0), guildId, c.getId(), saveId, filesSavedAlready+1, dontUpdateAvatars));
					currentMessages.remove(0);
				}
				
				if(printRetrievingActions) System.out.println(currentPartData.size());
				if(currentPartData.size() > 0) {
					Map<String, Object> data = new HashMap<>();
					data.put("messages", currentPartData);
					filesSavedAlready++;
					try {
						thisChannelFolder.mkdirs();
						new File(thisChannelFolder, filesSavedAlready + ".messages").createNewFile();
						YamlOperations.saveYaml(data, new File(thisChannelFolder, filesSavedAlready + ".messages"));
						if(printRetrievingActions) System.out.println("saved file num " + filesSavedAlready);
						if(!sp.shouldBeRunning()) {
							log.info("Stopped");
							return;
						}
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
			}
			
//			try { Thread.sleep(delay); } catch (InterruptedException e) { e.printStackTrace(); }
			
			if(forceSaveNow || retrievedNew.isEmpty()) break;
			
//			References.saveMap(References.storedUsersDataFile, References.storedUsers);
			if(printRetrievingActions) System.out.println("retrieving new");
			retrievedNew = history.retrieveFuture(100).complete();
		}
	}
	
	private static int historyContainsId(List<Message> list, long id) {
		for(int i = list.size() - 1; i >= 0; i--) {
			if(list.get(i).getIdLong() == id) return i;
		}
		return -1;
	}
	
	private static MessageHistory skipToIdAndNewer(GuildMessageChannel c, long thatId) {
		long id = 0;
		int outputCounter = 0;
		try {
			Message m = c.retrieveMessageById(thatId).complete();
			id = thatId;
//			System.out.println("case 1");
		} catch (ErrorResponseException e) {
			MessageHistory history = MessageHistory.getHistoryFromBeginning(c).limit(100).complete();
			List<Message> retrievedNew = history.getRetrievedHistory();
			a: while (true) {
				//System.out.println("Looking for a new start: " + retrievedNew);
				for(int i = retrievedNew.size() - 1; i >= 0; i--) {
//					System.out.println("id: " + retrievedNew.get(i).getIdLong());
					if(retrievedNew.get(i).getIdLong() >= thatId) {
						id = retrievedNew.get(i).getIdLong();
//						System.out.println("case 2");
						break a;
					}
				}
				if(id == 0) return null;
//				try { Thread.sleep(1000); } catch (InterruptedException e1) {}
				if(retrievedNew.isEmpty()) return null; // MessageHistory.getHistoryAfter(c, c.getLatestMessageId()).complete();
				retrievedNew = history.retrieveFuture(100).complete();
			}
		}
		MessageHistory tempHistoryBefore = MessageHistory.getHistoryBefore(c, String.valueOf(id)).limit(1).complete();
		if(tempHistoryBefore.getRetrievedHistory().isEmpty()) {
			if(printRetrievingActions) System.out.println("from beggining");
			return MessageHistory.getHistoryFromBeginning(c).limit(100).complete();
		}
		else {
			if(printRetrievingActions) System.out.println("from the message before " + id + " (after " + tempHistoryBefore.getRetrievedHistory().get(0).getId() + ")");
			//return MessageHistory.getHistoryAfter(c, tempHistoryBefore.getRetrievedHistory().get(0).getId()).limit(100).complete();
			return MessageHistory.getHistoryAfter(c, id + "").limit(100).complete();
		}
	}
	
	@SuppressWarnings("unchecked")
	private static MessageHistory getRelativeHistory(GuildMessageChannel c, String saveId, int lastSaveNum) {
		for (int i = lastSaveNum; i >= 1; i--) {
			Map<String, Object> data = YamlOperations.legacyLoadYaml(new File(getChannelMessagesDir(saveId, c.getId()), i + ".messages"));
			List<Object> list = ((List<Object>) data.get("messages"));
			for (int j = list.size() - 1; j >= 0; j--) {
				try {
					long id = Long.parseLong((String) ((Map<String, Object>) list.get(j)).get("id"));
					c.retrieveMessageById(id);
					return MessageHistory.getHistoryAfter(c, id + "").limit(100).complete();
				} catch (ErrorResponseException e) {}
			}
			// no try catch intentionally, need to crash if this somehow happens
		}
		return MessageHistory.getHistoryFromBeginning(c).limit(100).complete();
	}
	
	public static Map<String, Object> messageToData(Message m, String guildId, String channelId, String saveId, int saveNum, boolean dontUpdateAvatars) {
		return messageToData(m, guildId, channelId, saveId, String.valueOf(saveNum), dontUpdateAvatars);
	}
	
	public static Map<String, Object> messageToData(Message m, String guildId, String channelId, String saveId, String saveNum, boolean dontUpdateAvatars) {
		Map<String, Object> message = new HashMap<>();
		
		List<Long> storedUsersThisSession = getUsersSavedThisSession(guildId);
		Map<String, Object> storedUserData = getUserStoredData(guildId);
		if(!storedUsersThisSession.contains(m.getAuthor().getIdLong())) {
			storedUserData.put(m.getAuthor().getId(), authorMemberToData (m, guildId, dontUpdateAvatars));
			storedUsersThisSession.add(m.getAuthor().getIdLong());
		}
		
		message.put("id", m.getId());
		message.put("authorId", m.getAuthor().getId());
		message.put("contentRaw", m.getContentRaw());
		message.put("contentStripped", m.getContentStripped());
		message.put("contentDisplay", m.getContentDisplay());
		if(m.getApplicationId()!=null) message.put("applicationId", m.getApplicationId());
		if(m.getType()!=null) {
			Map<String, Object> type = new HashMap<>();
			type.put("name", m.getType().name());
			type.put("isSystem", m.getType().isSystem());
			type.put("canDelete", m.getType().canDelete());
			message.put("type", type);
		}
		// get started thread or just scan for threads if gmc doesn't include that
//		if(m instanceof SystemMessage) {
//			message.put("typeClass", "SystemMessage");
//			if(m.getType()==MessageType.CHANNEL_PINNED_ADD)
//			sysMessage.get
//		}
//		if(m instanceof ReceivedMessage) message.put("typeClass", "ReceivedMessage");
//		else message.put("typeClass", "ReceivedMessage");
		message.put("timeCreated", m.getTimeCreated().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
		if(m.getTimeEdited()!=null) message.put("timeEdited", m.getTimeEdited().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
		
		if(m.getReferencedMessage()!=null) {
			Map<String, Object> referredMessage = new HashMap<>();
			referredMessage.put("referencedMessageId", m.getReferencedMessage().getIdLong());
			referredMessage.put("referencedMessageContentRaw", m.getReferencedMessage().getContentRaw());
			message.put("referencedMessage", referredMessage);
		}
		
		if(m.getMessageReference()!=null) {
			Map<String, Object> messageReference = new HashMap<>();
			messageReference.put("messageReferenceGuildId", m.getMessageReference().getGuildId());
			messageReference.put("messageReferenceChannelId", m.getMessageReference().getChannelId());
			messageReference.put("messageReferenceMessageId", m.getMessageReference().getMessageId());
			try {
				messageReference.put("messageReferenceMessageContentRaw", m.getMessageReference().getChannel().retrieveMessageById(m.getMessageReference().getMessageId()).complete().getContentRaw());
			} catch (Exception e) {}
			message.put("messageReference", messageReference);
		}
		
		List<Object> stickers = new ArrayList<>();
		for(StickerItem st : m.getStickers()) {
			boolean savebleFormat = st.getFormatType() != StickerFormat.LOTTIE && st.getFormatType() != StickerFormat.UNKNOWN;
			Map<String, Object> sticker = new HashMap<>();
			sticker.put("stickerId", st.getIdLong());
			sticker.put("stickerName", st.getName());
			sticker.put("stickerFormatType", st.getFormatType().name());
			sticker.put("stickerSavebleFormat", savebleFormat);
			sticker.put("stickerIconUrl", st.getIconUrl());
			String ext = GeneralUtils.getFileExtention(st.getIconUrl());
			sticker.put("stickerExtention", ext);
			if(savebleFormat) MediaDownloader.downloadSticker(saveId, st, ext);
			stickers.add(sticker);
		}
		if(!stickers.isEmpty()) message.put("stickers", stickers);
		
		List<Object> reactions = new ArrayList<>();
		for(MessageReaction r : m.getReactions()) {
			Map<String, Object> reaction = new HashMap<>();
			reaction.put("reactionEmojiReactionCode", r.getEmoji().getAsReactionCode());
			reaction.put("reactionEmojiCount", r.getCount()); // TODO ???
			reactions.add(reaction);
		}
		if(!reactions.isEmpty()) message.put("reactions", reactions);
		
        List<Object> actionRows = new ArrayList<>(); // TODO
        for(MessageTopLevelComponentUnion component : m.getComponents()) {
            if(component.getType() == Component.Type.ACTION_ROW) {
                ActionRow ar = component.asActionRow();
                Map<String, Object> actionRow = new HashMap<>();
                actionRow.put("type", ar.getType().name());

                List<Object> buttons = new ArrayList<>();
                for(Button b : ar.getButtons()) {
                    Map<String, Object> button = new HashMap<>();
                    button.put("label", b.getLabel());
                    button.put("url", b.getUrl());
                    if(b.getEmoji()!=null) button.put("emojiReactionCode", b.getEmoji().getAsReactionCode());
                    button.put("type", b.getType().name());
                    button.put("style", b.getStyle().name());
//				button.put("maxPerRow", b.getMaxPerRow());
                    buttons.add(button);
                }
                if(!buttons.isEmpty()) actionRow.put("buttons", buttons);
                actionRows.add(actionRow);
            }
//            if(component.getType() == Component.Type.BUTTON) {
//                Button b = component.as
//                Map<String, Object> button = new HashMap<>();
//                button.put("label", b.getLabel());
//                button.put("url", b.getUrl());
//                if(b.getEmoji()!=null) button.put("emojiReactionCode", b.getEmoji().getAsReactionCode());
//                button.put("type", b.getType().name());
//                button.put("style", b.getStyle().name());
////				button.put("maxPerRow", b.getMaxPerRow());
//                buttons.add(button);
//            }
        }
		if(!actionRows.isEmpty()) message.put("actionRows", actionRows);
		
		List<Object> embeds = new ArrayList<>();
		int j = -1;
		for(MessageEmbed emb : m.getEmbeds()) {
			j++;
			Map<String, Object> embed = new HashMap<>();
			embed.put("description", emb.getDescription());
			embed.put("title", emb.getTitle());
			embed.put("url", emb.getUrl());
			embed.put("embedColorRaw", emb.getColorRaw());
			
			if(emb.getAuthor()!=null) {
				Map<String, Object> author = new HashMap<>();
				author.put("embedAuthorIconUrl", emb.getAuthor().getIconUrl());
				author.put("embedAuthorName", emb.getAuthor().getName());
				author.put("embedAuthorProxyIconUrl", emb.getAuthor().getProxyIconUrl());
				author.put("embedAuthorUrl", emb.getAuthor().getUrl());
				author.put("embedAuthorIconExtention", MediaDownloader.downloadEmbedAuthorIcon(saveId, channelId, m.getId(), saveNum, j, emb.getAuthor()));
				
				embed.put("author", author);
			}
			
			List<Object> fields = new ArrayList<>();
			for(Field f : emb.getFields()) {
				Map<String, Object> field = new HashMap<>();
				field.put("embedFieldName", f.getName());
				field.put("embedFieldValue", f.getValue());
				field.put("embedFieldIsInline", f.isInline());
			}
			if(!fields.isEmpty()) embed.put("fields", fields);
			
			if(emb.getFooter()!=null) {
				Map<String, Object> footer = new HashMap<>();
				footer.put("embedFooterIconUrl", emb.getFooter().getIconUrl());
				footer.put("embedFooterProxyIconUrl", emb.getFooter().getProxyIconUrl());
				footer.put("embedFooterText", emb.getFooter().getText());
				footer.put("embedFooterExtention", MediaDownloader.downloadEmbedFooterIcon(saveId, channelId, m.getId(), saveNum, j, emb.getFooter()));
				
				embed.put("footer", footer);
			}
			
			if(emb.getImage()!=null) {
				Map<String, Object> image = new HashMap<>();
				image.put("embedImageUrl", emb.getImage().getUrl());
				image.put("embedImageProxyUrl", emb.getImage().getProxyUrl());
				image.put("embedImageHeight", emb.getImage().getHeight());
				image.put("embedImageWidth", emb.getImage().getWidth());
				image.put("embedImageExtention", MediaDownloader.downloadEmbedImage(saveId, channelId, m.getId(), saveNum, j, emb.getImage()));
				embed.put("image", image);
			}
			
			embed.put("embedLength", emb.getLength());
			
			if(emb.getSiteProvider()!=null) {
				Map<String, Object> siteProvider = new HashMap<>();
				siteProvider.put("embedSiteProviderName", emb.getSiteProvider().getName());
				siteProvider.put("embedSiteProviderUrl", emb.getSiteProvider().getUrl());
				
				embed.put("siteProvider", siteProvider);
			}
			
			if(emb.getThumbnail()!=null) {
				Map<String, Object> thumbnail = new HashMap<>();
				thumbnail.put("embedThumbnailProxyUrl", emb.getThumbnail().getProxyUrl());
				thumbnail.put("embedThumbnailUrl", emb.getThumbnail().getUrl());
				thumbnail.put("embedThumbnailProxyUrl", emb.getThumbnail().getProxyUrl());
				thumbnail.put("embedThumbnailHeight", emb.getThumbnail().getHeight());
				thumbnail.put("embedThumbnailWidth", emb.getThumbnail().getWidth());
				thumbnail.put("embedThumbnailExtention", MediaDownloader.downloadEmbedThumbnail(saveId, channelId, m.getId(), saveNum, j, emb.getThumbnail()));
				
				embed.put("thumbnail", thumbnail);
			}
			
			if(emb.getTimestamp()!=null) embed.put("embedTimestamp", emb.getTimestamp().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
			// load back by using OffsetDateTime.parse(dateString, DateTimeFormatter.ISO_OFFSET_DATE_TIME);
			
			embed.put("type", emb.getType().name());
			
			if(emb.getVideoInfo()!=null) {
				Map<String, Object> videoInfo = new HashMap<>();
				videoInfo.put("embedVideoInfoUrl", emb.getVideoInfo().getUrl());
				videoInfo.put("embedVideoInfoHeight", emb.getVideoInfo().getHeight());
				videoInfo.put("embedVideoInfoWidth", emb.getVideoInfo().getWidth());
				
				embed.put("videoInfo", videoInfo);
			}
			
			embeds.add(embed);
		}
		if(!embeds.isEmpty()) message.put("embeds", embeds);
		
		int aCounter = -1;
		List<Object> attachments = new ArrayList<>();
		for(Attachment a : m.getAttachments()) {
			aCounter++;
			Map<String, Object> attachment = new HashMap<>();
			attachment.put("attachmentContentType", a.getContentType());
			attachment.put("attachmentDescription", a.getDescription());
			attachment.put("attachmentFileName", a.getFileName());
			attachment.put("attachmentProxyUrl", a.getProxyUrl());
			attachment.put("attachmentUrl", a.getUrl());
			attachment.put("attachmentDuration", a.getDuration());
			attachment.put("attachmentHeight", a.getHeight());
			attachment.put("attachmentWidth", a.getWidth());
			attachment.put("attachmentIsSpoiler", a.isSpoiler());
			attachment.put("attachmentIsImage", a.isImage());
			attachment.put("attachmentIsVideo", a.isVideo());
			MediaDownloader.downloadAttachmentFile(saveId, channelId, m.getId(), saveNum, aCounter, a);
			attachment.put("attachmentSize", a.getSize());
			attachment.put("attachmentTimeCreated", a.getTimeCreated().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME));
			//download a.getWaveform() by bytes[]
			
			String ext = a.getFileExtension();
			if(ext == null) ext = "";
			else ext = "." + ext;
			attachment.put("attachmentFileExtension", ext);
			
			attachments.add(attachment);
		}
		if(!attachments.isEmpty()) message.put("attachments", attachments);
		
//		m.getActionRows()
//		m.getComponents()
//		m.getInvites()
//		m.getFlags()
//		m.getMentions()
//		m.getStartedThread()
//		m.getInteraction() somewhere to show that, for example, something was sent with the /sticker
		
//		for(LayoutComponent b : m.getComponents()) {
//			Map<String, Object> button = new HashMap<>();
//			button.put("label", b.get());
//		}
		
//		message.put("authorMainNameCurrent", m.getAuthor().getName());
//		message.put("authorGlobalNameCurrent", m.getAuthor().getGlobalName());
//		message.put("authorGlobalNameCurrent", m.getAuthor().getEffectiveName());
//		message.put("memberNicknameCurrent", m.getMember().getNickname());
//		message.put("memberEffectiveNameCurrent", m.getMember().getEffectiveName());
		
		DataUtils.removeNulls(message);
		
		return message;
	}
	
	@SuppressWarnings("unchecked")
	private static Map<String, Object> authorMemberToData(Message m, String guildId, boolean dontUpdateAvatars) {
		Map<String, Object> st = getUserStoredData(guildId);
		Map<String, Object> author = null;
		if(st.containsKey(m.getAuthor().getId())) author = (Map<String, Object>) st.get(m.getAuthor().getId()); 
		else author = new HashMap<>();
		
		author.put("authorMainName", m.getAuthor().getName());
		author.put("authorDisplayName", m.getAuthor().getEffectiveName());
		if(m.getMember()==null) author.put("authorFinalName", m.getAuthor().getEffectiveName());
		else author.put("authorFinalName", m.getMember().getEffectiveName());
		author.put("highestColor", getHightestColor(m.getMember()));
		
		Data d = null;
		if(getUserStoredData(guildId).containsKey(m.getAuthor().getId())) d = new Data(getUserStoredData(guildId).get(m.getAuthor().getId()));
		
		if(m.getMember()==null) {
			if(d==null || (d!=null && d.getKey("originalFinalAvatarLink").isNull()) || (!dontUpdateAvatars && d!=null && !d.getKey("originalFinalAvatarLink").getStringValue().equals(m.getAuthor().getEffectiveAvatarUrl()))) {
				System.out.println("1 " + m.getAuthor().getEffectiveName());
				String ext = GeneralUtils.getFileExtention(m.getAuthor().getEffectiveAvatarUrl());
				author.put("storedAvatarLinks", MediaDownloader.downloadUserAvatar(m.getAuthor().getEffectiveAvatar(), m.getAuthor().getIdLong(), "final", ext));
				author.put("originalFinalAvatarLink", m.getAuthor().getEffectiveAvatarUrl());
				author.put("authorFinalAvatarExtention", ext);
			}
		} else {
			if(d==null || (d!=null && d.getKey("originalFinalAvatarLink").isNull()) || (!dontUpdateAvatars && d!=null && !d.getKey("originalFinalAvatarLink").getStringValue().equals(m.getMember().getEffectiveAvatarUrl()))) {
				System.out.println("2 " + m.getMember().getEffectiveName() + " dont update=" + dontUpdateAvatars + " " + m.getMember().getEffectiveAvatarUrl());
				if(d!=null) System.out.println(d.getKey("originalFinalAvatarLink").getStringValue());
				String ext = GeneralUtils.getFileExtention(m.getMember().getEffectiveAvatarUrl());
				author.put("storedAvatarLinks", MediaDownloader.downloadUserAvatar(m.getMember().getEffectiveAvatar(), m.getAuthor().getIdLong(), "final", ext));
				author.put("originalFinalAvatarLink", m.getMember().getEffectiveAvatarUrl());
				author.put("authorFinalAvatarExtention", ext);
			}
			if(d==null || (d!=null && d.getKey("originalMainAvatarLink").isNull()) || (!dontUpdateAvatars && d!=null && !d.getKey("originalMainAvatarLink").getStringValue().equals(m.getAuthor().getEffectiveAvatarUrl()))) {
				if(!m.getMember().getEffectiveAvatarUrl().equals(m.getAuthor().getEffectiveAvatarUrl())) {
					System.out.println("3 " + m.getMember().getEffectiveName());
					String ext2 = GeneralUtils.getFileExtention(m.getAuthor().getEffectiveAvatarUrl());
					author.put("storedAvatarLinks", MediaDownloader.downloadUserAvatar(m.getAuthor().getEffectiveAvatar(), m.getAuthor().getIdLong(), "main", ext2));
					author.put("originalMainAvatarLink", m.getAuthor().getEffectiveAvatarUrl());
					author.put("authorMainAvatarExtention", ext2);
				}
			}
		}
		
		return author;
	}
	
	private static int getHightestColor(Member m) {
		int defaultColor = 536870911;
		
		if(m == null) return defaultColor;
		for (Role r : m.getRoles()) {
			int color = r.getColorRaw();
			if(color != defaultColor) return color;
		}
		return defaultColor;
	}
}
