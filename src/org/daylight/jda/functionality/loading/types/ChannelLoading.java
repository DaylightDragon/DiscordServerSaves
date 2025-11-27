package org.daylight.jda.functionality.loading.types;

import java.io.File;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.daylight.jda.JdaSavesMain;
import org.daylight.jda.data.References;
import org.daylight.jda.functionality.datatypes.Data;
import org.daylight.jda.functionality.datatypes.StoredMessage;
import org.daylight.jda.functionality.idmapping.IdManager;
import org.daylight.jda.functionality.loading.ItemLoading;
import org.daylight.jda.functionality.loading.LoadingMessagesListPackager;
import org.daylight.jda.functionality.loading.LoadingMessagesPackager;
import org.daylight.jda.utils.YamlOperations;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.Region;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.PermissionOverride;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.attribute.IPostContainer.SortOrder;
import net.dv8tion.jda.api.entities.channel.attribute.ISlowmodeChannel;
import net.dv8tion.jda.api.entities.channel.attribute.IAgeRestrictedChannel;
import net.dv8tion.jda.api.entities.channel.attribute.ICategorizableChannel;
import net.dv8tion.jda.api.entities.channel.attribute.IPermissionContainer;
import net.dv8tion.jda.api.entities.channel.attribute.IPositionableChannel;
import net.dv8tion.jda.api.entities.channel.attribute.IPostContainer;
import net.dv8tion.jda.api.entities.channel.attribute.IThreadContainer;
import net.dv8tion.jda.api.entities.channel.concrete.Category;
import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel;
import net.dv8tion.jda.api.entities.channel.concrete.ThreadChannel;
import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel.Layout;
import net.dv8tion.jda.api.entities.channel.concrete.ThreadChannel.AutoArchiveDuration;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
import net.dv8tion.jda.api.entities.channel.forums.BaseForumTag;
import net.dv8tion.jda.api.entities.channel.forums.ForumTagData;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.entities.channel.middleman.StandardGuildMessageChannel;
import net.dv8tion.jda.api.entities.emoji.Emoji;
import net.dv8tion.jda.api.managers.channel.ChannelManager;
import net.dv8tion.jda.api.managers.channel.attribute.IAgeRestrictedChannelManager;
import net.dv8tion.jda.api.managers.channel.attribute.ICategorizableChannelManager;
import net.dv8tion.jda.api.managers.channel.attribute.IPermissionContainerManager;
import net.dv8tion.jda.api.managers.channel.attribute.IPostContainerManager;
import net.dv8tion.jda.api.managers.channel.attribute.ISlowmodeChannelManager;
import net.dv8tion.jda.api.managers.channel.attribute.IThreadContainerManager;
import net.dv8tion.jda.api.managers.channel.concrete.ForumChannelManager;
import net.dv8tion.jda.api.managers.channel.concrete.ThreadChannelManager;
import net.dv8tion.jda.api.managers.channel.concrete.VoiceChannelManager;
import net.dv8tion.jda.api.managers.channel.middleman.StandardGuildMessageChannelManager;
import net.dv8tion.jda.api.requests.restaction.ChannelAction;
import net.dv8tion.jda.api.requests.restaction.ForumPostAction;
import net.dv8tion.jda.api.requests.restaction.ThreadChannelAction;
import net.dv8tion.jda.api.requests.restaction.order.ChannelOrderAction;
import net.dv8tion.jda.api.requests.restaction.order.OrderAction;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;

public class ChannelLoading extends ItemLoading {
	private static ChannelLoading instance = null;
	
	public static ChannelLoading getInstance() {
		if(instance == null) instance = new ChannelLoading();
		return instance;
	}
	
	@Override
	protected String getKeyName() {
		return "channelsInfo";
	}
	
	@Override
	public Object abstractGetEfficientItem(String saveId, String fromGuildId, String toGuildId, String itemId, boolean createIfNeeded) {
		return IdManager.getEfficientChannel(saveId, fromGuildId, toGuildId, itemId, createIfNeeded, true);
	}
	
	@Override
	public File abstractGetDataFile(String saveId, String fromGuildId) {
		return References.getGeneralServerDataMainFile(saveId, fromGuildId);
	}
	
	@Override
	public boolean abstractEditItem(String saveId, String fromGuildId, String toGuildId, Object realItem, Data itemData) {
		return editChannel(saveId, fromGuildId, toGuildId, (GuildChannel) realItem, itemData);
	}
	
	@Override
	public boolean abstractCreateItem(String saveId, String fromGuildId, String toGuildId, Data roleData, String oldId) {
		return createChannel(saveId, fromGuildId, toGuildId, roleData, oldId);
	}
	
	@SuppressWarnings({ "rawtypes", "unchecked" })
	private boolean editChannel(String saveId, String fromGuildId, String toGuildId, GuildChannel realItem, Data itemData) {
		log.info("Editing channel " + realItem.getName() + " (" + realItem.getId() + ") to the saved state of " + itemData.getKey("name").getStringValue() + " (" + itemData.getKey("id").getStringValue() + ")");
		boolean hasAChange = false;
		
		Guild guild = JdaSavesMain.jda.getGuildById(toGuildId);
		ChannelManager a = realItem.getManager();
		Data typeSpecific = itemData.getKey("typeSpecific");
		
		if(typeSpecific.getKey("forum").nonNull()) {
			Data forumData = typeSpecific.getKey("forum");
//			a = ((ForumChannel) realItem).getManager();
			if(a instanceof ForumChannelManager) {
				ForumChannelManager am = (ForumChannelManager) a;
				ForumChannel r = (ForumChannel) realItem;
				if(forumData.getKey("defaultLayout").nonNull() && !r.getDefaultLayout().name().equals(forumData.getKey("defaultLayout").getStringValue())) {
					am.setDefaultLayout(Layout.valueOf(forumData.getKey("defaultLayout").getStringValue()));
					hasAChange = true;
				}
				if(forumData.getKey("defaultReactionReactionCode").nonNull() && !r.getDefaultReaction().getAsReactionCode().equals(forumData.getKey("defaultReactionReactionCode").getStringValue())) {
					am.setDefaultReaction(Emoji.fromFormatted(forumData.getKey("defaultReactionReactionCode").getStringValue()));
					hasAChange = true;
				}
				if(forumData.getKey("avaliableTags").nonNull()) {
					List<BaseForumTag> tags = new ArrayList<>();
					for(Data tag : forumData.getKey("avaliableTags").getDataListValue()) {
						tags.add(getTagFromData(tag));
					}
					List<BaseForumTag> origTags = new ArrayList<>();
					for(BaseForumTag tag : r.getAvailableTags()) {
						tags.add(tag);
					}
					if(!areForumTagListsIdentical(origTags, tags)) {
						am.setAvailableTags(tags);
						hasAChange = true;
					}
				}
			}
		}
		else if(typeSpecific.getKey("audioChannel").nonNull()) {
			Data audioData = typeSpecific.getKey("audioChannel");
			if(a instanceof VoiceChannelManager) {
				VoiceChannelManager am = (VoiceChannelManager) a;
				VoiceChannel r = (VoiceChannel) realItem;
//				if(audioData.getKey("region").getKey("key").nonNull() && !audioData.getKey("region").getKey("key").getStringValue().equals(r.getRegion().getKey())) {
//					am.setRegion(Region.fromKey(audioData.getKey("region").getKey("key").getStringValue()));
//					hasAChange = true;
//				}
				if(audioData.getKey("bitrate").nonNull() && audioData.getKey("bitrate").getIntValue() != r.getBitrate()) {
					am.setBitrate(audioData.getKey("bitrate").getIntValue());
					hasAChange = true;
				}
				if(audioData.getKey("userLimit").nonNull() && audioData.getKey("userLimit").getIntValue() != r.getUserLimit()) {
					am.setUserLimit(audioData.getKey("userLimit").getIntValue());
					hasAChange = true;
				}
			}
		}
		else if(typeSpecific.getKey("stageChannel").nonNull()) {
//			StageChannelManager am = (StageChannelManager) a;
		}
		else if(typeSpecific.getKey("thread").nonNull()) {
			GuildChannel mainChannel = IdManager.getEfficientChannel(saveId, fromGuildId, toGuildId, typeSpecific.getKey("thread").getKey("threadParentChannelId").getStringValue(), true, true);
			if(mainChannel instanceof ForumChannel) {
				if(((ThreadChannel) realItem).getTotalMessageCount() == 0) {
					LoadingMessagesPackager packager = new LoadingMessagesPackager((GuildMessageChannel) realItem, true);
					Data user = new Data(References.getUserStoredData(fromGuildId).get(typeSpecific.getKey("thread").getKey("ownerId").getStringValue()));
					packager.processMessage(new StoredMessage(typeSpecific.getKey("thread").getKey("startMessage")), user, fromGuildId, typeSpecific.getKey("thread").getKey("startMessage"), itemData.getKey("id").getStringValue(), saveId, "StartMessage", typeSpecific.getKey("thread").getKey("startMessage").getKey("id").getStringValue());
					packager.flush();
				}
			} else if(mainChannel instanceof IThreadContainer) {
//				((ThreadChannelManager) a).set !typeSpecific.getKey("thread").getKey("isPublic").getBooleanValue());
			}
			if(typeSpecific.getKey("thread").getKey("appliedTags").nonNull()) {
				// have no idea how to link the tags ids
//				((ThreadChannelManager) a).setAppliedTags(new ForumTagSnowflakeImpl(0));
			}
			if(a instanceof ThreadChannelManager) {
				ThreadChannelManager am = ((ThreadChannelManager) a);
				ThreadChannel r = (ThreadChannel) realItem;
				if(typeSpecific.getKey("thread").getKey("autoArchiveDuration").nonNull() && typeSpecific.getKey("thread").getKey("autoArchiveDuration").getIntValue() != r.getAutoArchiveDuration().getMinutes()) {
					am.setAutoArchiveDuration(AutoArchiveDuration.fromKey(typeSpecific.getKey("thread").getKey("autoArchiveDuration").getIntValue()));
					hasAChange = true;
				}
			}
		}
		else {
//			TextChannelManager am = (TextChannelManager) a;
		}
		
		if(itemData.getKey("postContainder").nonNull()) {
			if(itemData.getKey("postContainder").getKey("defaultSortOrderName").nonNull()) {
				if(a instanceof IPostContainerManager) {
					IPostContainerManager am = ((IPostContainerManager) a);
					IPostContainer r = (IPostContainer) realItem;
					if(itemData.getKey("postContainder").getKey("defaultSortOrderName").nonNull() && !itemData.getKey("postContainder").getKey("defaultSortOrderName").getStringValue().equals(r.getDefaultSortOrder().name())) {
						am.setDefaultSortOrder(SortOrder.valueOf(itemData.getKey("postContainder").getKey("defaultSortOrderName").getStringValue()));
						hasAChange = true;
					}
				}
			}
		}
		if(itemData.getKey("parentCategoryId").nonNull() && itemData.getKey("thread").isNull()) { // just in case
			if(a instanceof ICategorizableChannelManager) {
				ICategorizableChannelManager am = ((ICategorizableChannelManager) a);
				ICategorizableChannel r = (ICategorizableChannel) realItem;
				String idInSave = itemData.getKey("parentCategoryId").getStringValue();
				GuildChannel parent = IdManager.getEfficientChannel(saveId, fromGuildId, toGuildId, idInSave, true, true);
				if((parent == null && r.getParentCategoryId() != null) || (parent != null && r.getParentCategoryId() == null) || !parent.getId().equals(r.getParentCategoryId())) {
					am.setParent((Category) parent);
					hasAChange = true;
				}
			}
		}
		if(itemData.getKey("slowmode").nonNull()) {
			if(a!=null && a instanceof ISlowmodeChannelManager) {
				
				ISlowmodeChannelManager am = ((ISlowmodeChannelManager) a);
				ISlowmodeChannel r = (ISlowmodeChannel) realItem;
				if(itemData.getKey("slowmode").getIntValue() != r.getSlowmode()) {
					am.setSlowmode(itemData.getKey("slowmode").getIntValue());
					hasAChange = true;
				}
			}
		}
		if(itemData.getKey("isNSFW").nonNull()) {
			if(a instanceof IAgeRestrictedChannelManager) {
				IAgeRestrictedChannelManager am = ((IAgeRestrictedChannelManager) a);
				IAgeRestrictedChannel r = (IAgeRestrictedChannel) realItem;
				if(itemData.getKey("isNSFW").getBooleanValue() != r.isNSFW()) {
					am.setNSFW(itemData.getKey("isNSFW").getBooleanValue());
					hasAChange = true;
				}
			}
		}
		if(itemData.getKey("position").nonNull()) {
			//ignore, but remember
		}
		if(typeSpecific.getKey("standartChannel").nonNull()) {
			if(a instanceof StandardGuildMessageChannelManager) {
				StandardGuildMessageChannelManager am = (StandardGuildMessageChannelManager) a;
				StandardGuildMessageChannel r = (StandardGuildMessageChannel) realItem;
				if(!typeSpecific.getKey("standartChannel").getKey("topic").getStringValue().equals(r.getTopic())) {
					am.setTopic(typeSpecific.getKey("standartChannel").getKey("topic").getStringValue());
					hasAChange = true;
				}
			}
		}
		if(itemData.getKey("threadContainer").nonNull()) {
			if(itemData.getKey("threadContainer").getKey("defaultThreadSlowmode").nonNull()) {
				IThreadContainerManager am = (IThreadContainerManager) a;
				IThreadContainer r = (IThreadContainer) realItem;
				if(itemData.getKey("threadContainer").getKey("defaultThreadSlowmode").getIntValue() != r.getDefaultThreadSlowmode()) {
					am.setDefaultThreadSlowmode(itemData.getKey("threadContainer").getKey("defaultThreadSlowmode").getIntValue());
					hasAChange = true;
				}
			}
		}
		if(itemData.getKey("permissionOverrides").nonNull()) {
			if(a instanceof IPermissionContainerManager) {
				IPermissionContainerManager am = (IPermissionContainerManager) a;
				IPermissionContainer r = (IPermissionContainer) realItem;
				if(itemData.getKey("permissionOverrides").getKey("rolePermissionOverrides").nonNull()) {
					for(Data perm : itemData.getKey("permissionOverrides").getKey("rolePermissionOverrides").getDataListValue()) {
						Data allPerms = perm.getKey("permissionOverride");
						Role role = IdManager.getEfficientRole(saveId, fromGuildId, toGuildId, perm.getKey("id").getStringValue(), true);
						List<Permission> allow = getAllowOverrides(allPerms);
						List<Permission> deny = getDenyOverrides(allPerms);
						if(role != null) {
							if(!arePermissionListsIdentical(allow, r.getPermissionOverride(role).getAllowed()) || !arePermissionListsIdentical(deny, r.getPermissionOverride(role).getDenied())) {
								am.putRolePermissionOverride(role.getIdLong(), allow, deny);
								hasAChange = true;
							}
						} else System.out.println("Not found role: " + perm.getKey("id").getStringValue());
					}
					for(Data perm : itemData.getKey("permissionOverrides").getKey("memberPermissionOverrides").getDataListValue()) {
						Data allPerms = perm.getKey("permissionOverride");
						List<Permission> allow = getAllowOverrides(allPerms);
						List<Permission> deny = getDenyOverrides(allPerms);
						Member member = guild.getMemberById(perm.getKey("id").getStringValue());
						if(member != null) {
							if(!arePermissionListsIdentical(allow, r.getPermissionOverride(member).getAllowed()) || !arePermissionListsIdentical(deny, r.getPermissionOverride(member).getDenied())) {
								am.putMemberPermissionOverride(perm.getKey("id").getLongValue(), allow, deny);
								hasAChange = true;
							}
						}
					}
				}
			}
		}
		
		if(!itemData.getKey("name").getStringValue().equals(realItem.getName())) {
			a.setName(itemData.getKey("name").getStringValue());
			hasAChange = true;
		}
//		System.out.println(hasAChange);
		if(hasAChange) {
			if(a != null) a.complete();
		}
		else log.info("No changes at channel " + itemData.getKey("name").getStringValue() + " (" + itemData.getKey("id").getStringValue() + ")!");
		return hasAChange;
	}
	
	private boolean createChannel(String saveId, String fromGuildId, String toGuildId, Data itemData, String oldId) {
		log.info("Creating a channel from channel " + itemData.getKey("name").getStringValue() + " (" + itemData.getKey("id").getStringValue() + ")");
		Guild guild = JdaSavesMain.jda.getGuildById(toGuildId);
		
		ChannelAction<?> a = null;
		ThreadChannelAction ta = null;
		ForumPostAction fpa = null;
		
		Data typeSpecific = itemData.getKey("typeSpecific");
		
		if(typeSpecific.getKey("category").nonNull()) {
			a = guild.createCategory(itemData.getKey("name").getStringValue());
		}
		else if(typeSpecific.getKey("forum").nonNull()) {
			Data forumData = typeSpecific.getKey("forum");
			a = guild.createForumChannel(itemData.getKey("name").getStringValue());
			if(forumData.getKey("defaultLayout").nonNull()) a.setDefaultLayout(Layout.valueOf(forumData.getKey("defaultLayout").getStringValue()));
			if(forumData.getKey("defaultReactionReactionCode").nonNull()) a.setDefaultReaction(Emoji.fromFormatted(forumData.getKey("defaultReactionReactionCode").getStringValue()));
			if(forumData.getKey("avaliableTags").nonNull()) {
				List<BaseForumTag> tags = new ArrayList<>();
				for(Data tag : forumData.getKey("avaliableTags").getDataListValue()) {
					tags.add(getTagFromData(tag));
				}
				a.setAvailableTags(tags);
			}
		}
		else if(typeSpecific.getKey("audioChannel").nonNull()) {
			Data audioData = typeSpecific.getKey("audioChannel");
			a = guild.createVoiceChannel(itemData.getKey("name").getStringValue());
//			if(audioData.getKey("region").getKey("key").nonNull()) a.setRegion(Region.fromKey(audioData.getKey("region").getKey("key").getStringValue()));
			if(audioData.getKey("bitrate").nonNull()) a.setBitrate(audioData.getKey("bitrate").getIntValue());
			if(audioData.getKey("userLimit").nonNull()) a.setUserlimit(audioData.getKey("userLimit").getIntValue());
		}
		else if(typeSpecific.getKey("stageChannel").nonNull()) {
			a = guild.createStageChannel(itemData.getKey("name").getStringValue());
		}
		else if(typeSpecific.getKey("thread").nonNull()) {
			GuildChannel mainChannel = IdManager.getEfficientChannel(saveId, fromGuildId, toGuildId, typeSpecific.getKey("thread").getKey("threadParentChannelId").getStringValue(), true, true);
			if(mainChannel instanceof ForumChannel) {
				List<MessageCreateBuilder> messageBuilders = new ArrayList<>();
				MessageCreateBuilder finalMessageBuilder = null;
				LoadingMessagesListPackager packager = new LoadingMessagesListPackager(messageBuilders, true);
				Data user = new Data(References.getUserStoredData(fromGuildId).get(typeSpecific.getKey("thread").getKey("ownerId").getStringValue()));
				packager.processMessage(new StoredMessage(typeSpecific.getKey("thread").getKey("startMessage")), user, fromGuildId, typeSpecific.getKey("thread").getKey("startMessage"), itemData.getKey("id").getStringValue(), saveId, "StartMessage", typeSpecific.getKey("thread").getKey("startMessage").getKey("id").getStringValue());
				packager.flush();
				if(messageBuilders.size() == 0) {
					log.warn("No messages from processed thread start message!");
					finalMessageBuilder = new MessageCreateBuilder().setContent("Не удалось загрузить содержимое первого сообщения");
				} else finalMessageBuilder = messageBuilders.get(0);
				
				if(messageBuilders.size() > 1) {
					log.warn("More than one message from processed thread start message!");
				}
				
				fpa = ((ForumChannel) mainChannel).createForumPost(itemData.getKey("name").getStringValue(), finalMessageBuilder.build());
			} else if(mainChannel instanceof IThreadContainer) {
				ta = ((IThreadContainer) mainChannel).createThreadChannel(itemData.getKey("name").getStringValue(), !typeSpecific.getKey("thread").getKey("isPublic").getBooleanValue());
			}
			if(ta != null) ta.setAutoArchiveDuration(AutoArchiveDuration.fromKey(typeSpecific.getKey("thread").getKey("autoArchiveDuration").getIntValue()));
			if(fpa != null) fpa.setAutoArchiveDuration(AutoArchiveDuration.fromKey(typeSpecific.getKey("thread").getKey("autoArchiveDuration").getIntValue()));
		}
		else {
			a = guild.createTextChannel(itemData.getKey("name").getStringValue());
		}
		
		if(itemData.getKey("postContainder").nonNull()) {
			if(itemData.getKey("postContainder").getKey("defaultSortOrderName").nonNull()) a.setDefaultSortOrder(SortOrder.valueOf(itemData.getKey("postContainder").getKey("defaultSortOrderName").getStringValue()));
		}
		if(itemData.getKey("parentCategoryId").nonNull() && itemData.getKey("thread").isNull()) { // just in case
			a.setParent((Category) IdManager.getEfficientChannel(saveId, fromGuildId, toGuildId, itemData.getKey("parentCategoryId").getStringValue(), true, true));
		}
		if(itemData.getKey("slowmode").nonNull()) {
			if(a!=null) a.setSlowmode(itemData.getKey("slowmode").getIntValue());
//			else ta.setSlowmode(itemData.getKey("slowmode").getIntValue()); // jda problem
		}
		if(itemData.getKey("isNSFW").nonNull()) {
			a.setNSFW(itemData.getKey("isNSFW").getBooleanValue());
		}
		if(itemData.getKey("position").nonNull()) {
			//ignore, but remember
		}
		if(typeSpecific.getKey("standartChannel").nonNull()) {
			a.setTopic(typeSpecific.getKey("standartChannel").getKey("topic").getStringValue());
		}
		if(itemData.getKey("threadContainer").nonNull()) {
			if(itemData.getKey("threadContainer").getKey("defaultThreadSlowmode").nonNull()) a.setDefaultThreadSlowmode(itemData.getKey("threadContainer").getKey("defaultThreadSlowmode").getIntValue());
		}
		if(itemData.getKey("permissionOverrides").nonNull()) {
			if(itemData.getKey("permissionOverrides").getKey("rolePermissionOverrides").nonNull()) {
				for(Data perm : itemData.getKey("permissionOverrides").getKey("rolePermissionOverrides").getDataListValue()) {
					Data allPerms = perm.getKey("permissionOverride");
//					System.out.println(perm.getKey("id").getStringValue());
					Role role = IdManager.getEfficientRole(saveId, fromGuildId, toGuildId, perm.getKey("id").getStringValue(), true);
					if(role != null) {
						a.addRolePermissionOverride(role.getIdLong(), getAllowOverrides(allPerms), getDenyOverrides(allPerms));
//						System.out.println(role.getName());
					} else System.out.println("Not found role: " + perm.getKey("id").getStringValue());
				}
				for(Data perm : itemData.getKey("permissionOverrides").getKey("memberPermissionOverrides").getDataListValue()) {
					Data allPerms = perm.getKey("permissionOverride");
					if(guild.getMemberById(perm.getKey("id").getStringValue()) != null) {
						a.addMemberPermissionOverride(perm.getKey("id").getLongValue(), getAllowOverrides(allPerms), getDenyOverrides(allPerms));
					}
				}
			}
		}
		
		String newId = null;
		if(a != null) newId = a.complete().getId();
		else if(ta != null) newId = ta.complete().getId();
		else if(fpa != null) newId = fpa.complete().getThreadChannel().getId();
		else {
			log.error("All possible actions are null!");
			return false;
		}
		IdManager.updateId(toGuildId, "channels", oldId, newId);
		return true;
	}
	
	private List<Permission> getAllowOverrides(Data allPerms) {
		if(allPerms.nonNull() && allPerms.getKey("allowed").nonNull()) {
			List<Permission> allowedList = new ArrayList<>();
			for(Object o : allPerms.getKey("allowed").getListValue()) {
				Permission permission = Permission.valueOf(String.valueOf(o));
				allowedList.add(permission);
			}
			return allowedList;
		}
		return null;
	}
	
	private List<Permission> getDenyOverrides(Data allPerms) {
		if(allPerms.nonNull() && allPerms.getKey("denied").nonNull()) {
			List<Permission> deniedList = new ArrayList<>();
			for(Object o : allPerms.getKey("denied").getListValue()) {
				Permission permission = Permission.valueOf(String.valueOf(o));
				deniedList.add(permission);
			}
			return deniedList;
		}
		return null;
	}
	
	private BaseForumTag getTagFromData(Data tag) {
		ForumTagData data = new ForumTagData(tag.getKey("name").getStringValue());
		data.setModerated(tag.getKey("isModerated").getBooleanValue());
		if(tag.getKey("emojiReactionCode").nonNull()) data.setEmoji(Emoji.fromFormatted(tag.getKey("emojiReactionCode").getStringValue()));
		return data;
	}
	
	private boolean areForumTagListsIdentical(List<BaseForumTag> list1, List<BaseForumTag> list2) {
		for(BaseForumTag tag1 : list1) {
			boolean found = false;
			for(BaseForumTag tag2 : list2) {
//				if(tag1.getName().equals(tag2.getName()) && !(tag1.isModerated() == tag2.isModerated() && (tag1.getEmoji() == null && tag2.getEmoji() == null) || tag1.getEmoji().getAsReactionCode().equals(tag2.getEmoji().getAsReactionCode()))) return false;
				if(tag1.getName().equals(tag2.getName()) && tag1.isModerated() == tag2.isModerated() && (tag1.getEmoji() == null && tag2.getEmoji() == null) || tag1.getEmoji().getAsReactionCode().equals(tag2.getEmoji().getAsReactionCode())) {
					found = true;
					break;
				}
			}
			if(!found) return false;
		}
		for(BaseForumTag tag1 : list2) {
			boolean found = false;
			for(BaseForumTag tag2 : list1) {
//				if(tag1.getName().equals(tag2.getName()) && !(tag1.isModerated() == tag2.isModerated() && (tag1.getEmoji() == null && tag2.getEmoji() == null) || tag1.getEmoji().getAsReactionCode().equals(tag2.getEmoji().getAsReactionCode()))) return false;
				if(tag1.getName().equals(tag2.getName()) && tag1.isModerated() == tag2.isModerated() && (tag1.getEmoji() == null && tag2.getEmoji() == null) || tag1.getEmoji().getAsReactionCode().equals(tag2.getEmoji().getAsReactionCode())) {
					found = true;
					break;
				}
			}
			if(!found) return false;
		}
		return true;
	}
	
	private boolean arePermissionOverrideListsIdentical(List<PermissionOverride> list1, List<PermissionOverride> list2) {
		for(PermissionOverride overr1 : list1) {
			boolean found = false;
			for(PermissionOverride overr2 : list2) {
				if(overr1.getId().equals(overr2.getId())) {
					if(overr1.getAllowedRaw() != overr2.getAllowedRaw() || overr1.getDeniedRaw() != overr2.getDeniedRaw()) return false;
					found = true;
				}
			}
			if(!found) return false;
		}
		for(PermissionOverride overr1 : list2) {
			boolean found = false;
			for(PermissionOverride overr2 : list1) {
				if(overr1.getId().equals(overr2.getId())) {
					if(overr1.getAllowedRaw() != overr2.getAllowedRaw() || overr1.getDeniedRaw() != overr2.getDeniedRaw()) return false;
					found = true;
				}
			}
			if(!found) return false;
		}
		return true;
	}
	
	private boolean arePermissionListsIdentical(Collection<Permission> list1, Collection<Permission> list2) {
		for(Permission perm : list1) {
			if(!list2.contains(perm)) return false;
		}
		for(Permission perm : list2) {
			if(!list1.contains(perm)) return false;
		}
		return true;
	}
	
	private static class ChannelAndData {
		public GuildChannel channel;
		public Data data;
		
		public ChannelAndData(GuildChannel channel, Data data) {
			this.channel = channel;
			this.data = data;
		}
	}
	
	@SuppressWarnings("rawtypes")
	public void sortRoles(String saveId, String fromGuildId, String toGuildId, boolean createIfNeeded) {
		Data d = YamlOperations.loadYaml(abstractGetDataFile(saveId, fromGuildId));
		Guild g = JdaSavesMain.jda.getGuildById(toGuildId);
		Map<Integer, ChannelAndData> categoriesMap = new HashMap<>();
		Map<Integer, ChannelAndData> voiceChannelsMap = new HashMap<>();
		Map<Integer, ChannelAndData> textChannelsMap = new HashMap<>();
		Map<Integer, ChannelAndData> otherChannelsMap = new HashMap<>();
		List<ChannelAndData> noOrderChannels = new ArrayList<>();
		if(d.getKey(getKeyName()).nonNull()) {
			for(Data itemData : d.getKey(getKeyName()).getDataListValue()) {
				if(itemData.getKey("position").nonNull()) {
					int pos = itemData.getKey("position").getIntValue();
					Data typeSpecific = itemData.getKey("typeSpecific");
					Map<Integer, ChannelAndData> theMap = null;
					if(typeSpecific.getKey("category").nonNull()) theMap = categoriesMap;
					else if(typeSpecific.getKey("audioChannel").nonNull()) theMap = voiceChannelsMap;
					else if(typeSpecific.getKey("thread").isNull()) theMap = textChannelsMap;
					else theMap = otherChannelsMap;
					theMap.put(pos, new ChannelAndData(IdManager.getEfficientChannel(saveId, fromGuildId, toGuildId, itemData.getKey("id").getStringValue(), createIfNeeded), itemData));
				} else noOrderChannels.add(new ChannelAndData(IdManager.getEfficientChannel(saveId, fromGuildId, toGuildId, itemData.getKey("id").getStringValue(), createIfNeeded), itemData));
			}
		}
		List<Integer> keys;
		
		log.info("CATEG");
		
		keys = new ArrayList<>(categoriesMap.keySet());
		Collections.sort(keys);
		for(int key : keys) {
			ChannelAndData ch = categoriesMap.get(key);
			ChannelOrderAction a = null;
			boolean needed = false;
			if(ch != null && key != -1 && !ch.channel.getId().equals(g.getBotRole().getId())) {
				try {
					int newPos = g.getCategories().size() - 1;
					a = g.modifyCategoryPositions().selectPosition(ch.channel).moveTo(newPos);
					if(ch.channel instanceof IPositionableChannel) needed = newPos != ((IPositionableChannel) ch.channel).getPosition();
				} catch (IllegalStateException e) {
					log.warn(e.getMessage());
				} catch (IllegalArgumentException e) {
					log.warn("Couldn't set position for category " + ch.channel.getId() + " \"" + ch.channel.getName() + "\": " + e.getMessage());
				}
			}
			if(a != null && needed) {
				a.queue();
				try { Thread.sleep(getLoadingAllDelay()); } catch (InterruptedException e) { e.printStackTrace(); }
			}
		}
		
		log.info("TEXT");
		
		keys = new ArrayList<>(textChannelsMap.keySet());
		Collections.sort(keys);
		Collections.reverse(keys);
		for(int key : keys) {
			ChannelAndData ch = textChannelsMap.get(key);
			if(ch != null && key != -1 && !ch.channel.getId().equals(g.getBotRole().getId())) {
				OrderAction a;
				boolean needed = false;
				int newPos;
				if(ch.data.getKey("parentCategoryId").nonNull() && !(ch.data.getKey("parentCategoryId").getStringValue().equals("null"))) {
					Category categ = (Category) IdManager.getEfficientChannel(saveId, fromGuildId, toGuildId, ch.data.getKey("parentCategoryId").getStringValue(), true);
					a = g.modifyTextChannelPositions(categ).selectPosition(ch.channel);
					newPos = categ.getTextChannels().size() - 1;
					a.selectPosition(newPos);
				} else {
					a = g.modifyTextChannelPositions().selectPosition(ch.channel);
					newPos = g.getTextChannels().size() - 1;
					a.selectPosition(newPos);
				}
				
				if(ch.channel instanceof IPositionableChannel) needed = newPos != ((IPositionableChannel) ch.channel).getPosition();
				
				if(needed) {
					a.queue();
					try { Thread.sleep(getLoadingAllDelay()); } catch (InterruptedException e) { e.printStackTrace(); }
				}
			}
		}
		Collections.sort(keys);
		
		log.info("VOICE");
		
		keys = new ArrayList<>(voiceChannelsMap.keySet());
		Collections.sort(keys);
		for(int key : keys) {
			ChannelAndData ch = voiceChannelsMap.get(key);
			if(ch != null && key != -1 && !ch.channel.getId().equals(g.getBotRole().getId())) {
				OrderAction a;
				boolean needed = false;
				int newPos;
				if(ch.data.getKey("parentCategoryId").nonNull() && !(ch.data.getKey("parentCategoryId").getStringValue().equals("null"))) {
					Category categ = (Category) IdManager.getEfficientChannel(saveId, fromGuildId, toGuildId, ch.data.getKey("parentCategoryId").getStringValue(), true);
					a = g.modifyVoiceChannelPositions(categ).selectPosition(ch.channel);
					newPos = categ.getVoiceChannels().size() - 1;
					a.selectPosition(newPos);
				} else {
					a = g.modifyVoiceChannelPositions().selectPosition(ch.channel);
					newPos = g.getVoiceChannels().size() - 1;
					a.selectPosition(newPos);
				}
				
				if(ch.channel instanceof IPositionableChannel) needed = newPos != ((IPositionableChannel) ch.channel).getPosition();
				
				if(needed) {
					a.queue();
					try { Thread.sleep(getLoadingAllDelay()); } catch (InterruptedException e) { e.printStackTrace(); }
				}
			}
		}
		
		log.info("OTHER");
		
		keys = new ArrayList<>(otherChannelsMap.keySet());
		Collections.sort(keys);
		for(int key : keys) {
			ChannelAndData ch = otherChannelsMap.get(key);
			if(ch != null && key != -1 && !ch.channel.getId().equals(g.getBotRole().getId())) {
				OrderAction a;
				boolean needed = false;
				int newPos;
				if(ch.data.getKey("parentCategoryId").nonNull() && !(ch.data.getKey("parentCategoryId").getStringValue().equals("null"))) {
					Category categ = (Category) IdManager.getEfficientChannel(saveId, fromGuildId, toGuildId, ch.data.getKey("parentCategoryId").getStringValue(), true);
					a = g.modifyVoiceChannelPositions(categ).selectPosition(ch.channel);
					newPos = categ.getVoiceChannels().size() - 1;
					a.selectPosition(newPos);
				} else {
					a = g.modifyVoiceChannelPositions().selectPosition(ch.channel);
					newPos = g.getVoiceChannels().size() - 1;
					a.selectPosition(newPos);
				}
				
				if(ch.channel instanceof IPositionableChannel) needed = newPos != ((IPositionableChannel) ch.channel).getPosition();
				
				if(needed) {
					a.queue();
					try { Thread.sleep(getLoadingAllDelay()); } catch (InterruptedException e) { e.printStackTrace(); }
				}
			}
		}
	}
}
