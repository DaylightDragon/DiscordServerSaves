package org.daylight.jda.functionality.loading.types;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.daylight.jda.JdaSavesMain;
import org.daylight.jda.data.References;
import org.daylight.jda.functionality.datatypes.Data;
import org.daylight.jda.functionality.idmapping.IdManager;
import org.daylight.jda.functionality.loading.ItemLoading;
import org.daylight.jda.utils.YamlOperations;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.managers.RoleManager;
import net.dv8tion.jda.api.requests.restaction.RoleAction;
import net.dv8tion.jda.api.requests.restaction.order.RoleOrderAction;

public class RoleLoading extends ItemLoading {
	private static RoleLoading instance = null;
	
	public static RoleLoading getInstance() {
		if(instance == null) instance = new RoleLoading();
		return instance;
	}
	
	@Override
	protected String getKeyName() {
		return "rolesInfo";
	}
	
	protected int getLoadingAllDelay() {
		return 4501;
	}
	
	@Override
	public Object abstractGetEfficientItem(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		return IdManager.getEfficientRole(saveId, fromGuildId, toGuildId, itemId, createIfNeeded);
	}
	
	@Override
	public File abstractGetDataFile(String saveId, String fromGuildId) {
		return References.getGeneralServerDataMainFile(saveId, fromGuildId);
	}
	
	@Override
	public boolean abstractEditItem(String saveId, String fromGuildId, String toGuildId, Object realItem, Data itemData) {
		return editRole(toGuildId, (Role) realItem, itemData);
	}
	
	@Override
	public boolean abstractCreateItem(String saveId, String fromGuildId, String toGuildId, Data roleData, String oldId) {
		return createRole(toGuildId, roleData, oldId);
	}
	
	public void sortRoles(String saveId, String fromGuildId, String toGuildId, boolean createIfNeeded) {
		Data d = YamlOperations.loadYaml(abstractGetDataFile(saveId, fromGuildId));
		Guild g = JdaSavesMain.jda.getGuildById(toGuildId);
		Map<Integer, Role> rolesMap = new HashMap<>();
		if(d.getKey(getKeyName()).nonNull()) {
			for(Data itemData : d.getKey(getKeyName()).getDataListValue()) {
				int pos = itemData.getKey("position").getIntValue();
				rolesMap.put(pos, IdManager.getEfficientRole(saveId, fromGuildId, toGuildId, itemData.getKey("id").getStringValue(), createIfNeeded));
			}
		}
		List<Integer> keys = new ArrayList<>(rolesMap.keySet());
		Collections.sort(keys);
//		Collections.reverse(keys);
		for(int key : keys) {
			Role role = rolesMap.get(key);
			if(role != null && !role.getId().equals(g.getBotRole().getId())) {
				if(key != -1) {
					try {
						System.out.println(role.getName());
						if(role.getPosition() != key) {
//							g.modifyRolePositions(true).selectPosition(role).moveTo(key).queue();
							g.modifyRolePositions().selectPosition(role).moveBelow(g.getBotRole()).queue();
							try { Thread.sleep(getLoadingAllDelay()); } catch (InterruptedException e) { e.printStackTrace(); }
						}
					} catch (IllegalStateException e) {
						log.warn(e.getMessage());
					}
				}
				loadItem(saveId, fromGuildId, toGuildId, role.getId(), createIfNeeded);
			}
		}
	}
	
	private boolean editRole(String toGuildId, Role realRole, Data roleData) {
		log.info("Editing role " + realRole.getName() + " (" + realRole.getId() + ") to the saved state of " + roleData.getKey("name").getStringValue() + " (" + roleData.getKey("id").getStringValue() + ")");
		RoleManager m = realRole.getManager();
		boolean hasAChange = false;
		if(roleData.getKey("colorRaw").nonNull() && roleData.getKey("colorRaw").getIntValue() != realRole.getColorRaw()) {
			m.setColor(roleData.getKey("colorRaw").getIntValue());
			hasAChange = true;
		}
		if(roleData.getKey("name").nonNull() && !roleData.getKey("name").getStringValue().equals(realRole.getName())) {
			m.setName(roleData.getKey("name").getStringValue());
			hasAChange = true;
		}
		if(roleData.getKey("isMentionable").nonNull() && roleData.getKey("isMentionable").getBooleanValue() != realRole.isMentionable()) {
			m.setMentionable(roleData.getKey("isMentionable").getBooleanValue());
			hasAChange = true;
		}
		if(roleData.getKey("isHoisted").nonNull() && roleData.getKey("isHoisted").getBooleanValue() != realRole.isHoisted()) {
			m.setHoisted(roleData.getKey("isHoisted").getBooleanValue());
			hasAChange = true;
		}
		
		List<Permission> perms = new ArrayList<>();
		if(roleData.getKey("permissions").nonNull()) {
			for(Object o : roleData.getKey("permissions").getListValue()) {
				try {
					Permission permission = Permission.valueOf(String.valueOf(o));
					perms.add(permission);
					if(!realRole.getPermissions().contains(permission)) {
						hasAChange = true;
					}
				} catch (Throwable e) {
					e.printStackTrace();
				}
			}
		}
		for(Permission permission : realRole.getPermissions()) {
			if(!perms.contains(permission)) hasAChange = true;
		}
		
		if(hasAChange) {
			if(m != null) m.queue();
		}
		else log.info("No changes at role " + roleData.getKey("name").getStringValue() + " (" + roleData.getKey("id").getStringValue() + ")!");
		return hasAChange;
	}
	
	private boolean createRole(String toGuildId, Data roleData, String oldId) {
		log.info("Creating a role from role " + roleData.getKey("name").getStringValue() + " (" + roleData.getKey("id").getStringValue() + ")");
		Guild guild = JdaSavesMain.jda.getGuildById(toGuildId);
		if(roleData.getKey("isPublicRole").nonNull() && roleData.getKey("isPublicRole").getBooleanValue()) {
			editRole(toGuildId, guild.getPublicRole(), roleData);
			return false;
		}
		if(roleData.getKey("tags").getKey("isBoost").nonNull() && roleData.getKey("tags").getKey("isBoost").getBooleanValue()) {
			Role boostRole = guild.getBoostRole();
			if(boostRole != null) editRole(toGuildId, boostRole, roleData);
			return false;
		}
		if(roleData.getKey("tags").getKey("isIntegration").nonNull() && roleData.getKey("tags").getKey("isIntegration").getBooleanValue()) return false;
		if(roleData.getKey("tags").getKey("isIntegration").nonNull() && roleData.getKey("tags").getKey("isIntegration").getBooleanValue() || roleData.getKey("tags").getKey("botId").nonNull()) return false;
		
		RoleAction a = guild.createRole();
		if(roleData.getKey("colorRaw").nonNull()) a.setColor(roleData.getKey("colorRaw").getIntValue());
		if(roleData.getKey("name").nonNull()) a.setName(roleData.getKey("name").getStringValue());
		if(roleData.getKey("isMentionable").nonNull()) a.setMentionable(roleData.getKey("isMentionable").getBooleanValue());
		if(roleData.getKey("isHoisted").nonNull()) a.setHoisted(roleData.getKey("isHoisted").getBooleanValue());
		
		List<Permission> perms = new ArrayList<>();
		if(roleData.getKey("permissions").nonNull()) {
			for(Object o : roleData.getKey("permissions").getListValue()) {
				try {
					perms.add(Permission.valueOf(String.valueOf(o)));
				} catch (Throwable e) {
					e.printStackTrace();
				}
			}
		}
		a.setPermissions(perms);
		String newId = a.complete().getId();
		IdManager.updateId(toGuildId, "roles", oldId, newId);
		
		return true;
	}
}
