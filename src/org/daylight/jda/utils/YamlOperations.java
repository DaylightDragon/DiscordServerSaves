package org.daylight.jda.utils;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.daylight.jda.functionality.datatypes.Data;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;

public class YamlOperations {
	public static Map<String, Object> legacyLoadYaml(String f) {
		return legacyLoadYaml(new File(f));
	}
	
	public static Map<String, Object> legacyLoadYaml(File f) {
		//f.getParentFile().mkdirs();
		Yaml y = new Yaml();
		Map<String, Object> data = null;
		FileInputStream fi = null;
		try {
			fi = new FileInputStream(f);
			data = y.load(fi);
		} catch (FileNotFoundException e) {
//			e.printStackTrace();
		}
		if(fi!=null)
			try {
				fi.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		return data;
	}
	
	public static Data loadYaml(String f) {
		return loadYaml(new File(f));
	}
	
	public static Data loadYaml(File f) {
		Map<String, Object> m = legacyLoadYaml(f);
		if(m != null) return new Data(m);
		else return new Data();
	}
	
	public static Object getValue(Map<String, Object> y, String key) throws Exception {
		String[] parts = key.split("\\.");
		if(parts.length==1) return y.get(key);
		return getDeeperValue(y, key);
	}
	
	@SuppressWarnings("unchecked")
	private static Object getDeeperValue(Map<String, Object> y, String key) throws Exception { // directory_permissions.dirperms.default
		String[] parts = key.split("\\.");
		Object o = y.get(parts[0]);
		if(o instanceof Map && parts.length>1) {
			return getDeeperValue((Map<String, Object>) o, key.substring(1 + parts[0].length()));
		} else {
			if(parts.length==1) {
				return y.get(key);
			} else {
//				throw new Exception("Such key doesn't exist!");
				return null;
			}
		}
	}
	
	public static void setValue(Map<String, Object> y, String key, Object value) throws IllegalArgumentException {
		setDeeperValue(y, key, value, false);
	}
	
	public static void setValue(Map<String, Object> y, String key, Object value, boolean removeSpareData) throws IllegalArgumentException {
		String[] parts = key.split("\\.");
		if(parts.length==1) y.put(key, value);
		else setDeeperValue(y, key, value, removeSpareData);
	}
	
	private static void setDeeperValue(Map<String, Object> y, String key, Object value) throws IllegalArgumentException {
		setDeeperValue(y, key, value, false);
	}
	
	@SuppressWarnings("unchecked")
	private static void setDeeperValue(Map<String, Object> y, String key, Object value, boolean removeSpareData) throws IllegalArgumentException { // directory_permissions.dirperms.default
		String[] parts = key.split("\\.");
		Object o = y.get(parts[0]);
		if(o instanceof Map && parts.length>1) {
			System.out.println(1);
			setDeeperValue((Map<String, Object>) o, key.substring(1 + parts[0].length()), value);
		} else {
			System.out.println(2);
			if(parts.length==1) {
				System.out.println(3);
				if(value==null) y.remove(key);
				else y.put(key, value);
			} else {
				System.out.println("4 " + y.toString() + " " + key);
				if(o instanceof Map) {
					y.put(parts[0], new HashMap<String, Object>()); // lazy fix, was above but sometimes erased some branches/maps
					setDeeperValue((Map<String, Object>) o, key.substring(1 + parts[0].length()), value);
				} else {
					if(removeSpareData) {
						y.put(parts[0], new HashMap<String, Object>());
						setDeeperValue((Map<String, Object>) y.get(parts[0]), key.substring(1 + parts[0].length()), value);
					} else throw new IllegalArgumentException("The class \"" + o.getClass().getName() + "\" is not supported for setting value inside of it in a config!");
				}
//				throw new Exception("Such key doesn't exist!");
			}
		}
	}
	
	public static void saveYaml(Data d, File f) throws IOException {
		saveYaml(d.getMapValue(), f);
	}
	
	public static void saveYaml(Map<String, Object> y, File f) throws IOException { // TODO check changes
		boolean doThat = true;
		try {
			Map<String, Object> map = legacyLoadYaml(f);
			if(map!=null && map.equals(y)) doThat = false;
		} catch (Throwable e) {}
		FileWriter writer = null;
		if(doThat) { // loadYaml(f)==null ADDED after copying from original (PcControlServer code)
			f.getParentFile().mkdirs();
			f.createNewFile();
			writer = new FileWriter(f);
			final DumperOptions options = new DumperOptions();
		    options.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
		    options.setPrettyFlow(true);
			Yaml yaml = new Yaml(options);
			yaml.dump(y, writer);
		}
		if(writer!=null) writer.close();
	}
	
	public static void main(String[] args) throws Exception {
//		System.out.println("jhgjk".split("\\.").length);
		File f = new File("D:\\Stuff\\Development\\PcControl\\groupsConfigConcept.yml");
		Map<String, Object> map = legacyLoadYaml(f);
		
		List<String> l = new ArrayList<>();
		l.add("dhgfh");
		l.add("ddfhgh");
		l.add("dhdfdgngfh");
		l.add("dhgfghjghjghjh");
		
		System.out.println(getValue(map, "permissions"));
		setValue(map, "asdf", true, true);
		saveYaml(map, f);
	}
}
