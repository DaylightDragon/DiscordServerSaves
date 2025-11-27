package org.daylight.jda.functionality.datatypes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Data {
	private Object obj;
	
	public Data() {
		obj = new HashMap<String, Object>();
	}
	
	public Data(Object data) {
		if(data instanceof Data) obj = ((Data) data).getObjectValue();
		else obj = data;
//		if(data instanceof Map<?, ?> || data instanceof List<?>) {
//			obj = data;
//		} else throw new IllegalArgumentException("Wrong type (not a map or a list)");
	}
	
	public boolean isNull() {
		return obj == null;
	}
	
	public boolean nonNull() {
		return obj != null;
	}
	
	@SuppressWarnings("unchecked")
	public Data getKey(String key) {
		if(obj == null) return new Data(null);
		if(!(obj instanceof Map<?, ?>)) return new Data(null);
		return new Data(((Map<String, Object>) obj).get(key));
	}
	
	@SuppressWarnings("unchecked")
	public Data getElem(int index) {
		if(obj == null) return new Data(null);
		if(!(obj instanceof List<?>)) return new Data(null);
		return new Data(((List<Object>) obj).get(index));
	}
	
	@SuppressWarnings("unchecked")
	public void putPair(String key, Object value) {
		try {
		if(obj == null) return;
		if(value instanceof Data) ((Map<String, Object>) obj).put(key, ((Data) value).getObjectValue());
		else ((Map<String, Object>) obj).put(key, value);
		} catch (Throwable e) {
			e.printStackTrace();
		}
	}
	
	@SuppressWarnings("unchecked")
	public Data setElem(Integer index, Object value) {
		if(obj == null) return null;
		if(value instanceof Data) ((List<Object>) obj).set(index, ((Data) value).getObjectValue());
		else ((List<Object>) obj).set(index, value);
		return this;
	}
	
	@SuppressWarnings("unchecked")
	public Data addElem(Object value) {
		if(obj == null) return null;
		if(value instanceof Data) ((List<Object>) obj).add(((Data) value).getObjectValue());
		else ((List<Object>) obj).add(value);
		return this;
	}
	
	@Override
	public String toString() {
		if(obj==null) return null;
		return "Data [obj=" + obj.toString() + "]";
	}

	public Data get(Object keyOrIndex) {
		if(obj == null) return new Data(null);
		if(keyOrIndex instanceof String && obj instanceof Map<?, ?>) {
			return getKey((String) keyOrIndex);
		} else if(keyOrIndex instanceof Integer && obj instanceof List<?>) {
			return getElem((Integer) keyOrIndex);
		} else throw new IllegalArgumentException("Wrong keyOrIndex type or the stored object type");
	}
	
	public Object getObjectValue() {
		return obj;
	}
	
	public String getStringValue() {
		if(obj==null) return null;
		if(!(obj instanceof String)) return obj.toString();
		return (String) obj;
	}
	
	public int getIntValue() {
		if(obj instanceof Integer) return (Integer) obj;
		else return Integer.parseInt((String) obj);
	}
	
	public long getLongValue() {
		if(obj instanceof Long) return (Long) obj;
		else return Long.parseLong((String) obj);
	}
	
	public double getDoubleValue() {
		return Double.parseDouble((String) obj);
	}
	
	public float getFloatValue() {
		return Float.parseFloat((String) obj);
	}
	
	public boolean getBooleanValue() {
		if(obj instanceof Boolean) return (Boolean) obj;
		else return Boolean.parseBoolean((String) obj);
	}
	
	public char getCharValue() {
		return (char) obj;
	}
	
	@SuppressWarnings("unchecked")
	public List<Object> getListValue() {
		if(obj==null) return null;
		return (List<Object>) obj;
	}
	
	@SuppressWarnings("unchecked")
	public List<Data> getDataListValue() {
		if(obj==null) return null;
		List<Data> result = new ArrayList<>();
		for(Object o : (List<Object>) obj) {
			result.add(new Data(o));
		}
		return result;
	}
	
	@SuppressWarnings("unchecked")
	public Map<String, Object> getMapValue() {
		if(obj==null) return null;
		return (Map<String, Object>) obj;
	}
}
