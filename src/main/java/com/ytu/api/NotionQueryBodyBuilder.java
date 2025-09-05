package com.ytu.api;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONArray;
import org.json.JSONObject;


public class NotionQueryBodyBuilder {
	
	private static final Logger log = LogManager.getLogger(NotionQueryBodyBuilder.class);
	
	private JSONObject body;
	
	public NotionQueryBodyBuilder () {
		body = new JSONObject();
	}
	
	public JSONObject build () {
		return body;
	}
	
	public NotionQueryBodyBuilder filter (String property, String type, String filterType, String value) {
		switch (filterType) {
			case "equals":
				body.put("filter", filterEquals(property, type, value));
				break;
			case "contains":
				body.put("filter", filterContains(property, type, value));
				break;
			case "does_not_contain":
				body.put("filter", filterNotContains(property, type, value));
				break;
		}
		return this;
	}
	
	public NotionQueryBodyBuilder filter (String property, String type, String filterType, boolean value) {
		if (filterType.equals("equals")) {
			body.put("filter", filterEquals(property, type, value));
			// Pas de sens contains (multi_select's name) sur boolean
			/*case "contains":
				body.put("filter", filterContains(property, type, value));
				break;*/
			/*case "does_not_contain":
				body.put("filter", filterNotContains(property, type, value));
				break;*/
		} else {
			log.fatal("boolean filter not supported");
		}
		return this;
	}
	
	private JSONObject filterContains (String property, String type, String value) {
		JSONObject filter = new JSONObject();
		filter.put("property", property);
		filter.put(type, new JSONObject().put("contains", value));
		return filter;
	}
	
	private JSONObject filterNotContains (String property, String type, String value) {
		JSONObject filter = new JSONObject();
		filter.put("property", property);
		filter.put(type, new JSONObject().put("does_not_contain", value));
		return filter;
	}
	
	private JSONObject filterEquals (String property, String type, String value) {
		JSONObject filter = new JSONObject();
		filter.put("property", property);
		filter.put(type, new JSONObject().put("equals", value));
		return filter;
	}
	
	private JSONObject filterEquals (String property, String type, boolean value) {
		JSONObject filter = new JSONObject();
		filter.put("property", property);
		filter.put(type, new JSONObject().put("equals", value));
		return filter;
	}
	
	public NotionQueryBodyBuilder andFilter (String p1, String t1, String v1, String p2, String t2, String v2) {
		JSONObject and = new JSONObject();
		body.put("filter", and);
		JSONObject filter1     = filterEquals(p1, t1, v1);
		JSONObject filter2     = filterEquals(p2, t2, v2);
		JSONArray  filtersList = new JSONArray().put(filter1).put(filter2);
		and.put("and", filtersList);
		return this;
	}
	
	public NotionQueryBodyBuilder startCursor (String start_cursor) {
		body.put("start_cursor", start_cursor);
		return this;
	}
	
	// TODO : Or filter
	// TODO : Chainer les filtres (Utilisation d'un objet filtre ?)
	// TODO : Sorts
}
