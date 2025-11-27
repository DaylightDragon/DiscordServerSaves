package org.daylight.jda.functionality.loading.types;

import java.io.File;
import java.io.IOException;
import org.daylight.jda.JdaSavesMain;
import org.daylight.jda.data.References;
import org.daylight.jda.functionality.datatypes.Data;
import org.daylight.jda.functionality.idmapping.IdManager;
import org.daylight.jda.functionality.loading.ItemLoading;
import org.daylight.jda.utils.GeneralUtils;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Icon;
import net.dv8tion.jda.api.entities.emoji.RichCustomEmoji;
import net.dv8tion.jda.api.managers.CustomEmojiManager;
import net.dv8tion.jda.api.requests.restaction.AuditableRestAction;

public class EmojiLoading extends ItemLoading {
	private static EmojiLoading instance = null;
	
	public static EmojiLoading getInstance() {
		if(instance == null) instance = new EmojiLoading();
		return instance;
	}
	
	@Override
	protected String getKeyName() {
		return "emojisInfo";
	}
	
	@Override
	public Object abstractGetEfficientItem(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		return IdManager.getEfficientEmoji(saveId, fromGuildId, toGuildId, itemId, createIfNeeded);
	}
	
	@Override
	public File abstractGetDataFile(String saveId, String fromGuildId) {
		return References.getGeneralServerDataMainFile(saveId, fromGuildId);
	}
	
	@Override
	public boolean abstractEditItem(String saveId, String fromGuildId, String toGuildId, Object realItem, Data itemData) {
		return editEmoji(toGuildId, (RichCustomEmoji) realItem, itemData);
	}
	
	@Override
	public boolean abstractCreateItem(String saveId, String fromGuildId, String toGuildId, Data roleData, String oldId) {
		return createEmoji(toGuildId, roleData, oldId);
	}
	
	private boolean editEmoji(String toGuildId, RichCustomEmoji realItem, Data itemData) {
		log.info("Editing emoji " + realItem.getName() + " (" + realItem.getId() + ") to the saved state of " + itemData.getKey("name").getStringValue() + " (" + itemData.getKey("id").getStringValue() + ")");
		CustomEmojiManager m = realItem.getManager();
		boolean hasAChange = false;
		if(itemData.getKey("name").nonNull() && !itemData.getKey("name").getStringValue().equals(realItem.getName())) {
			m.setName(itemData.getKey("name").getStringValue());
			hasAChange = true;
		}
		
		if(hasAChange) m.queue();
		else log.info("No changes at emoji " + itemData.getKey("name").getStringValue() + " (" + itemData.getKey("id").getStringValue() + ")!");
		return hasAChange;
	}
	
	private boolean createEmoji(String toGuildId, Data itemData, String oldId) {
		log.info("Creating an emoji from emoji " + itemData.getKey("name").getStringValue() + " (" + itemData.getKey("id").getStringValue() + ")");
		Guild guild = JdaSavesMain.jda.getGuildById(toGuildId);
		if(itemData.getKey("name").isNull()) {
			log.warn("Emoji with no name");
		}
		
		AuditableRestAction<RichCustomEmoji> a = null;
		try {
			a = guild.createEmoji(itemData.getKey("name").getStringValue(), Icon.from(GeneralUtils.findFileByName(References.getEmojisDir(itemData.getKey("saveId").getStringValue()), itemData.getKey("id").getStringValue())));
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		String newId = a.complete().getId();
		IdManager.updateId(toGuildId, "emojis", oldId, newId);
		return true;
	}
}
