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
public class DocumentationBpmsHelper {

	public List<Map<String, Object>> bpmsInformation(JSONObject bpms) {

		JSONArray bpmsArray = bpms.optJSONArray("bpmitemInfo");
		List<Map<String, Object>> bpmsList = new ArrayList<>();

		if (bpmsArray != null) {
			for (int i = 0; i < bpmsArray.length(); i++) {
				JSONObject bpm = bpmsArray.getJSONObject(i);
				bpmsList.add(new HashMap<String, Object>() {
					{
						put("identification", bpm.getString("identification"));
						put("owner", bpm.getString("owner"));
						put("date", bpm.getString("createAt").substring(0, bpm.getString("createAt").length() - 5));
						put("update", bpm.getString("updatedAt").substring(0, bpm.getString("updatedAt").length() - 5));
						put("lastTimeUsed", bpm.getString("lastTimeUsed"));
					}
				});
			}
		}
		return bpmsList;
	}

	public List<Map<String, Object>> generalBpmsIdicator(JSONObject bpms) {

		List<Map<String, Object>> generalIndicator = new ArrayList<>();

		generalIndicator.add(new HashMap<String, Object>() {
			{
				put("count", String.valueOf(bpms.getInt("count")));
				put("new", String.valueOf(bpms.getInt("newBPMs")));

				List<Map<String, String>> userList = new ArrayList<>();
				List<Map<String, String>> userCountList = new ArrayList<>();
				JSONArray users = bpms.optJSONArray("bpmsUsers");
				Map<String, String> identification;
				Map<String, String> count ;
				if (users != null && users.length() > 0) {
					for (int i = 0; i < users.length(); i++) {

						 identification = new HashMap<String, String>();
						 count = new HashMap<String, String>();

						JSONObject userObject = users.getJSONObject(i);
						identification.put("identification", userObject.getString("identification"));
						count.put("count", String.valueOf(userObject.getInt("count")));

						userList.add(identification);
						userCountList.add(count);
					}
				}else {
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
