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
package com.minsait.onesait.platform.business.services.documentation.service.bpm;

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
import com.minsait.onesait.platform.business.services.documentation.service.bpm.dto.BPMItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.bpm.dto.BPMsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.bpm.dto.BpmsComparation;
import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;
import com.minsait.onesait.platform.config.model.BPMTenant;
import com.minsait.onesait.platform.config.services.bpm.BPMTenantService;

@Service
public class DocumentationBpmsServiceImpl implements DocumentationBpmsService {

	@Autowired
	private BPMTenantService bPMTenantService;

	@Override
	public BPMsInfo getBpmInfo(List<String> bpmsId, String userId) {

		BPMsInfo bpmsInfo = new BPMsInfo();

		List<BPMTenant> bpmsTenant = bPMTenantService.getTenantsForUser(userId);

		for (String id : bpmsId) {

			for (BPMTenant tenant : bpmsTenant) {
				if (id.equals(tenant.getId())) {

					List<String> bpmsIdentification = new ArrayList<String>();

					for (BPMTenant bpm : bpmsTenant) {
						bpmsIdentification.add(bpm.getIdentification());
					}

					bpmsInfo.setCount(bpmsIdentification.size());
					bpmsInfo.setNewBPMs(getNewBpms(bpmsIdentification));
					bpmsInfo.setBPMsUsers(getBpmsUser(bpmsIdentification));
					bpmsInfo.setBPMItemInfo(getBpmItemInfo(bpmsIdentification));
				}
			}
		}

		return bpmsInfo;
	}

	private List<BPMItemInfo> getBpmItemInfo(List<String> bpmsIdentification) {

		List<BPMItemInfo> bPMItemInfoList = new ArrayList<BPMItemInfo>();
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");

		for (String identification : bpmsIdentification) {

			BPMItemInfo bPMItemInfo = new BPMItemInfo();
			BPMTenant bpm = bPMTenantService.getTenant(identification);
			bPMItemInfo.setId(bpm.getId());
			bPMItemInfo.setIdentification(bpm.getIdentification());
			bPMItemInfo.setOwner(bpm.getUser().getUserId());
			bPMItemInfo.setCreateAt(format.format(bpm.getCreatedAt()));
			bPMItemInfo.setUpdatedAt(format.format(bpm.getUpdatedAt()));
			bPMItemInfo.setLastTimeUsed(format.format(bpm.getUpdatedAt()));

			bPMItemInfoList.add(bPMItemInfo);
		}

		return bPMItemInfoList;
	}

	private List<IdentificatorCountDTO> getBpmsUser(List<String> bpmsIdentification) {

		List<IdentificatorCountDTO> userBpms = new ArrayList<IdentificatorCountDTO>();
		List<String> userIdList = new ArrayList<String>();
		List<String> userRepeated = new ArrayList<String>();

		for (String identification : bpmsIdentification) {

			BPMTenant bpm = bPMTenantService.getTenant(identification);
			userIdList.add(bpm.getUser().getUserId());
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
				userBpms.add(identificatorCount);
			}
		}
		userBpms = userBpms.stream().sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return userBpms;
	}

	private int getNewBpms(List<String> bpmsId) {

		int count = 0;
		Date date = new Date();

		for (String id : bpmsId) {
			BPMTenant bpm = bPMTenantService.getTenant(id);
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);
			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(bpm.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}
		return count;
	}

	@Override
	public BpmsComparation getBpmsComparation(JSONObject documentation1, JSONObject documentation2) {

		BpmsComparation bpmsComparation = new BpmsComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();

		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("bpms")) {

				JSONObject bpms = new JSONObject();
				bpms = resourceObject.getJSONObject("bpms");
				int bpmsCount = bpms.getInt("count");

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int bpmsCount2 = 0;

				JSONObject bpms2 = new JSONObject();

				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("bpms")) {
						bpms2 = resourceObject2.getJSONObject("bpms");
						bpmsCount2 = bpms2.getInt("count");
					}
				}

				int finalBpmsCount = bpmsCount - bpmsCount2;
				bpmsComparation.setBpmsCount(finalBpmsCount);
				if (finalBpmsCount > 0) {
					List<String> bpmsId = new ArrayList<String>();
					if (bpms2.optJSONArray("bpmitemInfo") != null) {
						JSONArray bpmsArray = bpms2.getJSONArray("bpmitemInfo");

						for (int i2 = 0; i2 < bpmsArray.length(); i2++) {
							JSONObject bpm = new JSONObject();
							bpm = bpmsArray.getJSONObject(i2);
							bpmsId.add(bpm.getString("id"));
						}
					}

					JSONArray bpmsArray2 = bpms.getJSONArray("bpmitemInfo");
					List<String> newBpmsId = new ArrayList<String>();

					for (int i2 = 0; i2 < bpmsArray2.length(); i2++) {
						JSONObject bpm = new JSONObject();
						bpm = bpmsArray2.getJSONObject(i2);
						if (!newBpmsId.contains(bpm.getString("id"))) {

							newBpmsId.add(bpm.getString("identification"));
						}
					}
					bpmsComparation.setBPMItemInfo(getBpmItemInfo(newBpmsId));
				}
			}
		}
		return bpmsComparation;
	}

}

