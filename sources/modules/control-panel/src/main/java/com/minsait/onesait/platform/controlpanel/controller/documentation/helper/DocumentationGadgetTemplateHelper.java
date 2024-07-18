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
						put("owner", "Publico");
					} else {
						put("owner", "Privado");
					}
					put("technology", gadgetTemplateObj.getString("technology"));
					put("date", gadgetTemplateObj.getString("createAt"));
					put("update", gadgetTemplateObj.getString("updatedAt"));

					List<Map<String, String>> gadgetsList = new ArrayList<>();
					Object gadgets = gadgetTemplateObj.get("createdGadgets");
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
						for (int i2 = 0; i2 < gadgetsArray.length(); i2++) {
							Map<String, String> gadget = new HashMap<String, String>();
							gadget.put("identification", gadgetsArray.get(i2).toString());
							gadgetsList.add(gadget);
						}
						put("gadgets", gadgetsList);
					}

					List<Map<String, String>> dashboardsList = new ArrayList<>();
					Object dashboards = gadgetTemplateObj.get("dashboards");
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
						for (int i2 = 0; i2 < dashboardsArray.length(); i2++) {
							Map<String, String> dashboard = new HashMap<String, String>();
							dashboard.put("identification", dashboardsArray.get(i2).toString());
							dashboardsList.add(dashboard);
						}
						put("dashboards", dashboardsList);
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
				for (int i = 0; i < users.length(); i++) {

					Map<String, String> identification = new HashMap<String, String>();
					Map<String, String> count = new HashMap<String, String>();

					JSONObject usersObject = users.getJSONObject(i);
					identification.put("identification", usersObject.getString("identification"));
					count.put("count", String.valueOf(usersObject.getInt("count")));

					userList.add(identification);
					countList.add(count);
				}
				put("user", userList);
				put("countList", countList);

				List<Map<String, String>> technologyList = new ArrayList<>();
				List<Map<String, String>> techCountList = new ArrayList<>();
				JSONArray tech = gadgetTemplates.getJSONArray("gadgetsTemplatesTechnology");
				for (int i = 0; i < tech.length(); i++) {

					Map<String, String> identification = new HashMap<String, String>();
					Map<String, String> count = new HashMap<String, String>();

					JSONObject usersObject = tech.getJSONObject(i);
					identification.put("identification", usersObject.getString("identification"));
					count.put("count", String.valueOf(usersObject.getInt("count")));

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
