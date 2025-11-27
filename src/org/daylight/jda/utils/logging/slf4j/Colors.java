package org.daylight.jda.utils.logging.slf4j;

public enum Colors {
	
	RESET("\u001B[0m"),
    BLACK("\u001B[30m"),
    RED("\u001B[31m"),
    GREEN("\u001B[32m"),
    YELLOW("\u001B[33m"),
    BLUE("\u001B[34m"),
    MAGENTA("\u001B[35m"),
    CYAN("\u001B[36m"),
    WHITE("\u001B[37m"),
	BOLD("\u001B[1m"),
	DIM_FAINT("\u001B[2m"),
	ITALIC("\u001B[3m"),
	UNDERLINE("\u001B[4m"),
	BLINKING("\u001B[5m"),
	INVERSE("\u001B[7m"),
	HIDDEN("\u001B[8m"),
	STRIKETHROUGH("\u001B[9m"),
	RESET_BOLD("\u001B[22m"),
	RESET_DIM_FAINT("\u001B[22m"),
	RESET_ITALIC("\u001B[23m"),
	RESET_UNDERLINE("\u001B[24m"),
	RESET_BLINKING("\u001B[25m"),
	RESET_REVERSE("\u001B[27m"),
	RESET_HIDDEN("\u001B[28m"),
	RESET_STRIKETHROUGH("\u001B[29m");

    private final String code;

    Colors(String code) {
        this.code = code;
    }

    @Override
    public String toString() {
        return code;
    }
    
    public static String background256(int code) {
    	return "\u001B[48;5;" + code + "m";
    }
    
    public static String foreground256(int code) {
    	return "\u001B[38;5;" + code + "m";
    }
    
    public static String backgroundRGB(String rbgWithSemicolons) {
    	return "\u001B[48;2;" + rbgWithSemicolons + "m";
    }
    
    public static String foregroundRGB(String rbgWithSemicolons) {
    	return "\u001B[38;2;" + rbgWithSemicolons + "m";
    }
    
    public static String backgroundRGB(int r, int g, int b) {
    	return "\u001B[48;2;" + r + ";" + g + ";" + b + "m";
    }
    
    public static String foregroundRGB(int r, int g, int b) {
    	return "\u001B[38;2;" + r + ";" + g + ";" + b + "m";
    }
}
