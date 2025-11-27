package org.daylight.jda.utils;

import java.io.File;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

import org.daylight.jda.data.References;
import org.daylight.jda.utils.logging.slf4j.ConsoleLoggerFactory;
import org.slf4j.Logger;

import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.entities.Message.Attachment;
import net.dv8tion.jda.api.entities.MessageEmbed.AuthorInfo;
import net.dv8tion.jda.api.entities.MessageEmbed.Footer;
import net.dv8tion.jda.api.entities.MessageEmbed.ImageInfo;
import net.dv8tion.jda.api.entities.MessageEmbed.Thumbnail;
import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;
import net.dv8tion.jda.api.entities.channel.middleman.StandardGuildMessageChannel;
import net.dv8tion.jda.api.entities.sticker.StickerItem;
import net.dv8tion.jda.api.utils.FileUpload;
import net.dv8tion.jda.api.utils.ImageProxy;

public class MediaDownloader {
	private static final Logger log = ConsoleLoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
	private static final boolean printActionTypes = true;
	
	private static File getFile(String path) {
		return getFile(new File(path));
	}
	
	private static File getFile(File f) {
		f.getParentFile().mkdirs();
		try {
			f.createNewFile();
		} catch (IOException e) {
			e.printStackTrace();
		}
		
		return f;
	}
	
	private static Map<String, Object> uploadFileAndGetLinks(File f, GuildMessageChannel channelToStore) {
		Message m = channelToStore.sendFiles(FileUpload.fromData(f)).complete();
		Map<String, Object> data = new HashMap<>();
		data.put("url", m.getAttachments().get(0).getUrl());
		data.put("proxyUrl", m.getAttachments().get(0).getProxyUrl());
		return data;
	}
	
	private static File tryToDownload(CompletableFuture<File> cf) {
		return tryToDownload(cf, false);
	}
	
	private static File tryToDownload(CompletableFuture<File> cf, boolean wResult) {
		try {
			if(wResult) return cf.get();
			else return null;
		} catch (InterruptedException e) {
			e.printStackTrace();
		} catch (ExecutionException e) {
			e.printStackTrace();
		}
		return null;
	}
	
	public static String downloadEmbedAuthorIcon(String saveId, String channelId, String messageId, String saveNum, int embedNumber, AuthorInfo authorInfo) {
		if(authorInfo==null || authorInfo.getProxyIcon()==null) return "";
		if(printActionTypes) log.info("Downloading embed author icon for message " + messageId + " in channel " + channelId);
		String ext = GeneralUtils.getFileExtention(authorInfo.getIconUrl());
		File f = getFile(new File(References.getChannelEmbedAuthorIconsDir(saveId, channelId), saveNum + "/" + messageId + "/" + embedNumber + ext));
		tryToDownload(authorInfo.getProxyIcon().downloadToFile(f));
		return ext;
	}
	
	public static String downloadEmbedFooterIcon(String saveId, String channelId, String messageId, String saveNum, int embedNumber, Footer footer) {
		if(footer==null || footer.getProxyIcon()==null) return "";
		if(printActionTypes) log.info("Downloading embed footer icon for message " + messageId + " in channel " + channelId);
		String ext = GeneralUtils.getFileExtention(footer.getIconUrl());
		File f = getFile(new File(References.getChannelEmbedFooterIconsDir(saveId, channelId), saveNum + "/" + messageId + "/" + embedNumber + ext));
		tryToDownload(footer.getProxyIcon().downloadToFile(f));
		return ext;
	}
	
	public static String downloadEmbedImage(String saveId, String channelId, String messageId, String saveNum, int embedNumber, ImageInfo imageInfo) {
		if(imageInfo==null || imageInfo.getProxy()==null) return "";
		if(printActionTypes) log.info("Downloading embed image for message " + messageId + " in channel " + channelId);
		String ext = GeneralUtils.getFileExtention(imageInfo.getUrl());
		File f = getFile(new File(References.getChannelEmbedImagesDir(saveId, channelId), saveNum + "/" + messageId + "/" + embedNumber + ext));
	//			if(imageInfo.getWidth() > 0 && imageInfo.getHeight() > 0) tryToDownload(imageInfo.getProxy().downloadToFile(f, imageInfo.getWidth(), imageInfo.getHeight()));
		tryToDownload(imageInfo.getProxy().downloadToFile(f));
		return ext;
	}
	
	public static String downloadEmbedThumbnail(String saveId, String channelId, String messageId, String saveNum, int embedNumber, Thumbnail thumbnail) {
		if(thumbnail==null || thumbnail.getProxy()==null) return "";
		if(printActionTypes) log.info("Downloading embed thumbnail for message " + messageId + " in channel " + channelId);
		String ext = GeneralUtils.getFileExtention(thumbnail.getUrl());
		File f = getFile(new File(References.getChannelEmbedThumbnailImagesDir(saveId, channelId), saveNum + "/" + messageId + "/" + embedNumber + ext));
//			if(thumbnail.getWidth() > 0 && thumbnail.getHeight() > 0) tryToDownload(thumbnail.getProxy().downloadToFile(f, thumbnail.getWidth(), thumbnail.getHeight()));
		tryToDownload(thumbnail.getProxy().downloadToFile(f));
		return ext;
	}
	
	public static void downloadAttachmentFile(String saveId, String channelId, String messageId, String saveNum, int attachmentNumber, Attachment attachment) {
		if(attachment==null || attachment.getProxy()==null) return;
		if(printActionTypes) log.info("Downloading attachment for message " + messageId + " in channel " + channelId);
		String ext = attachment.getFileExtension();
		if(ext == null) ext = "";
		else ext = "." + ext;
		File f = getFile(new File(References.getChannelAttachmentsDir(saveId, channelId), saveNum + "/" + messageId + "/" + attachmentNumber + ext));
		f.getParentFile().mkdirs();
		try {
			f.createNewFile();
		} catch (IOException e) {
			e.printStackTrace();
		}
//		if(attachment.getWidth() > 0 && attachment.getHeight() > 0) tryToDownload(attachment.getProxy().downloadToFile(f, attachment.getWidth(), attachment.getHeight()), true);
		tryToDownload(attachment.getProxy().downloadToFile(f), true);
	}
	
	public static Map<String, Object> downloadUserAvatar(ImageProxy image, long userId, String type, String ext) {
		if(image==null) return null;
		else {
			if(printActionTypes) log.info("Downloading user avatar " + userId);
			Map<String, Object> theMap = null;
			File f = getFile(new File(References.getUserAvatarsDir(), userId + "/" + type + ext));
			try {
				f.createNewFile();
			} catch (IOException e) {
				e.printStackTrace();
			}
			CompletableFuture<File> result = image.downloadToFile(f);
			if(type.equals("final")) {
				theMap = uploadFileAndGetLinks(tryToDownload(result, true), References.mainDataStorageChannel);
			}
			f = getFile(new File(References.getUserAvatarsDir(), userId + "/" + type + "_high_quality" + ext));
			try {
				f.createNewFile();
			} catch (IOException e) {
				e.printStackTrace();
			}
			image.downloadToFile(f, 4096);
			return theMap;
		}
	}
	
	public static void downloadSticker(String saveId, StickerItem st, String ext) {
		if(st==null || st.getIcon()==null) return;
		else {
			File f = getFile(new File(References.getStickersDir(saveId), st.getId() + ext));
			boolean download = !f.exists();
			try {
				if((f.exists() && Files.size(f.toPath())==0)) download = true;
			} catch (IOException e) {
				e.printStackTrace();
			}
			if(download) {
				if(printActionTypes) log.info("Downloading sticker \"" + st.getName() + "\" (" + st.getId() + ")");
				tryToDownload(new ImageProxy(st.getIconUrl()).downloadToFile(f));
			}
//			System.out.println();
		}
	}
	
	public static String downloadEmoji(ImageProxy image, String saveId, String emojiId) {
		if(image==null) return "";
		String ext = GeneralUtils.getFileExtention(image.getUrl());
		File f = getFile(new File(References.getEmojisDir(saveId), emojiId + ext));
		boolean download = !f.exists();
		try {
			if((f.exists() && Files.size(f.toPath())==0)) download = true;
		} catch (IOException e) {
			e.printStackTrace();
		}
		if(download) {
			if(printActionTypes) log.info("Downloading emoji " + emojiId);
			tryToDownload(image.downloadToFile(f));
		}
		return ext;
	}
	
	public static String downloadEmojiViaImageProxy(ImageProxy image, String saveId, String stickerId) {
		if(image==null) return "";
		String ext = GeneralUtils.getFileExtention(image.getUrl());
		File f = getFile(new File(References.getStickersDir(saveId), stickerId + ext));
		boolean download = !f.exists();
		try {
			if((f.exists() && Files.size(f.toPath())==0)) download = true;
		} catch (IOException e) {
			e.printStackTrace();
		}
		if(download) {
			if(printActionTypes) log.info("Downloading sticker via image proxy " + stickerId);
			tryToDownload(image.downloadToFile(f));
		}
		return ext;
	}
}
