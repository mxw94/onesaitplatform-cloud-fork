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
public class DocumentationEntityHelper {

	public List<Map<String, Object>> entityInformation(JSONObject entities) {

		JSONArray entitiesArray = entities.getJSONArray("entities");
		List<Map<String, Object>> listEntities = new ArrayList<>();

		for (int i = 0; i < entitiesArray.length(); i++) {
			JSONObject entity = entitiesArray.getJSONObject(i);

			listEntities.add(new HashMap<String, Object>() {
				{
					put("nombreOntologia", entity.get("identification"));
					put("owner", entity.get("owner"));
					put("description", entity.get("description"));
					if (entity.getBoolean("active")) {
						put("state", "Activo");
					} else {
						put("state", "Inactivo");
					}
					put("date", entity.get("createAt"));
					put("modification", entity.get("createAt"));
					put("database", entity.getString("supportDatabase"));
					put("newRecords", String.valueOf(entity.getInt("newRegistries")));
					put("operationNumber",
							String.valueOf(entity.getInt("operationNumber")));
					put("recordNumber", String.valueOf(entity.getInt("registryCount")));
					if (entity.getBoolean("public")) {
						put("visibility", "Publico");
					} else {
						put("visibility", "Private");
					}

					List<Map<String, String>> authorizedUsers = new ArrayList<>();
					List<Map<String, String>> authorizationList = new ArrayList<>();

					JSONArray users = entity.optJSONArray("userAuthorization");
					if (users != null) {
						for (int i2 = 0; i2 < users.length(); i2++) {
							Map<String, String> user = new HashMap<String, String>();
							Map<String, String> authorization = new HashMap<String, String>();

							JSONObject userObject = users.getJSONObject(i2);
							user.put("usuario", userObject.getString("user"));
							authorizedUsers.add(user);

							authorization.put("authorization", userObject.getString("authorization"));
							authorizationList.add(authorization);
						}
					}
					put("usuariospermitidos", authorizedUsers);
					put("authorizationList", authorizationList);

					List<Map<String, String>> authorizedDigital = new ArrayList<>();
					List<Map<String, String>> authorizationDigitalList = new ArrayList<>();
					JSONArray digitalClients = entity.optJSONArray("applicationAuthorization");

					if (digitalClients != null) {
						for (int i2 = 0; i2 < digitalClients.length(); i2++) {
							Map<String, String> digitalClient = new HashMap<String, String>();
							Map<String, String> authorization = new HashMap<String, String>();

							JSONObject digitalObject = digitalClients.getJSONObject(i2);
							digitalClient.put("digitalUser", digitalObject.getString("user"));
							authorizedDigital.add(digitalClient);

							authorization.put("digitalAuthorization", digitalObject.getString("authorization"));
							authorizationDigitalList.add(authorization);
						}
					}
					put("digitalUserList", authorizedDigital);
					put("digitalAuthorizationList", authorizationDigitalList);

					List<Map<String, String>> apiList = new ArrayList<>();
					JSONArray apis = entity.optJSONArray("dependentsApi");

					if (apis != null) {
						for (int i2 = 0; i2 < apis.length(); i2++) {
							Map<String, String> api = new HashMap<String, String>();

							api.put("api", apis.getString(i2));
							apiList.add(api);

						}
					}
					put("apiList", apiList);

					List<Map<String, String>> dashboardList = new ArrayList<>();
					JSONArray dashboards = entity.optJSONArray("dependentsDashboards");

					if (dashboards != null) {

						for (int i2 = 0; i2 < dashboards.length(); i2++) {
							Map<String, String> dashboard = new HashMap<String, String>();

							dashboard.put("dashboard", dashboards.getString(i2));
							dashboardList.add(dashboard);

						}
					}
					put("dashboardList", dashboardList);

					List<Map<String, String>> flowList = new ArrayList<>();
					JSONArray flows = entity.optJSONArray("dependentsFlows");

					if (flows != null) {
						for (int i2 = 0; i2 < flows.length(); i2++) {
							Map<String, String> flow = new HashMap<String, String>();

							flow.put("flow", flows.getString(i2));
							flowList.add(flow);

						}
					}
					put("flowList", flowList);

					List<Map<String, String>> dataflowList = new ArrayList<>();
					JSONArray dataflows = entity.optJSONArray("dependentsDataflows");

					if (dataflows != null) {

						for (int i2 = 0; i2 < dataflows.length(); i2++) {
							Map<String, String> dataflow = new HashMap<String, String>();

							dataflow.put("dataflow", dataflows.getString(i2));
							dataflowList.add(dataflow);

						}
					}
					put("dataflowList", dataflowList);
				}
			});
		}
		return listEntities;
	}

	public List<Map<String, Object>> generalEntityIdicator(JSONObject entities) {

		List<Map<String, Object>> generalIndicator = new ArrayList<>();
		generalIndicator.add(new HashMap<String, Object>() {
			{
				put("count", String.valueOf(entities.getInt("count")));
				put("newCount", String.valueOf(entities.getInt("newOntologyIdentification")));
				put("activeCount", String.valueOf(entities.getInt("activeOntology")));
				put("inactiveCount", String.valueOf(entities.getInt("inactiveOntology")));
				put("publicCount", String.valueOf(entities.getInt("publicOntology")));
				put("privateCount", String.valueOf(entities.getInt("privateOntology")));

				List<Map<String, String>> databaseList = new ArrayList<>();
				List<Map<String, String>> countList = new ArrayList<>();
				JSONArray databases = entities.getJSONArray("databasesType");
				for (int i = 0; i < databases.length(); i++) {

					Map<String, String> identification = new HashMap<String, String>();
					Map<String, String> count = new HashMap<String, String>();

					JSONObject databaseObject = databases.getJSONObject(i);
					identification.put("identification", databaseObject.getString("identification"));
					count.put("count", String.valueOf(databaseObject.getInt("count")));

					databaseList.add(identification);
					countList.add(count);

				}
				put("databaseIdentification", databaseList);
				put("databaseCount", countList);

				List<Map<String, String>> entityByUserList = new ArrayList<>();
				List<Map<String, String>> userCountList = new ArrayList<>();
				JSONArray entityByUser = entities.getJSONArray("userEntities");
				for (int i = 0; i < entityByUser.length(); i++) {

					Map<String, String> identification = new HashMap<String, String>();
					Map<String, String> count = new HashMap<String, String>();

					JSONObject databaseObject = entityByUser.getJSONObject(i);
					identification.put("identification", databaseObject.getString("identification"));
					count.put("count", String.valueOf(databaseObject.getInt("count")));

					entityByUserList.add(identification);
					userCountList.add(count);
				}
				put("userIdentification", entityByUserList);
				put("userCount", userCountList);

				List<Map<String, String>> recordsNumberList = new ArrayList<>();
				List<Map<String, String>> recordsCountList = new ArrayList<>();
				JSONArray numberRecords = entities.getJSONArray("entityByNumberOfRecords");

				for (int i = 0; i < numberRecords.length(); i++) {

					Map<String, String> identification = new HashMap<String, String>();
					Map<String, String> count = new HashMap<String, String>();

					JSONObject recordsObject = numberRecords.getJSONObject(i);
					if (recordsObject.getInt("count") > 0) {
						identification.put("identification", recordsObject.getString("identification"));
						count.put("count", String.valueOf(recordsObject.getInt("count")));

						recordsNumberList.add(identification);
						recordsCountList.add(count);
					}
				}
				put("recordIdentification", recordsNumberList);
				put("recordCount", recordsCountList);

				List<Map<String, String>> operationNumberList = new ArrayList<>();
				List<Map<String, String>> operationCountList = new ArrayList<>();
				JSONArray operations = entities.getJSONArray("entityByUse");

				for (int i = 0; i < operations.length(); i++) {

					Map<String, String> identification = new HashMap<String, String>();
					Map<String, String> count = new HashMap<String, String>();

					JSONObject operationsObject = numberRecords.getJSONObject(i);
					identification.put("identification", operationsObject.getString("identification"));
					count.put("count", String.valueOf(operationsObject.getInt("count")));

					operationNumberList.add(identification);
					operationCountList.add(count);
				}
				put("operationIdentification", operationNumberList);
				put("operationCount", operationCountList);
			}
		});
		return generalIndicator;
	}
}
