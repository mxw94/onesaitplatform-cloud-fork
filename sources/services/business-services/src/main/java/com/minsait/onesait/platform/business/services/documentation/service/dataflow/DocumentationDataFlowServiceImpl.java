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
package com.minsait.onesait.platform.business.services.documentation.service.dataflow;

import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.ws.rs.BadRequestException;

import org.jline.utils.Log;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.business.services.documentation.service.dataflow.dto.DataFlowComparation;
import com.minsait.onesait.platform.business.services.documentation.service.dataflow.dto.DataFlowItemInfo;
import com.minsait.onesait.platform.business.services.documentation.service.dataflow.dto.DataFlowLogs;
import com.minsait.onesait.platform.business.services.documentation.service.dataflow.dto.DataFlowsInfo;
import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;
import com.minsait.onesait.platform.config.model.DataflowInstance;
import com.minsait.onesait.platform.config.model.Pipeline;
import com.minsait.onesait.platform.config.services.dataflow.DataflowService;

@Service
public class DocumentationDataFlowServiceImpl implements DocumentationDataFlowService {

	@Autowired
	private DataflowService dataflowService;

	public DataFlowsInfo getDataFlow(List<String> pipelinesId) {
		List<Pipeline> pipes = new ArrayList<Pipeline>();
		List<DataFlowItemInfo> dt = new ArrayList<DataFlowItemInfo>();
		for (String id : pipelinesId) {
			try {
			Pipeline pipe = dataflowService.getPipelineById(id);
			pipes.add(pipe);
			}catch (Exception e) {
				Log.info("Unable to get: " + id);
				Log.info(e);
			}

		}
		DataFlowsInfo dataFlow = new DataFlowsInfo();
		dataFlow.setCount(pipes.size());
		dataFlow.setNewDataFlows(getNewDataFlow(pipes));
		dataFlow.setInstanceNumber(getInstanceNumber(pipes));
		dataFlow.setInstancedDataFlows(getInstancedDataFlows(pipes));
		dataFlow.setDataFlowsPerUser(getFlowsPerUser(pipes));
		for (Pipeline pipe : pipes) {
			try {
				dt.add(getDataflowItemInfo(pipe));
			} catch (Exception e) {
				Log.info("Unable to get: " + pipe.getIdentification());
				Log.info(e);
			}
			
		}
		dataFlow.setDataFlowItemInfo(dt);
		return dataFlow;
	}

	private DataFlowItemInfo getDataflowItemInfo(Pipeline pipe) {
		ObjectMapper mapper = new ObjectMapper();
		DataFlowItemInfo dt = new DataFlowItemInfo();
		try {
			List<Pipeline> pipesWithStatus = dataflowService.getPipelinesWithStatus(pipe.getUser().getUserId());
			for (Pipeline pipeWithStatus : pipesWithStatus) {
				if (pipeWithStatus.getIdentification().equals(pipe.getIdentification())) {
					dt.setStatus(pipeWithStatus.getStatus().toString());
				}
			}

			dt.setId(pipe.getId());
			dt.setIdentification(pipe.getIdentification());
			ResponseEntity<String> response = dataflowService.exportPipeline(pipe.getUser().getUserId(),
					pipe.getIdentification());
			SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");
			dt.setDescription(mapper.readTree(response.getBody()).get("pipelineConfig").get("description").asText());
			dt.setCreateAt(format.format(pipe.getCreatedAt()));
			dt.setUpdatedAt(format.format(pipe.getUpdatedAt()));
			dt.setOwner(pipe.getUser().getUserId());
			ResponseEntity<String> log_response = getLogs(pipe);
			JSONArray log_array = new JSONArray(log_response.getBody());
			List<DataFlowLogs> logs = new ArrayList<DataFlowLogs>();
			if (log_array.length() >= 4) {
				for (int i = log_array.length() - 4; i < log_array.length(); i++) {
					JSONObject obj = log_array.getJSONObject(i);
					DataFlowLogs log = new DataFlowLogs();
					Date date = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss,SSS").parse(obj.getString("timestamp"));
					log.setTimestamp(format.format(date));
					log.setSeverity(obj.getString("severity"));
					log.setMessage(obj.getString("message"));
					logs.add(log);
				}
				dt.setLastLogs(logs);
			}
		} catch (JsonMappingException e) {
			Log.error("Error: ", e);
		} catch (JsonProcessingException e) {
			Log.error("Error: ", e);
		} catch (ParseException e) {
			Log.error("Error: ", e);
		}

		return dt;

	}

	private ResponseEntity<String> getLogs(Pipeline pipe) {
		HttpMethod httpMethod = HttpMethod.GET;
		final RestTemplate restTemplate = new RestTemplate(new HttpComponentsClientHttpRequestFactory());
		restTemplate.getMessageConverters().add(0, new StringHttpMessageConverter(StandardCharsets.UTF_8));
		DataflowInstance instance = pipe.getInstance();
		String url = "/dataflow/app/rest/v1/system/logs?endingOffset=-1&pipeline=" + pipe.getIdstreamsets();
		String body = null;
		String contentType = "application/json;charset=UTF-8";
		HttpHeaders headers = dataflowService.getAuthorizationHeadersForPipelineAndUser(pipe, pipe.getUser());
		headers.setContentType(MediaType.parseMediaType(contentType));
		final HttpEntity<Object> request = new HttpEntity<>(body, headers);
		try {
			final URI uri = new URI(instance.getUrl() + url.substring(url.toLowerCase().indexOf("/rest")));
			return restTemplate.exchange(uri, httpMethod, request, String.class);
		} catch (final URISyntaxException e) {
			throw new BadRequestException(e.getMessage(), e);
		}
	}

	private int getNewDataFlow(List<Pipeline> pipes) {
		Date date = new Date();
		int count = 0;

		for (Pipeline pipe : pipes) {

			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);

			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(pipe.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}

		return count;

	}

	private int getInstanceNumber(List<Pipeline> pipes) {
		List<String> instances = new ArrayList<String>();
		int count = 0;
		for (Pipeline pipe : pipes) {
			if (!instances.contains(pipe.getInstance().getIdentification())) {
				count++;
				instances.add(pipe.getInstance().getIdentification());
			}
		}

		return count;
	}

	private List<IdentificatorCountDTO> getInstancedDataFlows(List<Pipeline> pipelines) {
		List<IdentificatorCountDTO> list = new ArrayList<IdentificatorCountDTO>();
		List<String> instances = new ArrayList<String>();
		for (Pipeline pipe : pipelines) {
			DataflowInstance instance = pipe.getInstance();
			if (!instances.contains(instance.getIdentification())) {
				instances.add(instance.getIdentification());
				IdentificatorCountDTO obj = new IdentificatorCountDTO();
				obj.setIdentification(instance.getIdentification());
				obj.setCount(1);
				list.add(obj);
			} else {
				for (IdentificatorCountDTO obj : list) {
					if (instance.getIdentification().equals(obj.getIdentification())) {
						obj.setCount(obj.getCount() + 1);
					}
				}

			}

		}

		return list;
	}

	private List<IdentificatorCountDTO> getFlowsPerUser(List<Pipeline> pipes) {
		List<IdentificatorCountDTO> list = new ArrayList<IdentificatorCountDTO>();
		List<String> users = new ArrayList<String>();
		for (Pipeline pipe : pipes) {
			if (!users.contains(pipe.getUser().getFullName())) {
				users.add(pipe.getUser().getFullName());
				IdentificatorCountDTO obj = new IdentificatorCountDTO();
				obj.setIdentification(pipe.getUser().getUserId());
				obj.setCount(1);
				list.add(obj);
			} else {
				for (IdentificatorCountDTO obj : list) {
					if (pipe.getUser().getUserId().equals(obj.getIdentification())) {
						obj.setCount(obj.getCount() + 1);
					}
				}
			}
		}
		return list;
	}

	@Override
	public DataFlowComparation getDataFlowComparation(JSONObject documentation1, JSONObject documentation2) {

		DataFlowComparation dataFlowComparation = new DataFlowComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();

		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("dataFlow")) {

				JSONObject dataflows = new JSONObject();
				dataflows = resourceObject.getJSONObject("dataFlow");
				int dataflowCount = dataflows.getInt("count");
				int instanceCount = dataflows.getInt("instanceNumber");

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int dataflowCount2 = 0;
				int instanceCount2 = 0;

				JSONObject dataflows2 = new JSONObject();

				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("dataFlow")) {
						dataflows2 = resourceObject2.getJSONObject("dataFlow");
						dataflowCount2 = dataflows2.getInt("count");
						instanceCount2 = dataflows2.getInt("instanceNumber");
					}
				}

				int finalDataflowCount = dataflowCount - dataflowCount2;
				int finalInstanceCount = instanceCount - instanceCount2;

				dataFlowComparation.setCount(finalDataflowCount);
				dataFlowComparation.setInstanceNumber(finalInstanceCount);

				if (finalDataflowCount > 0) {
					List<String> dataflowsId = new ArrayList<String>();
					if (dataflows2.optJSONArray("dataFlowItemInfo") != null) {
						JSONArray dataflowsArray = dataflows2.getJSONArray("dataFlowItemInfo");

						for (int i2 = 0; i2 < dataflowsArray.length(); i2++) {
							JSONObject dataflow = new JSONObject();
							dataflow = dataflowsArray.getJSONObject(i2);
							dataflowsId.add(dataflow.getString("id"));
						}
					}

					JSONArray dataflowsArray2 = dataflows.getJSONArray("dataFlowItemInfo");
					List<String> newDataflowId = new ArrayList<String>();

					for (int i2 = 0; i2 < dataflowsArray2.length(); i2++) {
						JSONObject dataflow = new JSONObject();
						dataflow = dataflowsArray2.getJSONObject(i2);

						if (!dataflowsId.contains(dataflow.getString("id"))) {
							newDataflowId.add(dataflow.getString("id"));
						}
					}
					List<DataFlowItemInfo> dtList = new ArrayList<DataFlowItemInfo>();
					for (String id : newDataflowId) {
						try {
							Pipeline pipe = dataflowService.getPipelineById(id);
							DataFlowItemInfo dt = getDataflowItemInfo(pipe);
							dtList.add(dt);
						} catch (Exception e) {

						}
					}
					dataFlowComparation.setDataFlowItemInfo(dtList);
				}
			}
		}
		return dataFlowComparation;
	}
}