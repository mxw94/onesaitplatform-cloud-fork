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
public class DocumentationRulesHelper {

	public List<Map<String, Object>> rulesInformation(JSONObject rules) {

		JSONArray ruleArray = rules.optJSONArray("rulesItemInfo");

		List<Map<String, Object>> rulesList = new ArrayList<>();
		if (ruleArray != null) {
			for (int i = 0; i < ruleArray.length(); i++) {
				JSONObject rule = ruleArray.getJSONObject(i);

				rulesList.add(new HashMap<String, Object>() {
					{
						put("identification", rule.getString("identification"));
						put("owner", rule.getString("owner"));
						put("date", rule.getString("createAt").substring(0, rule.getString("createAt").length() - 5));
						put("update", rule.getString("updatedAt").substring(0, rule.getString("updatedAt").length() - 5));
						if (rule.getBoolean("status")) {
							put("state", "Activo");
						} else {
							put("state", "Stopped");
						}

						List<Map<String, String>> userList = new ArrayList<>();
						List<Map<String, String>> userCountList = new ArrayList<>();
						JSONArray users = rule.getJSONArray("rulesTable");
						Map<String, String> identification ;
						Map<String, String> count;

						if(users != null && users.length() > 0) {
							for (int i = 0; i < users.length(); i++) {
	
								identification = new HashMap<String, String>();
								count = new HashMap<String, String>();
	
								JSONObject userObject = users.getJSONObject(i);
								identification.put("identification", userObject.getString("user"));
								count.put("authorization", userObject.getString("authorization"));
	
								userList.add(identification);
								userCountList.add(count);
							}
						}else {
							identification = new HashMap<String, String>();
							count = new HashMap<String, String>();

							identification.put("identification", "No hay registros");
							count.put("authorization", "No hay registros");

							userList.add(identification);
							userCountList.add(count);
						}
						put("userTable", userList);
						put("ruleTable", userCountList);
					}
				});
			}
		}
		return rulesList;
	}

	public List<Map<String, Object>> generalRuleIdicator(JSONObject rules) {

		List<Map<String, Object>> generalIndicator = new ArrayList<>();
		generalIndicator.add(new HashMap<String, Object>() {
			{

				put("count", String.valueOf(rules.getInt("ruleCount")));
				put("domainCount", String.valueOf(rules.getInt("domainCount")));
				put("newDomain", String.valueOf(rules.getInt("newDomains")));
				put("newRules", String.valueOf(rules.getInt("newRules")));
				put("activeDomains", String.valueOf(rules.getInt("activeDomains")));
				put("stoppedDomain", String.valueOf(rules.getInt("stoppedDomains")));

				List<Map<String, String>> userList = new ArrayList<>();
				List<Map<String, String>> userCountList = new ArrayList<>();
				JSONArray users = rules.optJSONArray("rulesByUser");
				Map<String, String> identification;
				Map<String, String> count;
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
				} else {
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
