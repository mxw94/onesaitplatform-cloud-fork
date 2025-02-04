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
package com.minsait.onesait.platform.business.services.documentation.service.gadget;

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
import com.minsait.onesait.platform.business.services.documentation.service.gadget.dto.GadgetItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.gadget.dto.GadgetsComparation;
import com.minsait.onesait.platform.business.services.documentation.service.gadget.dto.GadgetsInfo;
import com.minsait.onesait.platform.config.model.Dashboard;
import com.minsait.onesait.platform.config.model.Gadget;
import com.minsait.onesait.platform.config.model.GadgetMeasure;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.dashboard.DashboardService;
import com.minsait.onesait.platform.config.services.gadget.GadgetService;
import com.minsait.onesait.platform.config.services.user.UserService;

@Service
public class DocumentationGadgetServiceImpl implements DocumentationGadgetService {

	@Autowired
	private GadgetService gadgetService;

	@Autowired
	private DashboardService dashboardsService;

	@Autowired
	@Lazy
	private UserService userService;

	@Override
	public GadgetsInfo getGadgetsInfo(List<String> gadgetsId, String userId, User sessionUser) {

		GadgetsInfo gadgetsInfo = new GadgetsInfo();
		gadgetsInfo.setCount(gadgetsId.size());
		gadgetsInfo.setNewGadgets(getNewGadgets(gadgetsId, userId));
		gadgetsInfo.setGadgetsUsers(getGadgetsUsers(gadgetsId, userId));
		gadgetsInfo.setGadgetItemInfo(getGadgetsItemInfo(gadgetsId, userId, sessionUser));

		return gadgetsInfo;
	}

	private List<GadgetItemInfo> getGadgetsItemInfo(List<String> gadgetsId, String userId, User sessionUser) {

		List<GadgetItemInfo> gadgetItemInfoList = new ArrayList<GadgetItemInfo>();
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		for (String id : gadgetsId) {

			Gadget gadget = gadgetService.getGadgetById(userId, id);
			GadgetItemInfo gadgetItemInfo = new GadgetItemInfo();
			gadgetItemInfo.setId(gadget.getId());
			gadgetItemInfo.setIdentification(gadget.getIdentification());
			gadgetItemInfo.setDescription(gadget.getDescription());
			gadgetItemInfo.setOwner(gadget.getUser().getUserId());
			gadgetItemInfo.setCreateAt(format.format(gadget.getCreatedAt()));
			gadgetItemInfo.setUpdatedAt(format.format(gadget.getUpdatedAt()));
			gadgetItemInfo.setIsVisible(gadget.isPublic());
			gadgetItemInfo.setAssociatedDatasource(getAssociatedDatasource(id, userId));
			gadgetItemInfo.setAssociatedOntology(getAssociatedOntology(id, userId));
			gadgetItemInfo.setAssociatedDashboards(getAssociatedDashboards(id, userId, sessionUser));
			gadgetItemInfoList.add(gadgetItemInfo);
		}

		return gadgetItemInfoList;
	}

	private List<String> getAssociatedDashboards(String id, String userId, User sessionUser) {

		List<String> dashboardsIdentification = new ArrayList<String>();

		String ontology = null;
		List<GadgetMeasure> gadgetMeasures = gadgetService.getGadgetMeasuresByGadgetId(userId, id);
		for (GadgetMeasure gadgetMeasure : gadgetMeasures) {
			ontology = gadgetMeasure.getDatasource().getOntology().getIdentification();
		}

		for (final GadgetMeasure gadgetMeasure : gadgetMeasures) {
			List<Dashboard> dashboards = new ArrayList<Dashboard>();

			if (!sessionUser.isAdmin()) {
				dashboards = dashboardsService.findByUserPermission(sessionUser);
			} else {
				dashboards = dashboardsService.findAll();
			}
			dashboards = dashboards.stream().filter(c -> c.getModel().contains(gadgetMeasure.getGadget().getId()))
					.collect(Collectors.toList());
			for (final Dashboard dashboard : dashboards) {
				dashboardsIdentification.add(dashboard.getIdentification());
			}
		}
		return dashboardsIdentification;

	}

	private String getAssociatedOntology(String id, String userId) {

		String ontology = null;
		List<GadgetMeasure> gadgetMeasures = gadgetService.getGadgetMeasuresByGadgetId(userId, id);
		for (GadgetMeasure gadgetMeasure : gadgetMeasures) {
			ontology = gadgetMeasure.getDatasource().getOntology().getIdentification();
		}

		return ontology;
	}

	private String getAssociatedDatasource(String id, String userId) {

		String datasource = null;
		List<GadgetMeasure> gadgetMeasures = gadgetService.getGadgetMeasuresByGadgetId(userId, id);
		for (GadgetMeasure gadgetMeasure : gadgetMeasures) {
			datasource = gadgetMeasure.getDatasource().getIdentification();

		}

		return datasource;
	}

	private List<IdentificatorCountDTO> getGadgetsUsers(List<String> gadgetsId, String userId) {

		List<IdentificatorCountDTO> userGadget = new ArrayList<IdentificatorCountDTO>();
		List<String> userIdList = new ArrayList<String>();
		List<String> userRepeated = new ArrayList<String>();

		for (String id : gadgetsId) {
			Gadget gadget = gadgetService.getGadgetById(userId, id);
			userIdList.add(gadget.getUser().getUserId());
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
				userGadget.add(identificatorCount);
			}
		}
		userGadget = userGadget.stream().sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return userGadget;
	}

	private int getNewGadgets(List<String> gadgetsId, String userId) {
		int count = 0;
		Date date = new Date();

		for (String id : gadgetsId) {

			Gadget gadget = gadgetService.getGadgetById(userId, id);
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);
			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(gadget.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}

		return count;
	}

	public GadgetsComparation getGadgetComparation(JSONObject documentation1, JSONObject documentation2,
			User sessionUser) {

		GadgetsComparation gadgetsComparation = new GadgetsComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();
		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("gadget")) {

				JSONObject gadgets = new JSONObject();
				gadgets = resourceObject.getJSONObject("gadget");
				int gadgetsCount = gadgets.getInt("count");
				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int gadgetsCount2 = 0;
				JSONObject gadgets2 = new JSONObject();
				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("gadget")) {

						gadgets2 = resourceObject2.getJSONObject("gadget");
						gadgetsCount2 = gadgets2.getInt("count");
					}
				}

				int finalGadgetsCount = gadgetsCount - gadgetsCount2;
				gadgetsComparation.setGadgetsCount(finalGadgetsCount);

				if (finalGadgetsCount > 0) {

					List<String> gadgetsId = new ArrayList<String>();
					if (gadgets2.optJSONArray("gadgetItemInfo") != null) {
						JSONArray gadgetsArray = gadgets2.getJSONArray("gadgetItemInfo");

						for (int i2 = 0; i2 < gadgetsArray.length(); i2++) {
							JSONObject gadget = new JSONObject();
							gadget = gadgetsArray.getJSONObject(i2);
							gadgetsId.add(gadget.getString("id"));
						}
					}

					JSONArray gadgetsArray2 = gadgets.getJSONArray("gadgetItemInfo");
					List<String> newGadgetsId = new ArrayList<String>();

					for (int i2 = 0; i2 < gadgetsArray2.length(); i2++) {
						JSONObject gadgetsJson = new JSONObject();
						gadgetsJson = gadgetsArray2.getJSONObject(i2);

						if (!gadgetsId.contains(gadgetsJson.getString("id"))) {
							newGadgetsId.add(gadgetsJson.getString("id"));
						}
					}
					gadgetsComparation
							.setGadgetItemInfo(getGadgetsItemInfo(newGadgetsId, sessionUser.getUserId(), sessionUser));
				}
			}
		}
		return gadgetsComparation;
	}
}