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
public class DocumentationNotebookHelper {

	public List<Map<String, Object>> notebookInformation(JSONObject notebook) {

		JSONArray notebookArray = notebook.getJSONArray("notebookItemInfo");

		List<Map<String, Object>> notebookList = new ArrayList<>();
		for (int i = 0; i < notebookArray.length(); i++) {
			JSONObject notebookObj = notebookArray.getJSONObject(i);
		
			notebookList.add(new HashMap<String, Object>() {
				{
					put("identification", notebookObj.getString("identification"));
					put("owner", notebookObj.getString("owner"));
					put("date", notebookObj.getString("createAt").substring(0, notebookObj.getString("createAt").length() - 5));
					put("update", notebookObj.getString("updatedAt").substring(0, notebookObj.getString("updatedAt").length() - 5));
					if (notebookObj.getBoolean("visible")) {
						put("visible", "Publico");
					}else {
						put("visible", "Privado");
					}
				}
			});
		}
	return notebookList;
	}
	
	public List<Map<String, Object>> generalNotebookIdicator(JSONObject notebook) {
		
		List<Map<String, Object>> generalIndicator = new ArrayList<>();
		
		generalIndicator.add(new HashMap<String, Object>() {
			{

				put("count", String.valueOf(notebook.getInt("count")));
				put("new", String.valueOf(notebook.getInt("newNotebooks")));
				
				List<Map<String, String>> userList = new ArrayList<>();
				List<Map<String, String>> userCountList = new ArrayList<>();
				Map<String, String> identification ;
				Map<String, String> count;

				JSONArray users = notebook.getJSONArray("notebooksUser");
				if(users != null && users.length() > 0) {

					for (int i = 0; i < users.length(); i++) {
	
						identification = new HashMap<String, String>();
						count = new HashMap<String, String>();
	
						JSONObject userObject = users.getJSONObject(i);
						identification.put("identification", userObject.getString("identification"));
						count.put("count", String.valueOf(userObject.getInt("count")));
	
						userList.add(identification);
						userCountList.add(count);
					}
				} else {
					identification = new HashMap<String, String>();
					count = new HashMap<String, String>();
					identification.put("identification", "No hay registros");
					count.put("count", "No hay registros");

					userList.add(identification);
					userCountList.add(count);
				}
				put("userIdentification", userList);
				put("userCount", userCountList);
			}
		});
		return generalIndicator;
	}
}
