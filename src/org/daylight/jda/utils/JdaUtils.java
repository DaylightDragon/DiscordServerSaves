package org.daylight.jda.utils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.function.Consumer;

import org.daylight.jda.JdaSavesMain;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.Message.MentionType;
import net.dv8tion.jda.api.entities.channel.attribute.IPermissionContainer;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.entities.channel.middleman.MessageChannel;
import net.dv8tion.jda.api.entities.sticker.GuildSticker;
import net.dv8tion.jda.api.events.interaction.command.CommandAutoCompleteInteractionEvent;
import net.dv8tion.jda.api.requests.restaction.MessageCreateAction;
import net.dv8tion.jda.internal.utils.PermissionUtil;

public class JdaUtils {
	public static boolean botHasViewAndHistoryPerms(IPermissionContainer c) {
		return PermissionUtil.checkPermission(c, c.getGuild().getMember(JdaSavesMain.jda.getSelfUser()), Permission.VIEW_CHANNEL, Permission.MESSAGE_HISTORY);
		/*return channel.getPermissionOverrides()
	    .stream()
	    .anyMatch(override -> 
	        (override.isRoleOverride() && override.getRole().getId().equals(jda.getSelfUser().getId()))
	        || (override.isMemberOverride() && override.getMember().getId().equals(jda.getSelfUser().getId()))
	    )
	    && channel.canSyncPermissions();*/
	}
	
	public static void sendPossiblyMultipleMessages(MessageChannel c, String s) {
		sendPossiblyMultipleMessages(c, s, null, null);
	}
	
	public static void sendPossiblyMultipleMessages(MessageChannel c, String s, Consumer<? super Message> afterSent) {
		sendPossiblyMultipleMessages(c, s, null, afterSent);
	}
	
	public static void sendPossiblyMultipleMessages(MessageChannel c, String s, String replyMessageId) {
		sendPossiblyMultipleMessages(c, s, replyMessageId, null);
	}
	
	public static void sendPossiblyMultipleMessages(MessageChannel c, String s, String replyMessageId, Consumer<? super Message> afterSent) {
		sendPossiblyMultipleMessages(c, s, replyMessageId, afterSent, true);
	}
	
	public static void sendPossiblyMultipleMessages(MessageChannel c, String s, String replyMessageId, Consumer<? super Message> afterSent, boolean ping) {
		if(s.length()<2000) {
			c.sendMessage(s).queue();
			return;
		}
		int maxLength = 2000;
		while(s.length() > 0) {
			int maxCur = Math.min(maxLength, s.length());
			int endIndex = maxCur;
			for (int i = maxCur - 1; i >= 0; i--) {
				if(s.charAt(i) == '\n') {
					endIndex = i + 1;
					break;
				}
			}
			String newStr = s.substring(0, endIndex);
			s = s.substring(endIndex);
			MessageCreateAction m = c.sendMessage(newStr);
			if(replyMessageId != null) {
				m.setMessageReference(replyMessageId);
//				m.setSuppressedNotifications(!ping);
			}
			if(!ping) m.setAllowedMentions(new HashSet<MentionType>());
			ExceptionHandling.executeOrPrintToChannel(null, () -> {
				if(afterSent!=null) m.queue(afterSent);
				else m.queue();
			}, null, "Произошла ошибка при отправке нескольких сообщений: (Content = " + m.getContent() + " | replyMessageId = " + replyMessageId + " | AllowedMentions = " + m.getAllowedMentions() + ")");
		}
	}
	
	public static void applyFilteredinteractionSuggestions(CommandAutoCompleteInteractionEvent e, String[] possibleOptions) {
		List<String> choices = new ArrayList<>();
		String userInput = e.getFocusedOption().getValue().replace("-", "_").replace(" ", "_");

		for (String option : possibleOptions) {
			option = option.replace("-", "_").replace(" ", "_");
		    if (option.startsWith(userInput)) {
		        choices.add(option);
		    }
		}

		for (String option : possibleOptions) {
			option = option.replace("-", "_").replace(" ", "_");
		    if (option.contains(userInput) && !option.startsWith(userInput)) {
		        choices.add(option);
		    }
		}

		e.replyChoiceStrings(choices).queue();
	}
	
	public static void applyFilteredinteractionSuggestions(CommandAutoCompleteInteractionEvent e, Collection<String> possibleOptions) {
		List<String> choices = new ArrayList<>();
		String userInput = e.getFocusedOption().getValue().replace("-", "_").replace(" ", "_");

		for (String option : possibleOptions) {
			option = option.replace("-", "_").replace(" ", "_");
		    if (option.startsWith(userInput)) {
		        choices.add(option);
		    }
		}

		for (String option : possibleOptions) {
			option = option.replace("-", "_").replace(" ", "_");
		    if (option.contains(userInput) && !option.startsWith(userInput)) {
		        choices.add(option);
		    }
		}

		e.replyChoiceStrings(choices).queue();
	}
	
	public static void applyFilteredinteractionSuggestions(CommandAutoCompleteInteractionEvent e, List<Long> possibleOptions) {
		List<Long> choices = new ArrayList<>();
		String userInput = e.getFocusedOption().getValue().replace("-", "_").replace(" ", "_");

		for (long option : possibleOptions) {
			String s = String.valueOf(option);
		    if (s.contains(userInput) && !s.startsWith(userInput)) {
		        choices.add(option);
		    }
		}

		e.replyChoiceLongs(choices).queue();
	}
	
	public static void sendASticker(GuildMessageChannel c, String referMessageId, String text, long stikerId) {
		GuildSticker st = c.getGuild().getStickerById(stikerId);
		if(st == null) { c.sendMessage("Не могу отправить стикер(").queue(); return; }
		MessageCreateAction a = c.sendStickers(st); // setSuppressEmbeds???
		if(referMessageId!=null) a.setMessageReference(referMessageId);
		if(text!=null) a.setContent(text);
		a.queue();
	}
}
