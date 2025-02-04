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
package com.minsait.onesait.platform.business.services.documentation.service.gadgettemplate;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.ibm.icu.util.Calendar;
import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;
import com.minsait.onesait.platform.business.services.documentation.service.gadgettemplate.dto.GadgetTemplateComparation;
import com.minsait.onesait.platform.business.services.documentation.service.gadgettemplate.dto.GadgetTemplateItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.gadgettemplate.dto.GadgetTemplatesInfo;
import com.minsait.onesait.platform.config.model.Dashboard;
import com.minsait.onesait.platform.config.model.Gadget;
import com.minsait.onesait.platform.config.model.GadgetMeasure;
import com.minsait.onesait.platform.config.model.GadgetTemplate;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.dashboard.DashboardService;
import com.minsait.onesait.platform.config.services.gadget.GadgetService;
import com.minsait.onesait.platform.config.services.gadgettemplate.GadgetTemplateService;
import com.minsait.onesait.platform.config.services.user.UserService;

@Service
public class DocumentationGadgetTemplateServiceImpl implements DocumentationGadgetTemplateService {

	@Autowired
	private GadgetTemplateService gadgetTemplateService;

	@Autowired
	private GadgetService gadgetService;

	@Autowired
	@Lazy
	private UserService userService;
	
	@Autowired
	private DashboardService dashboardService;

	@Override
	public GadgetTemplatesInfo getGadgetTemplateInfo(List<String> gadgetsTemplateId, String userId, User sessionUser) {

		GadgetTemplatesInfo gadgetTemplatesInfo = new GadgetTemplatesInfo();

		gadgetTemplatesInfo.setCount(gadgetsTemplateId.size());
		gadgetTemplatesInfo.setNewGadgetsTemplates(getNewGadgetTemplate(gadgetsTemplateId));
		gadgetTemplatesInfo.setGadgetsTemplatesUser(getGadgetTemplatUsers(gadgetsTemplateId));
		gadgetTemplatesInfo.setGadgetsTemplatesTechnology(getGatgetTemplatTechnology(gadgetsTemplateId));
		gadgetTemplatesInfo
				.setGadgetTemplateItemInfo(getGadgetTemplateItemInfo(gadgetsTemplateId, userId, sessionUser));

		return gadgetTemplatesInfo;
	}

	private List<GadgetTemplateItemInfo> getGadgetTemplateItemInfo(List<String> gadgetsTemplateId, String userId,
			User sessionUser) {

		List<GadgetTemplateItemInfo> gadgetTemplateItemInfoList = new ArrayList<GadgetTemplateItemInfo>();
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");

		for (String id : gadgetsTemplateId) {

			GadgetTemplateItemInfo gadgetTemplateItemInfo = new GadgetTemplateItemInfo();
			GadgetTemplate gadgetTemplate = gadgetTemplateService.getGadgetTemplateById(id);
			gadgetTemplateItemInfo.setId(gadgetTemplate.getId());
			gadgetTemplateItemInfo.setIdentification(gadgetTemplate.getIdentification());
			gadgetTemplateItemInfo.setDescription(gadgetTemplate.getDescription());
			gadgetTemplateItemInfo.setOwner(gadgetTemplate.getUser().getUserId());
			gadgetTemplateItemInfo.setCreateAt(format.format(gadgetTemplate.getCreatedAt()));
			gadgetTemplateItemInfo.setUpdatedAt(format.format(gadgetTemplate.getUpdatedAt()));
			gadgetTemplateItemInfo.setTechnology(gadgetTemplate.getType());
			gadgetTemplateItemInfo.setVisible(gadgetTemplate.isPublic());
			gadgetTemplateItemInfo.setCreatedGadgets(getCreatedGadgets(id));
			gadgetTemplateItemInfo.setDashboards(getDashboards(id, userId, sessionUser));

			gadgetTemplateItemInfoList.add(gadgetTemplateItemInfo);

		}

		return gadgetTemplateItemInfoList;
	}

	private List<String> getDashboards(String id, String userId, User sessionUser) {

		List<String> dashboardsIdentification = new ArrayList<String>();

		String ontology = null;

		GadgetTemplate gadgetTemplate = gadgetTemplateService.getGadgetTemplateById(id);
		List<Gadget> gadgetsList = gadgetService.findByType(gadgetTemplate.getId());

		for (Gadget gadgetId : gadgetsList) {

			List<GadgetMeasure> gadgetMeasures = gadgetService.getGadgetMeasuresByGadgetId(userId, gadgetId.getId());
			for (GadgetMeasure gadgetMeasure : gadgetMeasures) {
				ontology = gadgetMeasure.getDatasource().getOntology().getIdentification();
			}

			for (final GadgetMeasure gadgetMeasure : gadgetMeasures) {
				List<Dashboard> dashboards = new ArrayList<Dashboard>();

				if (!sessionUser.isAdmin()) {
					dashboards = dashboardService.findByUserPermission(sessionUser);
				} else {
					dashboards = dashboardService.findAll();
				}
				dashboards = dashboards.stream().filter(c -> c.getModel().contains(gadgetMeasure.getGadget().getId()))
						.collect(Collectors.toList());
				for (final Dashboard dashboard : dashboards) {
					if (!dashboardsIdentification.contains(dashboard.getIdentification())) {
						dashboardsIdentification.add(dashboard.getIdentification());
					}
				}
			}
		}

		return dashboardsIdentification;

	}

	private List<String> getCreatedGadgets(String id) {

		List<String> createdGadgets = new ArrayList<String>();

		GadgetTemplate gadgetTemplate = gadgetTemplateService.getGadgetTemplateById(id);
		List<Gadget> gadgetsList = gadgetService.findByType(gadgetTemplate.getId());

		for (Gadget gadget : gadgetsList) {
			if (!createdGadgets.contains(gadget.getIdentification())) {
				createdGadgets.add(gadget.getIdentification());
			}
		}
		return createdGadgets;
	}

	private List<IdentificatorCountDTO> getGatgetTemplatTechnology(List<String> gadgetsTemplatetId) {

		List<IdentificatorCountDTO> technologyGadgetTemplate = new ArrayList<IdentificatorCountDTO>();
		List<String> technologyList = new ArrayList<String>();
		List<String> technologyRepeated = new ArrayList<String>();

		for (String id : gadgetsTemplatetId) {
			GadgetTemplate gadgetTemplate = gadgetTemplateService.getGadgetTemplateById(id);
			technologyList.add(gadgetTemplate.getType());
		}

		for (String tech : technologyList) {
			IdentificatorCountDTO identificatorCount = new IdentificatorCountDTO();
			int count = 0;
			for (String tech2 : technologyList) {
				if (tech.equals(tech2)) {
					count++;
				}
			}
			if (!technologyRepeated.contains(tech)) {
				technologyRepeated.add(tech);
				identificatorCount.setCount(count);
				identificatorCount.setIdentification(tech);
				technologyGadgetTemplate.add(identificatorCount);
			}
		}
		technologyGadgetTemplate = technologyGadgetTemplate.stream()
				.sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return technologyGadgetTemplate;
	}

	private List<IdentificatorCountDTO> getGadgetTemplatUsers(List<String> gadgetsTemplatetId) {

		List<IdentificatorCountDTO> userGadgetTemplate = new ArrayList<IdentificatorCountDTO>();
		List<String> userIdList = new ArrayList<String>();
		List<String> userRepeated = new ArrayList<String>();

		for (String id : gadgetsTemplatetId) {
			GadgetTemplate gadgetTemplat = gadgetTemplateService.getGadgetTemplateById(id);
			userIdList.add(gadgetTemplat.getUser().getUserId());
		}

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
				userGadgetTemplate.add(identificatorCount);
			}
		}
		userGadgetTemplate = userGadgetTemplate.stream()
				.sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return userGadgetTemplate;
	}

	private int getNewGadgetTemplate(List<String> gadgetsTemplatetId) {

		int count = 0;
		Date date = new Date();

		for (String id : gadgetsTemplatetId) {

			GadgetTemplate gadgetTemplate = gadgetTemplateService.getGadgetTemplateById(id);
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);
			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(gadgetTemplate.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}
		return count;
	}

	@Override
	public GadgetTemplateComparation getGadgetTemplateComparation(JSONObject documentation1, JSONObject documentation2,
			User sessionUser) {

		GadgetTemplateComparation gadgetTemplateComparation = new GadgetTemplateComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();

		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("gadgetTemplate")) {

				JSONObject gadgetsTemplates = new JSONObject();
				gadgetsTemplates = resourceObject.getJSONObject("gadgetTemplate");
				int gadgetsTemplateCount = gadgetsTemplates.getInt("count");

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int gadgetsTemplateCount2 = 0;
				JSONObject gadgetTemplates2 = new JSONObject();

				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("gadgetTemplate")) {
						gadgetTemplates2 = resourceObject2.getJSONObject("gadgetTemplate");
						gadgetsTemplateCount2 = gadgetTemplates2.getInt("count");
					}
				}

				int finalGadgetTemplatesCount = gadgetsTemplateCount - gadgetsTemplateCount2;
				gadgetTemplateComparation.setGadgetTemplatesCount(finalGadgetTemplatesCount);

				if (finalGadgetTemplatesCount > 0) {

					List<String> gadgetsTemplatesIdentification = new ArrayList<String>();
					if (gadgetTemplates2.optJSONArray("gadgetTemplateItemInfo") != null) {
						JSONArray gadgetsTemplatesArray = gadgetTemplates2.getJSONArray("gadgetTemplateItemInfo");

						for (int i2 = 0; i2 < gadgetsTemplatesArray.length(); i2++) {

							JSONObject gadgetTemplate = new JSONObject();
							gadgetTemplate = gadgetsTemplatesArray.getJSONObject(i2);
							gadgetsTemplatesIdentification.add(gadgetTemplate.getString("id"));
						}
					}
					JSONArray gadgetsTemplatesArray2 = gadgetsTemplates.getJSONArray("gadgetTemplateItemInfo");
					List<String> newgadgetsTemplatesId = new ArrayList<String>();

					for (int i2 = 0; i2 < gadgetsTemplatesArray2.length(); i2++) {
						JSONObject gadgetTemplate = new JSONObject();
						gadgetTemplate = gadgetsTemplatesArray2.getJSONObject(i2);
						if (!gadgetsTemplatesIdentification.contains(gadgetTemplate.getString("id"))) {
							newgadgetsTemplatesId.add(gadgetTemplate.getString("id"));
						}
					}

					gadgetTemplateComparation.setGadgetTemplateItemInfo(
							getGadgetTemplateItemInfo(newgadgetsTemplatesId, sessionUser.getUserId(), sessionUser));
				}
			}
		}
		return gadgetTemplateComparation;
	}
}