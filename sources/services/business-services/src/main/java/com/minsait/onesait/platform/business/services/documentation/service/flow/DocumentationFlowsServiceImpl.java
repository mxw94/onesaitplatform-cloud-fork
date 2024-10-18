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
package com.minsait.onesait.platform.business.services.documentation.service.flow;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ibm.icu.util.Calendar;
import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;
import com.minsait.onesait.platform.business.services.documentation.service.flow.dto.FlowComparation;
import com.minsait.onesait.platform.business.services.documentation.service.flow.dto.FlowDomainItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.flow.dto.FlowDomainsInfo;
import com.minsait.onesait.platform.config.model.FlowDomain;
import com.minsait.onesait.platform.config.services.flowdomain.FlowDomainService;

@Service
public class DocumentationFlowsServiceImpl implements DocumentationFlowsService {

	@Autowired
	private FlowDomainService flowDomainService;

	public FlowDomainsInfo getFlowInfo(List<String> flowId) {

		FlowDomainsInfo flowDomainsInfo = new FlowDomainsInfo();

		flowDomainsInfo.setCount(flowId.size());
		flowDomainsInfo.setNewFlows(getNewFlows(flowId));
		flowDomainsInfo.setActiveFlows(getActiveFlow(flowId));
		flowDomainsInfo.setStoppedFlows(getStoppedFlow(flowId));
		flowDomainsInfo.setFlowsUser(getFlowUser(flowId));
		flowDomainsInfo.setFlowDomainItemInfo(getFlowDomainItemInfo(flowId));
		return flowDomainsInfo;
	}

	private List<FlowDomainItemInfo> getFlowDomainItemInfo(List<String> flowId) {

		List<FlowDomainItemInfo> flowDomainList = new ArrayList<FlowDomainItemInfo>();
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");

		for (String id : flowId) {

			FlowDomain flowDomains = flowDomainService.getFlowDomainById(id);
			FlowDomainItemInfo flowDomainItemInfo = new FlowDomainItemInfo();

			flowDomainItemInfo.setId(flowDomains.getId());
			flowDomainItemInfo.setIdentification(flowDomains.getIdentification());
			flowDomainItemInfo.setOwner(flowDomains.getUser().getUserId());
			flowDomainItemInfo.setCreateAt(format.format(flowDomains.getCreatedAt()));
			flowDomainItemInfo.setUpdatedAt(format.format(flowDomains.getUpdatedAt()));
			flowDomainItemInfo.setStatus(flowDomains.getState());
			flowDomainList.add(flowDomainItemInfo);
		}
		return flowDomainList;
	}

	private List<IdentificatorCountDTO> getFlowUser(List<String> flowId) {

		List<IdentificatorCountDTO> userFlowDomain = new ArrayList<IdentificatorCountDTO>();
		List<String> userIdList = new ArrayList<String>();
		List<String> userRepeated = new ArrayList<String>();

		for (String id : flowId) {
			FlowDomain flowDomains = flowDomainService.getFlowDomainById(id);
			userIdList.add(flowDomains.getUser().getUserId());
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
				userFlowDomain.add(identificatorCount);
			}
		}
		userFlowDomain = userFlowDomain.stream()
				.sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return userFlowDomain;
	}

	private int getStoppedFlow(List<String> flowId) {

		int count = 0;
		for (String id : flowId) {

			FlowDomain flowDomains = flowDomainService.getFlowDomainById(id);

			if (flowDomains.getState().equals("STOP")) {
				count++;
			}
		}
		return count;
	}

	private int getActiveFlow(List<String> flowId) {

		int count = 0;
		for (String id : flowId) {

			FlowDomain flowDomains = flowDomainService.getFlowDomainById(id);
			if (flowDomains.getActive()) {
				count++;
			}
		}

		return count;
	}

	private int getNewFlows(List<String> flowId) {

		int count = 0;
		Date date = new Date();

		for (String id : flowId) {

			FlowDomain flowDomains = flowDomainService.getFlowDomainById(id);
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);
			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(flowDomains.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}

		return count;
	}

	@Override
	public FlowComparation getFlowComparation(JSONObject documentation1, JSONObject documentation2) {

		FlowComparation flowComparation = new FlowComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();

		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("flows")) {

				JSONObject flows = new JSONObject();
				flows = resourceObject.getJSONObject("flows");
				int flowsCount = flows.getInt("count");
				int activeFlows = flows.getInt("activeFlows");
				int inactiveFlows = flows.getInt("stoppedFlows");

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int flowsCount2 = 0;
				int activeFlows2 = 0;
				int inactiveFlows2 = 0;

				JSONObject flows2 = new JSONObject();

				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("flows")) {

						flows2 = resourceObject2.getJSONObject("flows");

						flowsCount2 = flows2.getInt("count");
						activeFlows2 = flows2.getInt("activeFlows");
						inactiveFlows2 = flows2.getInt("stoppedFlows");
					}
				}

				int finalFlows = flowsCount - flowsCount2;
				int finalActiveFlows = activeFlows - activeFlows2;
				int finalInactiveFlows = inactiveFlows - inactiveFlows2;

				flowComparation.setFlowCount(finalFlows);
				flowComparation.setNewActiveFlows(finalActiveFlows);
				flowComparation.setNewInactiveFlows(finalInactiveFlows);

				if (finalFlows > 0) {

					List<String> flowsId = new ArrayList<String>();
					if (flows2.optJSONArray("flowDomainItemInfo") != null) {
						JSONArray flowsArray = flows2.getJSONArray("flowDomainItemInfo");

						for (int i2 = 0; i2 < flowsArray.length(); i2++) {
							JSONObject flow = new JSONObject();
							flow = flowsArray.getJSONObject(i2);
							flowsId.add(flow.getString("id"));
						}
					}
					JSONArray flowsArray2 = flows.getJSONArray("flowDomainItemInfo");

					List<String> newFlowsId = new ArrayList<String>();

					for (int i2 = 0; i2 < flowsArray2.length(); i2++) {
						JSONObject flow = new JSONObject();
						flow = flowsArray2.getJSONObject(i2);

						if (!flowsId.contains(flow.getString("id"))) {

							newFlowsId.add(flow.getString("id"));
						}
					}
					flowComparation.setFlowDomainItemInfo(getFlowDomainItemInfo(newFlowsId));
				}
			}
		}
		return flowComparation;
	}
}