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
package com.minsait.onesait.platform.business.services.documentation.service.client;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.minsait.onesait.platform.business.services.documentation.service.client.dto.DigitalClientComparation;
import com.minsait.onesait.platform.business.services.documentation.service.client.dto.DigitalClientItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.client.dto.DigitalClientsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.client.dto.LastConnectionTable;
import com.minsait.onesait.platform.business.services.documentation.service.dto.AuthorizationDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;
import com.minsait.onesait.platform.config.model.ClientPlatform;
import com.minsait.onesait.platform.config.model.ClientPlatformInstance;
import com.minsait.onesait.platform.config.model.ClientPlatformOntology;
import com.minsait.onesait.platform.config.model.Token;
import com.minsait.onesait.platform.config.services.client.ClientPlatformService;
import com.minsait.onesait.platform.config.services.device.ClientPlatformInstanceService;

@Service
public class DocumentationDigitalClientServiceImpl implements DocumentationDigitalClientService {

	@Autowired
	private ClientPlatformService clientPlatformService;

	@Autowired
	private ClientPlatformInstanceService clientPlatformInstanceService;

	// TODO --> authoricedEntities (getDigitalClientItemInfo

	public DigitalClientsInfo getDigitalClients(List<String> digitalClientsIdentification) {

		DigitalClientsInfo digitalClientsInfo = new DigitalClientsInfo();
		digitalClientsInfo.setCount(digitalClientsIdentification.size());
		digitalClientsInfo.setNewDigitalClients(getNewDigitalClients(digitalClientsIdentification));
		digitalClientsInfo.setDigitalClientsUsers(getIdentificationCount(digitalClientsIdentification));
		digitalClientsInfo.setLastConectionTable(getLastConnectionTable(digitalClientsIdentification));
		digitalClientsInfo.setDigitalClientItemInfo(getDigitalClientItemInfo(digitalClientsIdentification));

		return digitalClientsInfo;

	}

	private List<LastConnectionTable> getLastConnectionTable(List<String> digitalClientsId) {

		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");
		List<LastConnectionTable> lastConnectionTableList = new ArrayList<LastConnectionTable>();

		for (String digitalClientId : digitalClientsId) {
			ClientPlatform digitalClient = clientPlatformService.getById(digitalClientId);

			List<ClientPlatformInstance> instanceList = clientPlatformInstanceService
					.getByClientPlatformId(digitalClient);

			for (ClientPlatformInstance instance : instanceList) {
				LastConnectionTable lastConnectionTable = new LastConnectionTable();

				lastConnectionTable.setIdentification(digitalClient.getIdentification());
				lastConnectionTable.setUpdateAt(format.format(instance.getUpdatedAt()));
				lastConnectionTableList.add(lastConnectionTable);
			}
		}
		Collections.sort(lastConnectionTableList, (x, y) -> x.updateAt.compareTo(y.updateAt));
		return lastConnectionTableList;
	}

	public int getNewDigitalClients(List<String> digitalClientsId) {

		Date date = new Date();
		int count = 0;

		for (String digitalClientId : digitalClientsId) {

			ClientPlatform digitalClient = clientPlatformService.getById(digitalClientId);
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);

			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(digitalClient.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}
		return count;
	}

	public List<IdentificatorCountDTO> getIdentificationCount(List<String> digitalClientsIdentification) {

		List<IdentificatorCountDTO> identificatorCountList = new ArrayList<IdentificatorCountDTO>();
		List<String> clientIdentification = new ArrayList<String>();
		List<String> clientRepeated = new ArrayList<String>();

		for (String identification : digitalClientsIdentification) {

			ClientPlatform client = clientPlatformService.getById(identification);
			clientIdentification.add(client.getUser().getUserId());
		}

		for (String identification : clientIdentification) {

			IdentificatorCountDTO identificationCount = new IdentificatorCountDTO();
			int count = 0;
			for (String identification2 : clientIdentification) {

				if (identification.equals(identification2)) {
					count++;
				}
			}

			if (!clientRepeated.contains(identification)) {
				clientRepeated.add(identification);
				identificationCount.setCount(count);
				identificationCount.setIdentification(identification);
				identificatorCountList.add(identificationCount);
			}
		}
		identificatorCountList = identificatorCountList.stream()
				.sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return identificatorCountList;
	}

	public List<DigitalClientItemInfo> getDigitalClientItemInfo(List<String> digitalClientsIdentification) {

		List<DigitalClientItemInfo> digitalClientItemInfo = new ArrayList<DigitalClientItemInfo>();
		List<ClientPlatform> clientList = new ArrayList<ClientPlatform>();
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");

		for (String identification : digitalClientsIdentification) {
			ClientPlatform client = clientPlatformService.getById(identification);
			clientList.add(client);

		}

		for (ClientPlatform client : clientList) {

			DigitalClientItemInfo digitalClientInfo = new DigitalClientItemInfo();
			digitalClientInfo.setId(client.getId());
			digitalClientInfo.setIdentification(client.getIdentification());
			digitalClientInfo.setDescription(client.getDescription());
			digitalClientInfo.setOwner(client.getUser().getUserId());
			digitalClientInfo.setCreateAt(format.format(client.getCreatedAt()));
			digitalClientInfo.setUpdatedAt(format.format(client.getUpdatedAt()));

			ClientPlatform digitalClient = clientPlatformService.getById(client.getId());

			List<ClientPlatformInstance> instanceList = clientPlatformInstanceService
					.getByClientPlatformId(digitalClient);

			for (ClientPlatformInstance instance : instanceList) {
				digitalClientInfo.setLastUpdated(format.format(instance.getUpdatedAt()));
			}

			Set<Token> tokenList = client.getTokens();
			int activeToken = 0;
			int inactiveToken = 0;
			for (Token token : tokenList) {
				if (token.isActive()) {
					activeToken++;
				} else {
					inactiveToken++;
				}
			}
			List<AuthorizationDTO> entities = new ArrayList<AuthorizationDTO>();
			for (ClientPlatformOntology client2 : client.getClientPlatformOntologies()) {

				AuthorizationDTO authorization = new AuthorizationDTO();
				authorization.setUser(client2.getOntology().getIdentification());

				if (client2.getAccess().toString().equals("ALL")) {
					authorization.setAuthorization("INSERT/QUERY");
				} else {
					authorization.setAuthorization(client2.getAccess().toString());
				}

				entities.add(authorization);
			}
			digitalClientInfo.setAuthoricedEntities(entities);
			digitalClientInfo.setActiveTokens(activeToken);
			digitalClientInfo.setInactiveTokens(inactiveToken);

			digitalClientItemInfo.add(digitalClientInfo);

		}
		return digitalClientItemInfo;
	}

	@Override
	public DigitalClientComparation getDigitalClientsComparations(JSONObject documentation1,
			JSONObject documentation2) {

		DigitalClientComparation digitalClientComparation = new DigitalClientComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();

		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("digitalClient")) {

				JSONObject digitalClients = new JSONObject();
				digitalClients = resourceObject.getJSONObject("digitalClient");
				int digitalClientsCount = digitalClients.getInt("count");

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int digitalClientsCount2 = 0;
				JSONObject digitalClients2 = new JSONObject();

				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("digitalClient")) {
						digitalClients2 = resourceObject2.getJSONObject("digitalClient");
						digitalClientsCount2 = digitalClients2.getInt("count");
					}
				}

				int finalDigitalClientCount = digitalClientsCount - digitalClientsCount2;
				digitalClientComparation.setDigitalClientCount(finalDigitalClientCount);

				if (finalDigitalClientCount > 0) {

					List<String> digitalClientsIdentification = new ArrayList<String>();
					
					JSONArray digitalClientsArray = digitalClients2.getJSONArray("digitalClientItemInfo");
					if (digitalClients2.optJSONArray("digitalClientItemInfo") != null) {
					for (int i2 = 0; i2 < digitalClientsArray.length(); i2++) {

						JSONObject digitalClient = new JSONObject();
						digitalClient = digitalClientsArray.getJSONObject(i2);
						ClientPlatform clientPlatform = clientPlatformService.getById(digitalClient.getString("id"));
						digitalClientsIdentification.add(clientPlatform.getId());
					}}
					JSONArray digitalClientsArray2 = digitalClients.getJSONArray("digitalClientItemInfo");
					List<String> newDigitalClientsId = new ArrayList<String>();

					for (int i2 = 0; i2 < digitalClientsArray2.length(); i2++) {
						JSONObject digitalClient = new JSONObject();
						digitalClient = digitalClientsArray2.getJSONObject(i2);
						if (!digitalClientsIdentification.contains(digitalClient.getString("id"))) {

							newDigitalClientsId.add(digitalClient.getString("id"));
						}
					}
					digitalClientComparation.setDigitalClientItemInfo(getDigitalClientItemInfo(newDigitalClientsId));
				}
			}
		}
		return digitalClientComparation;
	}
}