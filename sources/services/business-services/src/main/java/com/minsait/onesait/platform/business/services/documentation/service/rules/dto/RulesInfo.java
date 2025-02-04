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
package com.minsait.onesait.platform.business.services.documentation.service.rules.dto;

import java.util.List;

import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;

import lombok.Data;

@Data
public class RulesInfo {
    private int domainCount;
    private int ruleCount;
    private int newDomains;
    private int newRules;
    private int activeDomains;
    private int stoppedDomains;
    private List<IdentificatorCountDTO> rulesByUser; 
    private List<RulesItemInfo> rulesItemInfo;
}
