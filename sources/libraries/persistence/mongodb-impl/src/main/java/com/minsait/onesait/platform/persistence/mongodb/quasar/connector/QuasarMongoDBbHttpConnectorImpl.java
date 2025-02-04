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
package com.minsait.onesait.platform.persistence.mongodb.quasar.connector;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PostConstruct;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.HttpResponse;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.util.TimeValue;
import org.springframework.beans.factory.annotation.Value;

import com.minsait.onesait.platform.persistence.exceptions.DBPersistenceException;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Deprecated
public class QuasarMongoDBbHttpConnectorImpl implements QuasarMongoDBbHttpConnector {

	public static final String ACCEPT_TEXT_CSV = "text/csv; columnDelimiter=|&rowDelimiter=;&quoteChar='&escapeChar=\\\\";
	public static final String ACCEPT_APPLICATION_JSON = "application/json";
	static final String CONTENT_TYPE_HEADER = "Content-Type";
	private static final String BUILDING_ERROR = "Error building URL";

	@Value("${onesaitplatform.database.mongodb.quasar.maxHttpConnections:10}")
	private int maxHttpConnections;
	@Value("${onesaitplatform.database.mongodb.quasar.maxHttpConnectionsPerRoute:10}")
	private int maxHttpConnectionsPerRoute;
	@Value("${onesaitplatform.database.mongodb.quasar.connectionTimeout.millis:10000}")
	private int connectionTimeout;
	@Value("${onesaitplatform.database.mongodb.quasar.connector.http.endpoint:http://localhost:18200/query/fs/}")
	private String quasarEndpoint;
	@Value("${onesaitplatform.database.mongodb.database:onesaitplatform_rtdb}")
	private String database;

	private PoolingHttpClientConnectionManager cm;
//	private BasicHttpParams httpParams;

	@PostConstruct
	public void init() {
		/**
		 * Using the new way we obtain a java.io.EOFException: Unexpected end of ZLIB
		 * input stream It must be a bug in HttpClient
		 */

		cm = new PoolingHttpClientConnectionManager();
		cm.setMaxTotal(maxHttpConnections);
		cm.setDefaultMaxPerRoute(maxHttpConnectionsPerRoute);
		
	
//		httpParams = new BasicHttpParams();
//		cm.setMaxTotal(maxHttpConnections);
//		cm.setDefaultMaxPerRoute(maxHttpConnectionsPerRoute);
//		HttpConnectionParams.setConnectionTimeout(httpParams, connectionTimeout);
		
	}

	@Override
	public String queryAsJson(String ontology, String query, int offset, int limit) {
		String url;
		try {
			url = buildUrl(query, offset, limit);
		} catch (final UnsupportedEncodingException e) {
			log.error(BUILDING_ERROR, e);
			throw new DBPersistenceException(BUILDING_ERROR, e);
		}
		return invokeQuasar(url, ACCEPT_APPLICATION_JSON);
	}

	@Override
	public String queryAsTable(String query, int offset, int limit) {
		String url;
		try {
			url = buildUrl(query, offset, limit);
		} catch (final UnsupportedEncodingException e) {
			log.error(BUILDING_ERROR, e);
			throw new DBPersistenceException(BUILDING_ERROR, e);
		}
		return invokeQuasar(url, ACCEPT_TEXT_CSV);

	}

	private String invokeQuasar(String endpoint, String accept) {
		HttpGet httpGet = null;
		CloseableHttpResponse httpResponse = null;
		String output = null;
		
		
		try (CloseableHttpClient httpClient = HttpClients.custom().setConnectionManager(cm).build()) {
			cm.closeIdle(TimeValue.ofSeconds(0));
			cm.closeExpired();
			
			httpGet = createHttpGetRequest(endpoint, accept, null);

			if (httpGet != null) {
				try {
					log.info("Send message: to {}.", endpoint);
					httpResponse = httpClient.execute(httpGet);
					if (httpResponse != null ) {
						final int httpStatusCode = httpResponse.getCode();
						if (httpStatusCode != 200) {
							log.warn("Error notifying message to endpoint: {}. HTTP status code {}.", endpoint,
									httpStatusCode);
						}
					} else {
						log.error("Error notifying message to endpoint: {}. Malformed HTTP response.", endpoint);
					}
					if (httpResponse != null) {
						
						final HttpEntity en = httpResponse.getEntity();
						output = EntityUtils.toString(en);
					}
					return output;

				} catch (final Exception e) {
					log.error("Error notifing message to endpoint: {}", endpoint, e);
					throw new DBPersistenceException(e);
				} finally {
					httpGet.reset();
				}

			}

		} catch (final Exception e) {
			log.error("Unable to send message: error detected while building POST request.", e);
		}
		log.warn("Cannot notify message: the HTTPPost request cannot be build.");
		throw new DBPersistenceException("Cannot notify message: the HTTPPost request cannot be build.");

	}

	private HttpGet createHttpGetRequest(String endpoint, String accept, String contentType) {
		HttpGet httpGet;
		try {
			httpGet = new HttpGet(new URI(endpoint));
			if (null != accept && accept.trim().length() > 0) {
				httpGet.setHeader("Accept", accept);
			}
			if (null != contentType && contentType.trim().length() > 0) {
				httpGet.setHeader(CONTENT_TYPE_HEADER, contentType);
			}
			httpGet.setHeader("Connection", "close");
		} catch (final URISyntaxException e1) {
			throw new IllegalArgumentException("The URI of the endpoint is invalid.");
		}
		return httpGet;
	}

	/**
	 * FORMAT QUERY:
	 * /query/fs/[path]?q=[query]&offset=[offset]&limit=[limit]&var.[foo]=[value]
	 *
	 * @param query
	 * @param offset
	 * @param limit
	 * @return
	 * @throws UnsupportedEncodingException
	 */
	private String buildUrl(String query, int offset, int limit) throws UnsupportedEncodingException {
		String params = "q=" + URLEncoder.encode(query, "UTF-8");
		if (offset > 0) {
			params += "&offset=" + offset;
		}
		if (limit > 0) {
			params += "&limit=" + limit;
		}
		return quasarEndpoint + database + "/?" + params;
	}

	@Override
	public String compileQueryAsJson(String collection, String query, int offset) {
		return null;
	}

}
