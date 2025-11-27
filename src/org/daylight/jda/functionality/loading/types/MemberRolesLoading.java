package org.daylight.jda.functionality.loading.types;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.daylight.jda.JdaSavesMain;
import org.daylight.jda.data.References;
import org.daylight.jda.functionality.datatypes.Data;
import org.daylight.jda.functionality.idmapping.IdManager;
import org.daylight.jda.functionality.loading.ItemLoading;
import org.daylight.jda.utils.YamlOperations;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.managers.RoleManager;
import net.dv8tion.jda.api.requests.restaction.AuditableRestAction;
import net.dv8tion.jda.api.requests.restaction.RoleAction;
import net.dv8tion.jda.api.requests.restaction.order.RoleOrderAction;

public class MemberRolesLoading extends ItemLoading {
	private static MemberRolesLoading instance = null;
	
	public static MemberRolesLoading getInstance() {
		if(instance == null) instance = new MemberRolesLoading();
		return instance;
	}
	
	@Override
	protected String getKeyName() {
		return "memberRoleIds";
	}
	
	protected int getLoadingAllDelay() {
		return 1000;
	}
	
//	@Override
//	public void loadItems(String saveId, String fromGuildId, String toGuildId) {
//		Data d = YamlOperations.loadYaml(abstractGetDataFile(saveId, fromGuildId));
//		if(d.getKey(getKeyName()).nonNull()) {
//			for(Entry<String, Object> itemData : d.getKey(getKeyName()).getMapValue().entrySet()) {
//				loadItem(saveId, fromGuildId, toGuildId, itemData.getKey());
//				try { Thread.sleep(getLoadingAllDelay()); } catch (InterruptedException e) { e.printStackTrace(); }
//			}
//		}
//	}
//	
//	@Override
//	public Data getItemDataById(String saveId, String fromGuildId, String toGuildId, String itemId) {
//		Data d = YamlOperations.loadYaml(abstractGetDataFile(saveId, fromGuildId));
//		if(d.getKey(getKeyName()).nonNull()) {
//			for(Entry<String, Object> itemData : d.getKey(getKeyName()).getMapValue().entrySet()) {
//				if(itemId.equals(itemData.getKey())) {
//					return new Data(itemData.getValue());
//				}
//			}
//		}
//		return null;
//	}
	
	@Override
	public Object abstractGetEfficientItem(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		return JdaSavesMain.jda.getGuildById(toGuildId).getMemberById(itemId);
	}
	
	@Override
	public File abstractGetDataFile(String saveId, String fromGuildId) {
		return References.getGeneralServerDataMemberRolesFile(saveId, fromGuildId);
	}
	
	@Override
	public boolean abstractEditItem(String saveId, String fromGuildId, String toGuildId, Object realItem, Data itemData) {
		return editMember(saveId, fromGuildId, toGuildId, (Member) realItem, itemData);
	}
	
	@Override
	public boolean abstractCreateItem(String saveId, String fromGuildId, String toGuildId, Data roleData, String oldId) {
		return false;
	}
	
	private boolean editMember(String saveId, String fromGuildId, String toGuildId, Member realItem, Data itemData) {
		if(realItem == null) return false;
		log.info("Editing member roles: " + realItem.getEffectiveName());
		boolean hasAChange = false;
		
		List<Role> roles = new ArrayList<>();
		for(Object o : itemData.getKey("roles").getListValue()) {
			Role r = IdManager.getEfficientRole(saveId, fromGuildId, toGuildId, String.valueOf(o), true);
			if(r != null) roles.add(r);
		}
		
		for(Role r : realItem.getRoles()) {
			if(!roles.contains(r)) {
				hasAChange = true;
				break;
			}
		}
		if(!hasAChange) {
			for(Role r : roles) {
				if(!realItem.getRoles().contains(r)) {
					hasAChange = true;
					break;
				}
			}
		}
		
		if(hasAChange) {
			realItem.getGuild().modifyMemberRoles(realItem, roles).queue();
		}
		else log.info("No changes at member " + realItem.getEffectiveName());
		return hasAChange;
	}
}
