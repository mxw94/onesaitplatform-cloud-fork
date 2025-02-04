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
package com.minsait.onesait.platform.business.services.documentation.service.report;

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
import com.minsait.onesait.platform.business.services.documentation.service.report.dto.ReportComparation;
import com.minsait.onesait.platform.business.services.documentation.service.report.dto.ReportItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.report.dto.ReportsInfo;
import com.minsait.onesait.platform.config.model.Report;
import com.minsait.onesait.platform.config.services.reports.ReportService;

@Service
public class DocumentationReportServiceImpl implements DocumentationReportService {

	@Autowired
	private ReportService reportService;

	@Override
	public ReportsInfo getReportInfo(List<String> reportId) {

		ReportsInfo reportsInfo = new ReportsInfo();
		reportsInfo.setCount(reportId.size());
		reportsInfo.setNewReports(getNewReports(reportId));
		reportsInfo.setReportsUsers(getReportUser(reportId));
		reportsInfo.setReportItemInfo(getrReportItemInfo(reportId));

		return reportsInfo;
	}

	private List<ReportItemInfo> getrReportItemInfo(List<String> reportId) {

		List<ReportItemInfo> reportItemInfoList = new ArrayList<ReportItemInfo>();
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");

		for (String id : reportId) {

			Report report = reportService.findById(id);
			ReportItemInfo reportItemInfo = new ReportItemInfo();

			reportItemInfo.setId(report.getId());
			reportItemInfo.setIdentification(report.getIdentification());
			reportItemInfo.setDescription(report.getDescription());
			reportItemInfo.setCreateAt(format.format(report.getCreatedAt()));
			reportItemInfo.setUpdatedAt(format.format(report.getUpdatedAt()));
			reportItemInfo.setIsActive(report.getActive());

			reportItemInfoList.add(reportItemInfo);
		}

		return reportItemInfoList;
	}

	private List<IdentificatorCountDTO> getReportUser(List<String> reportId) {

		List<IdentificatorCountDTO> userReport = new ArrayList<IdentificatorCountDTO>();
		List<String> userIdList = new ArrayList<String>();
		List<String> userRepeated = new ArrayList<String>();

		for (String id : reportId) {
			Report report = reportService.findById(id);
			userIdList.add(report.getUser().getUserId());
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
				userReport.add(identificatorCount);
			}
		}
		userReport = userReport.stream().sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return userReport;
	}

	private int getNewReports(List<String> reportId) {

		int count = 0;
		Date date = new Date();

		for (String id : reportId) {

			Report report = reportService.findById(id);
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);
			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(report.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}
		return count;
	}

	@Override
	public ReportComparation getReportComparation(JSONObject documentation1, JSONObject documentation2) {

		ReportComparation reportComparation = new ReportComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();

		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("reports")) {
				JSONObject reports = new JSONObject();
				reports = resourceObject.getJSONObject("reports");
				int reportsCount = reports.getInt("count");

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int reportsCount2 = 0;

				JSONObject reports2 = new JSONObject();

				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("reports")) {

						reports2 = resourceObject2.getJSONObject("reports");
						reportsCount2 = reports2.getInt("count");
					}
				}

				int finalReports = reportsCount - reportsCount2;

				reportComparation.setReportCount(finalReports);

				if (finalReports > 0) {

					List<String> reportsId = new ArrayList<String>();
					if (reports2.optJSONArray("reportItemInfo") != null) {
						JSONArray reportsArray = reports2.getJSONArray("reportItemInfo");

						for (int i2 = 0; i2 < reportsArray.length(); i2++) {
							JSONObject report = new JSONObject();
							report = reportsArray.getJSONObject(i2);
							reportsId.add(report.getString("id"));
						}
					}
					JSONArray reportsArray2 = reports.getJSONArray("reportItemInfo");

					List<String> newReportsId = new ArrayList<String>();

					for (int i2 = 0; i2 < reportsArray2.length(); i2++) {
						JSONObject report = new JSONObject();
						report = reportsArray2.getJSONObject(i2);

						if (!reportsId.contains(report.getString("id"))) {

							newReportsId.add(report.getString("id"));
						}
					}
					reportComparation.setReportItemInfo(getrReportItemInfo(newReportsId));
				}
			}
		}
		return reportComparation;
	}
}