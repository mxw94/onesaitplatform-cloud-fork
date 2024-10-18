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
package com.minsait.onesait.platform.business.services.documentation.service.rules;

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
import com.minsait.onesait.platform.business.services.documentation.service.dto.AuthorizationDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;
import com.minsait.onesait.platform.business.services.documentation.service.rules.dto.RulesComparation;
import com.minsait.onesait.platform.business.services.documentation.service.rules.dto.RulesInfo;
import com.minsait.onesait.platform.business.services.documentation.service.rules.dto.RulesItemInfo;
import com.minsait.onesait.platform.config.model.DroolsRule;
import com.minsait.onesait.platform.config.model.DroolsRuleDomain;
import com.minsait.onesait.platform.config.services.drools.DroolsRuleService;

@Service
public class DocumentationRulesServiceImpl implements DocumentationRulesService {

	@Autowired
	private DroolsRuleService droolsRuleService;

	@Override
	public RulesInfo getRulesInfo(List<String> rulesId) {

		List<String> rulesIdentificator = new ArrayList<String>();
		RulesInfo rulesInfo = new RulesInfo();
		for (DroolsRule rule : droolsRuleService.getAllRules()) {
			if (rulesId.contains(rule.getId())) {
				rulesIdentificator.add(rule.getIdentification());

				rulesInfo = new RulesInfo();
				rulesInfo.setRuleCount(rulesIdentificator.size());
				rulesInfo.setDomainCount(droolsRuleService.getAllDomains().size());
				rulesInfo.setNewDomains(getNewDomain(rulesIdentificator));
				rulesInfo.setNewRules(getNewRules(rulesIdentificator));
				rulesInfo.setActiveDomains(getActiveDomain());
				rulesInfo.setStoppedDomains(getStoppedDomain());
				rulesInfo.setRulesByUser(getRulesByUser(rulesIdentificator));
				rulesInfo.setRulesItemInfo(getRulesItemInfo(rulesIdentificator));
			}
		}

		return rulesInfo;
	}

	private List<RulesItemInfo> getRulesItemInfo(List<String> rulesIdentification) {

		List<RulesItemInfo> rulesItemInfoList = new ArrayList<RulesItemInfo>();
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");

		for (String id : rulesIdentification) {

			RulesItemInfo rulesItemInfo = new RulesItemInfo();
			DroolsRule rule = droolsRuleService.getRule(id);

			rulesItemInfo.setId(rule.getId());
			rulesItemInfo.setIdentification(rule.getIdentification());
			rulesItemInfo.setOwner(rule.getUser().getUserId());
			rulesItemInfo.setCreateAt(format.format(rule.getCreatedAt()));
			rulesItemInfo.setUpdatedAt(format.format(rule.getUpdatedAt()));
			rulesItemInfo.setStatus(rule.isActive());

			List<AuthorizationDTO> authorizationDTO = new ArrayList<AuthorizationDTO>();
			AuthorizationDTO authorization = new AuthorizationDTO();
			authorization.setUser(rule.getUser().getUserId());
			authorization.setAuthorization(rule.getType().name());
			authorizationDTO.add(authorization);

			rulesItemInfo.setRulesTable(authorizationDTO);
			rule.getDecisionTable();

			rulesItemInfoList.add(rulesItemInfo);

		}
		return rulesItemInfoList;
	}

	private List<IdentificatorCountDTO> getRulesByUser(List<String> rulesIdentification) {

		List<IdentificatorCountDTO> IdentificatorCountList = new ArrayList<IdentificatorCountDTO>();
		List<String> userIdList = new ArrayList<String>();
		List<String> userRepeated = new ArrayList<String>();

		for (String id : rulesIdentification) {

			DroolsRule rule = droolsRuleService.getRule(id);
			userIdList.add(rule.getUser().getUserId());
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
				IdentificatorCountList.add(identificatorCount);
			}
		}
		IdentificatorCountList = IdentificatorCountList.stream()
				.sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return IdentificatorCountList;
	}

	private int getStoppedDomain() {
		int count = 0;
		for (DroolsRuleDomain domain : droolsRuleService.getAllDomains()) {

			if (!domain.isActive()) {
				count++;
			}
		}

		return count;
	}

	private int getActiveDomain() {
		int count = 0;

		for (DroolsRuleDomain domain : droolsRuleService.getAllDomains()) {

			if (domain.isActive()) {
				count++;
			}
		}

		return count;
	}

	private int getNewRules(List<String> rulesIdentification) {
		int count = 0;
		Date date = new Date();

		for (String id : rulesIdentification) {

			DroolsRule rule = droolsRuleService.getRule(id);

			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);
			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(rule.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}
		return count;
	}

	private int getNewDomain(List<String> rulesId) {
		int count = 0;
		Date date = new Date();

		for (DroolsRuleDomain domain : droolsRuleService.getAllDomains()) {

			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);
			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(domain.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}
		return count;
	}

	@Override
	public RulesComparation getRulesComparation(JSONObject documentation1, JSONObject documentation2) {

		RulesComparation rulesComparation = new RulesComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();

		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("rules")) {
				JSONObject rules = new JSONObject();
				rules = resourceObject.getJSONObject("rules");
				int rulesCount = rules.getInt("ruleCount");
				int stoppedDomains = rules.getInt("stoppedDomains");
				int activeDomains = rules.getInt("activeDomains");

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int rulesCount2 = 0;
				int stoppedDomains2 = 0;
				int activeDomains2 = 0;

				JSONObject rules2 = new JSONObject();

				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("rules")) {

						rules2 = resourceObject2.getJSONObject("rules");
						rulesCount2 = rules2.getInt("ruleCount");
						stoppedDomains2 = rules2.getInt("stoppedDomains");
						activeDomains2 = rules2.getInt("activeDomains");
					}
				}
				int finalRulesCount = rulesCount - rulesCount2;
				int finalActiveDomains = activeDomains - activeDomains2;
				int finalStoppedDomains = stoppedDomains - stoppedDomains2;

				rulesComparation.setRulesCount(finalRulesCount);
				rulesComparation.setActiveRules(finalActiveDomains);
				rulesComparation.setInactiveRules(finalStoppedDomains);

				if (finalRulesCount > 0) {
					List<String> rulesId = new ArrayList<String>();
					
					if (rules2.optJSONArray("rulesItemInfo") != null) {
						JSONArray rulesArray = rules2.getJSONArray("rulesItemInfo");

						for (int i2 = 0; i2 < rulesArray.length(); i2++) {
							JSONObject rule = new JSONObject();
							rule = rulesArray.getJSONObject(i2);
							rulesId.add(rule.getString("id"));
						}
					}
					JSONArray rulesArray2 = rules.getJSONArray("rulesItemInfo");

					List<String> entification = new ArrayList<String>();

					for (int i2 = 0; i2 < rulesArray2.length(); i2++) {
						JSONObject rule = new JSONObject();
						rule = rulesArray2.getJSONObject(i2);

						if (!rulesId.contains(rule.getString("id"))) {

							entification.add(rule.getString("identification"));
						}
					}
					rulesComparation.setRulesItemInfo(getRulesItemInfo(entification));
				}
			}
		}
		return rulesComparation;
	}
}