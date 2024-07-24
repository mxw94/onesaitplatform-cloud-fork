/*
 * Copyright Indra Soluciones Tecnologías de la Información, S.L.U.
 * 2013-2023 SPAIN
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *      http://www.apache.org/licenses/LICENSE-2.0
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.minsait.onesait.platform.controlpanel.controller.documentation.helper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.stereotype.Component;

@Component
public class DocumentationApiHelper {

public List<Map<String, Object>> apiInformation(JSONObject apis) {
		
		JSONArray apiArray = apis.getJSONArray("apiDataDTO");
		List<Map<String, Object>> apiList = new ArrayList<>();
		for (int i = 0; i < apiArray.length(); i++) {
			JSONObject api = apiArray.getJSONObject(i);

			apiList.add(new HashMap<String, Object>() {
				{
					put("apiIdentification", api.getString("identification"));
					put("description", api.getString("description"));
					put("owner", api.getString("owner"));
					put("date", api.getString("createdAt"));
					put("update", api.getString("updatedAt"));
					put("state", api.getString("status"));
					put("apiType", api.getString("type"));
					put("operations", String.valueOf(api.getInt("operationsDone")));
					put("days", String.valueOf(api.getInt("operationsDone")));

					List<Map<String, String>> entitiesList = new ArrayList<>();
					Object entitiesObj = api.get("ontology");
					if (entitiesObj != null && entitiesObj != "" && !entitiesObj.toString().equals("null")) {

						String[] parts = entitiesObj.toString().split(",");
						JSONArray entitiesArray = new JSONArray();
						for (String part : parts) {

							part = part.replace("[", "");
							part = part.replace("]", "");
							part = part.replace(",", "");
							part = part.replace("\"", "");
							entitiesArray.put(part);
						}
						for (int i2 = 0; i2 < entitiesArray.length(); i2++) {
							Map<String, String> entity = new HashMap<String, String>();
							entity.put("entity", entitiesArray.get(i2).toString());
							entitiesList.add(entity);
						}
						put("entities", entitiesList);
					}

					put("entity", api.get("ontology"));

					List<Map<String, String>> usersList = new ArrayList<>();
					Object users = api.get("authoricedUsers");

					if (users != null && users != "" && !users.toString().equals("null")) {

						String[] parts = users.toString().split(",");
						JSONArray usersArray = new JSONArray();
						for (String part : parts) {

							part = part.replace("[", "");
							part = part.replace("]", "");
							part = part.replace(",", "");
							part = part.replace("\"", "");
							usersArray.put(part);
						}

						for (int i2 = 0; i2 < usersArray.length(); i2++) {
							Map<String, String> user = new HashMap<String, String>();
							user.put("user", usersArray.get(i2).toString());
							usersList.add(user);
						}
						put("users", usersList);

					}
				}
			});
		}
		return apiList;
	}

	public List<Map<String, Object>> generalApiIdicator(JSONObject apis) {

		List<Map<String, Object>> generalIndicator = new ArrayList<>();
		generalIndicator.add(new HashMap<String, Object>() {
			{
				put("count", String.valueOf(apis.getInt("count")));
				put("newCount", String.valueOf(apis.getInt("newAPIs")));
				put("developing", String.valueOf(apis.getInt("inDevelop")));
				put("created", String.valueOf(apis.getInt("created")));
				put("deprecated", String.valueOf(apis.getInt("deprecated")));
				put("published", String.valueOf(apis.getInt("published")));

				List<Map<String, String>> userList = new ArrayList<>();
				List<Map<String, String>> countList = new ArrayList<>();
				JSONArray user = apis.getJSONArray("newApiIdentification");

				for (int i = 0; i < user.length(); i++) {
					Map<String, String> identification = new HashMap<String, String>();
					Map<String, String> count = new HashMap<String, String>();

					JSONObject userObject = user.getJSONObject(i);
					identification.put("identification", userObject.getString("identification"));
					count.put("count", String.valueOf(userObject.getInt("count")));

					userList.add(identification);
					countList.add(count);
				}
				put("users", userList);
				put("usersCount", countList);
			}
		});
		return generalIndicator;
	}
	
	
}
