package org.daylight.jda.utils;

import java.io.File;
import java.io.FileFilter;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

public class GeneralUtils {
	public static void sleepForTheDelay(int delay) {
		try { Thread.sleep(delay); } catch (InterruptedException e) { e.printStackTrace(); }
	}
	
	public static boolean isEmoji(String text){
	    return text.matches("(?:[\uD83C\uDF00-\uD83D\uDDFF]|[\uD83E\uDD00-\uD83E\uDDFF]|" +
	            "[\uD83D\uDE00-\uD83D\uDE4F]|[\uD83D\uDE80-\uD83D\uDEFF]|" +
	            "[\u2600-\u26FF]\uFE0F?|[\u2700-\u27BF]\uFE0F?|\u24C2\uFE0F?|" +
	            "[\uD83C\uDDE6-\uD83C\uDDFF]{1,2}|" +
	            "[\uD83C\uDD70\uD83C\uDD71\uD83C\uDD7E\uD83C\uDD7F\uD83C\uDD8E\uD83C\uDD91-\uD83C\uDD9A]\uFE0F?|" +
	            "[\u0023\u002A\u0030-\u0039]\uFE0F?\u20E3|[\u2194-\u2199\u21A9-\u21AA]\uFE0F?|[\u2B05-\u2B07\u2B1B\u2B1C\u2B50\u2B55]\uFE0F?|" +
	            "[\u2934\u2935]\uFE0F?|[\u3030\u303D]\uFE0F?|[\u3297\u3299]\uFE0F?|" +
	            "[\uD83C\uDE01\uD83C\uDE02\uD83C\uDE1A\uD83C\uDE2F\uD83C\uDE32-\uD83C\uDE3A\uD83C\uDE50\uD83C\uDE51]\uFE0F?|" +
	            "[\u203C\u2049]\uFE0F?|[\u25AA\u25AB\u25B6\u25C0\u25FB-\u25FE]\uFE0F?|" +
	            "[\u00A9\u00AE]\uFE0F?|[\u2122\u2139]\uFE0F?|\uD83C\uDC04\uFE0F?|\uD83C\uDCCF\uFE0F?|" +
	            "[\u231A\u231B\u2328\u23CF\u23E9-\u23F3\u23F8-\u23FA]\uFE0F?)+");
	}
	
	public static boolean consistsOfEmojis(String text) {
		if(isEmoji(text)) return true;
//		System.out.println(isEmoji(text));
//		System.out.println(text.equals(text.charAt(0) + ""));
//		System.out.println(text);
//		System.out.println(text.charAt(0) + "");
		for (int i = 0; i < text.length(); i++) {
//			System.out.println(Character.isWhitespace(text.charAt(i)) + " " + isEmoji(text.charAt(i) + ""));
			if(!Character.isWhitespace(text.charAt(i)) && !isEmoji(text.charAt(i) + "")) return false;
		}
		return true;
	}
	
	public static String getFileExtention(String url) {
		if(url==null) throw new IllegalArgumentException("Passed null to getFileExtention!");
		String result = "";
		for(int i = url.length()-1; i >= 0; i--) {
			char c = url.charAt(i);
			result = c + result;
			if(c=='?') result = "";
			if(c=='.') {
				String badSymbols = "\\/:*?\"<>|";
		        int index = StringUtils.indexOfAny(result, badSymbols.toCharArray());
		        if(index > 0) result = result.substring(0, index);
				return result;
			}
		}
		
		return "";
	}
	
	public static String getDateStringForSaving(OffsetDateTime date) {
		return date.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
	}
	
	public static File findFileByName(File folder, String targetName) {
		File[] files = folder.listFiles(new FileFilter() {
			@Override
			public boolean accept(File f) {
				String fName = f.getName();
				int lastDot = fName.lastIndexOf(".");
//				System.out.println(fName);
//				System.out.println(lastDot);
				if(lastDot < 0) return fName.equals(targetName);
				else {
//					System.out.println(fName.substring(0, lastDot));
					return fName.substring(0, lastDot).equals(targetName);
				}
			}
		});
		if(files.length > 0) return files[0];
		else return null;
	}
	
	public static boolean areListsIdentical(List<Object> l1, List<Object> l2) {
		for(Object o : l1) {
			if(!l2.contains(o)) return false;
		}
		for(Object o : l2) {
			if(!l1.contains(o)) return false;
		}
		return true;
	}
}
