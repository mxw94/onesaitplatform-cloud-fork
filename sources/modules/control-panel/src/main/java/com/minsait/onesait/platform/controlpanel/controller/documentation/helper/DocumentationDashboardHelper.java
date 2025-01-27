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
public class DocumentationDashboardHelper {

	public List<Map<String, Object>> dashboardInformation(JSONObject dashboard) {
		
		List<Map<String, Object>> dashboardList = new ArrayList<>();
		JSONArray dashboardsArray = dashboard.getJSONArray("dashboardItemInfo");
		
		for (int i = 0; i < dashboardsArray.length(); i++) {
			JSONObject dashboardObj = dashboardsArray.getJSONObject(i);

			dashboardList.add(new HashMap<String, Object>() {
				{

					put("identification", dashboardObj.getString("identification"));
					put("description", dashboardObj.getString("description"));
					put("date", dashboardObj.getString("createAt").substring(0, dashboardObj.getString("createAt").length() - 5));
					put("update", dashboardObj.getString("updatedAt").substring(0, dashboardObj.getString("updatedAt").length() - 5));
					put("owner", dashboardObj.getString("owner"));
					if(dashboardObj.getBoolean("visible")) {
						put("visible", "Publico");
					}else {
						put("visible", "Privado");
					}
					
					List<Map<String, String>> authorizedUser = new ArrayList<>();
					List<Map<String, String>> authorizationList = new ArrayList<>();
					JSONArray users = dashboardObj.getJSONArray("authoricedUsers");
					Map<String, String> identification ;
					Map<String, String> authorization ;
					if (users != null && users.length() > 0) {
						for (int i = 0; i < users.length(); i++) {
	
							identification = new HashMap<String, String>();
							authorization = new HashMap<String, String>();
	
							JSONObject databaseObject = users.getJSONObject(i);
							identification.put("identification", databaseObject.getString("user"));
							authorization.put("auth", String.valueOf(databaseObject.getString("authorization")));
	
							authorizedUser.add(identification);
							authorizationList.add(authorization);
						}
					} else {
						identification = new HashMap<String, String>();
						authorization = new HashMap<String, String>();

						
						identification.put("identification", "No hay registros");
						authorization.put("auth", "No hay registros");

						authorizedUser.add(identification);
						authorizationList.add(authorization);
					}
					put("users", authorizedUser);
					put("authorization", authorizationList);
					
					List<Map<String, String>> ontologyList = new ArrayList<>();
					List<Map<String, String>> gadgetList = new ArrayList<>();
					List<Map<String, String>> datasourceList = new ArrayList<>();
					JSONArray access = dashboardObj.getJSONArray("accesedOntologies");
					Map<String, String> ontology ;
					Map<String, String> gadget;
					Map<String, String> datasource;
					if (access != null && access.length() > 0) {
						for (int i = 0; i < access.length(); i++) {
							
							ontology = new HashMap<String, String>();
							gadget = new HashMap<String, String>();
							datasource = new HashMap<String, String>();
							
							JSONObject accessObj = access.getJSONObject(i);
							ontology.put("identificationO", accessObj.getString("ontology"));
							gadget.put("identificationG", accessObj.getString("gadget"));
							datasource.put("identificationD", accessObj.getString("datasource"));
							
							ontologyList.add(ontology);
							gadgetList.add(gadget);
							datasourceList.add(datasource);
						}
					} else {
						ontology = new HashMap<String, String>();
						gadget = new HashMap<String, String>();
						datasource = new HashMap<String, String>();
						
						ontology.put("identificationO", "No hay registros");
						gadget.put("identificationG", "No hay registros");
						datasource.put("identificationD", "No hay registros");
						
						ontologyList.add(ontology);
						gadgetList.add(gadget);
						datasourceList.add(datasource);
					}
					put("entity", ontologyList);
					put("gadget", gadgetList);
					put("datasource", datasourceList);
				}
			});
		}
		
		return dashboardList;
	}
	
	public List<Map<String, Object>> generalDashboardIdicator(JSONObject dashboard) {
		
		List<Map<String, Object>> generalIndicator = new ArrayList<>();
		
		generalIndicator.add(new HashMap<String, Object>() {
			{
				put("count", String.valueOf(dashboard.getInt("count")));
				put("new", String.valueOf(dashboard.getInt("newDashboards")));
				put("public", String.valueOf(dashboard.getInt("publicDashboards")));
				put("private", String.valueOf(dashboard.getInt("privateDashboards")));

				List<Map<String, String>> userList = new ArrayList<>();
				List<Map<String, String>> countList = new ArrayList<>();
				JSONArray user = dashboard.getJSONArray("dashboardsUser");
				Map<String, String> identification;
				Map<String, String> count;
				if (user != null && user.length() > 0) {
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
