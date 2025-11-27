package org.daylight.jda.functionality.idmapping;

import java.lang.invoke.MethodHandles;
import java.util.HashMap;
import java.util.Map;

import org.daylight.jda.JdaSavesMain;
import org.daylight.jda.data.References;
import org.daylight.jda.functionality.datatypes.Data;
import org.daylight.jda.functionality.loading.types.ChannelLoading;
import org.daylight.jda.functionality.loading.types.EmojiLoading;
import org.daylight.jda.functionality.loading.types.RoleLoading;
import org.daylight.jda.functionality.loading.types.StickerLoading;
import org.daylight.jda.utils.logging.slf4j.ConsoleLoggerFactory;
import org.slf4j.Logger;

import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.entities.emoji.RichCustomEmoji;
import net.dv8tion.jda.api.entities.sticker.GuildSticker;

public class IdManager {
	private static final Logger log = ConsoleLoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
	
	public static class IdPair {
		long originalId;
		long newId;
	}
	
	private static String lookForIdInMap(Map<String, Object> map, String itemId) {
		for(Map.Entry<String, Object> entry : map.entrySet()) {
			if(entry.getKey().equals(itemId)) return String.valueOf(entry.getValue());
		}
		return itemId;
	}
	
	private static String getEfficientIdNoCheck(String toGuildId, String type, String itemId) {
		Data d = new Data(References.getIdMappings(toGuildId));
		Map<String, Object> map;
		if(d.getKey(type).nonNull()) map = d.getKey(type).getMapValue();
		else map = new HashMap<>();
		return lookForIdInMap(map, itemId);
	}
	
	public static String getEfficientForumTagId(String toGuildId, String itemId) {
		return getEfficientIdNoCheck(toGuildId, "forumTags", itemId);
	}
	
	public static String getEfficientRoleId(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		String id = getEfficientIdNoCheck(toGuildId, "roles", itemId);
		Role role = JdaSavesMain.jda.getGuildById(toGuildId).getRoleById(id);
		if(role != null) return id;
		else if(createIfNeeded) {
			RoleLoading.getInstance().loadItem(saveId, fromGuildId, toGuildId, itemId, createIfNeeded);
			id = getEfficientIdNoCheck(toGuildId, "roles", itemId);
			if(JdaSavesMain.jda.getGuildById(toGuildId).getRoleById(id) != null) return id;
			else {
				System.out.println(itemId + " " + id);
				return null;
			}
		}
		else return null;
	}
	
//	public static Role getEfficientRole(String saveId, String fromGuildId, String toGuildId, String itemId) {
//		return getEfficientRole(saveId, fromGuildId, toGuildId, itemId, false);
//	}
	
	public static Role getEfficientRole(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		if(JdaSavesMain.jda.getGuildById(fromGuildId).getRoleById(itemId).isPublicRole()) {
			return JdaSavesMain.jda.getGuildById(toGuildId).getPublicRole();
		}
		else if(itemId.equals(JdaSavesMain.jda.getGuildById(fromGuildId).getBoostRole().getId())) {
			return JdaSavesMain.jda.getGuildById(toGuildId).getBoostRole();
		}
		else if(itemId.equals(JdaSavesMain.jda.getGuildById(fromGuildId).getBotRole().getId())) {
			return JdaSavesMain.jda.getGuildById(toGuildId).getBotRole();
		}
		if(JdaSavesMain.jda.getGuildById(fromGuildId).getRoleById(itemId).getTags().isIntegration()) return null;
		
		String id = getEfficientRoleId(saveId, fromGuildId, toGuildId, itemId, createIfNeeded);
		try {
			Role role = JdaSavesMain.jda.getGuildById(toGuildId).getRoleById(id);
			return role;
		} catch (IllegalArgumentException e) {
//			log.warn("Null new role id in getEfficientRole!");
			return null;
		}
	}
	
	public static String getEfficientChannelId(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded, boolean createLowerLevels) {
		String id = getEfficientIdNoCheck(toGuildId, "channels", itemId);
		GuildChannel channel = JdaSavesMain.jda.getGuildById(toGuildId).getChannelById(GuildChannel.class, id);
		if(channel != null) return id;
		else if(createIfNeeded) {
			ChannelLoading.getInstance().loadItem(saveId, fromGuildId, toGuildId, itemId, createIfNeeded); // lower alwasys true
			id = getEfficientIdNoCheck(toGuildId, "channels", itemId);
			return id;
		}
		else return null;
	}
	
	public static GuildChannel getEfficientChannel(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		return getEfficientChannel(saveId, fromGuildId, toGuildId, itemId, createIfNeeded, false);
	}
	
	public static GuildChannel getEfficientChannel(String saveId, String fromGuildId, String toGuildId, String itemId) {
		return getEfficientChannel(saveId, fromGuildId, toGuildId, itemId, false, false);
	}
	
	public static GuildChannel getEfficientChannel(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded, boolean createLowerLevels) {
		String id = getEfficientChannelId(saveId, fromGuildId, toGuildId, itemId, createIfNeeded, createLowerLevels);
		try {
			return JdaSavesMain.jda.getGuildById(toGuildId).getChannelById(GuildChannel.class, id);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
	
	public static String getEfficientEmojiId(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		String id = getEfficientIdNoCheck(toGuildId, "emojis", itemId);
		RichCustomEmoji emoji = JdaSavesMain.jda.getGuildById(toGuildId).getEmojiById(id);
		if(emoji != null) return id;
		else if(createIfNeeded) {
			EmojiLoading.getInstance().loadItem(saveId, fromGuildId, toGuildId, itemId, createIfNeeded);
			id = getEfficientIdNoCheck(toGuildId, "emojis", itemId);
			if(JdaSavesMain.jda.getGuildById(toGuildId).getEmojiById(id) != null) return id;
			else return null;
		}
		else return null;
	}
	
	public static RichCustomEmoji getEfficientEmoji(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		String id = getEfficientEmojiId(saveId, fromGuildId, toGuildId, itemId, createIfNeeded);
		try {
			return JdaSavesMain.jda.getGuildById(toGuildId).getEmojiById(id);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
	
	public static String getEfficientStickerId(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		String id = getEfficientIdNoCheck(toGuildId, "stickers", itemId);
		GuildSticker sticker = JdaSavesMain.jda.getGuildById(toGuildId).getStickerById(id);
		if(sticker != null) return id;
		else if(createIfNeeded) {
			StickerLoading.getInstance().loadItem(saveId, fromGuildId, toGuildId, itemId, createIfNeeded);
			id = getEfficientIdNoCheck(toGuildId, "stickers", itemId);
			if(JdaSavesMain.jda.getGuildById(toGuildId).getStickerById(id) != null) return id;
			else return null;
		}
		else return null;
	}
	
	public static GuildSticker getEfficientSticker(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		String id = getEfficientStickerId(saveId, fromGuildId, toGuildId, itemId, createIfNeeded);
		try {
			return JdaSavesMain.jda.getGuildById(toGuildId).getStickerById(id);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}
	
	@SuppressWarnings("unchecked")
	public static void updateId(String toGuildId, String type, String oldId, String newId) {
		Map<String, Object> map = (Map<String, Object>) References.getIdMappings(toGuildId).get(type);
		if(map == null) {
			map = new HashMap<>();
			References.getIdMappings(toGuildId).put(type, map);
		}
		
		for(Map.Entry<String, Object> entry : map.entrySet()) {
			if(entry.getValue().equals(oldId)) {
				map.put(entry.getKey(), newId);
				return;
			}
		}
		map.put(oldId, newId);
		References.saveMap(References.getIdMappingsFile(toGuildId), References.getIdMappings(toGuildId));
	}
}
