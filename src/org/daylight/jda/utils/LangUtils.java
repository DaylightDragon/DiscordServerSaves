package org.daylight.jda.utils;

public class LangUtils {
	public static String getEnabledDisabled(boolean value, int gender) {
		if(value) {
			if(gender == 0) return "Включено";
			else if(gender == 1) return "Включен";
			else if(gender == 2) return "Включена";
			else if(gender == 3) return "Включены";
			else return "Enabled";
		}
		else {
			if(gender == 0) return "Выключено";
			else if(gender == 1) return "Выключен";
			else if(gender == 2) return "Выключена";
			else if(gender == 3) return "Выключены";
			else return "Disabled";
		}
	}
	
	public static int checkForAnyBoolean(String s) {
		if(s.equals("1") || s.equalsIgnoreCase("true") || s.equalsIgnoreCase("on")) return 1;
		if(s.equals("0") || s.equalsIgnoreCase("false") || s.equalsIgnoreCase("off")) return 0;
		return -1;
	}
	
	public static String getUsualEnding(int amount) {
		if(amount%10 == 1) return "е";
		if(amount%10 > 1 && amount%10 < 5) return "я";
		return "й";
	}
}
