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
public class DocumentationDataFlowHelper {

	public List<Map<String, Object>> dataflowInformation(JSONObject dataflowObj) {

		JSONArray dataflowaArray = dataflowObj.getJSONArray("dataFlowItemInfo");

		List<Map<String, Object>> dataflowList = new ArrayList<>();

		for (int i = 0; i < dataflowaArray.length(); i++) {
			JSONObject dataflow = dataflowaArray.getJSONObject(i);
			dataflowList.add(new HashMap<String, Object>() {
				{
					put("identification", dataflow.getString("identification"));
					put("description", dataflow.getString("description"));
					put("owner", dataflow.getString("owner"));
					put("date", dataflow.getString("createAt").substring(0, dataflow.getString("createAt").length() - 5));
					put("update", dataflow.getString("updatedAt").substring(0, dataflow.getString("updatedAt").length() - 5));
					put("state", dataflow.getString("status"));

					List<Map<String, String>> timestampList = new ArrayList<>();
					List<Map<String, String>> severityList = new ArrayList<>();
					List<Map<String, String>> messageList = new ArrayList<>();
					
					 JSONArray logs;
  
			        if (dataflow.has("lastLogs") && !dataflow.isNull("lastLogs")) {
			            logs = dataflow.getJSONArray("lastLogs");
			        } else {
			            logs = new JSONArray();
			        }
					Map<String, String> timestamp;
					Map<String, String> severity;
					Map<String, String> message;
					if (logs != null && logs.length() > 0) {
						for (int i2 = 0; i2 < logs.length(); i2++) {
	
							timestamp = new HashMap<String, String>();
							severity = new HashMap<String, String>();
							message = new HashMap<String, String>();
							JSONObject logObject = logs.getJSONObject(i2);
	
							timestamp.put("timestamp", logObject.getString("timestamp"));
							timestampList.add(timestamp);
							severity.put("severity", logObject.getString("severity"));
							severityList.add(severity);
							message.put("message", logObject.getString("message"));
							messageList.add(message);
						}
					}else {
						timestamp = new HashMap<String, String>();
						severity = new HashMap<String, String>();
						message = new HashMap<String, String>();
						

						timestamp.put("timestamp", "No hay registros");
						timestampList.add(timestamp);
						severity.put("severity", "No hay registros");
						severityList.add(severity);
						message.put("message", "No hay registros");
						messageList.add(message);
					}
					put("timestampList", timestampList);
					put("severityList", severityList);
					put("messageList", messageList);
				}
			});
		}

		return dataflowList;
	}

	public List<Map<String, Object>> generalDataflowIdicator(JSONObject dataflow) {

		List<Map<String, Object>> generalIndicator = new ArrayList<>();

		generalIndicator.add(new HashMap<String, Object>() {
			{

				put("count", String.valueOf(dataflow.getInt("count")));
				put("new", String.valueOf(dataflow.getInt("newDataFlows")));
				put("instance", String.valueOf(dataflow.getInt("instanceNumber")));

				List<Map<String, String>> users = new ArrayList<>();
				List<Map<String, String>> userCountList = new ArrayList<>();
				Map<String, String> user;
				Map<String, String> count;
				JSONArray usersObj = dataflow.getJSONArray("dataFlowsPerUser");
				if (usersObj != null && usersObj.length() > 0) {
					for (int i2 = 0; i2 < usersObj.length(); i2++) {
						user = new HashMap<String, String>();
						count = new HashMap<String, String>();
	
						JSONObject userObject = usersObj.getJSONObject(i2);
						user.put("identification", userObject.getString("identification"));
						users.add(user);
	
						count.put("authorization", String.valueOf(userObject.getInt("count")));
						userCountList.add(count);
					}
				}else {
					user = new HashMap<String, String>();
					count = new HashMap<String, String>();
					user.put("identification", "No hay registros");
					users.add(user);
					count.put("authorization", "No hay registros");
					userCountList.add(count);
				}
				put("users", users);
				put("userCount", userCountList);

				List<Map<String, String>> instances = new ArrayList<>();
				List<Map<String, String>> instanceCountList = new ArrayList<>();
				Map<String, String> instance ;
				JSONArray instacneObj = dataflow.getJSONArray("instancedDataFlows");
				if (instacneObj != null && instacneObj.length() > 0) {
					for (int i2 = 0; i2 < instacneObj.length(); i2++) {
						instance = new HashMap<String, String>();
						 count = new HashMap<String, String>();
	
						JSONObject userObject = instacneObj.getJSONObject(i2);
						instance.put("identification", userObject.getString("identification"));
						instances.add(instance);
	
						count.put("count", String.valueOf(userObject.getInt("count")));
						instanceCountList.add(count);
					}
				}else {
					instance = new HashMap<String, String>();
					count = new HashMap<String, String>();
					instance.put("identification", "No hay registros");
					instances.add(instance);
					count.put("count", "No hay registros");
					instanceCountList.add(count);
				}
				put("instanceList", instances);
				put("instanceCount", instanceCountList);
			}
		});
		return generalIndicator;
	}
}
