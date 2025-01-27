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
public class DocumentationDigitalTwinHelper {

	public List<Map<String, Object>> digitalTwinInformation(JSONObject digitalTwin) {
		
		JSONArray digitalTwinsArray = digitalTwin.getJSONArray("digitalTwinDeviceInfo");
		List<Map<String, Object>> digitalTwinList = new ArrayList<>();
		
		for (int i = 0; i < digitalTwinsArray.length(); i++) {
			JSONObject digitalTwinObj = digitalTwinsArray.getJSONObject(i);
			
			digitalTwinList.add(new HashMap<String, Object>() {
				{
					put("identification", digitalTwinObj.getString("identification"));
					put("date", digitalTwinObj.getString("createAt").substring(0, digitalTwinObj.getString("createAt").length() - 5));
					put("owner", digitalTwinObj.getString("owner"));
					put("update", digitalTwinObj.getString("updatedAt").substring(0, digitalTwinObj.getString("updatedAt").length() - 5));
					put("lasConnection", digitalTwinObj.getString("lastConnection"));
			
				}
			});
		}
		return digitalTwinList;
	}
	
	public List<Map<String, Object>> generalDigitalTwinIdicator(JSONObject digitalTwin) {
		List<Map<String, Object>> generalIndicator = new ArrayList<>();
		
		generalIndicator.add(new HashMap<String, Object>() {
			{
		
				put("count", String.valueOf(digitalTwin.getInt("count")));
				put("new", String.valueOf(digitalTwin.getInt("newDigitalTwins")));
				
				List<Map<String, String>> userList = new ArrayList<>();
				List<Map<String, String>> countList = new ArrayList<>();
				JSONArray users = digitalTwin.getJSONArray("digitalTwinsUsers");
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
				put("userList", userList);
				put("userCountList", countList);
				
				List<Map<String, String>> userLcList = new ArrayList<>();
				List<Map<String, String>> countLcList = new ArrayList<>();
				JSONArray usersLc = digitalTwin.getJSONArray("digitalTwinsUsers");
				Map<String, String> authorization ;
				if(usersLc != null && usersLc.length() > 0) {
					for (int i = 0; i < usersLc.length(); i++) {
						
						authorization = new HashMap<String, String>();
						count = new HashMap<String, String>();
						
						JSONObject userObject = usersLc.getJSONObject(i);
						authorization.put("identification", userObject.getString("identification"));
						count.put("count", String.valueOf(userObject.getInt("count")));
						
						userLcList.add(authorization);
						countLcList.add(count);
					}
				}else {
					authorization = new HashMap<String, String>();
					count = new HashMap<String, String>();
					
					
					authorization.put("identification", "No hay registros");
					count.put("count", "No hay registros");
					
					userLcList.add(authorization);
					countLcList.add(count);
				}
				put("userLcList", userLcList);
				put("userLcCountList", countLcList);
			}
		});		
		
		return generalIndicator;
	}
}
