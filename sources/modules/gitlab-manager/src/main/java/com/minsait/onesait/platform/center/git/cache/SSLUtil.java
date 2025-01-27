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
package com.minsait.onesait.platform.center.git.cache;

import java.security.KeyManagementException;
import java.security.KeyStoreException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;
import java.time.Duration;

import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactoryBuilder;
import org.apache.hc.client5.http.ssl.TrustAllStrategy;
import org.apache.hc.core5.ssl.SSLContexts;
import org.springframework.http.client.BufferingClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public final class SSLUtil {

	private static final TrustManager[] UNQUESTIONING_TRUST_MANAGER = new TrustManager[] { new X509TrustManager() {
		@Override
		public java.security.cert.X509Certificate[] getAcceptedIssuers() {
			return new X509Certificate[0];
		}

		@Override
		public void checkClientTrusted(X509Certificate[] certs, String authType) {
			// This function is empty
		}

		@Override
		public void checkServerTrusted(X509Certificate[] certs, String authType) {
			// This function is empty
		}
	} };

	public static void turnOffSslChecking() throws NoSuchAlgorithmException, KeyManagementException {
		// Install the all-trusting trust manager
		final SSLContext sc = SSLContext.getInstance("SSL");
		sc.init(null, UNQUESTIONING_TRUST_MANAGER, null);
		HttpsURLConnection.setDefaultSSLSocketFactory(sc.getSocketFactory());
		HttpsURLConnection.setDefaultHostnameVerifier(NoopHostnameVerifier.INSTANCE);
	}

	public static HttpComponentsClientHttpRequestFactory getHttpRequestFactoryRuntime(boolean trustAll)
			throws RuntimeException {
		try {
			final HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory();

			requestFactory.setHttpClient(getHttpClient(trustAll, 200, 200));
			requestFactory.setConnectionRequestTimeout(Duration.ofMillis(5000));
			requestFactory.setConnectTimeout(Duration.ofMillis(5000));
			return requestFactory;
		} catch (final Exception e) {
			log.error("Error configuring HttpClient", e);
			throw new RuntimeException("Error configuring HttpClient", e);
		}
	}

	public static ClientHttpRequestFactory getHttpRequestFactoryRuntimeBeta(boolean trustAll) throws RuntimeException {
		try {
			final HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory();

			requestFactory.setHttpClient(getHttpClient(trustAll, 200, 200));
			requestFactory.setConnectionRequestTimeout(Duration.ofMillis(5000));
			requestFactory.setConnectTimeout(Duration.ofMillis(5000));
			return new BufferingClientHttpRequestFactory(requestFactory);
		} catch (final Exception e) {
			log.error("Error configuring HttpClient", e);
			throw new RuntimeException("Error configuring HttpClient", e);
		}
	}

	public static HttpComponentsClientHttpRequestFactory getHttpRequestFactory(boolean trustAll)
			throws KeyStoreException, NoSuchAlgorithmException, KeyManagementException {

		final HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory();

		requestFactory.setHttpClient(getHttpClient(trustAll, 200, 200));
		requestFactory.setConnectionRequestTimeout(Duration.ofMillis(5000));
		requestFactory.setConnectTimeout(Duration.ofMillis(5000));
		return requestFactory;
	}

	public static HttpComponentsClientHttpRequestFactory getHttpRequestFactory(boolean trustAll, int maxTotalConnection,
			int maxTotalConnectionsPerRoute)
			throws KeyStoreException, NoSuchAlgorithmException, KeyManagementException {

		final HttpComponentsClientHttpRequestFactory requestFactory = new HttpComponentsClientHttpRequestFactory();

		requestFactory.setHttpClient(getHttpClient(trustAll, maxTotalConnection, maxTotalConnectionsPerRoute));
		requestFactory.setConnectionRequestTimeout(Duration.ofMillis(5000));
		requestFactory.setConnectTimeout(Duration.ofMillis(5000));
		return requestFactory;
	}

	private static CloseableHttpClient getHttpClient(boolean trustAll, int maxTotalConnection,
			int maxTotalConnectionsPerRoute)
			throws KeyStoreException, NoSuchAlgorithmException, KeyManagementException {

		boolean configureSystemProperties = false;

		final String httpProxyHost = System.getenv("http.proxyHost");
		final String httpProxyPort = System.getenv("http.proxyPort");
		final String httpNonProxyHosts = System.getenv("http.nonProxyHosts");

		if (httpProxyHost != null && httpProxyHost.trim().length() > 0 && httpProxyPort != null
				&& httpProxyPort.trim().length() > 0) {
			System.setProperty("http.proxyHost", httpProxyHost);
			System.setProperty("http.proxyPort", httpProxyPort);
			if (httpNonProxyHosts != null && httpNonProxyHosts.trim().length() > 0) {
				System.setProperty("http.nonProxyHosts", httpNonProxyHosts);
			}
			configureSystemProperties = true;
		}

		final String httpsProxyHost = System.getenv("https.proxyHost");
		final String httpsProxyPort = System.getenv("https.proxyPort");
		if (httpsProxyHost != null && httpsProxyHost.trim().length() > 0 && httpsProxyPort != null
				&& httpsProxyPort.trim().length() > 0) {
			System.setProperty("https.proxyHost", httpsProxyHost);
			System.setProperty("https.proxyPort", httpsProxyPort);
			if (httpNonProxyHosts != null && httpNonProxyHosts.trim().length() > 0) { // No existe https.nonProxyHosts
				System.setProperty("http.nonProxyHosts", httpNonProxyHosts);
			}
			configureSystemProperties = true;
		}

		final PoolingHttpClientConnectionManagerBuilder poolingHttpClientConnectionManagerBuilder = PoolingHttpClientConnectionManagerBuilder
				.create().setMaxConnPerRoute(maxTotalConnectionsPerRoute).setMaxConnTotal(maxTotalConnection);

		if (trustAll) {
			poolingHttpClientConnectionManagerBuilder.setSSLSocketFactory(SSLConnectionSocketFactoryBuilder.create()
					.setSslContext(SSLContexts.custom().loadTrustMaterial(null, TrustAllStrategy.INSTANCE).build())
					.setHostnameVerifier((s, sslSession) -> true).build());
		}

		final HttpClientBuilder httpClientBuilder = HttpClients.custom().disableCookieManagement();
		if (configureSystemProperties) {
			httpClientBuilder.useSystemProperties();
		}
		httpClientBuilder.setConnectionManager(poolingHttpClientConnectionManagerBuilder.build());

		return httpClientBuilder.build();
	}

	private SSLUtil() {
		throw new UnsupportedOperationException("Do not instantiate libraries.");
	}
}