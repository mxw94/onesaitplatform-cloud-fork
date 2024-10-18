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
package com.minsait.onesait.platform.business.services.documentation.service.dashboard;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ibm.icu.util.Calendar;
import com.minsait.onesait.platform.business.services.documentation.service.dashboard.dto.DashboardAcessedOntologiesDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dashboard.dto.DashboardComparation;
import com.minsait.onesait.platform.business.services.documentation.service.dashboard.dto.DashboardItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.dashboard.dto.DashboardsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.dto.AuthorizationDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;
import com.minsait.onesait.platform.config.model.Dashboard;
import com.minsait.onesait.platform.config.model.DashboardUserAccess;
import com.minsait.onesait.platform.config.model.Gadget;
import com.minsait.onesait.platform.config.model.GadgetMeasure;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.dashboard.DashboardService;
import com.minsait.onesait.platform.config.services.gadget.GadgetService;
import com.minsait.onesait.platform.config.services.user.UserService;

@Service
public class DocumentationDashboardServiceImpl implements DocumentationDashboardService {

	@Autowired
	private DashboardService dashboardService;

	@Autowired
	@Lazy
	private UserService userService;
	
	@Autowired
	private GadgetService gadgetService;

	private ObjectMapper mapper = new ObjectMapper();

	@Override
	public DashboardsInfo getDashboardInfo(List<String> dashboardId, String userId) {

		DashboardsInfo dashboardsInfo = new DashboardsInfo();

		dashboardsInfo.setCount(dashboardId.size());
		dashboardsInfo.setNewDashboards(getNewDashboard(dashboardId, userId));
		dashboardsInfo.setPublicDashboards(getPublicDashboad(dashboardId, userId));
		dashboardsInfo.setPrivateDashboards(getPrivateDashboad(dashboardId, userId));
		dashboardsInfo.setDashboardsUser(getAuthorizedUser(dashboardId, userId));
		dashboardsInfo.setDashboardItemInfo(getDashboardItemInfo(dashboardId, userId));

		return dashboardsInfo;
	}

	private List<DashboardItemInfo> getDashboardItemInfo(List<String> dashboardId, String userId) {

		List<DashboardItemInfo> dashboardList = new ArrayList<DashboardItemInfo>();
		for (String id : dashboardId) {

			List<AuthorizationDTO> authoricedUsers = new ArrayList<AuthorizationDTO>();
			List<DashboardAcessedOntologiesDTO> dashboardAcessedOntologiesList = new ArrayList<DashboardAcessedOntologiesDTO>();

			Dashboard dashboard = dashboardService.getDashboardById(id, userId);
			DashboardItemInfo dashboardItemInfo = new DashboardItemInfo();
			SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");

			dashboardItemInfo.setId(dashboard.getId());
			dashboardItemInfo.setIdentification(dashboard.getIdentification());
			dashboardItemInfo.setDescription(dashboard.getDescription());
			dashboardItemInfo.setOwner(dashboard.getUser().getUserId());
			dashboardItemInfo.setCreateAt(format.format(dashboard.getCreatedAt()));
			dashboardItemInfo.setUpdatedAt(format.format(dashboard.getUpdatedAt()));
			dashboardItemInfo.setVisible(dashboard.isPublic());
			List<DashboardUserAccess> dashboardUserAccess = dashboardService.getDashboardUserAccesses(dashboard);

			for (DashboardUserAccess dashboard2 : dashboardUserAccess) {
				AuthorizationDTO authorizationDTO = new AuthorizationDTO();
				authorizationDTO.setAuthorization(dashboard2.getDashboardUserAccessType().getName());
				authorizationDTO.setUser(dashboard2.getUser().getUserId());
				authoricedUsers.add(authorizationDTO);

			}
			dashboardItemInfo.setAuthoricedUsers(authoricedUsers);

			try {
				JsonNode interaction = mapper.readTree(dashboard.getModel()).get("interactionHash");
				Iterator<String> it = interaction.fieldNames();
				while (it.hasNext()) {
					Optional<Gadget> gadget = gadgetService.findById(it.next());
					if (gadget.isPresent()) {
						List<GadgetMeasure> gadgetMeasures = gadgetService.getGadgetMeasuresByGadgetId(userId, gadget.get().getId());
						
						for (GadgetMeasure gadgetMeasure : gadgetMeasures) {

							DashboardAcessedOntologiesDTO dashboardAcessedOntologiesDTO = new DashboardAcessedOntologiesDTO();

							dashboardAcessedOntologiesDTO
									.setOntology(gadgetMeasure.getDatasource().getOntology().getIdentification());
							dashboardAcessedOntologiesDTO.setGadget(gadget.get().getIdentification());
							dashboardAcessedOntologiesDTO
									.setDatasource(gadgetMeasure.getDatasource().getIdentification());

							if (!dashboardAcessedOntologiesList.contains(dashboardAcessedOntologiesDTO)) {
								dashboardAcessedOntologiesList.add(dashboardAcessedOntologiesDTO);
							}
						}
					}
				}
			} catch (JsonMappingException e) {
				e.printStackTrace();
			} catch (JsonProcessingException e) {
				e.printStackTrace();
			}

			dashboardItemInfo.setAccesedOntologies(dashboardAcessedOntologiesList);
			dashboardList.add(dashboardItemInfo);
		}

		return dashboardList;
	}

	private List<IdentificatorCountDTO> getAuthorizedUser(List<String> dashboardId, String userId) {

		List<IdentificatorCountDTO> userDashboard = new ArrayList<IdentificatorCountDTO>();
		List<String> userIdList = new ArrayList<String>();
		List<String> userRepeated = new ArrayList<String>();

		for (String id : dashboardId) {
			Dashboard dashboard = dashboardService.getDashboardById(id, userId);
			userIdList.add(dashboard.getUser().getUserId());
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
				userDashboard.add(identificatorCount);
			}
		}
		userDashboard = userDashboard.stream()
				.sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return userDashboard;
	}

	private int getPublicDashboad(List<String> dashboardId, String userId) {

		int count = 0;
		for (String id : dashboardId) {

			Dashboard dashboard = dashboardService.getDashboardById(id, userId);
			if (dashboard.isPublic()) {
				count++;
			}
		}
		return count;
	}

	private int getPrivateDashboad(List<String> dashboardId, String userId) {

		int count = 0;
		for (String id : dashboardId) {

			Dashboard dashboard = dashboardService.getDashboardById(id, userId);
			if (!dashboard.isPublic()) {
				count++;
			}
		}
		return count;
	}

	private int getNewDashboard(List<String> dashboardId, String userId) {

		int count = 0;
		Date date = new Date();

		for (String id : dashboardId) {

			Dashboard dashboard = dashboardService.getDashboardById(id, userId);
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);
			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(dashboard.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}
		return count;
	}

	@Override
	public DashboardComparation getDashboardComparation(JSONObject documentation1, JSONObject documentation2,
			User sessionUser) {

		DashboardComparation dashboardComparation = new DashboardComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();

		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("dashboard")) {

				JSONObject dashboards = new JSONObject();
				dashboards = resourceObject.getJSONObject("dashboard");
				int dashboardsCount = dashboards.getInt("count");
				int dashboardNewPrivate = dashboards.getInt("privateDashboards");
				int dashboardNewPublic = dashboards.getInt("publicDashboards");

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int dashboardsCount2 = 0;
				int dashboardNewPrivate2 = 0;
				int dashboardNewPublic2 = 0;
				JSONObject dashboards2 = new JSONObject();

				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("dashboard")) {
						dashboards2 = resourceObject2.getJSONObject("dashboard");
						dashboardsCount2 = dashboards2.getInt("count");
						dashboardNewPrivate2 = dashboards2.getInt("privateDashboards");
						dashboardNewPublic2 = dashboards2.getInt("publicDashboards");
					}
				}
				int finalDashboardsCount = dashboardsCount - dashboardsCount2;
				int finalDashboardPrivateCount = dashboardNewPrivate - dashboardNewPrivate2;
				int finalDashboardPublicCount = dashboardNewPublic - dashboardNewPublic2;

				dashboardComparation.setDashboardCount(finalDashboardsCount);
				dashboardComparation.setNewPrivate(finalDashboardPrivateCount);
				dashboardComparation.setNewPublic(finalDashboardPublicCount);

				if (finalDashboardsCount > 0) {
					List<String> dashboardsId = new ArrayList<String>();
					if (dashboards2.optJSONArray("dashboardItemInfo") != null) {
						JSONArray dashboardsArray = dashboards2.getJSONArray("dashboardItemInfo");

						for (int i2 = 0; i2 < dashboardsArray.length(); i2++) {
							JSONObject dashboard = new JSONObject();
							dashboard = dashboardsArray.getJSONObject(i2);
							dashboardsId.add(dashboard.getString("id"));
						}
					}

					JSONArray dashboardsArray2 = dashboards.getJSONArray("dashboardItemInfo");
					List<String> newDashboardId = new ArrayList<String>();

					for (int i2 = 0; i2 < dashboardsArray2.length(); i2++) {
						JSONObject dashboard = new JSONObject();
						dashboard = dashboardsArray2.getJSONObject(i2);

						if (!dashboardsId.contains(dashboard.getString("id"))) {

							newDashboardId.add(dashboard.getString("id"));
						}
					}

					dashboardComparation
							.setDashboardItemInfo(getDashboardItemInfo(newDashboardId, sessionUser.getUserId()));
				}
			}
		}
		return dashboardComparation;
	}
}