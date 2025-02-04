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
public class DocumentationDigitalClientHelper {
	
	public List<Map<String, Object>> digitalClientInformation(JSONObject digitalCLient) {

		JSONArray clientsArray = digitalCLient.getJSONArray("digitalClientItemInfo");

		List<Map<String, Object>> clientList = new ArrayList<>();

		for (int i = 0; i < clientsArray.length(); i++) {

			JSONObject client = clientsArray.getJSONObject(i);
			clientList.add(new HashMap<String, Object>() {
				{

					put("owner", client.getString("owner"));
					put("description", client.getString("description"));
					put("identification", client.getString("identification"));
					put("date", client.getString("createAt").substring(0, client.getString("createAt").length() - 5));
					put("modification", client.getString("updatedAt").substring(0, client.getString("updatedAt").length() - 5));
					Object lastUpdate = client.optString("lastUpdated", "");
					put("lastConnection", lastUpdate.toString());
					put("active", String.valueOf(client.getInt("activeTokens")));
					put("inactive", String.valueOf(client.getInt("inactiveTokens")));

				}
			});
		}
		return clientList;
	}
	
	public List<Map<String, Object>> generalDigitalClientIdicator(JSONObject digitalClient) {
		
		
		List<Map<String, Object>> generalIndicator = new ArrayList<>();
		
		generalIndicator.add(new HashMap<String, Object>() {
			{

				put("count", String.valueOf(digitalClient.getInt("count")));
				put("new", String.valueOf(digitalClient.get("newDigitalClients")));
				
				List<Map<String, String>> clientUser = new ArrayList<>();
				List<Map<String, String>> userCountList = new ArrayList<>();
				JSONArray clientsUsers = digitalClient.getJSONArray("digitalClientsUsers");
				Map<String, String> identification;
				Map<String, String> count;
				if (clientsUsers != null && clientsUsers.length() > 0) {
					for (int i = 0; i < clientsUsers.length(); i++) {
	
						identification = new HashMap<String, String>();
						count = new HashMap<String, String>();
						JSONObject userObj = clientsUsers.getJSONObject(i);
						identification.put("identification", userObj.getString("identification"));
						count.put("count", String.valueOf(userObj.getInt("count")));
						clientUser.add(identification);
						userCountList.add(count);
					}
				}else {
					identification = new HashMap<String, String>();
					count = new HashMap<String, String>();
					
					identification.put("identification", "No hay registros");
					count.put("count", "No hay registros");
					clientUser.add(identification);
					userCountList.add(count);
				}
				put("userIdentification", clientUser);
				put("userCount", userCountList);

				List<Map<String, String>> clientUserLC = new ArrayList<>();
				List<Map<String, String>> userLCCountList = new ArrayList<>();
				JSONArray clientsLC = digitalClient.getJSONArray("lastConectionTable");
				if (clientsLC != null && clientsLC.length() > 0) {
					for (int i = 0; i < clientsLC.length(); i++) {
	
						 identification = new HashMap<String, String>();
						 count = new HashMap<String, String>();
	
						JSONObject userObj = clientsLC.getJSONObject(i);
						identification.put("identification", userObj.getString("identification"));
						count.put("date", userObj.getString("updateAt"));
						clientUserLC.add(identification);
						userLCCountList.add(count);
					}
				}else {
					identification = new HashMap<String, String>();
					 count = new HashMap<String, String>();
					identification.put("identification", "No hay registros");
					count.put("date", "No hay registros");
					clientUserLC.add(identification);
					userLCCountList.add(count);
				}
				put("userLC", clientUserLC);
				put("lcCount", userLCCountList);
			}
		});
		return generalIndicator;
	}
}
