/*
 * Copyright Indra Soluciones Tecnologías de la Información, S.L.U.
 * 2013-2024 SPAIN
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
public class DocumentationWebProjectHelper {

	public List<Map<String, Object>> webProjectInformation(JSONObject webProject) {

		JSONArray webProjectArray = webProject.optJSONArray("webProjectsItemInfo");

		List<Map<String, Object>> webProjectList = new ArrayList<>();

		if (webProjectArray != null) {
			for (int i = 0; i < webProjectArray.length(); i++) {
				JSONObject web = webProjectArray.getJSONObject(i);
				webProjectList.add(new HashMap<String, Object>() {
					{
						put("identification", web.getString("identification"));
						put("description", web.getString("description"));
						put("owner", web.getString("owner"));
						put("date", web.getString("createAt").substring(0, web.getString("createAt").length() - 5));
						put("update", web.getString("updatedAt").substring(0, web.getString("updatedAt").length() - 5));
						put("url", web.getString("url"));
					}
				});
			}
		}
		return webProjectList;
	}

	public List<Map<String, Object>> generalWebProjectIdicator(JSONObject webProject) {

		List<Map<String, Object>> generalIndicator = new ArrayList<>();

		generalIndicator.add(new HashMap<String, Object>() {
			{

				List<Map<String, String>> userList = new ArrayList<>();
				List<Map<String, String>> countList = new ArrayList<>();
				JSONArray user = webProject.optJSONArray("webProjectsByUser");
				Map<String, String> identification;
				Map<String, String> count ;
				if (user != null && user.length() > 0) {
					for (int i = 0; i < user.length(); i++) {
						identification = new HashMap<String, String>();
						count = new HashMap<String, String>();
	
						JSONObject userObject = user.getJSONObject(i);
						identification.put("identification", userObject.getString("identification"));
						count.put("count", String.valueOf(userObject.getInt("count")));
	
						userList.add(identification);
						countList.add(count);
					}
				} else {
					identification = new HashMap<String, String>();
					count = new HashMap<String, String>();
					identification.put("identification", "No hay registros");
					count.put("count", "No hay registros");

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
