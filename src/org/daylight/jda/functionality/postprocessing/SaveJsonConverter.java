package org.daylight.jda.functionality.postprocessing;

import static org.daylight.jda.data.References.getChannelMessagesDir;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.util.ArrayList;
import java.util.List;

import org.daylight.jda.data.References;
import org.daylight.jda.functionality.ChannelsManager;
import org.daylight.jda.functionality.datatypes.Data;
import org.daylight.jda.functionality.datatypes.StoredMessage;
import org.daylight.jda.functionality.loading.LoadingMessagesPackager;
import org.daylight.jda.utils.YamlOperations;
import org.daylight.jda.utils.logging.slf4j.ConsoleLoggerFactory;
import org.slf4j.Logger;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonIOException;

public class SaveJsonConverter {
	private static final Logger log = ConsoleLoggerFactory.getLogger(MethodHandles.lookup().lookupClass());
	
	private static int minLength = 1;
	private static int maxLength = 300;
	
	private static int c = 0;
	
	public static List<String> getChannel(String guildIdFrom, String channelIdFrom, String saveId) {
		if(!getChannelMessagesDir(saveId, channelIdFrom + "").exists()) {
			log.warn(channelIdFrom + " hasn't been saved and can't be loaded!");
			return null;
		}
		
		List<String> texts = new ArrayList<>();
		int lastSaveNum = ChannelsManager.getLastSaveNumber(saveId, channelIdFrom);
		for (int saveNum = 1; saveNum <= lastSaveNum; saveNum++) {
			Data fullData = new Data(YamlOperations.legacyLoadYaml(new File(getChannelMessagesDir(saveId, channelIdFrom), saveNum + ".messages")));
			List<Object> allMessagesList = fullData.getKey("messages").getListValue();
			for (int jForMessagesList = 0; jForMessagesList < allMessagesList.size(); jForMessagesList++) {
				c++;
				Data data = new Data(allMessagesList.get(jForMessagesList));
				String text = data.getKey("contentRaw").getStringValue().strip();
				if(text.length() > maxLength || text.length() < minLength) continue;
				texts.add(text);
			}
		}
		
		return texts;
	}
	
	public static void saveDataToJson(List<String> data, String path) {
		if(data == null) return;
		
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		
		try(FileWriter fw = new FileWriter(path)) {
			gson.toJson(data, fw);
		} catch (JsonIOException e) {
			e.printStackTrace();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	public static void saveChannel(String channel) {
//		System.out.println(getChannel("1040201228682006538", channel, "MainSave1").size());
		saveDataToJson(getChannel("1040201228682006538", channel, "MainSave1"), "D:\\Stuff\\Development\\AI\\SentimentAnalysis\\Dataset\\Raw\\" + channel + ".json");
	}
	
	public static void main(String[] args) {
//		saveChannel("1040201228682006547");
		c = 0;
		for(File f : new File("D:\\Stuff\\Development\\JDA\\ServerSaves\\Data\\Saves\\MainSave1\\ChannelMessages").listFiles()) {
//			System.out.println(f.getName());
			saveChannel(f.getName());
		}
		System.out.println(c);
	}
}
