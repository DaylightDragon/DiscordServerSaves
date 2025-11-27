package org.daylight.jda.data;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.daylight.jda.JdaSavesMain;
import org.daylight.jda.utils.YamlOperations;

import net.dv8tion.jda.api.entities.Message.MentionType;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.entities.channel.middleman.StandardGuildMessageChannel;

public class References {
	public static File mainDataDir = new File("D:\\Stuff\\Development\\JDA\\ServerSaves\\Data_unkn"); // D:\\Stuff\\Development\\JDA\\ServerSaves\\Data
	private static String generalServerData = "/GeneralServerData/";
	private static String savesRelative = "/Saves/";
	private static String recoveryRelative = "/Recovery/";
	private static String channelMessagesRelative = "/ChannelMessages/";
	private static String filesRelative = "/Files/";
	private static String embedsRelative = "/Embeds/";
	private static String embedsAuthorIconsRelative = "/AuthorIcons/";
	private static String embedsFooterIconsRelative = "/FooterIcons/";
	private static String embedsImagesRelative = "/Images/";
	private static String embedsThumbnailsRelative = "/Thumbnails/";
	private static String attachmentsRelative = "/Attachments/";
	private static String otherDataRelative = "/OtherData/";
	private static String guildSpecificRelative = "/GuildSpecific/";
	private static String storedUsersDataFileRelative = "/StoredUsers.yml";
	private static String idMappingsFileRelative = "/IdMappings.yml";
//	private static String storedAvatarUrlsRelative = new File(otherDataDir, "StoredAvatarUrls.yml");
	private static String userAvatarsRelative = "/UserAvatars/";
	private static String stickersRelative = "/Stickers/";
	private static String emojisRelative = "/Emojis/";
	public static ExecutorService executorService = null;
	
	public static List<Long> ignoreChannels = new ArrayList<Long>(Arrays.asList(1132197895387500544L, 1189947149111267348L));
	public static List<SavingProcess> savingProcesses = new ArrayList<>();
	public static final HashSet<MentionType> noMentions = new HashSet<>();
	
	public static final String defaultEmbedUrl = "https://discord.com";
	
	public static SavingProcess findProcess(int id) {
		for(SavingProcess pr : savingProcesses) {
			if(pr.getId() == id) return pr;
		}
		return null;
	}
	
	public static List<Long> findProcessIdsForUser(long userId) {
		List<Long> ids = new ArrayList<>();
		for(SavingProcess pr : savingProcesses) {
			if(pr.getAuthorId() == userId) ids.add(Long.parseLong(String.valueOf(pr.getId())));
		}
		return ids;
	}
	
	public static void removeProcess(int id) {
		SavingProcess sp = findProcess(id);
		if(sp!=null) savingProcesses.remove(sp);
	}
	
	public static void init() {
		mainDataStorageChannel = JdaSavesMain.jda.getChannelById(GuildMessageChannel.class, IDs.mainDataStorageChannelId);
		restoringCurrentChannel = JdaSavesMain.jda.getChannelById(StandardGuildMessageChannel.class, IDs.restoringCurrentChannelId);
		executorService = Executors.newCachedThreadPool();
	}
	
	private static void checkSaveId(String saveId) {
		if(saveId==null || saveId.trim().equals("")) throw new IllegalArgumentException("Invalid saveId!");
	}
	
	public static File getSaveRootDir(String saveId) {
		checkSaveId(saveId);
		return new File(mainDataDir, savesRelative + saveId);
	}
	
	public static File getChannelMessagesDir(String saveId, String channelId) {
		checkSaveId(saveId);
		return new File(mainDataDir, savesRelative + saveId + channelMessagesRelative + channelId);
	}
	
	public static File getChannelFilesDir(String saveId, String channelId) {
		checkSaveId(saveId);
		return new File(mainDataDir, savesRelative + saveId + filesRelative + channelId);
	}
	
	public static File getChannelOtherDataDir() {
		return new File(mainDataDir, otherDataRelative);
	}
	
	public static File getGeneralServerDataDir(String saveId, String guildId) {
		checkSaveId(saveId);
		return new File(mainDataDir, savesRelative + saveId + generalServerData + guildId);
	}
	
	public static File getGeneralServerDataMainFile(String saveId, String fromGuildId) {
		return new File(References.getGeneralServerDataDir(saveId, fromGuildId), "generalData.yml");
	}
	
	public static File getGeneralServerDataMemberRolesFile(String saveId, String fromGuildId) {
		return new File(References.getGeneralServerDataDir(saveId, fromGuildId), "memberRoles.yml");
	}
	
	public static File getChannelEmbedsDir(String saveId, String channelId) {
		checkSaveId(saveId);
		return new File(mainDataDir, savesRelative + saveId + filesRelative + embedsRelative + channelId);
	}
	
	public static File getChannelEmbedAuthorIconsDir(String saveId, String channelId) {
		checkSaveId(saveId);
		return new File(mainDataDir, savesRelative + saveId + filesRelative + embedsRelative + embedsAuthorIconsRelative + channelId);
	}
	
	public static File getChannelEmbedFooterIconsDir(String saveId, String channelId) {
		checkSaveId(saveId);
		return new File(mainDataDir, savesRelative + saveId + filesRelative + embedsRelative + embedsFooterIconsRelative + channelId);
	}
	
	public static File getChannelEmbedImagesDir(String saveId, String channelId) {
		checkSaveId(saveId);
		return new File(mainDataDir, savesRelative + saveId + filesRelative + embedsRelative + embedsImagesRelative + channelId);
	}
	
	public static File getChannelEmbedThumbnailImagesDir(String saveId, String channelId) {
		checkSaveId(saveId);
		return new File(mainDataDir, savesRelative + saveId + filesRelative + embedsRelative + embedsThumbnailsRelative + channelId);
	}
	
	public static File getChannelAttachmentsDir(String saveId, String channelId) {
		checkSaveId(saveId);
		return new File(mainDataDir, savesRelative + saveId + filesRelative + attachmentsRelative + channelId);
	}
	
	public static File getStickersDir(String saveId) {
		checkSaveId(saveId);
		return new File(mainDataDir, savesRelative + saveId + filesRelative + stickersRelative);
	}
	
	public static File getEmojisDir(String saveId) {
		checkSaveId(saveId);
		return new File(mainDataDir, savesRelative + saveId + filesRelative + emojisRelative);
	}
	
	public static File getUserAvatarsDir() {
		return new File(mainDataDir, otherDataRelative + userAvatarsRelative);
	}
	
	public static List<String> getAvaliableSaveIds() {
		List<String> saveIds = new ArrayList<>();
		for(File f : new File(mainDataDir, savesRelative).listFiles()) {
			if(f.isDirectory()) {
				saveIds.add(f.getName());
			}
		}
		return saveIds;
	}
	
	public static List<String> getAvaliableGuildsInSave(String saveId) {
		List<String> saveIds = new ArrayList<>();
		for(File f : new File(mainDataDir, savesRelative + saveId + generalServerData).listFiles()) {
			if(f.isDirectory()) {
				saveIds.add(f.getName());
			}
		}
		return saveIds;
	}
	
	public static File getUserStoredDataFile(String guildId) {
		checkSaveId(guildId);
		File f = new File(mainDataDir, otherDataRelative + guildSpecificRelative + guildId + storedUsersDataFileRelative);
		f.getParentFile().mkdirs();
		try {
			f.createNewFile();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return f;
	}
	
	public static File getIdMappingsFile(String guildId) {
		checkSaveId(guildId);
		File f = new File(mainDataDir, recoveryRelative + guildSpecificRelative + guildId + idMappingsFileRelative);
		f.getParentFile().mkdirs();
		try {
			f.createNewFile();
		} catch (IOException e) {
			e.printStackTrace();
		}
		return f;
	}
	
	public static GuildMessageChannel mainDataStorageChannel = null;
	public static StandardGuildMessageChannel restoringCurrentChannel = null;
	
//	public static Map<String, Object> storedUsers = new HashMap<>();
//	public static Map<String, Object> storedAvatarUrls;
	
	public static String mainWebhookName = "savingChannelsWebhook";
	
	public static volatile boolean currentlySaving = false;
	
	private static Map<String, List<Long>> storedUsersThisSession = new HashMap<>();
	private static Map<String, Map<String, Object>> storedUsersData = new HashMap<>();
	private static Map<String, Map<String, Object>> idMappings = new HashMap<>();
	
	public static Map<String, Object> getUserStoredData(String guildId) {
		return getUserStoredData(guildId, false);
	}
	
	public static Map<String, Object> getUserStoredData(String guildId, boolean forceRefresh) {
		if(!forceRefresh && storedUsersData.containsKey(guildId)) return storedUsersData.get(guildId);
		Map<String, Object> map = YamlOperations.legacyLoadYaml(getUserStoredDataFile(guildId));
		if(map == null) map = new HashMap<>();
		storedUsersData.put(guildId, map);
		return map;
	}
	
	public static List<Long> getUsersSavedThisSession(String guildId) {
		if(storedUsersThisSession.containsKey(guildId)) return storedUsersThisSession.get(guildId);
		List<Long> list = new ArrayList<>();
		storedUsersThisSession.put(guildId, list);
		return list;
	}
	
	public static Map<String, Object> getIdMappings(String toGuildId) {
		if(idMappings.containsKey(toGuildId)) return idMappings.get(toGuildId);
		Map<String, Object> map = YamlOperations.legacyLoadYaml(getIdMappingsFile(toGuildId));
		if(map == null) map = new HashMap<>();
		idMappings.put(toGuildId, map);
		System.out.println(map);
		return map;
	}
	
//	private static void loadMap(File f, Map<String, Object> map) {
//		if(f.exists()) map = YamlOperations.loadYaml(f);
//	}
	
	public static void saveMap(File f, Map<String, Object> map) {
		try {
			f.createNewFile();
			YamlOperations.saveYaml(map, f);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
