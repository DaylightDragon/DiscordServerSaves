package org.daylight.jda.utils;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.invoke.MethodHandles;

import org.daylight.jda.utils.logging.slf4j.Colors;
import org.daylight.jda.utils.logging.slf4j.ConsoleLoggerFactory;
import org.slf4j.Logger;

import net.dv8tion.jda.api.entities.channel.middleman.GuildMessageChannel;

public class ExceptionHandling {
	private static final Logger log = ConsoleLoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
	
	public static String getStackTraceText(Throwable throwable) {
	     StringWriter writer = new StringWriter();
	     PrintWriter printWriter = new PrintWriter(writer);
	     throwable.printStackTrace(printWriter);
	     return writer.getBuffer().toString();
	}
	
	public static String cutOffStacktraceEndingForChat(Throwable e) {
		return cutOffStacktraceEnding(e, "**", "**", false);
	}
	
	public static String cutOffStacktraceEndingForConsole(Throwable e) {
		return cutOffStacktraceEnding(e, Colors.BOLD + "", Colors.RESET_BOLD + "", true);
//		return cutOffStacktraceEnding(e, "", "", true);
	}
	
	private static String cutOffStacktraceEnding(Throwable e, String boldStart, String boldEnd, boolean printFull) {
		String ownStart = "org.daylight";
		String fileLineColor = Colors.foreground256(39);
		String specialFileLineColor = Colors.foreground256(160);
		
	    String stacktraceText = getStackTraceText(e);
	    
	    boolean startedImportant = false;
	    if(printFull) startedImportant = true;
	    String[] lines = stacktraceText.split("\n");
	    String result = "";
	    for (int i = lines.length - 1; i >= 0; i--) {
	    	String line = lines[i];
//	    	String updatedLine = line.replaceFirst("(\\()(.+)(\\))", "$1YOUR_STRING$3");
	    	if(i == 0) result = boldStart + line.substring(0, line.length()-1) + boldEnd + "\n" + result;
	    	else if(startedImportant || line.contains(ownStart)) {
	    		if(!boldStart.equals("**") && !boldEnd.equals("**")) {
		    		try {
			    		line = line.replaceAll("\\(", fileLineColor + "\\("); // 44
			    		line = line.replaceAll("\\)",  "\\)" + Colors.RESET);
		    		} catch (IndexOutOfBoundsException e1) {}
		    	}
	    		if(line.contains(ownStart)) {
	    			line = line.replace(fileLineColor, specialFileLineColor);
	    			result = boldStart + line.substring(0, line.length()-1) + boldEnd + "\n" + result;
	    		}
	    		else result = line + result;
	    		startedImportant = true;
	    	}
	    }
	    
		//String result = "";
		//for (int i = e.getStackTrace().length - 1; i >= 0; i--) {
			//StackTraceElement el = e.getStackTrace()[i];
			//if(el.getClassName().startsWith(ownStart)) {
			//	result += el.toString();
			//}
			//sString fullName = el.getClassName();
			//String lastPart = el.getFileName();
			//System.out.println(fullName);
			//System.out.println(lastPart);
			//System.out.println(fullName.substring(0, fullName.length() - lastPart.length() + 6)); // 5 = .java length
		//}
		return result;
	}
	
	public static void executeOrPrintToChannel(GuildMessageChannel channel, Runnable r) {
		executeOrPrintToChannel(channel, r, null, null);
	}
	
	public static void executeOrPrintToChannel(GuildMessageChannel channel, Runnable r, Runnable onError, String header) {
		try {
			r.run();
		} catch (Throwable e1) {
    		try {
    			log.error("An exception in MessageListener:");
    			log.error(cutOffStacktraceEndingForConsole(e1));
    			String text = "Произошла ошибка:";
    			if(header!=null) text = header;
    			text += "\n" + ExceptionHandling.cutOffStacktraceEndingForChat(e1);
    			if(channel!=null) JdaUtils.sendPossiblyMultipleMessages(channel, text, null, null, false);
    			if(onError != null) onError.run();
    		} catch (Throwable e2) {
    			log.error("Exception in alerting about an exception:");
    			e2.printStackTrace();
    		}
		}
	}
}