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
package com.minsait.onesait.platform.business.services.documentation.service.webproject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.jline.utils.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.ibm.icu.util.Calendar;
import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;
import com.minsait.onesait.platform.business.services.documentation.service.webproject.dto.WebProjectComparation;
import com.minsait.onesait.platform.business.services.documentation.service.webproject.dto.WebProjectsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.webproject.dto.WebProjectsItemInfo;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.webproject.WebProjectDTO;
import com.minsait.onesait.platform.config.services.webproject.WebProjectService;

@Service
public class DocumentationWebProjectServiceImpl implements DocumentationWebProjectService {

	@Autowired
	private WebProjectService webProjectService;

	@Value("${onesaitplatform.webproject.baseurl:https://localhost:18000/web/}")
	private String rootWWW;

	private static final String SLASH_STRING = "/";

	@Override
	public WebProjectsInfo getWebProject(List<String> webProjectId, String userId) {

		WebProjectsInfo webProjectsInfo = new WebProjectsInfo();
		int count = 0;
		
		for (String id : webProjectId) {
			try {
				webProjectsInfo.setNewWebProjects(getNewWebProject(id, userId));
				webProjectsInfo.setWebProjectsByUser(getWebProjectByUser(id, userId));
				webProjectsInfo.setWebProjectsItemInfo(getWebProjectsItemInfo(id, userId));
				count ++;
			}catch (Exception e ) {
				Log.info(e);
			}
		}
		webProjectsInfo.setCount(count);
		return webProjectsInfo;
	}

	private List<WebProjectsItemInfo> getWebProjectsItemInfo(String webProjectId, String userId) {

		List<WebProjectsItemInfo> webProjectsItemInfoList = new ArrayList<WebProjectsItemInfo>();
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy");

		WebProjectDTO webProject = webProjectService.getWebProjectById(webProjectId, userId);
		WebProjectsItemInfo webProjectsItemInfo = new WebProjectsItemInfo();

		webProjectsItemInfo.setId(webProject.getId());
		webProjectsItemInfo.setIdentification(webProject.getIdentification());
		webProjectsItemInfo.setOwner(webProject.getUserId());
		webProjectsItemInfo.setDescription(webProject.getDescription());

		Date createAt = null;
		Date updateAt = null;
		try {
			String createAtString = webProject.getCreated();
			String[] parts = createAtString.split("/");
			String formatDate = parts[2] + "/" + parts[2] + "/" + parts[0];
			createAt = format.parse(formatDate);

			String updateAtString = webProject.getCreated();
			String[] updateParts = updateAtString.split("/");
			String formatDateUpdate = updateParts[2] + "/" + updateParts[2] + "/" + updateParts[0];
			updateAt = format.parse(formatDateUpdate);
		} catch (ParseException e) {
			e.printStackTrace();
		}

		webProjectsItemInfo.setCreateAt(format.format(createAt));
		webProjectsItemInfo.setUpdatedAt(format.format(updateAt));
		webProjectsItemInfo
		.setUrl(rootWWW + webProject.getIdentification() + SLASH_STRING + webProject.getMainFile());

		webProjectsItemInfoList.add(webProjectsItemInfo);

		return webProjectsItemInfoList;

	}

	private List<IdentificatorCountDTO> getWebProjectByUser(String webProjectId, String userId) {

		List<IdentificatorCountDTO> userWebProjects = new ArrayList<IdentificatorCountDTO>();
		List<String> userIdList = new ArrayList<String>();
		List<String> userRepeated = new ArrayList<String>();

		WebProjectDTO webProject = webProjectService.getWebProjectById(webProjectId, userId);
		userIdList.add(webProject.getUserId());

		for (String user : userIdList) {
			IdentificatorCountDTO identificatorCount = new IdentificatorCountDTO();
			int count = 0;
			for (String user2 : userIdList) {
				if (user.equals(user2)) {
					count++;
				}
			}
			if (!userRepeated.contains(user)) {
				userRepeated.add(user);
				identificatorCount.setCount(count);
				identificatorCount.setIdentification(user);
				userWebProjects.add(identificatorCount);
			}
		}
		userWebProjects = userWebProjects.stream()
				.sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return userWebProjects;
	}

	private int getNewWebProject(String webProjectId, String userId) {

		int count = 0;
		Date date = new Date();

			WebProjectDTO webProject = webProjectService.getWebProjectById(webProjectId, userId);
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);
			Calendar calendar2 = Calendar.getInstance();
			webProject.getCreated();
			SimpleDateFormat format = new SimpleDateFormat("yyyy/MM/dd");
			Date createAt = null;
			try {
				createAt = format.parse(webProject.getCreated());
			} catch (ParseException e) {
				e.printStackTrace();
			}
			calendar2.setTime(createAt);

			if (calendar2.before(calendar)) {
				count++;
			}

		return count;
	}

	@Override
	public WebProjectComparation getWebProjectComparation(JSONObject documentation1, JSONObject documentation2,
			User sessionUser) {

		WebProjectComparation webProjectComparation = new WebProjectComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();

		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("webProject")) {

				JSONObject webProjects = new JSONObject();
				webProjects = resourceObject.getJSONObject("webProject");
				int webProjectCount = 0;
				if (webProjects.optJSONArray("webProjectsItemInfo") != null) {

					JSONArray webProjectsItemInfo = webProjects.getJSONArray("webProjectsItemInfo");
					webProjectCount = webProjectsItemInfo.length();
				}

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();
				
				JSONObject webProjects2 = new JSONObject();
				int webProjectCount2 = 0;
				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);

					if (resourceObject2.has("webProject")) {

						
						webProjects2 = resourceObject2.getJSONObject("webProject");

						if (webProjects2.optJSONArray("webProjectsItemInfo") != null) {

							JSONArray webProjectsItemInfo = webProjects2.getJSONArray("webProjectsItemInfo");
							webProjectCount2 = webProjectsItemInfo.length();
						}
					}
				}
				int finalWebProjectCount = webProjectCount - webProjectCount2;
				webProjectComparation.setWebProjectCount(finalWebProjectCount);

				if (finalWebProjectCount > 0) {

					List<String> webProjectsId = new ArrayList<String>();
					if (webProjects2.optJSONArray("webProjectsItemInfo") != null) {
						JSONArray webProjectsArray = webProjects2.getJSONArray("webProjectsItemInfo");

						for (int i3 = 0; i3 < webProjectsArray.length(); i3++) {
							JSONObject webProject = new JSONObject();
							webProject = webProjectsArray.getJSONObject(i3);
							webProjectsId.add(webProject.getString("id"));
						}
					}

					JSONArray webProjectsArray2 = webProjects.getJSONArray("webProjectsItemInfo");

					List<String> newWebProjectsId = new ArrayList<String>();

					for (int i4 = 0; i4 < webProjectsArray2.length(); i4++) {
						JSONObject webProject = new JSONObject();
						webProject = webProjectsArray2.getJSONObject(i4);

						if (!webProjectsId.contains(webProject.getString("id"))) {

							newWebProjectsId.add(webProject.getString("id"));
						}
					}
					List<WebProjectsItemInfo> webProjectsItemInfo =  new ArrayList<WebProjectsItemInfo>();
					for (String id : newWebProjectsId) {
						webProjectsItemInfo.addAll(getWebProjectsItemInfo(id, sessionUser.getUserId()));
					}
					webProjectComparation.setWebProjectsItemInfo(webProjectsItemInfo);
					
				}
			}
		}
		return webProjectComparation;
	}
}
