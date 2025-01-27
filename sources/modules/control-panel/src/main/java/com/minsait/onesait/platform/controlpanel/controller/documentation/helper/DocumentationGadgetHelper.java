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
public class DocumentationGadgetHelper {

	public List<Map<String, Object>> gadgetInformation(JSONObject gadget) {

		JSONArray gadgetsArray = gadget.getJSONArray("gadgetItemInfo");
		List<Map<String, Object>> gadgetList = new ArrayList<>();

		for (int i = 0; i < gadgetsArray.length(); i++) {
			JSONObject gadgetObj = gadgetsArray.getJSONObject(i);

			gadgetList.add(new HashMap<String, Object>() {
				{

					put("identification", gadgetObj.getString("identification"));
					put("description", gadgetObj.getString("description"));
					put("owner", gadgetObj.getString("owner"));
					put("date", gadgetObj.getString("createAt").substring(0, gadgetObj.getString("createAt").length() - 5));
					put("update", gadgetObj.getString("updatedAt").substring(0, gadgetObj.getString("updatedAt").length() - 5));
					if (gadgetObj.getBoolean("isVisible")) {
						put("visibility", "Publico");
					} else {
						put("visibility", "Privado");
					}
					
					if (gadgetObj.optString("associatedDatasource") != null) {
						put("datasource", gadgetObj.optString("associatedDatasource"));
					}else {
						put("datasource", "No hay registros");
					}
					if (gadgetObj.optString("associatedOntology") != null) {
						put("ontology", gadgetObj.optString("associatedOntology"));
					}else {
						put("ontology", "No hay registros");
					}
				}
			});
		}
		return gadgetList;
	}

	public List<Map<String, Object>> generalGadgetIdicator(JSONObject gadget) {

		List<Map<String, Object>> generalIndicator = new ArrayList<>();

		generalIndicator.add(new HashMap<String, Object>() {
			{
				put("count", String.valueOf(gadget.getInt("count")));
				put("new", String.valueOf(gadget.getInt("newGadgets")));

				List<Map<String, String>> userList = new ArrayList<>();
				List<Map<String, String>> countList = new ArrayList<>();
				JSONArray user = gadget.getJSONArray("gadgetsUsers");
				Map<String, String> identification ;
				Map<String, String> count;
				if(user != null && user.length() > 0) {
					for (int i = 0; i < user.length(); i++) {
						identification = new HashMap<String, String>();
						count = new HashMap<String, String>();
	
						JSONObject userObject = user.getJSONObject(i);
						identification.put("identification", userObject.getString("identification"));
						count.put("count", String.valueOf(userObject.getInt("count")));
	
						userList.add(identification);
						countList.add(count);
					}
				}else {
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
