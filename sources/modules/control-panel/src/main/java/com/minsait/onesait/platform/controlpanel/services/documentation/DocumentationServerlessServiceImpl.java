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
package com.minsait.onesait.platform.controlpanel.services.documentation;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ibm.icu.util.Calendar;
import com.minsait.onesait.platform.business.services.documentation.service.dto.KeyValuesDTO;
import com.minsait.onesait.platform.business.services.documentation.service.serverless.DocumentationServerlessService;
import com.minsait.onesait.platform.business.services.documentation.service.serverless.dto.ServerlessComparation;
import com.minsait.onesait.platform.business.services.documentation.service.serverless.dto.ServerlessFunctionData;
import com.minsait.onesait.platform.business.services.documentation.service.serverless.dto.ServerlessInfo;
import com.minsait.onesait.platform.business.services.documentation.service.serverless.dto.ServerlessItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.serverless.dto.ServerlessUserFunction;
import com.minsait.onesait.platform.controlpanel.controller.serverless.ApplicationInfo;
import com.minsait.onesait.platform.controlpanel.controller.serverless.FunctionInfo;
import com.minsait.onesait.platform.controlpanel.service.serverless.ServerlessService;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DocumentationServerlessServiceImpl implements DocumentationServerlessService {

	@Autowired
	ServerlessService serverlessService;

	@Override
	public ServerlessInfo getServerlessInfo(List<String> serverlessIds) {
		ServerlessInfo serverless = new ServerlessInfo();
		List<ApplicationInfo> serverlessApps = new ArrayList<ApplicationInfo>();
		for (String name : serverlessIds) {
			try {
				serverlessApps.add(serverlessService.getApplication(name));
			} catch (Exception e) {
				log.info("Unable to get: " + name);
				log.info(e.getMessage());
			}

		}
		serverless.setAppCount(serverlessApps.size());
		serverless.setFunctionCount(getFunctionTotal(serverlessApps));
		serverless.setNewApps(newApps(serverlessApps));
		serverless.setNewFunctions(newFunctions(serverlessApps));
		serverless.setFunctionsPerUserAndApp(getFunctionUserAndApp(serverlessApps));
		List<ServerlessItemInfo> serverlessItemList = new ArrayList<ServerlessItemInfo>();
		for (ApplicationInfo app : serverlessApps) {
			try {
				serverlessItemList.add(getServerlessItemInfo(app));
			} catch (Exception e) {
				log.info("Unable to get: " + app.getName());
				log.info(e.getMessage());
			}

		}
		serverless.setServerlessItemInfo(serverlessItemList);
		return serverless;

	}

	private ServerlessItemInfo getServerlessItemInfo(ApplicationInfo app) {
		ServerlessItemInfo serverlessItemInfo = new ServerlessItemInfo();
		serverlessItemInfo.setIdentification(app.getName());
		serverlessItemInfo.setId(app.getName());
		serverlessItemInfo.setOwner(app.getOwner());
		serverlessItemInfo.setTotalFunctions(app.getFunctions().size());
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");

		serverlessItemInfo.setCreateAt(format.format(app.getCreatedAt()));
		serverlessItemInfo.setUpdatedAt(format.format(app.getUpdatedAt()));
		List<ServerlessFunctionData> functionsDTO = new ArrayList<ServerlessFunctionData>();
		Collection<FunctionInfo> functions = app.getFunctions();
		for (FunctionInfo function : functions) {
			ServerlessFunctionData sfd = new ServerlessFunctionData();
			sfd.setIdentification(function.getName());
			sfd.setContextPath(function.getPathToYaml());
			functionsDTO.add(sfd);
		}
		serverlessItemInfo.setFunctionsTable(functionsDTO);
		return serverlessItemInfo;
	}

	private int getFunctionTotal(List<ApplicationInfo> apps) {
		int count = 0;
		for (ApplicationInfo app : apps) {
			count = count + app.getFunctions().size();

		}
		return count;
	}

	private List<ServerlessUserFunction> getFunctionUserAndApp(List<ApplicationInfo> list) {
		List<ServerlessUserFunction> result = new ArrayList<ServerlessUserFunction>();
		for (ApplicationInfo app : list) {
			ServerlessUserFunction suf = new ServerlessUserFunction();
			Collection<FunctionInfo> functions = app.getFunctions();
			suf.setCount(functions.size());
			suf.setUser(app.getOwner());
			suf.setApplication(app.getName());
			result.add(suf);
		}

		return result;

	}

	private int newApps(List<ApplicationInfo> apps) {
		int count = 0;
		Date date = new Date();

		for (ApplicationInfo app : apps) {
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, -30);
			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(app.getCreatedAt());
			if (calendar2.before(calendar)) {
				count++;
			}

		}
		return count;
	}

	private int newFunctions(List<ApplicationInfo> apps) {
		int count = 0;
		Date date = new Date();

		for (ApplicationInfo app : apps) {
			Collection<FunctionInfo> funcs = app.getFunctions();
			for (FunctionInfo function : funcs) {

				Calendar calendar = Calendar.getInstance();
				calendar.setTime(date);
				calendar.add(Calendar.DAY_OF_YEAR, -30);

				Calendar calendar2 = Calendar.getInstance();
				calendar2.setTime(function.getCreatedAt());

				if (calendar2.before(calendar)) {
					count++;
				}
			}
		}
		return count;
	}

	public ServerlessComparation getServerlessComparation(JSONObject documentation1, JSONObject documentation2) {

		ServerlessComparation serverlessComparation = new ServerlessComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();

		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("serverless")) {
				JSONObject serverless = new JSONObject();
				serverless = resourceObject.getJSONObject("serverless");
				int serverlessCount = serverless.getInt("appCount");
				int functionCount = serverless.getInt("functionCount");

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int serverlessCount2 = 0;
				int functionCount2 = 0;
				JSONObject serverless2 = new JSONObject();

				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("serverless")) {
						serverless2 = resourceObject2.getJSONObject("serverless");
						serverlessCount2 = serverless2.getInt("appCount");
						functionCount2 = serverless2.getInt("functionCount");
					}
				}
				int finalServerlessCount = serverlessCount - serverlessCount2;
				int finalFunctionCount = functionCount - functionCount2;

				serverlessComparation.setFunctionCount(finalFunctionCount);
				serverlessComparation.setServerlessCount(finalServerlessCount);

				if (finalServerlessCount > 0) {

					List<String> serverlessId = new ArrayList<String>();
					if (serverless2.optJSONArray("entities") != null) {
						JSONArray serverlessArray = serverless2.getJSONArray("serverlessItemInfo");

						for (int i2 = 0; i2 < serverlessArray.length(); i2++) {
							JSONObject serverlessItem = new JSONObject();
							serverlessItem = serverlessArray.getJSONObject(i2);
							serverlessId.add(serverlessItem.getString("id"));
						}
					}
					JSONArray serverlesssArray2 = serverless.getJSONArray("serverlessItemInfo");

					List<String> newServerlessId = new ArrayList<String>();

					for (int i2 = 0; i2 < serverlesssArray2.length(); i2++) {
						JSONObject serverlessItem = new JSONObject();
						serverlessItem = serverlesssArray2.getJSONObject(i2);

						if (!serverlessId.contains(serverlessItem.getString("id"))) {

							newServerlessId.add(serverlessItem.getString("id"));
						}
					}

					List<ApplicationInfo> serverlessApps = new ArrayList<ApplicationInfo>();
					for (String name : newServerlessId) {
						serverlessApps.add(serverlessService.getApplication(name));
					}

					List<ServerlessItemInfo> serverlessItemList = new ArrayList<ServerlessItemInfo>();
					for (ApplicationInfo app : serverlessApps) {
						ServerlessItemInfo serverlessItemInfo = getServerlessItemInfo(app);
						serverlessItemList.add(serverlessItemInfo);
					}

					serverlessComparation.setServerlessItemInfo(serverlessItemList);
				} else {
					List<ServerlessItemInfo> serverlessItemList = new ArrayList<ServerlessItemInfo>();
					serverlessComparation.setServerlessItemInfo(serverlessItemList);
				}
			}
		}
		return serverlessComparation;
	}

	public List<KeyValuesDTO> getServerlessIdByUser(String userId) {

		List<KeyValuesDTO> keyValues = new ArrayList<KeyValuesDTO>();

		try  {
			Collection<ApplicationInfo> serverless = serverlessService.getApplications();
			for (ApplicationInfo info : serverless) {
				if (userId.equals(info.getOwner())) {
					KeyValuesDTO key = new KeyValuesDTO();
					key.setId(info.getName());
					key.setIdentification(info.getName());
					keyValues.add(key);
				}
			}
		} catch (Exception e) {
			log.info("Cant connect with serverless");
		}

		return keyValues;
	}
}