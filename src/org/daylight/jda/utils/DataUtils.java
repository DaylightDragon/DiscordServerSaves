package org.daylight.jda.utils;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class DataUtils {
	@SuppressWarnings("unchecked")
	public static void removeNulls(Object data) {
		if(data instanceof Map<?, ?>) {
			Map<String, Object> map = (Map<String, Object>) data;
			Object[] keys = map.keySet().toArray();
			for(Object key : keys) {
				if(map.get(key) == null) {
					map.remove(key);
				} else removeNulls(map.get(key));
			}
		} else if(data instanceof List<?>) {
			List<Object> list = (List<Object>) data;
			int size = list.size(); // TODO check that there is no unintentional "i < list.size()" in a for loop when it's getting elements removed
			for(int i = 0; i < size; i++) {
				if(list.get(i) == null) {
					list.remove(i);
				} else removeNulls(list.get(i));
			}
		} // else throw new IllegalArgumentException("Unexpected argument type");
	}
}
