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
package com.minsait.onesait.platform.business.services.documentation.service.digitaltwin;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import com.ibm.icu.util.Calendar;
import com.minsait.onesait.platform.business.services.documentation.service.digitaltwin.dto.DigitalTwinComparation;
import com.minsait.onesait.platform.business.services.documentation.service.digitaltwin.dto.DigitalTwinDeviceitemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.digitaltwin.dto.DigitalTwinDevicesInfo;
import com.minsait.onesait.platform.business.services.documentation.service.dto.AuthorizationDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSelectionDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;
import com.minsait.onesait.platform.config.model.DigitalTwin;
import com.minsait.onesait.platform.config.model.DigitalTwinTemplate;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.digitaltwin.device.DigitalTwinService;
import com.minsait.onesait.platform.config.services.digitaltwin.type.DigitalTwinTemplateService;
import com.minsait.onesait.platform.persistence.interfaces.BasicOpsDBRepository;

@Service
public class DocumentationDigitalTwinServiceImpl implements DocumentationDigitalTwinService {

	private static final String FIND_DEVICEID = ".find({deviceId:'";
	private static final String SORT_TIMESTAMP = "'}).sort({timestamp: -1}).limit(";
	static final String LOG_COLLECTION = "TwinLogs";

	@Autowired
	private DigitalTwinTemplateService typeService;

	@Autowired
	private DigitalTwinService deviceService;

	@Autowired
	@Lazy
	@Qualifier("MongoBasicOpsDBRepository")
	BasicOpsDBRepository mongoRepo;

	@Override
	public DigitalTwinDevicesInfo getDigitalTwinInfo(List<String> digitalTwinId, User sessionUser) {

		final DigitalTwinDevicesInfo digitalTwinDevicesInfo = new DigitalTwinDevicesInfo();
		digitalTwinDevicesInfo.setCount(digitalTwinId.size());
		digitalTwinDevicesInfo.setNewDigitalTwins(getNewDigitalTwin(digitalTwinId));
		digitalTwinDevicesInfo.setDigitalTwinsUsers(getDigitalTwinUser(digitalTwinId));
		digitalTwinDevicesInfo.setLastConectionTable(getLastConnectionTable(digitalTwinId, sessionUser));
		digitalTwinDevicesInfo.setDigitalTwinDeviceInfo(getDigitalTwinDeviceInfo(digitalTwinId, sessionUser));

		return digitalTwinDevicesInfo;
	}

	private List<DigitalTwinDeviceitemInfo> getDigitalTwinDeviceInfo(List<String> digitalTwinId, User sessionUser) {

		final List<DigitalTwinDeviceitemInfo> digitalTwinDeviceInfo = new ArrayList<DigitalTwinDeviceitemInfo>();
		final SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");

		for (final String id : digitalTwinId) {
			final DigitalTwin digitalTwin = deviceService.getDigitalTwinById(id);
			final DigitalTwinDeviceitemInfo digitalTwinDeviceitem = new DigitalTwinDeviceitemInfo();
			digitalTwinDeviceitem.setId(digitalTwin.getId());
			digitalTwinDeviceitem.setIdentification(digitalTwin.getIdentification());
			digitalTwinDeviceitem.setOwner(digitalTwin.getUser().getUserId());
			digitalTwinDeviceitem.setCreateAt(format.format(digitalTwin.getCreatedAt()));
			digitalTwinDeviceitem.setUpdatedAt(format.format(digitalTwin.getUpdatedAt()));
			digitalTwinDeviceitem.setLastConnection(getLastConnection(id, sessionUser));
			digitalTwinDeviceInfo.add(digitalTwinDeviceitem);

		}

		return digitalTwinDeviceInfo;
	}

	private String getLastConnection(String id, User sessionUser) {

		String queryResult = null;
		final String collection = LOG_COLLECTION;
		String date = "";

		final DigitalTwin device = deviceService.getDigitalTwinById(id);

		final List<String> types = new ArrayList<>();
		List<String> devices = new ArrayList<>();
		final List<String> results = new ArrayList<>();

		devices = this.deviceService.getDigitalTwinIdsByUser(sessionUser.getId().toString());
		final List<DigitalTwinTemplate> lTypes = this.typeService
				.getDigitalTwinTypesByUserId(sessionUser.getId().toString());
		for (final DigitalTwinTemplate t : lTypes) {
			types.add(t.getIdentification());
		}

		for (final String d : devices) {
			for (final String t : types) {
				queryResult = mongoRepo.queryNativeAsJson(collection,
						"db." + collection + FIND_DEVICEID + d + SORT_TIMESTAMP + "1)");
				final JSONArray arrayResult = new JSONArray(queryResult);

				for (int i = 0; i < arrayResult.length(); i++) {
					results.add(arrayResult.getJSONObject(i).toString());
				}
			}

		}

		final List<String> deviceIdList = new ArrayList<String>();
		for (final String object : results) {
			final JSONObject result = new JSONObject(object);
			final String deviceId = result.getString("deviceId");
			if (!deviceIdList.contains(deviceId) && deviceId.equals(device.getId())) {

				deviceIdList.add(deviceId);
				JSONObject timeStamp = new JSONObject();
				timeStamp = result.getJSONObject("timestamp");
				date = timeStamp.getString("$date");
				final String[] parts = date.split("T");
				date = parts[0];
				date = date.replace("-", "/");
				final String[] parts2 = date.split("/");
				date = parts2[2] + "/" + parts2[1] + "/" + parts2[0];
			}

		}

		return date;
	}

	private List<AuthorizationDTO> getLastConnectionTable(List<String> digitalTwinId, User sessionUser) {

		final List<AuthorizationDTO> userDigitalTwin = new ArrayList<AuthorizationDTO>();

		for (final String id : digitalTwinId) {

			final DigitalTwin device = deviceService.getDigitalTwinById(id);

			final AuthorizationDTO authorizationDTO = new AuthorizationDTO();
			authorizationDTO.setUser(device.getIdentification());
			authorizationDTO.setAuthorization(getLastConnection(id, sessionUser));
			if (!authorizationDTO.getAuthorization().equals("") && !authorizationDTO.getAuthorization().equals(null)) {

				userDigitalTwin.add(authorizationDTO);
			}
		}
		Collections.sort(userDigitalTwin, (x, y) -> x.getAuthorization().compareTo(y.getAuthorization()));
		return userDigitalTwin;
	}

	private List<IdentificatorCountDTO> getDigitalTwinUser(List<String> digitalTwinId) {

		List<IdentificatorCountDTO> userDigitalTwin = new ArrayList<IdentificatorCountDTO>();
		final List<String> userIdList = new ArrayList<String>();
		final List<String> userRepeated = new ArrayList<String>();

		for (final String id : digitalTwinId) {
			final DigitalTwin digitalTwinDevice = deviceService.getDigitalTwinById(id);
			userIdList.add(digitalTwinDevice.getUser().getUserId());
		}
		for (final String user : userIdList) {

			final IdentificatorCountDTO identificatorCount = new IdentificatorCountDTO();
			int count = 0;
			for (final String user2 : userIdList) {

				if (user.equals(user2)) {
					count++;
				}
			}
			if (!userRepeated.contains(user)) {
				userRepeated.add(user);
				identificatorCount.setCount(count);
				identificatorCount.setIdentification(user);
				userDigitalTwin.add(identificatorCount);
			}
		}
		userDigitalTwin = userDigitalTwin.stream()
				.sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return userDigitalTwin;
	}

	private int getNewDigitalTwin(List<String> digitalTwinIdentification) {

		int count = 0;
		final Date date = new Date();

		for (final String identification : digitalTwinIdentification) {
			final DigitalTwin digitalTwinDevice = deviceService.getDigitalTwinById(identification);

			final Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);
			final Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(digitalTwinDevice.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}
		return count;
	}

	@Override
	public DigitalTwinComparation getDigitalTwinComparation(JSONObject documentation1, JSONObject documentation2,
			User sessionUser) {

		final DigitalTwinComparation digitalTwinComparation = new DigitalTwinComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();
		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("digitalTwin")) {
				JSONObject digitalTwins = new JSONObject();
				digitalTwins = resourceObject.getJSONObject("digitalTwin");
				final int digitalTwinCount = digitalTwins.getInt("count");

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int digitalTwinCount2 = 0;
				JSONObject digitalTwins2 = new JSONObject();
				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("digitalTwin")) {
						digitalTwins2 = resourceObject2.getJSONObject("digitalTwin");
						digitalTwinCount2 = digitalTwins2.getInt("count");
					}
				}

				final int finalDigitalTwinCount = digitalTwinCount - digitalTwinCount2;
				digitalTwinComparation.setDigitalTwinCount(finalDigitalTwinCount);

				if (finalDigitalTwinCount > 0) {
					final List<String> digitalTwinsId = new ArrayList<String>();
					if (digitalTwins2.optJSONArray("digitalTwinDeviceInfo") != null) {
						final JSONArray digitalTwinsArray = digitalTwins2.getJSONArray("digitalTwinDeviceInfo");

						for (int i2 = 0; i2 < digitalTwinsArray.length(); i2++) {
							JSONObject digitalTwin = new JSONObject();
							digitalTwin = digitalTwinsArray.getJSONObject(i2);
							digitalTwinsId.add(digitalTwin.getString("id"));
						}
					}
					final JSONArray digitalTwinsArray2 = digitalTwins.getJSONArray("digitalTwinDeviceInfo");
					final List<DocumentationSelectionDTO> resources = new ArrayList<DocumentationSelectionDTO>();

					final List<String> newDigitalTwinId = new ArrayList<String>();

					for (int i2 = 0; i2 < digitalTwinsArray2.length(); i2++) {
						JSONObject digitalTwin = new JSONObject();
						digitalTwin = digitalTwinsArray2.getJSONObject(i2);
						if (!digitalTwinsId.contains(digitalTwin.getString("id"))) {
							newDigitalTwinId.add(digitalTwin.getString("id"));
						}
						digitalTwinComparation
								.setDigitalTwinDeviceInfo(getDigitalTwinDeviceInfo(newDigitalTwinId, sessionUser));
					}
				}
			}
		}
		return digitalTwinComparation;
	}
}