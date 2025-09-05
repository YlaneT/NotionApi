package com.ytu.api;

import com.ytu.config.Props;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.JSONObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.*;
import java.util.HashMap;
import java.util.Map;

import static com.ytu.rest.RestRequest.*;

public class Notion {
	private static final String BASE_URL       = "https://api.notion.com";
	private static final String TOKEN          = "Bearer " + Props.getSecret("notion_token");
	private static final String NOTION_VERSION = Props.getSecret("notion_version");
	private static final String DATABASE_ID    = Props.getSecret("notion_db_id");
	private static final String USER_ID        = Props.getSecret("notion_user_id");
	private static final Logger log            = LogManager.getLogger(Notion.class);
	
	private HttpResponse<String> queryEndpoint (String endpoint, Map<String, String> params,
		Map<String, String> headers, JSONObject body, String method) {
		log.debug("Endpoint : {}", endpoint);
		if (headers == null) {
			headers = baseHeaders();
		}
		try {
			URI         uri     = buildUri(BASE_URL, endpoint, params);
			HttpRequest request = buildRequest(uri, headers, method, body);
			return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
		} catch (IOException | InterruptedException e) {
			log.error("Error querying endpoint.", e);
			throw new RuntimeException(e);
		}
	}
	
	/**
	 * Gets a list of Pages and/or Databases contained in the database, filtered and ordered according to the filter
	 * conditions and sort criteria provided in the request. The response may contain fewer than page_size of results.
	 * If the response includes a next_cursor value, refer to the pagination reference for details about how to use a
	 * cursor to iterate through the list.
	 *
	 * @param databaseId ID of the requested database
	 * @param body       optional filters / sorts / start_cursor / page_size
	 * @return list of Pages and/or Databases in JSONArray
	 */
	public JSONObject queryDatabase (String databaseId, JSONObject body) {
		String endpoint = "/v1/databases/" + databaseId + "/query";
		
		HttpResponse<String> httpResponse = queryEndpoint(endpoint, null, baseHeaders(), body, "POST");
		log.info("Querying database with ID {}. Status code -> {}.", databaseId, httpResponse.statusCode());
		// TODO v3: Do something (if code not 200?)
		JSONObject database = formatHttpResponse(httpResponse);
		log.info("Transactions found : {}.", database.getJSONArray("results").length());
		boolean hasMore = database.getBoolean("has_more");
		log.info("{}", hasMore ? "There are more transactions to query" : "NO MORE TRANSACTIONS TO QUERY.");
		
		return database;
	}
	
	public JSONObject queryDatabase () {
		return queryDatabase(DATABASE_ID, new JSONObject());
	}
	
	public JSONObject queryDatabase (JSONObject body) {
		return queryDatabase(DATABASE_ID, body);
	}
	
	private Map<String, String> baseHeaders () {
		Map<String, String> headers = new HashMap<>();
		headers.put("Notion-Version", NOTION_VERSION);
		headers.put("content-type", "application/json;charset=UTF-8");
		headers.put("Authorization", TOKEN);
		return headers;
	}
}
