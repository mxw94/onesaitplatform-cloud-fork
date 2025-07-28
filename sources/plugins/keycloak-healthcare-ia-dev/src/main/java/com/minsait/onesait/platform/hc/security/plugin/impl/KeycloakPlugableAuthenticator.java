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
package com.minsait.onesait.platform.hc.security.plugin.impl;

import java.net.MalformedURLException;
import java.net.URL;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Conditional;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;

import com.minsait.onesait.platform.hc.security.plugin.cache.PluginCacheManager;
import com.minsait.onesait.platform.hc.security.plugin.condition.PluginLoadCondition;
import com.minsait.onesait.platform.hc.security.plugin.mappers.ClaimsExtractor;
import com.minsait.onesait.platform.hc.security.plugin.mappers.KeycloakPrincipalExtractor;
import com.minsait.onesait.platform.hc.security.plugin.model.KeycloakOauth2User;
import com.minsait.onesait.platform.hc.security.plugin.model.User;
import com.minsait.onesait.platform.hc.security.plugin.service.UserService;
import com.minsait.onesait.platform.multitenant.MultitenancyContextHolder;
import com.minsait.onesait.platform.multitenant.Tenant2SchemaMapper;
import com.minsait.onesait.platform.security.PlugableOauthAuthenticator;
import com.nimbusds.jose.JOSEObjectType;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSObject;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.DefaultJOSEObjectTypeVerifier;
import com.nimbusds.jose.proc.JWSKeySelector;
import com.nimbusds.jose.proc.JWSVerificationKeySelector;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jwt.JWTClaimNames;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTClaimsVerifier;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;

import lombok.extern.slf4j.Slf4j;

@Component
@EnableScheduling
@Conditional(PluginLoadCondition.class)
@Slf4j
public class KeycloakPlugableAuthenticator implements PlugableOauthAuthenticator {

	private static final String VERTICAL = "vertical";
	@Autowired
	private UserService userService;
	@Autowired(required = false)
	@Qualifier("configDBDetailsService")
	private UserDetailsService userDetailsService;
	@Autowired
	private PluginCacheManager pluginCacheManager;
	@Autowired
	private ClaimsExtractor claimsExtractor;

	private static final String DEFAULT_CLIENT = "onesait-platform";
	private static final String REGEX_REALM = ".*\\/realms\\/([a-z-_]+).*";
	private static final Pattern PATTERN_REALM = Pattern.compile(REGEX_REALM);
	private final Map<String, ConfigurableJWTProcessor<SecurityContext>> jwtProcessors = new HashMap<>();

	@Value("${oauth2.client.clientId}")
	private String clientId;
	@Value("${oauth2.client.jwksUri}")
	private String jwksUri;

	@Override
	public void postProcessAuthentication(Authentication authentication) {
		if (authentication instanceof OAuth2AuthenticationToken) {
			try {
				final User user = claimsExtractor
						.mapFromClaims(((OAuth2User) authentication.getPrincipal()).getAttributes());
				if (user.getRole() != null) {
					createUser(user);
					MultitenancyContextHolder.setForced(true);
					MultitenancyContextHolder.setVerticalSchema(user.getVertical());
					final UserDetails details = userDetailsService.loadUserByUsername(authentication.getName());
					final UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(details,
							details.getPassword(), DEFAULT_CLIENT.equals(clientId) ? details.getAuthorities()
									: authentication.getAuthorities());
					SecurityContextHolder.getContext().setAuthentication(auth);
				} else {
					SecurityContextHolder.getContext().setAuthentication(null);
					RequestContextHolder.getRequestAttributes().setAttribute("block_prior_login", "/403", 0);
				}

			} catch (final Exception e) {
				log.error("Error creating user", e);
				throw new RuntimeException("Error creating user within plugin");
			}
		}

	}

	@Override
	public String generateTokenForControlpanel(Authentication authentication) {
		if (authentication.getPrincipal() instanceof KeycloakOauth2User) {
			return ((KeycloakOauth2User) authentication.getPrincipal()).getAccessToken();
		}
		return null;

	}

	@Override
	public Authentication loadOauthAuthentication(String token) {
		try {
			final JWSObject jwt = JWSObject.parse(token);
			final String jwksUri = computeJwksURL(jwt);
			final ConfigurableJWTProcessor<SecurityContext> jwtProcessor = getJwtProcessor(jwksUri);
			final JWTClaimsSet claims = jwtProcessor.process(token, null);
			final User user = claimsExtractor.mapFromClaims(claims.getClaims());
			if (user.getRole() == null) {
				return null;
			}
			try {
				createUser(user);
			} catch (final Exception e) {
				log.error("Error creating user", e);
				throw new RuntimeException("Error creating user within plugin");
			}

			if (claims.getStringClaim(VERTICAL) != null) {
				MultitenancyContextHolder
						.setVerticalSchema(Tenant2SchemaMapper.verticalToSchema(claims.getStringClaim(VERTICAL)));
				MultitenancyContextHolder.setForced(true);
			}
			if (userDetailsService != null) {
				final UserDetails details = userDetailsService
						.loadUserByUsername(claims.getStringClaim(KeycloakPrincipalExtractor.USERNAME));
				final UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(details,
						details.getPassword(), AuthorityUtils.createAuthorityList(user.getRole()));
				return auth;
			} else {
				final UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
						new KeycloakOauth2User(AuthorityUtils.createAuthorityList(user.getRole()),
								claims.toJSONObject(), KeycloakPrincipalExtractor.USERNAME, token),
						"", AuthorityUtils.createAuthorityList(user.getRole()));
				return auth;
			}

		} catch (final Exception e) {
			log.error("Error loading authentication from JWT token", e);
		}
		return null;
	}

	@Override
	@Cacheable(cacheNames = "loadFullAuthentication", unless = "#result==null")
	public Authentication loadFullAuthentication(String token) {
		return loadOauthAuthentication(token);
	}

	@Scheduled(fixedDelayString = "${cache.eviction.time}")
	public void clearCaches() {
		pluginCacheManager.evictCache();
	}

	@Value("${oauth2.client.logoutUrl:/}")
	private String logoutUrl;

	@Override
	public String getLogoutUrl() {
		return logoutUrl;
	}

	public ConfigurableJWTProcessor<SecurityContext> getJwtProcessor(String jwksUri) throws MalformedURLException {
		if (jwtProcessors.containsKey(jwksUri)) {
			return jwtProcessors.get(jwksUri);
		} else {
			final ConfigurableJWTProcessor<SecurityContext> jwtProcessor = doGetJwtProcessor(jwksUri);
			jwtProcessors.put(jwksUri, jwtProcessor);
			return jwtProcessor;
		}
	}

	public ConfigurableJWTProcessor<SecurityContext> doGetJwtProcessor(String jwksUri) throws MalformedURLException {
		final ConfigurableJWTProcessor<SecurityContext> jwtProcessor = new DefaultJWTProcessor<>();
		jwtProcessor.setJWSTypeVerifier(new DefaultJOSEObjectTypeVerifier<>(JOSEObjectType.JWT));
		final JWKSource<SecurityContext> keySource = JWKSourceBuilder.create(new URL(jwksUri)).retrying(true).build();
		final JWSAlgorithm expectedJWSAlg = JWSAlgorithm.RS256;
		final JWSKeySelector<SecurityContext> keySelector = new JWSVerificationKeySelector<>(expectedJWSAlg, keySource);
		jwtProcessor.setJWSKeySelector(keySelector);
		jwtProcessor.setJWTClaimsSetVerifier(new DefaultJWTClaimsVerifier<>(new JWTClaimsSet.Builder().build(),
				new HashSet<>(Arrays.asList(KeycloakPrincipalExtractor.USERNAME, JWTClaimNames.ISSUED_AT,
						JWTClaimNames.EXPIRATION_TIME, JWTClaimNames.JWT_ID))));
		return jwtProcessor;
	}

	private String computeJwksURL(JWSObject jwt) {
		final String issuer = jwt.getPayload().toJSONObject().get("iss").toString();
		Matcher matcher = PATTERN_REALM.matcher(issuer);
		String realm = null;
		if (matcher.find()) {
			realm = matcher.group(1);
		} else {
			log.info("No match found for keycloak realm");
		}
		if (realm != null) {
			matcher = PATTERN_REALM.matcher(jwksUri);
			if (matcher.find()) {
				return new StringBuilder(jwksUri).replace(matcher.start(1), matcher.end(1), realm).toString();
			}
		}
		return jwksUri;
	}

	private void createUser(User user) {
		if (!userService.userExists(user.getUsername())) {
			userService.createUser(user);
		} else {
			userService.updateUser(user);
		}
	}

}
