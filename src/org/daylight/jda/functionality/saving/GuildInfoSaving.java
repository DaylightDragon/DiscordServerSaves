package org.daylight.jda.functionality.saving;

import static org.daylight.jda.data.References.getUserStoredData;
import static org.daylight.jda.data.References.getUsersSavedThisSession;

import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.daylight.jda.data.References;
import org.daylight.jda.functionality.ChannelsManager;
import org.daylight.jda.functionality.datatypes.Data;
import org.daylight.jda.utils.DataUtils;
import org.daylight.jda.utils.GeneralUtils;
import org.daylight.jda.utils.MediaDownloader;
import org.daylight.jda.utils.logging.slf4j.ConsoleLoggerFactory;
import org.slf4j.Logger;

import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.ISnowflake;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.PermissionOverride;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.ChannelFlag;
import net.dv8tion.jda.api.entities.channel.attribute.IAgeRestrictedChannel;
import net.dv8tion.jda.api.entities.channel.attribute.ICategorizableChannel;
import net.dv8tion.jda.api.entities.channel.attribute.IGuildChannelContainer;
import net.dv8tion.jda.api.entities.channel.attribute.IMemberContainer;
import net.dv8tion.jda.api.entities.channel.attribute.IPermissionContainer;
import net.dv8tion.jda.api.entities.channel.attribute.IPositionableChannel;
import net.dv8tion.jda.api.entities.channel.attribute.IPostContainer;
import net.dv8tion.jda.api.entities.channel.attribute.ISlowmodeChannel;
import net.dv8tion.jda.api.entities.channel.attribute.IThreadContainer;
import net.dv8tion.jda.api.entities.channel.concrete.Category;
import net.dv8tion.jda.api.entities.channel.concrete.ForumChannel;
import net.dv8tion.jda.api.entities.channel.concrete.NewsChannel;
import net.dv8tion.jda.api.entities.channel.concrete.StageChannel;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.concrete.ThreadChannel;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
import net.dv8tion.jda.api.entities.channel.forums.ForumTag;
import net.dv8tion.jda.api.entities.channel.middleman.AudioChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.entities.channel.middleman.StandardGuildMessageChannel;
import net.dv8tion.jda.api.entities.emoji.RichCustomEmoji;
import net.dv8tion.jda.api.entities.sticker.GuildSticker;
import net.dv8tion.jda.api.exceptions.ErrorResponseException;

public class GuildInfoSaving {
	private static final Logger log = ConsoleLoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
	
	public static void saveServerGeneralData(Guild g, String saveId, boolean allThreads) {
		log.info("Saving guild " + g);
		References.getGeneralServerDataDir(saveId, g.getId()).mkdirs();
		References.saveMap(References.getGeneralServerDataMainFile(saveId, g.getId()), GuildInfoSaving.allGuildDataToMap(g, saveId, allThreads).getMapValue());
		References.saveMap(References.getGeneralServerDataMemberRolesFile(saveId, g.getId()), GuildInfoSaving.allMemberRolesToData(g).getMapValue());
		log.info("Completed saving server general data!");
	}
	
	public static Data allGuildDataToMap(Guild g, String saveId, boolean allThreads) {
		if(g == null) throw new IllegalArgumentException("Provided guild is null");
		Data data = new Data(new HashMap<String, Object>());
		data.putPair("generalInfo", guildGeneralDataToMap(g));
		data.putPair("channelsInfo", allChannelsToData(g, saveId, allThreads));
		data.putPair("rolesInfo", allRolesToData(g));
		data.putPair("emojisInfo", allEmojisToData(g, saveId));
		data.putPair("stickersInfo", allStickersToData(g, saveId));
		DataUtils.removeNulls(data);
		return data;
	}
	
	private static Data guildGeneralDataToMap(Guild g) {
		Data data = new Data(new HashMap<String, Object>());
		data.putPair("guildId", g.getId());
		data.putPair("guildName", g.getName());
		data.putPair("guildOwenerId", g.getOwnerId());
		data.putPair("guildDescription", g.getDescription());
		data.putPair("guildVerificationLevel", g.getVerificationLevel().name());
		data.putPair("guildTimeCreated", GeneralUtils.getDateStringForSaving(g.getTimeCreated()));
		data.putPair("guildAfkTimeout", g.getAfkTimeout().name());
		if(g.getBoostRole()!=null) data.putPair("boostRoleId", g.getBoostRole().getId());
		if(g.getBotRole()!=null) data.putPair("thisBotRoleId", g.getBotRole().getId());
		if(g.getPublicRole()!=null) data.putPair("publicRoleId", g.getPublicRole().getId());
		data.putPair("defaultNotificationLevel", g.getDefaultNotificationLevel().name());
		data.putPair("explicitContentLevel", g.getExplicitContentLevel().name());
		data.putPair("guildNSFWLevel", g.getNSFWLevel().name());
		data.putPair("requiredMFALevel", g.getRequiredMFALevel().name());
		data.putPair("verificationLevel", g.getVerificationLevel().name());
		if(g.getDefaultChannel()!=null) data.putPair("defaultChannelId", g.getDefaultChannel().getId());
		if(g.getAfkChannel()!=null) data.putPair("afkChannelId", g.getAfkChannel().getId());
		if(g.getSystemChannel()!=null) data.putPair("systemChannelId", g.getSystemChannel().getId());
		if(g.getCommunityUpdatesChannel()!=null) data.putPair("communityUpdatesChannelId", g.getCommunityUpdatesChannel().getId());
		// download icon and banner, splash
		// emojis very important and then roles on users
		return data;
	}
	
	private static Data permissionOverrideToData(PermissionOverride p) { // DO I NEED TO SAVE ONLY ONE INSTANCE FOR C AND CATEG
		Data data = new Data(new HashMap<String, Object>());
		List<String> allowedList = new ArrayList<>();
		List<String> deniedList = new ArrayList<>();
		for (Permission allowed : p.getAllowed()) {
			allowedList.add(allowed.name());
		}
		for (Permission denied : p.getDenied()) {
			deniedList.add(denied.name());
		}
		data.putPair("allowed", allowedList);
		data.putPair("denied", deniedList);
		return data;
	}
	
	private static Data allRolesToData(Guild g) {
		Data data = new Data(new ArrayList<Object>());
		for(Role r : g.getRoles()) {
			data.addElem(roleToData(r));
		}
		return data;
	}
	
	private static Data roleToData(Role r) {
		Data data = new Data(new HashMap<String, Object>());
		data.putPair("id", r.getId());
		data.putPair("name", r.getName());
		data.putPair("colorRaw", r.getColorRaw());
		List<String> permsissions = new ArrayList<>();
		for (Permission p : r.getPermissions()) {
			permsissions.add(p.name());
		}
		data.putPair("permissions", permsissions);
		data.putPair("position", r.getPosition());
		data.putPair("isMentionable", r.isMentionable());
		data.putPair("isHoisted", r.isHoisted());
		data.putPair("isManaged", r.isManaged());
		data.putPair("isPublicRole", r.isPublicRole());
		data.putPair("timeCreated", GeneralUtils.getDateStringForSaving(r.getTimeCreated()));
		// r.getIcon().getIcon();
		if(r.getTags()!=null) {
			Data tags = new Data(new HashMap<String, Object>());
			tags.putPair("botId", r.getTags().getBotId());
			tags.putPair("integrationId", r.getTags().getIntegrationId());
			tags.putPair("subscriptionId", r.getTags().getSubscriptionId());
			tags.putPair("isAvailableForPurchase", r.getTags().isAvailableForPurchase());
			tags.putPair("isBoost", r.getTags().isBoost());
			tags.putPair("isIntegration", r.getTags().isIntegration());
			tags.putPair("isLinkedRole", r.getTags().isLinkedRole());
			tags.putPair("hasSubscriptionListing", r.getTags().hasSubscriptionListing());
			
			data.putPair("tags", tags);
		}
		return data;
	}
	
	private static Data allEmojisToData(Guild g, String saveId) {
		Data data = new Data(new ArrayList<Object>());
		for(RichCustomEmoji ej : g.getEmojis()) {
			Data emoji = new Data();
			emoji.putPair("id", ej.getId());
			emoji.putPair("name", ej.getName());
			emoji.putPair("asReactionCode", ej.getAsReactionCode());
			emoji.putPair("imageUrl", ej.getImageUrl());
			emoji.putPair("isManaged", ej.isManaged());
			emoji.putPair("isAnimated", ej.isAnimated());
			emoji.putPair("saveId", saveId); // needs to be here
			
			MediaDownloader.downloadEmoji(ej.getImage(), saveId, ej.getId());
			
			data.addElem(emoji);
		}
		return data;
	}
	
	private static Data allStickersToData(Guild g, String saveId) {
		Data data = new Data(new ArrayList<Object>());
		for(GuildSticker st : g.getStickers()) {
			Data sticker = new Data();
			sticker.putPair("id", st.getId());
			sticker.putPair("name", st.getName());
			sticker.putPair("description", st.getDescription());
			sticker.putPair("iconUrl", st.getIconUrl());
			sticker.putPair("typeName", st.getType().name());
			
			Data formatType = new Data();
			formatType.putPair("name", st.getFormatType().name());
			formatType.putPair("extension", st.getFormatType().getExtension());
			sticker.putPair("formatType", formatType);
			
			List<String> tags = new ArrayList<>();
			for(String s : st.getTags()) {
				tags.add(s);
			}
			sticker.putPair("tags", tags);
			sticker.putPair("saveId", saveId); // needs to be here
			
			MediaDownloader.downloadEmojiViaImageProxy(st.getIcon(), saveId, st.getId());
			
			data.addElem(sticker);
		}
		return data;
	}
	
	private static Data allChannelsToData(Guild g, String saveId, boolean allThreads) {
		Data data = new Data(new ArrayList<Object>());
		for(GuildChannel ch : g.getChannels()) {
			data.addElem(channelToData(ch, saveId));
		}
		
		List<ThreadChannel> threads = new ArrayList<>();
		if(allThreads) {
			List<Long> threadIds = new ArrayList<>();
			ChannelsManager.getAllPossibleThreads(g, threadIds, threads);
		} else threads = g.getThreadChannels();
		
		for(ThreadChannel ch : threads) {
			data.addElem(channelToData(ch, saveId));
		}
		return data;
	}
	
	private static Data channelToData(GuildChannel channel, String saveId) {
		Data data = new Data(new HashMap<String, Object>());
		if(channel instanceof ISnowflake) {
			ISnowflake s = ((ISnowflake) channel);
			data.putPair("id", s.getId());
			data.putPair("timeCreated", GeneralUtils.getDateStringForSaving(s.getTimeCreated()));
		}
		data.putPair("name", channel.getName());
		data.putPair("type", channel.getType().name());
//		data.putPair("type", ((GuildMessageChannel) channel).get);
		Data flags = new Data(new ArrayList<Object>());
		for(ChannelFlag flag : channel.getFlags()) {
			flags.addElem(flag.name());
		}
		data.putPair("flags", flags);
		
		if(channel instanceof ICategorizableChannel) {
			data.putPair("parentCategoryId", ((ICategorizableChannel) channel).getParentCategoryId());
			data.putPair("isSynced", ((ICategorizableChannel) channel).isSynced());
		}
		if(channel instanceof IPermissionContainer) data.putPair("permissionOverrides", getPermsData((IPermissionContainer) channel));
		if(channel instanceof ISlowmodeChannel) data.putPair("slowmode", ((ISlowmodeChannel) channel).getSlowmode());
		if(channel instanceof IAgeRestrictedChannel) data.putPair("isNSFW", ((IAgeRestrictedChannel) channel).isNSFW());
		if(channel instanceof IPositionableChannel) data.putPair("position", ((IPositionableChannel) channel).getPosition());
//		net.dv8tion.jda.api.entities.channel.attribute.
		if(channel instanceof IThreadContainer) {
			IThreadContainer tc = ((IThreadContainer) channel);
			Data threadContainder = new Data(new HashMap<String, Object>());
			threadContainder.putPair("defaultThreadSlowmode", tc.getDefaultThreadSlowmode());
			Data chnls = new Data(new ArrayList<Object>());
			for(ThreadChannel subChannel : tc.getThreadChannels()) {
				chnls.addElem(subChannel.getId());
			}
			threadContainder.putPair("threadChannels", chnls);
			
			data.putPair("threadContainer", threadContainder);
		}
		if(channel instanceof IPostContainer) {
			IPostContainer pc = ((IPostContainer) channel);
			Data postContainder = new Data(new HashMap<String, Object>());
			postContainder.putPair("defaultSortOrderName", pc.getDefaultSortOrder().name());
			
			data.putPair("postContainder", postContainder);
		}
		if(channel instanceof IMemberContainer) {
			IMemberContainer mc = ((IMemberContainer) channel);
			Data members = new Data(new ArrayList<Object>());
			for(Member m : mc.getMembers()) {
				members.addElem(m.getId());
			}
			data.putPair("memberContainderMembers", members);
		}
		if(channel instanceof IGuildChannelContainer) {
			IGuildChannelContainer containder = ((IGuildChannelContainer) channel);
			Data cont = new Data(new HashMap<String, Object>());
			Data chnls = new Data(new ArrayList<Object>());
			for(Category subChannel : (List<Category>) containder.getCategories()) {
				chnls.addElem(subChannel.getId());
			}
			cont.putPair("categories", chnls);
			chnls = new Data(new ArrayList<Object>());
			for(ForumChannel subChannel : (List<ForumChannel>) containder.getForumChannels()) {
				chnls.addElem(subChannel.getId());
			}
			cont.putPair("forumChannels", chnls);
			chnls = new Data(new ArrayList<Object>());
			for(NewsChannel subChannel : (List<NewsChannel>) containder.getNewsChannels()) {
				chnls.addElem(subChannel.getId());
			}
			cont.putPair("newsChannels", chnls);
			chnls = new Data(new ArrayList<Object>());
			for(StageChannel subChannel : (List<StageChannel>) containder.getStageChannels()) {
				chnls.addElem(subChannel.getId());
			}
			cont.putPair("stageChannels", chnls);
			chnls = new Data(new ArrayList<Object>());
			for(TextChannel subChannel : (List<TextChannel>) containder.getTextChannels()) {
				chnls.addElem(subChannel.getId());
			}
			cont.putPair("textChannels", chnls);
			chnls = new Data(new ArrayList<Object>());
			for(ThreadChannel subChannel : (List<ThreadChannel>) containder.getThreadChannels()) {
				chnls.addElem(subChannel.getId());
			}
			cont.putPair("threadChannels", chnls);
			chnls = new Data(new ArrayList<Object>());
			for(VoiceChannel subChannel : (List<VoiceChannel>) containder.getVoiceChannels()) {
				chnls.addElem(subChannel.getId());
			}
			cont.putPair("voiceChannels", chnls);
			
			data.putPair("guildChannelContainer", cont);
		}
		Data specific = new Data(new HashMap<String, Object>());
		if(channel instanceof StandardGuildMessageChannel) {
			StandardGuildMessageChannel st = ((StandardGuildMessageChannel) channel);
			Data standart = new Data(new HashMap<String, Object>());
			standart.putPair("topic", st.getTopic());
			
			specific.putPair("standartChannel", standart);
		}
//		if(channel instanceof TextChannel) {
//			TextChannel t = ((TextChannel) channel);
//			Data text = new Data(new HashMap<String, Object>());
//			text.putPair("topic", t.isgetTopic());
//			
//			specific.putPair("textChannel", text);
//		}
		if(channel instanceof Category) {
			Category ct = ((Category) channel);
			Data category = new Data(new HashMap<String, Object>());
			Data chnls = new Data(new ArrayList<Object>());
			for(GuildChannel subChannel : ct.getChannels()) {
				chnls.addElem(subChannel.getId());
			}
			category.putPair("channelIds", chnls);
			chnls = new Data(new ArrayList<Object>());
			for(ForumChannel subChannel : ct.getForumChannels()) {
				chnls.addElem(subChannel.getId());
			}
			category.putPair("forumChannels", chnls);
			chnls = new Data(new ArrayList<Object>());
			for(NewsChannel subChannel : ct.getNewsChannels()) {
				chnls.addElem(subChannel.getId());
			}
			category.putPair("newsChannels", chnls);
			chnls = new Data(new ArrayList<Object>());
			for(StageChannel subChannel : ct.getStageChannels()) {
				chnls.addElem(subChannel.getId());
			}
			category.putPair("stageChannels", chnls);
			chnls = new Data(new ArrayList<Object>());
			for(TextChannel subChannel : ct.getTextChannels()) {
				chnls.addElem(subChannel.getId());
			}
			category.putPair("textChannels", chnls);
			chnls = new Data(new ArrayList<Object>());
			for(VoiceChannel subChannel : ct.getVoiceChannels()) {
				chnls.addElem(subChannel.getId());
			}
			category.putPair("voiceChannels", chnls);
			
			specific.putPair("category", category);
		}
		if(channel instanceof ThreadChannel) {
			specific.putPair("thread", threadChannelToData((ThreadChannel) channel, saveId));
		}
		if(channel instanceof ForumChannel) {
			ForumChannel f = ((ForumChannel) channel);
			Data forum = new Data(new HashMap<String, Object>());
			forum.putPair("forumTopic", f.getTopic());
			forum.putPair("defaultLayout", f.getDefaultLayout().name());
			forum.putPair("defaultReactionReactionCode", f.getDefaultReaction().getAsReactionCode());
			Data avaliableTags = new Data(new ArrayList<Object>());
			for(ForumTag tg : f.getAvailableTags()) {
				avaliableTags.addElem(forumTagToData(tg));
			}
			forum.putPair("isTagRequired", f.isTagRequired());
			forum.putPair("avaliableTags", avaliableTags);
			
			specific.putPair("forum", forum);
		}
		if(channel instanceof AudioChannel) {
			AudioChannel v = ((AudioChannel) channel);
			Data audioChannel = new Data(new HashMap<String, Object>());
			audioChannel.putPair("regionRaw", v.getRegionRaw());
			audioChannel.putPair("bitrate", v.getBitrate());
			Data region = new Data(new HashMap<String, Object>());
			region.putPair("emoji", v.getRegion().getEmoji());
			region.putPair("key", v.getRegion().getKey());
			region.putPair("name", v.getRegion().getName());
			region.putPair("isVip", v.getRegion().isVip());
			audioChannel.putPair("region", region);
			audioChannel.putPair("userLimit", v.getUserLimit());
			audioChannel.putPair("isSynced", v.isSynced());
			
			specific.putPair("audioChannel", audioChannel);
		}
		if(channel instanceof StageChannel) {
			StageChannel n = ((StageChannel) channel);
			Data stageChannelChannel = new Data(new HashMap<String, Object>());
			stageChannelChannel.putPair("instanceTopic", n.getStageInstance().getTopic());
			stageChannelChannel.putPair("instancePrivacyLevel", n.getStageInstance().getPrivacyLevel().name());
			
			specific.putPair("stageChannel", stageChannelChannel);
			// is member
		}
//		if(channel instanceof NewsChannel) {
//			NewsChannel n = ((NewsChannel) channel);
//			Data stageChannelChannel = new Data(new HashMap<String, Object>());
//			
//			specific.putPair("newsChannel", stageChannelChannel);
//		}
		
		data.putPair("typeSpecific", specific);
		return data;
	}
	
	private static Data threadChannelToData(ThreadChannel th, String saveId) {
		Data thread = new Data(new HashMap<String, Object>());
		thread.putPair("threadParentChannelId", th.getParentChannel().getId());
		thread.putPair("ownerId", th.getOwnerId());
		Data appliedTags = new Data(new ArrayList<Object>());
		for(ForumTag tg : th.getAppliedTags()) {
			appliedTags.addElem(forumTagToData(tg));
		}
		thread.putPair("autoArchiveDuration", th.getAutoArchiveDuration().getMinutes());
		thread.putPair("appliedTags", appliedTags);
		thread.putPair("threadParentChannelType", th.getParentChannel().getType().name());
		thread.putPair("isArchived", th.isArchived());
		if(!th.isPublic()) thread.putPair("isInvitable", th.isInvitable());
		thread.putPair("isJoined", th.isJoined());
		thread.putPair("isLocked", th.isLocked());
		thread.putPair("isPublic", th.isPublic());
		
		thread.putPair("ownerId", th.getOwnerId());
		thread.putPair("saveId", saveId);
		try {
			Message startMessage = th.retrieveStartMessage().complete();
			thread.putPair("startMessage", SavingMessages.messageToData(startMessage, th.getGuild().getId(), th.getId(), saveId, "StartMessage", true));
		} catch (ErrorResponseException e) {
			
		} catch (Throwable e) {
			e.printStackTrace();
		}
		
		return thread;
	}
	
	private static Data forumTagToData(ForumTag tg) {
		Data tag = new Data(new HashMap<String, Object>());
		tag.putPair("id", tg.getId());
		tag.putPair("name", tg.getName());
		tag.putPair("position", tg.getPosition());
		if(tg.getEmoji()!=null) tag.putPair("emojiReactionCode", tg.getEmoji().getAsReactionCode());
		tag.putPair("timeCreated", GeneralUtils.getDateStringForSaving(tg.getTimeCreated()));
		tag.putPair("isModerated", tg.isModerated());
		return tag;
	}
	
	private static Data getPermsData(IPermissionContainer container) {
		Data data = new Data(new HashMap<String, Object>());
		Data roleOverrides = new Data(new ArrayList<Object>());
		for(PermissionOverride override : container.getRolePermissionOverrides()) {
			Data role = new Data(new HashMap<String, Object>());
			role.putPair("id", override.getRole().getId());
			role.putPair("permissionOverride", permissionOverrideToData(override));
			roleOverrides.addElem(role);
		}
		Data memberOverrides = new Data(new ArrayList<Object>());
		for(PermissionOverride override : container.getMemberPermissionOverrides()) {
			Data member = new Data(new HashMap<String, Object>());
			member.putPair("id", override.getMember().getId());
			member.putPair("permissionOverride", permissionOverrideToData(override));
			memberOverrides.addElem(member);
		}
		data.putPair("rolePermissionOverrides", roleOverrides);
		data.putPair("memberPermissionOverrides", memberOverrides);
		return data;
	}
	
	public static Data allMemberRolesToData(Guild g) {
		Data data = new Data();
		Data allMembers = new Data(new ArrayList<Data>());
		for(Member m : g.getMembers()) {
			Data memberData = new Data();
			List<String> roles = new ArrayList<>();
			for(Role r : m.getRoles()) {
				roles.add(r.getId());
			}
			memberData.putPair("roles", roles);
			memberData.putPair("id", m.getId());
			
			allMembers.addElem(memberData);
		}
		data.putPair("memberRoleIds", allMembers);
		return data;
	}
}
