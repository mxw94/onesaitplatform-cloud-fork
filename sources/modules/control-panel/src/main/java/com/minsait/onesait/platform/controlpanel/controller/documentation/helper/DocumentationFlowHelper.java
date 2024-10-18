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
public class DocumentationFlowHelper {

	public List<Map<String, Object>> flowInformation(JSONObject flow) {

		JSONArray flowArray = flow.getJSONArray("flowDomainItemInfo");

		List<Map<String, Object>> flowList = new ArrayList<>();
		
		for (int i = 0; i < flowArray.length(); i++) {
			JSONObject flowObj = flowArray.getJSONObject(i);
		
			flowList.add(new HashMap<String, Object>() {
				{
					put("identification", flowObj.getString("identification"));
					put("owner", flowObj.getString("owner"));
					put("date", flowObj.getString("createAt").substring(0, flowObj.getString("createAt").length() - 5));
					put("update", flowObj.getString("updatedAt").substring(0, flowObj.getString("updatedAt").length() - 5));
					put("state", flowObj.getString("status"));
				}
			});
		}
	
	return flowList;
	}
	
	public List<Map<String, Object>> generalFlowIdicator(JSONObject flows) {
		
		List<Map<String, Object>> generalIndicator = new ArrayList<>();
		
		generalIndicator.add(new HashMap<String, Object>() {
			{
		
				put("count", String.valueOf(flows.getInt("count")));
				put("new", String.valueOf(flows.getInt("newFlows")));
				put("stopped", String.valueOf(flows.getInt("stoppedFlows")));
				put("active", String.valueOf(flows.getInt("activeFlows")));
		
				List<Map<String, String>> userList = new ArrayList<>();
				List<Map<String, String>> userCountList = new ArrayList<>();
				JSONArray users = flows.getJSONArray("flowsUser");
				Map<String, String> identification;
				Map<String, String> count;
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
