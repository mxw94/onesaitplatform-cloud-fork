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
package com.minsait.onesait.platform.business.services.documentation.service.apimanager;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ibm.icu.util.Calendar;
import com.minsait.onesait.platform.business.services.crud.CrudService;
import com.minsait.onesait.platform.business.services.documentation.service.apimanager.dto.ApiDTO;
import com.minsait.onesait.platform.business.services.documentation.service.apimanager.dto.ApiDataDTO;
import com.minsait.onesait.platform.business.services.documentation.service.apimanager.dto.ApiOperationDataDTO;
import com.minsait.onesait.platform.business.services.documentation.service.apimanager.dto.ApiQueryParameterDataDTO;
import com.minsait.onesait.platform.business.services.documentation.service.apimanager.dto.ApisComparation;
import com.minsait.onesait.platform.business.services.documentation.service.dto.AuthorizationDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;
import com.minsait.onesait.platform.config.model.Api;
import com.minsait.onesait.platform.config.model.ApiOperation;
import com.minsait.onesait.platform.config.model.ApiQueryParameter;
import com.minsait.onesait.platform.config.model.ProjectResourceAccess;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.model.UserApi;
import com.minsait.onesait.platform.config.repository.ProjectResourceAccessRepository;
import com.minsait.onesait.platform.config.services.apimanager.ApiManagerServiceImpl;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesService;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesServiceImpl.Module;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesServiceImpl.ServiceUrl;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DocumentationApiServiceImpl implements DocumentationApiService {

	private final String METRICS_API = "MetricsApi";

	@Autowired
	private CrudService crudService;

	@Autowired
	private ProjectResourceAccessRepository projectResourceAccessRepository;
	
	@Autowired
	private ApiManagerServiceImpl apiManagerServiceImpl;
	
	@Autowired
	private IntegrationResourcesService resourcesService;

	@Override
	public ApiDTO getApiData(List<String> apiIds, User sessionUser) {

		ApiDTO api = new ApiDTO();

		List<Api> apiList = new ArrayList<Api>();
		for (String apiId : apiIds) {

			try {
				apiList.add(apiManagerServiceImpl.getById(apiId));
			} catch (Exception e) {
				log.info("Unable to get: " + apiId);
				log.info(e.getMessage());
			}
		}
		List<String> newApis = getAllNewApis(apiList);
		List<String> deprecated = getDeprecatedApis(apiList);
		List<String> created = getCreatedApis(apiList);
		List<String> development = getApisInDevelopment(apiList);
		List<String> published = getPublishedApis(apiList);
		List<IdentificatorCountDTO> nApis = new ArrayList<IdentificatorCountDTO>();
		List<ApiDataDTO> apiDataList = new ArrayList<ApiDataDTO>();
		for (Api a : apiList) {
			try {
			apiDataList.add(getApiInfo(a, sessionUser));
			getApisPerUser(a, nApis);
			} catch (Exception e) {
				log.info("Unable to get: " + a.getIdentification());
				log.info(e.getMessage());
			}
		}
		api.setNewApiIdentification(getApiByUser(apiList));
		api.setNewAPIs(newApis.size());
		api.setCount(apiList.size());
		api.setDeprecated(deprecated.size());
		api.setInDevelop(development.size());
		api.setCreated(created.size());
		api.setPublished(published.size());
		api.setApiDataDTO(apiDataList);
		return api;
	}

	private List<IdentificatorCountDTO> getApiByUser(List<Api> apiList) {
		List<IdentificatorCountDTO> identificatorCountList = new ArrayList<IdentificatorCountDTO>();
		List<String> clientIdentification = new ArrayList<String>();
		List<String> userRepeated = new ArrayList<String>();

		for (Api api : apiList) {
			clientIdentification.add(api.getUser().getUserId());
		}

		for (String id : clientIdentification) {
			IdentificatorCountDTO identificationCount = new IdentificatorCountDTO();
			int count = 0;

			for (String id2 : clientIdentification) {
				if (id.equals(id2)) {
					count++;
				}
			}
			if (!userRepeated.contains(id)) {
				userRepeated.add(id);
				identificationCount.setCount(count);
				identificationCount.setIdentification(id);
				identificatorCountList.add(identificationCount);
			}

		}
		identificatorCountList = identificatorCountList.stream()
				.sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return identificatorCountList;
	}

	private void getApisPerUser(Api api, List<IdentificatorCountDTO> result) {

		Set<UserApi> list = api.getUserApiAccesses();
		List<String> idList = new ArrayList<String>();
		for (IdentificatorCountDTO idc : result) {
			idList.add(idc.getIdentification());
		}
		for (UserApi o : list) {
			IdentificatorCountDTO idc = new IdentificatorCountDTO();
			if (!idList.contains(o.getUser().getUserId())) {
				idList.add(o.getUser().getUserId());
				idc.setIdentification(o.getUser().getUserId());
				idc.setCount(1);
				result.add(idc);

			} else {
				for (IdentificatorCountDTO idco : result) {
					if (o.getUser().getUserId().equals(idco.getIdentification()))
						;
					idco.setCount(idco.getCount() + 1);

				}
			}
		}
	}

	private ApiDataDTO getApiInfo(Api api, User sessionUser) {
		ApiDataDTO apiData = new ApiDataDTO();
		
		apiData = getBasicInfo(api, sessionUser);
		
		apiData.setApiOperations(getApiOperations(api.getApiOperations()));
		apiData.setAuthoricedApps(getAuthorizations(api));

		return apiData;
	}

	private ApiDataDTO getBasicInfo(Api api, User sessionUser) {
		ApiDataDTO apiData = new ApiDataDTO();
		
		apiData.setId(api.getId());
		apiData.setIdentification(api.getIdentification() + " - V" + api.getNumversion());
		apiData.setDescription(api.getDescription());
		SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");

		apiData.setCreatedAt(format.format(api.getCreatedAt()));
		apiData.setUpdatedAt(format.format(api.getUpdatedAt()));
		apiData.setDaysInStatus(getDaysSinceUpdate(api));
		apiData.setOperationsDone(getOperations(api, sessionUser));
		apiData.setOwner(api.getUser().getUserId());
		apiData.setStatus(api.getState().toString());
		apiData.setServiceUrl(resourcesService.getUrl(Module.APIMANAGER, ServiceUrl.BASE).concat("server/api/v").concat(api.getNumversion() + "/").concat(api.getIdentification()));

		apiData.setType(api.getApiType().name());
		if (api.getApiType() == Api.ApiType.INTERNAL_ONTOLOGY) {
			apiData.setOntology(api.getOntology().getIdentification());
			List<String> userApiAccesses = new ArrayList<String>();

			for (UserApi userApi : api.getUserApiAccesses()) {
				userApiAccesses.add(userApi.getUser().getUserId());
			}
			apiData.setAuthoricedUsers(userApiAccesses);
		} else {
			String swaggerJsonString = api.getSwaggerJson().toString();

			apiData.setSwagger(api.getSwaggerJson().toString());
			
			if (swaggerJsonString.startsWith("{")
					&& swaggerJsonString.substring(swaggerJsonString.length() - 1).equals("}")) {
				JSONObject swaggerJson = new JSONObject(api.getSwaggerJson());
				JSONArray servers = swaggerJson.getJSONArray("servers");
				String url = servers.getJSONObject(0).getString("url");
				apiData.setServiceUrl(url);
			} else if (swaggerJsonString.startsWith("http") || swaggerJsonString.startsWith("https")) {
				apiData.setServiceUrl(swaggerJsonString);
			} else {
				apiData.setServiceUrl("");
			}

		}

		return apiData;
	}

	private List<AuthorizationDTO> getAuthorizations(Api api) {
		List<AuthorizationDTO> authorisedapps = new ArrayList<AuthorizationDTO>();
		List<ProjectResourceAccess> rlist = projectResourceAccessRepository.findByResource(api);
		List<String> praList = new ArrayList<String>();
		for (ProjectResourceAccess pra : rlist) {
			AuthorizationDTO auth = new AuthorizationDTO();
			if (!praList.contains(pra.getProject().getIdentification())) {
				praList.add(pra.getProject().getIdentification());
				auth.setUser(pra.getProject().getIdentification());
				if (pra.getAccess().toString().equals("ALL")) {
					auth.setAuthorization("INSERT/QUERY");
				} else {
					auth.setAuthorization(pra.getAccess().toString());
				}
				authorisedapps.add(auth);
			}

		}
		return authorisedapps;
	}

	private List<ApiOperationDataDTO> getApiOperations(Set<ApiOperation> apiOperations) {
		List<ApiOperationDataDTO> apiOperationDataDTOs = new ArrayList<ApiOperationDataDTO>();
	
		for (ApiOperation apiOperation : apiOperations) {
			ApiOperationDataDTO apiOperationDataDTO = new ApiOperationDataDTO();
			apiOperationDataDTO.setOperation(apiOperation.getOperation());
			apiOperationDataDTO.setIdentification(apiOperation.getIdentification());
			apiOperationDataDTO.setDescription(apiOperation.getDescription());
			apiOperationDataDTO.setEndpoint(apiOperation.getEndpoint());
			apiOperationDataDTO.setBasePath(apiOperation.getBasePath());
			apiOperationDataDTO.setPath(apiOperation.getPath());
			apiOperationDataDTO.setPostProcess(apiOperation.getPostProcess());
			apiOperationDataDTO.setQueryParams(getApiOperationParameters(apiOperation.getApiqueryparameters()));
			
			apiOperationDataDTOs.add(apiOperationDataDTO);
		}
		
		return apiOperationDataDTOs;
	}

	private List<ApiQueryParameterDataDTO> getApiOperationParameters(Set<ApiQueryParameter> apiqueryparameters) {
		List<ApiQueryParameterDataDTO> apiOperationParameterDataDTOs = new ArrayList<ApiQueryParameterDataDTO>();
		
		for (ApiQueryParameter apiQueryParameter : apiqueryparameters) {
			ApiQueryParameterDataDTO apiQueryParameterDataDTO = new ApiQueryParameterDataDTO();
			apiQueryParameterDataDTO.setName(apiQueryParameter.getName());
			apiQueryParameterDataDTO.setValue(apiQueryParameter.getValue());
			apiQueryParameterDataDTO.setDescription(apiQueryParameter.getDescription());
			apiQueryParameterDataDTO.setHeaderType(apiQueryParameter.getHeaderType());
			apiQueryParameterDataDTO.setDataType(apiQueryParameter.getDataType());
			apiQueryParameterDataDTO.setCondition(apiQueryParameter.getCondition());
			
			apiOperationParameterDataDTOs.add(apiQueryParameterDataDTO);
		}
		
		return apiOperationParameterDataDTOs;
	}

	private int getOperations(Api api, User sessionUser) {

		int count = 0;

		String query = "SELECT * FROM " + METRICS_API;
		String result = crudService.processQuery(query, METRICS_API, ApiOperation.Type.GET, "", "",
				sessionUser.getUserId());
		JSONArray ja = new JSONArray(result);

		for (int i = 0; i < ja.length(); i++) {

			SimpleDateFormat formatMonth = new SimpleDateFormat("MM");
			SimpleDateFormat formatDay = new SimpleDateFormat("dd");
			SimpleDateFormat formatYear = new SimpleDateFormat("yyyy");

			JSONObject jo = ja.getJSONObject(i);
			JSONObject timeSerie = jo.getJSONObject("TimeSerie");
			String windowType = timeSerie.getString("windowType");
			String apiName = timeSerie.getString("api");
			JSONObject timestamp = timeSerie.getJSONObject("timestamp");
			String dateJson = timestamp.getString("$date");

			String[] dateParts = dateJson.split("-");
			Date date = new Date();
			String day = formatDay.format(date);
			String year = formatYear.format(date);
			if (day.startsWith("0")) {
				day = day.substring(1);
			}
			String month = formatMonth.format(date);

			if (windowType.equals("MONTHS") && apiName.equals(api.getIdentification()) && month.equals(dateParts[1])
					&& year.equals(dateParts[0])) {

				int countdown = 30;

				JSONObject values = timeSerie.getJSONObject("values");
				JSONObject v = values.getJSONObject("v");

				int dayNumber = Integer.parseInt(day);

				for (int i2 = dayNumber; i2 > 0; i2--) {
					String i2String = String.valueOf(i2);
					String registries = v.get(i2String).toString();
					int registriesNumber = Integer.parseInt(registries);
					count = count + registriesNumber;
					countdown--;
				}
				if (countdown != 0) {
					for (int i2 = 0; i2 < ja.length(); i2++) {

						JSONObject jo2 = ja.getJSONObject(i2);
						JSONObject timeSerie2 = jo2.getJSONObject("TimeSerie");
						String windowType2 = timeSerie2.getString("windowType");
						String apiName2 = timeSerie2.getString("api");
						JSONObject timestamp2 = timeSerie2.getJSONObject("timestamp");
						String dateJson2 = timestamp2.getString("$date");
						String[] dateParts2 = dateJson2.split("-");

						int previousMonth = Integer.parseInt(month) - 1;
						if (month.equals("0")) {
							month = "12";
						}
						String previousMonthString = String.valueOf(previousMonth);
						int dateParserPreviousMonth = Integer.parseInt(dateParts2[1]);
						String dateParserPreviousMonthString = String.valueOf(dateParserPreviousMonth);

						String day2 = formatDay.format(date);
						if (day2.startsWith("0")) {
							day2 = day2.substring(1);
						}
						if (windowType2.equals("MONTHS") && apiName2.equals(api.getIdentification())
								&& previousMonthString.equals(dateParserPreviousMonthString)
								&& year.equals(dateParts2[0])) {

							JSONObject values2 = timeSerie2.getJSONObject("values");
							JSONObject v2 = values2.getJSONObject("v");

							for (int i3 = v2.length(); i3 > 0; i3--) {
								String i3String = String.valueOf(i3);
								String registries2 = v2.get(i3String).toString();
								int registriesNumber2 = Integer.parseInt(registries2);
								count = count + registriesNumber2;
								countdown--;
								if (countdown == 0) {
									break;
								}
							}
						}
					}
				}
			}
		}

		return count;
	}

	private List<String> getAllNewApis(List<Api> apiList) {

		List<String> newApiIdentification = new ArrayList<String>();
		Date date = new Date();

		for (Api api : apiList) {

			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);

			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(api.getCreatedAt());

			if (calendar2.before(calendar)) {
				newApiIdentification.add(api.getIdentification());
			}
		}
		return newApiIdentification;
	}

	private int getDaysSinceUpdate(Api api) {

		Date date = new Date();

		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);

		Calendar calendar2 = Calendar.getInstance();
		calendar2.setTime(api.getCreatedAt());

		return daysBetween(calendar2, calendar);
	}

	private static int daysBetween(Calendar startDate, Calendar endDate) {
		long end = endDate.getTimeInMillis();
		long start = startDate.getTimeInMillis();
		return (int) TimeUnit.MILLISECONDS.toDays(Math.abs(end - start));
	}

	private List<String> getApisInDevelopment(List<Api> apiList) {

		List<String> newApiIdentification = new ArrayList<String>();

		for (Api api : apiList) {
			api.getState();
			if (api.getState() == Api.ApiStates.DEVELOPMENT) {
				newApiIdentification.add(api.getIdentification());
			}

		}
		return newApiIdentification;
	}

	private List<String> getPublishedApis(List<Api> apiList) {

		List<String> newApiIdentification = new ArrayList<String>();

		for (Api api : apiList) {
			api.getState();
			if (api.getState() == Api.ApiStates.PUBLISHED) {
				newApiIdentification.add(api.getIdentification());
			}

		}
		return newApiIdentification;
	}

	private List<String> getDeprecatedApis(List<Api> apiList) {

		List<String> newApiIdentification = new ArrayList<String>();

		for (Api api : apiList) {
			api.getState();
			if (api.getState() == Api.ApiStates.DEPRECATED) {
				newApiIdentification.add(api.getIdentification());
			}

		}
		return newApiIdentification;
	}

	private List<String> getCreatedApis(List<Api> apiList) {

		List<String> newApiIdentification = new ArrayList<String>();

		for (Api api : apiList) {
			api.getState();
			if (api.getState() == Api.ApiStates.CREATED) {
				newApiIdentification.add(api.getIdentification());
			}

		}
		return newApiIdentification;
	}

	@Override
	public ApisComparation getApisComparations(JSONObject documentation1, JSONObject documentation2, User sessionUser) {

		ApisComparation apisComparation = new ApisComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();
		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("apis")) {

				JSONObject apis = new JSONObject();
				apis = resourceObject.getJSONObject("apis");
				int apiCount = apis.getInt("created");
				int apiDeveloping = apis.getInt("inDevelop");
				int apiCreated = apiCount - apiDeveloping;
				int apiDeprecated = apis.getInt("deprecated");
				int apiPublisehd = apis.getInt("published");
				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int apiCount2 = 0;
				int apiDeveloping2 = 0;
				int apiCreated2 = apiCount2 - apiDeveloping2;
				int apiDeprecated2 = 0;
				int apiPublisehd2 = 0;
				JSONObject apis2 = new JSONObject();
				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("apis")) {
						apis2 = resourceObject2.getJSONObject("apis");
						apiCount2 = apis2.getInt("created");
						apiDeveloping2 = apis2.getInt("inDevelop");
						apiCreated2 = apiCount2 - apiDeveloping2;
						apiDeprecated2 = apis2.getInt("deprecated");
						apiPublisehd2 = apis2.getInt("published");
					}
				}

				int finalApiCount = apiCount - apiCount2;
				int finalApiDeveloping = apiDeveloping - apiDeveloping2;
				int finalApiCreated = apiCreated - apiCreated2;
				int finalApiDeprecated = apiDeprecated - apiDeprecated2;
				int finalApiPublished = apiPublisehd - apiPublisehd2;

				apisComparation.setApis(finalApiCount);
				apisComparation.setNewDeveloping(finalApiDeveloping);
				apisComparation.setNewCreated(finalApiCreated);
				apisComparation.setNewDeprecated(finalApiDeprecated);
				apisComparation.setNewPublished(finalApiPublished);

				if (finalApiCount > 0) {
					List<String> apisId = new ArrayList<String>();

					if (apis2.optJSONArray("apiDataDTO") != null) {
						JSONArray apisArray = apis2.getJSONArray("apiDataDTO");

						for (int i2 = 0; i2 < apisArray.length(); i2++) {
							JSONObject api = new JSONObject();
							api = apisArray.getJSONObject(i2);
							apisId.add(api.getString("id"));
						}
					}

					JSONArray apisArray2 = apis.getJSONArray("apiDataDTO");
					List<String> newApisId = new ArrayList<String>();

					for (int i2 = 0; i2 < apisArray2.length(); i2++) {
						JSONObject apisJson = new JSONObject();
						apisJson = apisArray2.getJSONObject(i2);

						if (!apisId.contains(apisJson.getString("id"))) {
							newApisId.add(apisJson.getString("id"));
						}
					}

					List<Api> apiList = new ArrayList<Api>();
					for (String identification : newApisId) {
						apiList.add(apiManagerServiceImpl.getById(identification));
					}
					List<ApiDataDTO> apiDataList = new ArrayList<ApiDataDTO>();
					for (Api a : apiList) {
						apiDataList.add(getApiInfo(a, sessionUser));
					}
					apisComparation.setApiDataDTO(apiDataList);
				}
			}
		}
		return apisComparation;
	}
}