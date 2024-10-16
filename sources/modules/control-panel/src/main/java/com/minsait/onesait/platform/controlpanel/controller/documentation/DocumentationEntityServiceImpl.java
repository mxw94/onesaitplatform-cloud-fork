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
package com.minsait.onesait.platform.controlpanel.controller.documentation;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.TimeZone;
import java.util.stream.Collectors;

import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ibm.icu.util.Calendar;
import com.minsait.onesait.platform.business.services.crud.CrudService;
import com.minsait.onesait.platform.business.services.documentation.service.DocumentationService;
import com.minsait.onesait.platform.business.services.documentation.service.dto.AuthorizationDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.DocumentationSelectionDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.IdentificatorCountDTO;
import com.minsait.onesait.platform.business.services.documentation.service.dto.KeyValuesDTO;
import com.minsait.onesait.platform.business.services.documentation.service.ontology.DocumentationEntityService;
import com.minsait.onesait.platform.business.services.documentation.service.ontology.dto.EntitiesComparation;
import com.minsait.onesait.platform.business.services.documentation.service.ontology.dto.EntitiesInfo;
import com.minsait.onesait.platform.business.services.documentation.service.ontology.dto.EntityItemInfo;
import com.minsait.onesait.platform.config.model.Api;
import com.minsait.onesait.platform.config.model.ApiOperation;
import com.minsait.onesait.platform.config.model.ClientPlatform;
import com.minsait.onesait.platform.config.model.ClientPlatformOntology;
import com.minsait.onesait.platform.config.model.Dashboard;
import com.minsait.onesait.platform.config.model.FlowDomain;
import com.minsait.onesait.platform.config.model.GadgetDatasource;
import com.minsait.onesait.platform.config.model.GadgetMeasure;
import com.minsait.onesait.platform.config.model.Ontology;
import com.minsait.onesait.platform.config.model.OntologyUserAccess;
import com.minsait.onesait.platform.config.model.User;
import com.minsait.onesait.platform.config.services.apimanager.ApiManagerService;
import com.minsait.onesait.platform.config.services.client.ClientPlatformService;
import com.minsait.onesait.platform.config.services.dashboard.DashboardService;
import com.minsait.onesait.platform.config.services.dataflow.DataflowService;
import com.minsait.onesait.platform.config.services.flowdomain.FlowDomainService;
import com.minsait.onesait.platform.config.services.gadget.GadgetDatasourceService;
import com.minsait.onesait.platform.config.services.gadget.GadgetService;
import com.minsait.onesait.platform.config.services.lineage.LineageService;
import com.minsait.onesait.platform.config.services.ontology.OntologyService;
import com.minsait.onesait.platform.controlpanel.rest.management.flowengine.FlowengineManagementController;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
public class DocumentationEntityServiceImpl implements DocumentationEntityService {

	//This class is here beacuse we need to use flowengineManagementController.exportDomain() on FlowengineManagementController
	//If we move this class to BusinessService we will have a cyclic dependency error
	
	private final String METRICS_ONTOLOGY = "MetricsOntology";

	@Autowired
	private DocumentationService documentationService;

	@Autowired
	private ClientPlatformService clientPlatforService;

	@Autowired
	private OntologyService ontologyService;

	@Autowired
	private ApiManagerService apiManagerService;

	@Autowired
	private GadgetDatasourceService gadgetDatasourceService;

	@Autowired
	private GadgetService gadgetService;
	
	@Autowired
	private DashboardService dashboardService;

	@Autowired
	private LineageService lineageService;

	@Autowired
	private FlowDomainService flowdomainService;

	@Autowired
	private FlowengineManagementController flowengineManagementController;

	@Autowired
	private DataflowService dataflowService;

	@Autowired
	private CrudService crudService;

	@Override
	public EntitiesInfo getEntityData(List<String> entitiesId, User sessionUser,
			List<DocumentationSelectionDTO> resources) {

		EntitiesInfo entity = new EntitiesInfo();
		List<Ontology> ontologyList = new ArrayList<Ontology>();

		for (String id : entitiesId) {
			try {
			Ontology ontology = ontologyService.getOntologyById(id, sessionUser.getUserId());
			ontologyList.add(ontology);
			} catch (Exception e) {
				log.info("Unable to get: " + id);
				log.info(e.getMessage());
			}
		}
		entity.setCount(ontologyList.size());
		entity.setNewOntologyIdentification(getAllNewOntologies(ontologyList));
		entity.setActiveOntology(getActiveOntologies(ontologyList));
		entity.setInactiveOntology(getInactiveOntologies(ontologyList));
		entity.setPublicOntology(getPublicOntologies(ontologyList));
		entity.setPrivateOntology(getPrivateOntologies(ontologyList));
		entity.setEntityByNumberOfRecords(getEntityByNumberOfRecords(ontologyList, sessionUser));
		entity.setEntityByUse(getEntityByUse(ontologyList, sessionUser));
		entity.setUserEntities(getUserEntity(ontologyList));
		entity.setDatabasesType(getDatabases(ontologyList));
		entity.setEntities(getEntityItemInformation(entitiesId, sessionUser, resources));

		return entity;
	}

	private List<IdentificatorCountDTO> getEntityByUse(List<Ontology> ontologyList, User sessionUser) {

		List<IdentificatorCountDTO> identificatorCountList = new ArrayList<IdentificatorCountDTO>();

		for (Ontology ontology : ontologyList) {
			try {
				IdentificatorCountDTO identificatorCount = new IdentificatorCountDTO();
				int count = 0;

				String query = "SELECT * FROM " + METRICS_ONTOLOGY;
				String result = crudService.processQuery(query, METRICS_ONTOLOGY, ApiOperation.Type.GET, "", "",
						sessionUser.getUserId());
				JSONArray ja = new JSONArray(result);

				for (int i = 0; i < ja.length(); i++) {

					SimpleDateFormat formatMonth = new SimpleDateFormat("MM");
					SimpleDateFormat formatDay = new SimpleDateFormat("dd");
					SimpleDateFormat formatYear = new SimpleDateFormat("yyyy");

					JSONObject jo = ja.getJSONObject(i);
					JSONObject timeSerie = jo.getJSONObject("TimeSerie");
					String windowType = timeSerie.getString("windowType");
					String resultJson = timeSerie.getString("result");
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

					if (windowType.equals("MONTHS") && resultJson.equals("OK")
							&& ontology.getIdentification().equals(timeSerie.getString("ontology"))
							&& month.equals(dateParts[1]) && year.equals(dateParts[0])) {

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
								String resultJson2 = timeSerie2.getString("result");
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
								if (windowType2.equals("MONTHS") && resultJson2.equals("OK")
										&& ontology.getIdentification().equals(timeSerie.getString("ontology"))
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

						identificatorCount.setIdentification(timeSerie.getString("ontology"));
						identificatorCount.setCount(count);
						identificatorCountList.add(identificatorCount);
					}
				}
			} catch (Exception e) {
				log.info("Unable to get: " + ontology.getIdentification());
				log.info(e.getMessage());
			}

		}
		identificatorCountList = identificatorCountList.stream()
				.sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return identificatorCountList;
	}

	private List<IdentificatorCountDTO> getEntityByNumberOfRecords(List<Ontology> ontologyList, User sessionUser) {

		List<IdentificatorCountDTO> identificatorCountList = new ArrayList<IdentificatorCountDTO>();

		for (Ontology ontology : ontologyList) {

			IdentificatorCountDTO identificatorCount = new IdentificatorCountDTO();

			String query = "SELECT COUNT(*) FROM " + ontology.getIdentification();
			String result = crudService.processQuery(query, ontology.getIdentification(), ApiOperation.Type.GET, "", "",
					sessionUser.getUserId());

			
			try {
				JSONArray ja = new JSONArray(result);
				if (ja.length() > 0) {
					JSONObject jo = ja.getJSONObject(0);
					identificatorCount.setCount(jo.getInt("count"));
				} else {
					identificatorCount.setCount(0);
				}
			} catch (Exception e) {
				log.error("Error on " + ontology.getIdentification());		
			}


			identificatorCount.setIdentification(ontology.getIdentification());
			identificatorCountList.add(identificatorCount);

		}

		identificatorCountList = identificatorCountList.stream()
				.sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return identificatorCountList;
	}

	private List<IdentificatorCountDTO> getDatabases(List<Ontology> ontologyList) {

		List<IdentificatorCountDTO> databases = new ArrayList<IdentificatorCountDTO>();
		List<String> databaseId = new ArrayList<String>();
		List<String> databaseRepeated = new ArrayList<String>();

		for (Ontology ontology : ontologyList) {
			databaseId.add(ontology.getRtdbDatasource().toString());
		}

		for (String database : databaseId) {
			IdentificatorCountDTO databaseData = new IdentificatorCountDTO();
			int count = 0;
			for (String database2 : databaseId) {
				if (database.equals(database2)) {
					count++;
				}
			}

			if (!databaseRepeated.contains(database)) {
				databaseRepeated.add(database);
				databaseData.setCount(count);
				databaseData.setIdentification(database);
				databases.add(databaseData);
			}
		}
		databases = databases.stream().sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return databases;
	}

	private List<IdentificatorCountDTO> getUserEntity(List<Ontology> ontologyList) {

		List<IdentificatorCountDTO> userEntities = new ArrayList<IdentificatorCountDTO>();
		List<String> userId = new ArrayList<String>();
		List<String> userRepeated = new ArrayList<String>();

		for (Ontology ontology : ontologyList) {
			userId.add(ontology.getUser().getUserId());
		}

		for (String user : userId) {
			IdentificatorCountDTO userEntity = new IdentificatorCountDTO();
			int count = 0;
			for (String user2 : userId) {

				if (user.equals(user2)) {
					count++;
				}
			}
			if (!userRepeated.contains(user)) {
				userRepeated.add(user);
				userEntity.setIdentification(user);
				userEntity.setCount(count);
				userEntities.add(userEntity);
			}
		}
		userEntities = userEntities.stream().sorted(Comparator.comparingInt(IdentificatorCountDTO::getCount).reversed())
				.collect(Collectors.toList());
		return userEntities;
	}

	private int getPrivateOntologies(List<Ontology> ontologyList) {

		int count = 0;
		for (Ontology ontology : ontologyList) {

			if (!ontology.isPublic()) {
				count++;
			}
		}
		return count;
	}

	private int getPublicOntologies(List<Ontology> ontologyList) {

		int count = 0;
		for (Ontology ontology : ontologyList) {
			if (ontology.isPublic()) {
				count++;
			}
		}
		return count;
	}

	private int getInactiveOntologies(List<Ontology> ontologyList) {

		int count = 0;
		for (Ontology ontology : ontologyList) {
			if (!ontology.isActive()) {
				count++;
			}
		}
		return count;
	}

	private int getActiveOntologies(List<Ontology> ontologyList) {

		int count = 0;
		for (Ontology ontology : ontologyList) {
			if (ontology.isActive()) {
				count++;
			}
		}
		return count;
	}

	private int getAllNewOntologies(List<Ontology> ontologyList) {

		Date date = new Date();
		int count = 0;

		for (Ontology ontology : ontologyList) {

			Calendar calendar = Calendar.getInstance();
			calendar.setTime(date);
			calendar.add(Calendar.DAY_OF_YEAR, 30);

			Calendar calendar2 = Calendar.getInstance();
			calendar2.setTime(ontology.getCreatedAt());

			if (calendar2.before(calendar)) {
				count++;
			}
		}
		return count;
	}

	private List<EntityItemInfo> getEntityItemInformation(List<String> ontologyIdList, User sessionUser,
			List<DocumentationSelectionDTO> resources) {

		List<EntityItemInfo> entityDataList = new ArrayList<EntityItemInfo>();

		for (String ontologyId : ontologyIdList) {

			EntityItemInfo entityData = new EntityItemInfo();
			String userId = sessionUser.getId().toString();
			Ontology ontology = ontologyService.getOntologyById(ontologyId, userId);
			SimpleDateFormat format = new SimpleDateFormat("dd/MM/yyyy HH:mm");

			entityData.setId(ontology.getId());
			entityData.setIdentification(ontology.getIdentification());
			entityData.setDescription(ontology.getDescription());
			entityData.setCreateAt(format.format(ontology.getCreatedAt()));
			entityData.setUpdatedAt(format.format(ontology.getUpdatedAt()));
			String database = ontology.getRtdbDatasource().toString();

			if (database.equals("MONGO")) {
				entityData.setSupportDatabase("MongoDB");
			} else if (database.equals("ELASTIC_SEARCH")) {
				entityData.setSupportDatabase("Elastic");
			} else if (database.equals("ELASTIC_SEARCH")) {
				entityData.setSupportDatabase("Elastic Search");
			} else if (database.equals("KUDU")) {
				entityData.setSupportDatabase("Kudu");
			} else if (database.equals("API_REST")) {
				entityData.setSupportDatabase("Rest");
			} else if (database.equals("DIGITAL_TWIN")) {
				entityData.setSupportDatabase(" Digital Twin");
			} else if (database.equals("VIRTUAL")) {
				entityData.setSupportDatabase("Virtual");
			} else if (database.equals("COSMOS_DB")) {
				entityData.setSupportDatabase("CosmosDB");
			} else if (database.equals("NO_PERSISTENCE")) {
				entityData.setSupportDatabase("Sin persistencia");
			} else if (database.equals("PRESTO")) {
				entityData.setSupportDatabase("Presto");
			} else if (database.equals("TIMESCALE")) {
				entityData.setSupportDatabase("Timescale");
			} else if (database.equals("AI_MINDS_DB")) {
				entityData.setSupportDatabase("MindsDB");
			} else if (database.equals("NEBULA_GRAPH")) {
				entityData.setSupportDatabase("Nebula");
			} else {
				entityData.setSupportDatabase(database);
			}

			entityData.setOwner(ontology.getUser().getUserId());
			entityData.setActive(ontology.isActive());
			entityData.setPublic(ontology.isPublic());
			Set<OntologyUserAccess> userAccesses = ontology.getOntologyUserAccesses();
			List<AuthorizationDTO> AuthorizationList = new ArrayList<AuthorizationDTO>();
			for (OntologyUserAccess user : userAccesses) {
				AuthorizationDTO authorization = new AuthorizationDTO();
				authorization.setUser(user.getUser().getUserId());
				authorization.setAuthorization(user.getOntologyUserAccessType().toString());
				AuthorizationList.add(authorization);
			}
			entityData.setUserAuthorization(AuthorizationList);

			List<String> dependetsApi = new ArrayList<String>();
			List<Api> apiList = apiManagerService.getAllApis(sessionUser);

			for (Api api : apiList) {

				if (api.getOntology() != null && ontology.getId().equals(api.getOntology().getId())) {
					dependetsApi.add(api.getIdentification());
				}
			}
			entityData.setDependentsApi(dependetsApi);
			entityData.setDependentsDashboards(getLinkedDashboards(ontology, sessionUser));
			lineageService.findByTargetOrSource(ontology, sessionUser);
			for (DocumentationSelectionDTO dso : resources) {
				if (dso.getIdentification().equals("flows")) {
					entityData.setDependentsFlows(getLinkedFlows(ontology, sessionUser, dso.getKeyValues()));

				} else if (dso.getIdentification().equals("dataflow")) {
					entityData.setDependentsDataflows(getLinkedDataflows(ontology, dso.getKeyValues(), sessionUser));

				} else if (dso.getIdentification().equals("digitalClients")) {
					List<AuthorizationDTO> AuthorizationListApplication = new ArrayList<AuthorizationDTO>();
					List<ClientPlatformOntology> clientList = ontologyService.findByOntologyIdNoCache(ontology);
							if (clientList != null && clientList.size() > 0) {

						for (ClientPlatformOntology client : clientList) {

							AuthorizationDTO authorizationDTO = new AuthorizationDTO();
							authorizationDTO.setAuthorization(client.getAccess().name());
							authorizationDTO.setUser(clientPlatforService.getById(client.getClientPlatform().getId()).getIdentification());
							AuthorizationListApplication.add(authorizationDTO);
							entityData.setApplicationAuthorization(AuthorizationList);
						}
					}
				}
			}

			List<Ontology> idList = new ArrayList<Ontology>();
			idList.add(ontology);

			List<IdentificatorCountDTO> operations = getEntityByUse(idList, sessionUser);
			if (!operations.isEmpty()) {
				entityData.setOperationNumber(operations.get(0).getCount());
			} else {
				entityData.setOperationNumber(0);
			}

			List<IdentificatorCountDTO> registry = getEntityByNumberOfRecords(idList, sessionUser);
			entityData.setRegistryCount(registry.get(0).getCount());

			entityData.setApplicationAuthorization(getLinkedDigitalClients(ontology, sessionUser));

			entityData.setNewRegistries(getNewRegistries(ontology, sessionUser));

			entityDataList.add(entityData);

		}

		return entityDataList;
	}

	private List<AuthorizationDTO> getLinkedDigitalClients(Ontology ontology, User user) {

		List<AuthorizationDTO> result = new ArrayList<AuthorizationDTO>();
		List<ClientPlatform> clients = clientPlatforService.getAllClientPlatforms();
		
		for (ClientPlatform client : clients) {

			Set<ClientPlatformOntology> ontologies = client.getClientPlatformOntologies();
			for (ClientPlatformOntology ontologyFor : ontologies) {

				if (ontologyFor.getOntology().getIdentification().equals(ontology.getIdentification())) {
					AuthorizationDTO authorizationDTO = new AuthorizationDTO();
					authorizationDTO.setUser(client.getIdentification());
					if (ontologyFor.getAccess().toString().equals("ALL")) {
						authorizationDTO.setAuthorization("INSERT/QUERY");
					} else {
						authorizationDTO.setAuthorization(ontologyFor.getAccess().toString());
					}

					result.add(authorizationDTO);
				}
			}
		}

		return result;
	}

	private int getNewRegistries(Ontology ontology, User sessionUser) {

		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
		format.setTimeZone(TimeZone.getTimeZone("GMT"));
		Date date = new Date();
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		calendar.add(Calendar.DATE, -30);
		Date ThirtydaysBefore = calendar.getTime();
		String dateOfNewRegistry = format.format(ThirtydaysBefore);

		String query = "SELECT count (*) FROM " + ontology.getIdentification()
				+ " as c WHERE c.contextData.timestamp > '" + dateOfNewRegistry + "'";
		String result = crudService.processQuery(query, ontology.getIdentification(), ApiOperation.Type.GET, "", "",
				sessionUser.getUserId());

		try {
			JSONArray resultArray = new JSONArray(result);
			JSONObject resultObject = resultArray.getJSONObject(0);
	
			int resultInt = resultObject.getInt("value");
			return resultInt;
		} catch (Exception e) {
			log.error("Error on " + ontology.getIdentification());
			log.error(e.getMessage());
			return 0;
		}
	}

	private List<String> getLinkedFlows(Ontology ontology, User user, List<KeyValuesDTO> domains) {
		String ontologyIdentification = ontology.getIdentification();
		List<String> result = new ArrayList<String>();
		ObjectMapper mapper = new ObjectMapper();

		for (KeyValuesDTO domain : domains) {
			FlowDomain flowDomain = flowdomainService.getFlowDomainByIdentification(ontologyIdentification);

			try {

				ResponseEntity<String> response = flowengineManagementController.exportDomain(flowDomain);

				if (!response.getStatusCode().equals(HttpStatus.OK)) {

					return result;
				}
				JsonNode data = mapper.readTree(response.getBody());

				if (data.isArray()) {
					HashMap<String, String> tabs = new HashMap<String, String>();
					for (JsonNode d : data) {
						if (d.get("type").asText().equals("tab")) {
							tabs.put(d.get("id").asText(), d.get("label").asText());
						} else if ((d.get("type").asText().equals("onesaitplatform-query-static")
								|| d.get("type").asText().equals("onesaitplatform-notification-endpoint"))
								&& d.get("ontology").asText().equals(ontologyIdentification)) {
							result.add(tabs.get(d.get("z").asText()));
						} else if (d.get("type").asText().equals("onesaitplatform-insert")
								&& d.get("ontology").asText().equals(ontologyIdentification)) {
							result.add(tabs.get(d.get("z").asText()));
						}
					}
				}

			} catch (final Exception e) {
				log.info(e.getMessage());
			}
		}
		return result;
	}

	private List<String> getLinkedDataflows(Ontology ontology, List<KeyValuesDTO> pipelines, User user) {

		List<String> result = new ArrayList<String>();

		ObjectMapper mapper = new ObjectMapper();

		try {
			for (KeyValuesDTO pipeline : pipelines) {

				ResponseEntity<String> response = dataflowService.exportPipeline(user.getUserId(),
						pipeline.getIdentification());

				if (!response.getStatusCode().equals(HttpStatus.OK)) {

					return result;
				}
				JsonNode stages = mapper.readTree(response.getBody()).get("pipelineConfig").get("stages");
				if (stages.isArray()) {
					for (JsonNode stage : stages) {
						if (stage.get("library").asText().equals("onesaitplatform-streamsets")) {
							if (stage.get("instanceName").asText().contains("OnesaitPlatformDestination")) {
								JsonNode configurations = stage.get("configuration");
								if (configurations.isArray()) {
									for (JsonNode config : configurations) {
										if (config.get("name").asText().equals("stageDConfig.ontology")) {
											if (config.get("value").asText().equals(ontology.getIdentification())) {
												result.add(pipeline.getIdentification());
											}
										}
									}
								}

							} else if (stage.get("instanceName").asText().contains("OnesaitPlatformOrigin")
									|| stage.get("instanceName").asText().contains("OnesaitPlatformLookup")) {
								JsonNode configurations = stage.get("configuration");
								if (configurations.isArray()) {
									for (JsonNode config : configurations) {
										if (config.get("name").asText().equals("stageDConfig.ontology")) {
											if (config.get("value").asText().equals(ontology.getIdentification())) {
												result.add(pipeline.getIdentification());
											}
										}
									}
								}
							}
						}
					}
				}
			}
		} catch (final Exception e) {
		}
		return result;
	}

	private List<String> getLinkedDashboards(Ontology ontology, User user) {

		List<String> dashboardId = new ArrayList<String>();
		List<GadgetDatasource> gadgetDatasources = new ArrayList<>();
		List<String> dashboardIds = new ArrayList<String>();
		if (!user.isAdmin()) {
			gadgetDatasources = gadgetDatasourceService.findAllDatasources();
		} else {
			gadgetDatasources = gadgetDatasourceService.findByOntology(ontology);
		}

		try {
			for (final GadgetDatasource datasource : gadgetDatasources) {

				// Creación de enlaces con gadget
				List<GadgetMeasure> gadgets = gadgetService.findByDatasource(datasource);
				for (final GadgetMeasure gadget : gadgets) {
					// Creación de enlaces con dashboard
					List<Dashboard> dashboards = new ArrayList<>();
					if (!user.isAdmin()) {
						dashboards = dashboardService.findByUserPermission(user);
					} else {
						dashboards = dashboardService.findAll();
					}

					dashboards = dashboards.stream().filter(c -> c.getModel().contains(gadget.getGadget().getId()))
							.collect(Collectors.toList());
					for (final Dashboard dashboard : dashboards) {

						if (!dashboardId.contains(dashboard.getIdentification())) {
							dashboardIds.add(dashboard.getIdentification());
							dashboardId.add(dashboard.getIdentification());
						}
					}
				}
			}
			return dashboardIds;

		} catch (final Exception e) {
			return null;
		}
	}

	@Override
	public EntitiesComparation getEntityComparation(JSONObject documentation1, JSONObject documentation2,
			User sessionUser, String projectId) {

		EntitiesComparation entitiesComparation = new EntitiesComparation();

		JSONObject documentationJson = new JSONObject();
		documentationJson = documentation1.getJSONObject("documentation");
		JSONArray resource = new JSONArray();
		resource = documentationJson.getJSONArray("resource");
		JSONObject resourceObject = new JSONObject();
		for (int i = 0; i < resource.length(); i++) {
			resourceObject = resource.getJSONObject(i);
			if (resourceObject.has("entities")) {
				JSONObject entities = new JSONObject();
				entities = resourceObject.getJSONObject("entities");
				int entitiesCount = entities.getInt("count");
				int publicEntities = entities.getInt("publicOntology");
				int inactiveEntities = entities.getInt("inactiveOntology");
				int privateEntities = entities.getInt("privateOntology");
				int activeEntities = entities.getInt("activeOntology");

				JSONObject documentationJson2 = new JSONObject();
				documentationJson2 = documentation2.getJSONObject("documentation");
				JSONArray resource2 = new JSONArray();
				resource2 = documentationJson2.getJSONArray("resource");
				JSONObject resourceObject2 = new JSONObject();

				int entitiesCount2 = 0;
				int publicEntities2 = 0;
				int inactiveEntities2 = 0;
				int privateEntities2 = 0;
				int activeEntities2 = 0;
				JSONObject entities2 = new JSONObject();

				for (int i2 = 0; i2 < resource2.length(); i2++) {
					resourceObject2 = resource2.getJSONObject(i2);
					if (resourceObject2.has("entities")) {
						entities2 = resourceObject2.getJSONObject("entities");
						entitiesCount2 = entities2.getInt("count");
						publicEntities2 = entities2.getInt("publicOntology");
						inactiveEntities2 = entities2.getInt("inactiveOntology");
						privateEntities2 = entities2.getInt("privateOntology");
						activeEntities2 = entities2.getInt("activeOntology");
					}
				}
				int finalEntityCount = entitiesCount - entitiesCount2;
				int finalPublicEntities = publicEntities - publicEntities2;
				int finalPrivateEntities = privateEntities - privateEntities2;
				int finalActiveEntities = activeEntities - activeEntities2;
				int finalInactiveEntities = inactiveEntities - inactiveEntities2;

				entitiesComparation.setEntitiesCount(finalEntityCount);
				entitiesComparation.setNewPublic(finalPublicEntities);
				entitiesComparation.setNewPrivate(finalPrivateEntities);
				entitiesComparation.setNewActive(finalActiveEntities);
				entitiesComparation.setNewInactive(finalInactiveEntities);

				if (finalEntityCount > 0) {

					List<String> entitiesId = new ArrayList<String>();
					if (entities2.optJSONArray("entities") != null) {
						JSONArray entitiesArray = entities2.getJSONArray("entities");

						for (int i2 = 0; i2 < entitiesArray.length(); i2++) {
							JSONObject entity = new JSONObject();
							entity = entitiesArray.getJSONObject(i2);
							entitiesId.add(entity.getString("id"));
						}
					}
					JSONArray entitiesArray2 = entities.getJSONArray("entities");
					List<DocumentationSelectionDTO> resources = new ArrayList<DocumentationSelectionDTO>();

					List<String> newEntitiesId = new ArrayList<String>();

					for (int i2 = 0; i2 < entitiesArray2.length(); i2++) {
						JSONObject entity = new JSONObject();
						entity = entitiesArray2.getJSONObject(i2);

						if (!entitiesId.contains(entity.getString("id"))) {

							newEntitiesId.add(entity.getString("id"));
							resources = documentationService.getSpecificResources(projectId, sessionUser.getUserId());
						}
					}
					entitiesComparation.setEntities(getEntityItemInformation(newEntitiesId, sessionUser, resources));
				}
			}
		}
		return entitiesComparation;
	}
}