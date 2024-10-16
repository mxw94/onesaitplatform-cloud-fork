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
public class DocumentationGadgetTemplateHelper {

	public List<Map<String, Object>> gadgetTemplateInformation(JSONObject gadgetTemplate) {

		JSONArray gadgetTemplateArray = gadgetTemplate.getJSONArray("gadgetTemplateItemInfo");
		List<Map<String, Object>> listGadgetTemplates = new ArrayList<>();

		for (int i = 0; i < gadgetTemplateArray.length(); i++) {
			JSONObject gadgetTemplateObj = gadgetTemplateArray.getJSONObject(i);

			listGadgetTemplates.add(new HashMap<String, Object>() {
				{

					put("identification", gadgetTemplateObj.getString("identification"));
					put("owner", gadgetTemplateObj.getString("owner"));
					put("description", gadgetTemplateObj.getString("description"));
					if (gadgetTemplateObj.getBoolean("visible")) {
						put("visibility", "Publico");
					} else {
						put("visibility", "Privado");
					}
					put("technology", gadgetTemplateObj.getString("technology"));
					put("date", gadgetTemplateObj.getString("createAt").substring(0, gadgetTemplateObj.getString("createAt").length() - 5));
					put("update", gadgetTemplateObj.getString("updatedAt").substring(0, gadgetTemplateObj.getString("updatedAt").length() - 5));

					List<Map<String, String>> gadgetsList = new ArrayList<>();
					Object gadgets = gadgetTemplateObj.get("createdGadgets");
					Map<String, String> gadget;
					if (gadgets != null && gadgets != "" && !gadgets.toString().equals("null")) {

						String[] parts = gadgets.toString().split(",");
						JSONArray gadgetsArray = new JSONArray();
						for (String part : parts) {

							part = part.replace("[", "");
							part = part.replace("]", "");
							part = part.replace(",", "");
							part = part.replace("\"", "");
							gadgetsArray.put(part);
						} 
						if (gadgetsArray.length() > 0 && !(gadgetsArray.length() == 1 && gadgetsArray.getString(0).isEmpty())) {
							for (int i2 = 0; i2 < gadgetsArray.length(); i2++) {
							    gadget = new HashMap<String, String>();
								gadget.put("identification", gadgetsArray.get(i2).toString());
								gadgetsList.add(gadget);
							}
							put("gadgets", gadgetsList);
						}else {
						gadget = new HashMap<String, String>();
						gadget.put("identification", "No hay registros");
						gadgetsList.add(gadget);
						put("gadgets", gadgetsList);}
						
					}

					List<Map<String, String>> dashboardsList = new ArrayList<>();
					Object dashboards = gadgetTemplateObj.get("dashboards");
					Map<String, String> dashboard;
					if (dashboards != null && dashboards != "" && !dashboards.toString().equals("null")) {

						String[] parts = dashboards.toString().split(",");
						JSONArray dashboardsArray = new JSONArray();
						for (String part : parts) {

							part = part.replace("[", "");
							part = part.replace("]", "");
							part = part.replace(",", "");
							part = part.replace("\"", "");
							dashboardsArray.put(part);
						}
						if (dashboardsArray.length() > 0 && !(dashboardsArray.length() == 1 && dashboardsArray.getString(0).isEmpty())) {
						for (int i2 = 0; i2 < dashboardsArray.length(); i2++) {
							dashboard = new HashMap<String, String>();
							dashboard.put("identification", dashboardsArray.get(i2).toString());
							dashboardsList.add(dashboard);
						}
						put("dashboards", dashboardsList);
						}else {
							dashboard = new HashMap<String, String>();
							dashboard.put("identification","No hay registros");
							dashboardsList.add(dashboard);
							put("dashboards", dashboardsList);
						}
						
					}

				}
			});
		}
		return listGadgetTemplates;
	}

	public List<Map<String, Object>> generalGadgetTemplateIdicator(JSONObject gadgetTemplates) {

		List<Map<String, Object>> generalIndicator = new ArrayList<>();

		generalIndicator.add(new HashMap<String, Object>() {
			{

				put("count", String.valueOf(gadgetTemplates.getInt("count")));
				put("new", String.valueOf(gadgetTemplates.getInt("newGadgetsTemplates")));

				List<Map<String, String>> userList = new ArrayList<>();
				List<Map<String, String>> countList = new ArrayList<>();
				JSONArray users = gadgetTemplates.getJSONArray("gadgetsTemplatesUser");
				Map<String, String> identification;
				Map<String, String> count;
				if(users != null && users.length() > 0) {
					for (int i = 0; i < users.length(); i++) {
	
						 identification = new HashMap<String, String>();
						 count = new HashMap<String, String>();
	
						JSONObject usersObject = users.getJSONObject(i);
						identification.put("identification", usersObject.getString("identification"));
						count.put("count", String.valueOf(usersObject.getInt("count")));
	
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
				put("user", userList);
				put("countList", countList);

				List<Map<String, String>> technologyList = new ArrayList<>();
				List<Map<String, String>> techCountList = new ArrayList<>();
				JSONArray tech = gadgetTemplates.getJSONArray("gadgetsTemplatesTechnology");
				if (tech != null && tech.length() > 0) {
					for (int i = 0; i < tech.length(); i++) {
	
						 identification = new HashMap<String, String>();
						 count = new HashMap<String, String>();
	
						JSONObject usersObject = tech.getJSONObject(i);
						identification.put("identification", usersObject.getString("identification"));
						count.put("count", String.valueOf(usersObject.getInt("count")));
	
						technologyList.add(identification);
						techCountList.add(count);
					}
				}else {
					identification = new HashMap<String, String>();
					count = new HashMap<String, String>();
					identification.put("identification", "No hay registros");
					count.put("count", "No hay registros");
					technologyList.add(identification);
					techCountList.add(count);
				}
				put("tech", technologyList);
				put("countTechList", techCountList);
			}
		});
		return generalIndicator;
	}
}
