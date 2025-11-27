package org.daylight.jda.functionality.loading.types;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.daylight.jda.JdaSavesMain;
import org.daylight.jda.data.References;
import org.daylight.jda.functionality.datatypes.Data;
import org.daylight.jda.functionality.idmapping.IdManager;
import org.daylight.jda.functionality.loading.ItemLoading;
import org.daylight.jda.utils.GeneralUtils;

import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.sticker.GuildSticker;
import net.dv8tion.jda.api.managers.GuildStickerManager;
import net.dv8tion.jda.api.requests.restaction.AuditableRestAction;
import net.dv8tion.jda.api.utils.FileUpload;

public class StickerLoading extends ItemLoading {
	private static StickerLoading instance = null;
	
	public static StickerLoading getInstance() {
		if(instance == null) instance = new StickerLoading();
		return instance;
	}
	
	@Override
	protected String getKeyName() {
		return "stickersInfo";
	}
	
	@Override
	public Object abstractGetEfficientItem(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		return IdManager.getEfficientSticker(saveId, fromGuildId, toGuildId, itemId, createIfNeeded);
	}
	
	@Override
	public File abstractGetDataFile(String saveId, String fromGuildId) {
		return References.getGeneralServerDataMainFile(saveId, fromGuildId);
	}
	
	@Override
	public boolean abstractEditItem(String saveId, String fromGuildId, String toGuildId, Object realItem, Data itemData) {
		return editSticker(toGuildId, (GuildSticker) realItem, itemData);
	}
	
	@Override
	public boolean abstractCreateItem(String saveId, String fromGuildId, String toGuildId, Data roleData, String oldId) {
		return createSticker(toGuildId, roleData, oldId);
	}
	
	private boolean editSticker(String toGuildId, GuildSticker realItem, Data itemData) {
		log.info("Editing sticker " + realItem.getName() + " (" + realItem.getId() + ") to the saved state of " + itemData.getKey("name").getStringValue() + " (" + itemData.getKey("id").getStringValue() + ")");
		GuildStickerManager m = realItem.getManager();
		boolean hasAChange = false;
		if(itemData.getKey("name").nonNull() && !itemData.getKey("name").getStringValue().equals(realItem.getName())) {
			m.setName(itemData.getKey("name").getStringValue());
			hasAChange = true;
		}
		if(itemData.getKey("description").nonNull() && !itemData.getKey("description").getStringValue().equals(realItem.getDescription())) {
			m.setDescription(itemData.getKey("description").getStringValue());
			hasAChange = true;
		}
		if(itemData.getKey("tags").nonNull() && itemData.getKey("tags").getListValue() != null) {
			List<String> tags = new ArrayList<>();
			for(Object o : itemData.getKey("tags").getListValue()) {
				tags.add(String.valueOf(o));
			}
			for(String s : tags) {
				if(!realItem.getTags().contains(s)) {
					hasAChange = true;
					break;
				}
			}
			if(!hasAChange) {
				for(String s : realItem.getTags()) {
					if(!tags.contains(s)) {
						hasAChange = true;
						break;
					}
				}
			}
			
			m.setTags(tags);
		}
		
		if(hasAChange) m.queue();
		else log.info("No changes at sticker " + itemData.getKey("name").getStringValue() + " (" + itemData.getKey("id").getStringValue() + ")!");
		return hasAChange;
	}
	
	private boolean createSticker(String toGuildId, Data itemData, String oldId) {
		log.info("Creating sticker from sticker " + itemData.getKey("name").getStringValue() + " (" + itemData.getKey("id").getStringValue() + ")");
		Guild guild = JdaSavesMain.jda.getGuildById(toGuildId);
		if(itemData.getKey("name").isNull()) {
			log.warn("Emoji with no name");
		}
		
		if(itemData.getKey("name").isNull() || itemData.getKey("description").isNull() || itemData.getKey("id").isNull() || itemData.getKey("tags").isNull()) {
			log.warn("Not complete data for a sticker!");
			return false;
		}
		
		List<String> tags = new ArrayList<>();
		for(Object o : itemData.getKey("tags").getListValue()) {
			tags.add(String.valueOf(o));
		}
		
		AuditableRestAction<GuildSticker> a = guild.createSticker(itemData.getKey("name").getStringValue(), itemData.getKey("description").getStringValue(), FileUpload.fromData(GeneralUtils.findFileByName(References.getStickersDir(itemData.getKey("saveId").getStringValue()), itemData.getKey("id").getStringValue())), tags);
		
		String newId = a.complete().getId();
		IdManager.updateId(toGuildId, "emojis", oldId, newId);
		return true;
	}
}
