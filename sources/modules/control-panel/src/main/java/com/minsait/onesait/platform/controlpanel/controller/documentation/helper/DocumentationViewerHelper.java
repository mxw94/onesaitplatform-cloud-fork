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
public class DocumentationViewerHelper {

	public List<Map<String, Object>> viewerInformation(JSONObject viewerJson) {

		JSONArray viewerArray = viewerJson.getJSONArray("gisitemInfo");

		List<Map<String, Object>> listViewer = new ArrayList<>();
		for (int i = 0; i < viewerArray.length(); i++) {
			JSONObject viewer = viewerArray.getJSONObject(i);

			listViewer.add(new HashMap<String, Object>() {
				{
					put("identification", viewer.getString("identification"));
					put("description", viewer.getString("description"));
					put("owner", viewer.getString("owner"));
					put("date", viewer.getString("createAt"));
					put("update", viewer.getString("updatedAt"));
					put("tech", viewer.getString("technology"));
					put("base", viewer.getString("baseMap"));
					if (viewer.getBoolean("visible")) {
						put("visible", "Publico");
					} else {
						put("visible", "Privado");
					}

					List<Map<String, String>> layerList = new ArrayList<>();
					Object layersObj = viewer.get("layersList");

					if (layersObj != null && layersObj != "" && !layersObj.toString().equals("null")) {

						String[] parts = layersObj.toString().split(",");
						JSONArray layerArray = new JSONArray();
						for (String part : parts) {

							part = part.replace("[", "");
							part = part.replace("]", "");
							part = part.replace(",", "");
							part = part.replace("\"", "");
							layerArray.put(part);
						}
						for (int i2 = 0; i2 < layerArray.length(); i2++) {
							Map<String, String> layer = new HashMap<String, String>();
							layer.put("layer", layerArray.get(i2).toString());
							layerList.add(layer);
						}
						put("layers", layerList);
					}
				}
			});
		}
		return listViewer;
	}
	
	public List<Map<String, Object>> generalViewerIdicator(JSONObject viewers) {
		
		List<Map<String, Object>> generalIndicator = new ArrayList<>();
		generalIndicator.add(new HashMap<String, Object>() {
			{
				put("count", String.valueOf(viewers.getInt("count")));
				put("new", String.valueOf(viewers.getInt("newGIS")));
				put("private", String.valueOf(viewers.getInt("privateGIS")));
				put("public", String.valueOf(viewers.getInt("publicGIS")));

				List<Map<String, String>> userList = new ArrayList<>();
				List<Map<String, String>> userCountList = new ArrayList<>();
				JSONArray users = viewers.getJSONArray("gisperUser");

				for (int i = 0; i < users.length(); i++) {

					Map<String, String> identification = new HashMap<String, String>();
					Map<String, String> count = new HashMap<String, String>();

					JSONObject userObject = users.getJSONObject(i);
					identification.put("identification", userObject.getString("identification"));
					count.put("count", String.valueOf(userObject.getInt("count")));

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
