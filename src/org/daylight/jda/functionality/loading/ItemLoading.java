package org.daylight.jda.functionality.loading;

import java.io.File;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.daylight.jda.JdaSavesMain;
import org.daylight.jda.data.References;
import org.daylight.jda.functionality.datatypes.Data;
import org.daylight.jda.functionality.idmapping.IdManager;
import org.daylight.jda.utils.YamlOperations;
import org.daylight.jda.utils.logging.slf4j.ConsoleLoggerFactory;
import org.slf4j.Logger;

public class ItemLoading {
	protected final Logger log = ConsoleLoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
	
	protected String getKeyName() {
		return "unknown";
	}
	
	protected int getLoadingAllDelay() {
		return 9001;
	}
	
	public void loadItems(String saveId, String fromGuildId, String toGuildId, boolean createIfNeeded) {
		Data d = YamlOperations.loadYaml(abstractGetDataFile(saveId, fromGuildId));
		if(d.getKey(getKeyName()).nonNull()) {
			for(Data itemData : d.getKey(getKeyName()).getDataListValue()) {
				if(loadItem(saveId, fromGuildId, toGuildId, itemData.getKey("id").getStringValue(), createIfNeeded)) {
					try { Thread.sleep(getLoadingAllDelay()); } catch (InterruptedException e) { e.printStackTrace(); }
				}
			}
		}
	}
	
	public Data getItemDataById(String saveId, String fromGuildId, String toGuildId, String itemId) {
		Data d = YamlOperations.loadYaml(abstractGetDataFile(saveId, fromGuildId));
		if(d.getKey(getKeyName()).nonNull()) {
			for(Data itemData : d.getKey(getKeyName()).getDataListValue()) {
				if(itemData.getKey("id").getStringValue().equals(itemId)) {
					return itemData;
				}
			}
		}
		return null;
	}
	
	public boolean loadItem(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		Data itemData = getItemDataById(saveId, fromGuildId, toGuildId, itemId);
		if(itemData != null) return loadItem(saveId, fromGuildId, toGuildId, itemData, abstractGetEfficientItem(saveId, fromGuildId, toGuildId, itemData.getKey("id").getStringValue(), false), createIfNeeded);
		return false;
//		else abstractCreateItem(saveId, fromGuildId, toGuildId, itemData, itemId); // ???
	}
	
	public boolean loadItem(String saveId, String fromGuildId, String toGuildId, Data itemData, Object realItem, boolean createIfNeeded) {
		if(realItem != null) {
			return abstractEditItem(saveId, fromGuildId, toGuildId, realItem, itemData);
		} else if(createIfNeeded) {
			return abstractCreateItem(saveId, fromGuildId, toGuildId, itemData, itemData.getKey("id").getStringValue());
		}
		return false;
	}
	
	public Object abstractGetEfficientItem(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		return null;
	}
	
	public File abstractGetDataFile(String saveId, String fromGuildId) {
		return References.getGeneralServerDataMainFile(saveId, fromGuildId);
	}
	
	public boolean abstractEditItem(String saveId, String fromGuildId, String toGuildId, Object realItem, Data itemData) {
		return false;
	}
	
	public boolean abstractCreateItem(String saveId, String fromGuildId, String toGuildId, Data roleData, String oldId) {
		return false;
	}
}
