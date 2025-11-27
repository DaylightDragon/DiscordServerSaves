package org.daylight.jda.functionality;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.attribute.IThreadContainer;
import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel;
import net.dv8tion.jda.api.entities.channel.concrete.ThreadChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.entities.channel.unions.MessageChannelUnion;
import net.dv8tion.jda.api.exceptions.ErrorResponseException;
import net.dv8tion.jda.api.exceptions.InsufficientPermissionException;
import static org.daylight.jda.data.References.*;

import java.io.File;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.daylight.jda.data.References;
import org.daylight.jda.data.SavingProcess;
import org.daylight.jda.functionality.saving.GuildInfoSaving;
import org.daylight.jda.functionality.saving.SavingMessages;
import org.daylight.jda.utils.YamlOperations;
import org.daylight.jda.utils.logging.slf4j.ConsoleLoggerFactory;
import org.slf4j.Logger;

public class ChannelsManager {
	private static final Logger log = ConsoleLoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
	
	public static void save(Guild g, String saveId, MessageBuffer replyTo, SavingProcess sp, boolean dontUpdateAvatars) {
		References.saveMap(References.getGeneralServerDataMainFile(saveId, g.getId()), GuildInfoSaving.allGuildDataToMap(g, saveId, true).getMapValue());
		References.saveMap(References.getGeneralServerDataMemberRolesFile(saveId, g.getId()), GuildInfoSaving.allMemberRolesToData(g).getMapValue());
		getUserStoredData(g.getId(), true);
		getUsersSavedThisSession(g.getId()); //.clear();
		for(GuildChannel channel : g.getChannels()) {
			if(!ignoreChannels.contains(channel.getIdLong())) {
//				if(channel.getIdLong() == 1105988534017462284L) {
					saveSingleChannel(g, saveId, replyTo, channel, sp, dontUpdateAvatars, false);
					if(!sp.shouldBeRunning()) {
						replyTo.sendMessage("Процесс был остановлен на чате " + channel.getAsMention());
						removeProcess(sp.getId());
						return;
					}
//				}
			}
		}
		
		replyTo.sendMessage("Подготовка списка веток...");
		List<Long> threadIds = new ArrayList<>();
		List<ThreadChannel> threads = new ArrayList<>();
		getAllPossibleThreads(g, threadIds, threads);
		replyTo.sendMessage("Подготовка завершена!");
		
		for(ThreadChannel channel : threads) {
			saveSingleChannel(g, saveId, replyTo, channel, sp, dontUpdateAvatars, false);
			if(!sp.shouldBeRunning()) {
				replyTo.sendMessage("Процесс был остановлен на ветке " + channel.getAsMention());
				removeProcess(sp.getId());
				return;
			}
		}
		log.info("Сервер успешно сохранён!");
//		replyTo.sendMessage("Сервер успешно сохранён!").queue();
	}
	
	public static void getAllPossibleThreads(Guild g, List<Long> threadIds, List<ThreadChannel> threads) {
		for(ThreadChannel thr : g.getThreadChannels()) {
			addTheradToList(threadIds, threads, thr);
		}
		try {
			for(GuildChannel channel : g.getChannels()) {
				if(channel instanceof IThreadContainer) {
					try {
						for(ThreadChannel thr : ((IThreadContainer) channel).retrieveArchivedPublicThreadChannels().complete()) {
							addTheradToList(threadIds, threads, thr);
						}
					} catch (ErrorResponseException e) {}
					try {
						for(ThreadChannel thr : ((IThreadContainer) channel).retrieveArchivedPrivateThreadChannels().complete()) {
							addTheradToList(threadIds, threads, thr);
						}
					} catch (ErrorResponseException e) {}
					try {
						for(ThreadChannel thr : ((IThreadContainer) channel).retrieveArchivedPrivateJoinedThreadChannels().complete()) {
							addTheradToList(threadIds, threads, thr);
						}
					} catch (ErrorResponseException e) {}
				}
			}
		} catch (InsufficientPermissionException e) {
			log.warn("Недостаточно прав для просмотра архивированных веток!");
		}
	}
	
	private static void addTheradToList(List<Long> threadIds, List<ThreadChannel> threads, ThreadChannel thr) {
		if(!threadIds.contains(thr.getIdLong()) && !ignoreChannels.contains(thr.getIdLong())) {
			threadIds.add(thr.getIdLong());
			threads.add(thr);
		}
	}
	
	private static void saveSingleChannel(Guild g, String saveId, MessageBuffer replyTo, GuildChannel channel, SavingProcess sp, boolean dontUpdateAvatars, boolean announceReady) {
		//System.out.println(channel.getName() + " " + channel.getClass().getName() + (channel instanceof GuildMessageChannel));
		if(channel instanceof MessageChannelUnion) {
			log.info("Сохраняется " + channel.getName());
			replyTo.sendMessage("Сохраняется канал " + channel.getAsMention() + " (" + channel.getName() + ")...");
//			GuildMessageChannel gmc = ((GuildMessageChannel) channel);
			try {
				int lastSaveNumber = getLastSaveNumber(saveId, channel.getIdLong());
				SavingMessages.saveRequested((GuildMessageChannel) channel, g.getId(), saveId, lastSaveNumber, sp, dontUpdateAvatars);
				if(!sp.shouldBeRunning()) {
					return;
				}
				log.info("Сохранён канал " + channel.getName());
				if(announceReady) replyTo.sendMessage("Сохранён канал " + channel.getAsMention());
			} catch (InsufficientPermissionException e) {
				log.info("Нет доступа к каналу " + channel.getName());
				replyTo.sendMessage("Нет доступа к каналу " + channel.getAsMention() + "!");
			}
			References.saveMap(References.getUserStoredDataFile(g.getId()), References.getUserStoredData(g.getId()));
		}
	}
	
	public static void save(GuildChannel c, String guildId, String saveId, SavingProcess sp, boolean updateExistingAvatars) {
		save(c, guildId, saveId, -1, -1, sp, updateExistingAvatars);
	}
	
	public static void save(GuildChannel c, String guildId, String saveId, long startId, long endId, SavingProcess sp, boolean dontUpdateAvatars) {
		References.currentlySaving = true;
		getUserStoredData(guildId, true);
		getUsersSavedThisSession(guildId); //.clear();
		int lastSaveNumber = getLastSaveNumber(saveId, c.getIdLong());
        if(c instanceof GuildMessageChannel guildMessageChannel) {
            SavingMessages.saveRequested(guildMessageChannel, guildId, saveId, lastSaveNumber, startId, endId, sp, dontUpdateAvatars);
            References.saveMap(References.getUserStoredDataFile(guildId), References.getUserStoredData(guildId));
        } else if(c instanceof ForumChannel forumChannel) {
            for(ThreadChannel threadChannel : forumChannel.getThreadChannels()) {
                save(threadChannel, guildId, saveId, startId, endId, sp, dontUpdateAvatars);
            }
        }
		log.info("Completed saving!");
		References.currentlySaving = false;
	}
	
	public static int getLastSaveNumber(String saveId, long id) {
		return getLastSaveNumber(saveId, id + "");
	}
	
	public static int getLastSaveNumber(String saveId, String channelId) {
		File folder = getChannelMessagesDir(saveId, channelId);
		if(!folder.exists()) return 0;
		
		int num = 1;
		while (true) {
			if(!(new File(folder, num + ".messages").exists())) return num-1;
			num++;
		}
	}
	
	@SuppressWarnings("unchecked")
	public static long getLastIdInSaves(GuildMessageChannel c, String saveId, int saveNum) {
		File file = new File(getChannelMessagesDir(saveId, c.getId()), saveNum + ".messages");
		if(!file.exists()) return -1;
		
		Map<String, Object> data = YamlOperations.legacyLoadYaml(file);
		try {
			List<Object> list = ((List<Object>) data.get("messages"));
			//if(list.size() == 0) return -2;
			return Long.parseLong((String) ((Map<String, Object>) list.get(list.size() - 1)).get("id"));
		} catch (Throwable e) {
			e.printStackTrace();
			return -1;
		}
	}
}
