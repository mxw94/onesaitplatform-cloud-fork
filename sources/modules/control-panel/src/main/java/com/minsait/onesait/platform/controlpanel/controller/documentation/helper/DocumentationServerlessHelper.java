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
public class DocumentationServerlessHelper {

	public List<Map<String, Object>> serverlessInformation(JSONObject serverlessObj) {

		JSONArray serverlessArray = serverlessObj.optJSONArray("serverlessItemInfo");
		List<Map<String, Object>> serverlessList = new ArrayList<>();
		if (serverlessArray != null) {

			for (int i = 0; i < serverlessArray.length(); i++) {

				JSONObject serverless = serverlessArray.getJSONObject(i);

				serverlessList.add(new HashMap<String, Object>() {
					{
						put("owner", serverless.getString("owner"));
						put("identification", serverless.getString("identification"));
						put("totalFunction", String.valueOf("totalFunction"));
						put("date", serverless.getString("createAt").substring(0, serverless.getString("createAt").length() - 5));
						put("update", serverless.getString("updatedAt").substring(0, serverless.getString("updatedAt").length() - 5));

						List<Map<String, String>> identificationList = new ArrayList<>();
						List<Map<String, String>> contextPathList = new ArrayList<>();
						JSONArray function = serverless.getJSONArray("functionsTable");
						Map<String, String> identification;
						Map<String, String> contextPath;
						if(function != null && function.length() > 0) {
							for (int i = 0; i < function.length(); i++) {

							identification = new HashMap<String, String>();
							contextPath = new HashMap<String, String>();
							JSONObject functionObject = function.getJSONObject(i);

							identification.put("identification", functionObject.getString("identification"));
							contextPath.put("contextPath", functionObject.getString("contextPath"));
							identificationList.add(identification);
							contextPathList.add(contextPath);
							} 
						}else {
							identification = new HashMap<String, String>();
							contextPath = new HashMap<String, String>();
							identification.put("identification", "No hay registros");
							contextPath.put("contextPath", "No hay registros");
							identificationList.add(identification);
							contextPathList.add(contextPath);
							}
						put("functionIdentification", identificationList);
						put("contextPathList", contextPathList);
					}
				});

			}
		}
		return serverlessList;
	}

	public List<Map<String, Object>> generalServerlessIdicator(JSONObject serverless) {

		List<Map<String, Object>> generalIndicator = new ArrayList<>();

		generalIndicator.add(new HashMap<String, Object>() {
			{

				put("appCount", String.valueOf(serverless.getInt("appCount")));
				put("new", String.valueOf(serverless.getInt("newApps")));
				put("functionCount", String.valueOf(serverless.getInt("functionCount")));
				put("newFunctions", String.valueOf(serverless.getInt("newFunctions")));

				List<Map<String, String>> userList = new ArrayList<>();
				List<Map<String, String>> countList = new ArrayList<>();
				List<Map<String, String>> applicationList = new ArrayList<>();

				JSONArray users = serverless.optJSONArray("functionsPerUserAndApp");
				Map<String, String> user ;
				Map<String, String> count ;
				Map<String, String> application;
				if (users != null && users.length() > 0) {
					for (int i2 = 0; i2 < users.length(); i2++) {
						 user = new HashMap<String, String>();
						 count = new HashMap<String, String>();
						 application = new HashMap<String, String>();

						JSONObject userObject = users.getJSONObject(i2);
						user.put("user", userObject.getString("user"));
						count.put("count", String.valueOf(userObject.getInt("count")));
						application.put("application", userObject.getString("application"));

						userList.add(user);
						countList.add(count);
						applicationList.add(application); 
					}
				}else {
					user = new HashMap<String, String>();
					count = new HashMap<String, String>();
					application = new HashMap<String, String>();
					user.put("user", "No hay registros");
					count.put("count", "No hay registros");
					application.put("application","No hay registros");
					userList.add(user);
					countList.add(count);
					applicationList.add(application); 
				}

				put("userList", userList);
				put("countList", countList); 
				put("applicationList", applicationList);

			}
		});

		return generalIndicator;
	}
}
