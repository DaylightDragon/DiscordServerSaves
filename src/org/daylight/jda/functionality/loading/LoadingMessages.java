package org.daylight.jda.functionality.loading;

import static org.daylight.jda.data.References.*;

import java.awt.Color;
import java.io.File;
import java.lang.invoke.MethodHandles;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ScheduledExecutorService;

import org.daylight.jda.data.References;
import org.daylight.jda.functionality.ChannelsManager;
import org.daylight.jda.functionality.datatypes.Data;
import org.daylight.jda.functionality.datatypes.StoredMessage;
import org.daylight.jda.utils.GeneralUtils;
import org.daylight.jda.utils.YamlOperations;
import org.daylight.jda.utils.logging.slf4j.ConsoleLoggerFactory;
import org.slf4j.Logger;

import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Icon;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.Message.MentionType;
import net.dv8tion.jda.api.entities.MessageEmbed;
import net.dv8tion.jda.api.entities.MessageHistory;
import net.dv8tion.jda.api.entities.MessageType;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.concrete.Category;
import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.concrete.ThreadChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.entities.channel.middleman.StandardGuildMessageChannel;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.entities.sticker.StickerSnowflake;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.exceptions.ErrorResponseException;
//import net.dv8tion.jda.api.interactions.components.ActionRow;
//import net.dv8tion.jda.api.interactions.components.LayoutComponent;
import net.dv8tion.jda.api.utils.FileUpload;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;
import net.dv8tion.jda.api.utils.messages.MessageCreateData;

public class LoadingMessages {
	private static final Logger log = ConsoleLoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
	
	private static final int maxEmbeds = 10;
	private static final int maxAttachments = 10;
	private static DateTimeFormatter messageTimespampsFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
	private static final int waitEveryMessages = 10;
	private static int currentMessagesWaitingPoint = 0;
	private static final boolean printActions = true;
	
	private static void send(MessageCreateBuilder b, GuildMessageChannel c) {
		if(!b.isEmpty()) {
			currentMessagesWaitingPoint++;
			if(currentMessagesWaitingPoint >= waitEveryMessages) {
				currentMessagesWaitingPoint = 0;
				if(printActions) log.info("Sending a stored message and waiting");
				c.sendMessage(b.build()).setAllowedMentions(new HashSet<MentionType>()).complete();
			} else {
				if(printActions) log.info("Sending a stored message to the queue");
				c.sendMessage(b.build()).setAllowedMentions(new HashSet<MentionType>()).queue();
			}
		}
	}
	
	public static void loadChannel(String guildIdFrom, String idFrom, Guild gTo, Category category, String saveId) {
		GuildMessageChannel channel = gTo.createTextChannel(idFrom + "", category).complete();
		loadChannel(guildIdFrom, idFrom, channel, saveId);
	}	
	
	public static void loadChannel(String guildIdFrom, String channelIdFrom, GuildMessageChannel to, String saveId) {
		if(!getChannelMessagesDir(saveId, channelIdFrom + "").exists()) {
			log.warn(channelIdFrom + " hasn't been saved and can't be loaded!");
			return;
		}
		log.info("Loading " + channelIdFrom + " to " + to.getId());
		LoadingMessagesPackager packager = new LoadingMessagesPackager(to, false);
		int lastSaveNum = ChannelsManager.getLastSaveNumber(saveId, channelIdFrom);
		for (int saveNum = 1; saveNum <= lastSaveNum; saveNum++) {
			Data fullData = new Data(YamlOperations.legacyLoadYaml(new File(getChannelMessagesDir(saveId, channelIdFrom), saveNum + ".messages")));
			List<Object> allMessagesList = fullData.getKey("messages").getListValue();
			for (int jForMessagesList = 0; jForMessagesList < allMessagesList.size(); jForMessagesList++) {
				Data data = new Data(allMessagesList.get(jForMessagesList));
				StoredMessage sm = new StoredMessage(data);
				Data user = new Data(References.getUserStoredData(guildIdFrom).get(sm.getAuthorId()));
				packager.processMessage(sm, user, guildIdFrom, data, channelIdFrom, saveId, String.valueOf(saveNum), data.getKey("id").getStringValue());
			}
		}
	}
	
	private static void printMessageDataTest(MessageReceivedEvent e, Message m) {
		e.getChannel().sendMessage("Author names: \"" + m.getAuthor().getName() + "\" \"" + m.getAuthor().getGlobalName() + "\" \"" + m.getAuthor().getEffectiveName() + "\"").queue();
		e.getChannel().sendMessage("Author avatars: " + m.getAuthor().getAvatarUrl() + " " + m.getAuthor().getEffectiveAvatarUrl()).queue();
		if(m.getMember()!=null) {
			e.getChannel().sendMessage("Member names: \"" + m.getMember().getNickname() + "\" \"" + m.getMember().getEffectiveName() + "\"").queue();
			e.getChannel().sendMessage("Member avatars: " + m.getMember().getAvatarUrl() + " " + m.getMember().getEffectiveAvatarUrl()).queue();
		} else e.getChannel().sendMessage("null member").queue();
	}
	
	public static int countChannelMessages(String guildIdFrom, String channelIdFrom, String saveId) {
		if(!getChannelMessagesDir(saveId, channelIdFrom + "").exists()) {
			log.warn(channelIdFrom + " hasn't been saved and can't be counted!");
			return 0;
		}
		int counter = 0;
		log.info("Counting messages in " + channelIdFrom);
		int lastSaveNum = ChannelsManager.getLastSaveNumber(saveId, channelIdFrom);
		for (int saveNum = 1; saveNum <= lastSaveNum; saveNum++) {
			Data fullData = new Data(YamlOperations.legacyLoadYaml(new File(getChannelMessagesDir(saveId, channelIdFrom), saveNum + ".messages")));
			counter += fullData.getKey("messages").getListValue().size();
		}
		return counter;
	}
	
	public static void test(MessageReceivedEvent e) { // MessageCreateData
		printMessageDataTest(e, MessageHistory.getHistoryAround(e.getJDA().getTextChannelById(1040201229042720814L), "1093535581436379186").complete().getMessageById(1093535581436379186L));
		printMessageDataTest(e, MessageHistory.getHistoryAround(e.getJDA().getTextChannelById(1040201229042720814L), "1130725440437358682").complete().getMessageById(1130725440437358682L));
		printMessageDataTest(e, MessageHistory.getHistoryAround(e.getJDA().getTextChannelById(1040201229042720816L), "1128270468785373204").complete().getMessageById(1128270468785373204L));
		
		
		// check for members what is global name
		
		// message 1093535581436379186, user 788260133288542248, channel 1040201229042720814
//		WebhookInstance.testSend();
		if(true) return;
		
		MessageCreateBuilder b = new MessageCreateBuilder();
		String mention = e.getMember().getAsMention();
		
		EmbedBuilder eb = new EmbedBuilder();
//			Icon authorIcon = net.dv8tion.jda.api.entities.Icon.from(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\tests\\img.webp"));
		
		eb.setAuthor(e.getMember().getEffectiveName() + "/" + e.getMember().getUser().getName(), null, "attachment://author.webp");
//			eb.setTitle("Сообщение");
		eb.setImage("attachment://image.webp");
		eb.setDescription(mention + "\n\n>>> Уву-сообщение");
		//eb.setDescription("От " + mention);
//			eb.addField("Сообщение", "Уву-сообщение", false);
//			eb.addField("Системное сообщение", "", false);
		
		b.addEmbeds(eb.build());
		b.setAllowedMentions(new HashSet<MentionType>());
		e.getChannel().sendMessage(b.addFiles(FileUpload.fromData(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\tests\\img.webp"), "author.webp"), FileUpload.fromData(new File("C:\\Users\\andpo\\Desktop\\SummerCode\\tests\\img.webp"), "image.webp")).build()).queue();
	}
}
