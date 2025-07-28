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
package com.minsait.onesait.platform.controlpanel.config;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.core.session.SessionRegistry;
import org.springframework.security.core.session.SessionRegistryImpl;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import org.springframework.security.web.authentication.logout.LogoutSuccessHandler;
import org.springframework.security.web.session.InvalidSessionStrategy;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.security.web.util.matcher.RegexRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;

import com.minsait.onesait.platform.controlpanel.interceptor.BearerTokenFilter;
import com.minsait.onesait.platform.controlpanel.interceptor.MicrosoftTeamsTokenFilter;
import com.minsait.onesait.platform.controlpanel.interceptor.XOpAPIKeyFilter;
import com.minsait.onesait.platform.controlpanel.security.SecurityFailureHandler;
import com.minsait.onesait.platform.controlpanel.security.Securityhandler;
import com.minsait.onesait.platform.resources.service.IntegrationResourcesService;

import jakarta.servlet.http.HttpServletRequest;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class FilterSecurityConfig {

	@Autowired
	private IntegrationResourcesService integrationResourcesService;

	@Autowired
	private AccessDeniedHandler accessDeniedHandler;

	@Autowired
	private AuthenticationProvider authenticationProvider;

	@Autowired
	private LogoutSuccessHandler logoutSuccessHandler;

	@Autowired
	private Securityhandler successHandler;

	@Autowired
	private SecurityFailureHandler failureHandler;

	@Autowired
	private UserDetailsService userDetailsService;

	@Autowired
	@Lazy
	private AuthenticationEntryPoint authenticationEntryPoint;

	@Autowired
	private InvalidSessionStrategy invalidSessionStrategy;

	@Autowired(required = false)
	private OAuth2UserService<OAuth2UserRequest, OAuth2User> oauth2UserService;
	@Autowired(required = false)
	private GrantedAuthoritiesMapper grantedAuthoritiesMapper;

	@Value("${csrf.enable}")
	private boolean csrfOn;

	@Value("${onesaitplatform.authentication.oauth.enabled:false}")
	private boolean oauthLogin;

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

		final RequestMatcher csrfRequestMatcher = new RequestMatcher() {

			private final List<RegexRequestMatcher> requestMatchers = Arrays.asList(
					new RegexRequestMatcher("^/api-ops.*", null), new RegexRequestMatcher("^/notebook-ops.*", null),
					new RegexRequestMatcher("^/management.*", null), new RegexRequestMatcher("^/deployment.*", null),
					new RegexRequestMatcher("^/dashboardapi.*", null), new RegexRequestMatcher("^/model.*", null),
					new RegexRequestMatcher("^/api.*", null), new RegexRequestMatcher("^/layer.*", null),
					new RegexRequestMatcher("^/binary-repository.*", null),
					new RegexRequestMatcher("^/dataflow.*", null), new RegexRequestMatcher("^/notebooks.*", null),
					new RegexRequestMatcher("^/dashboards.*", null), new RegexRequestMatcher("^/viewers.*", null),
					new RegexRequestMatcher("^/virtualdatasources.*", null),
					new RegexRequestMatcher("^/querytool.*", null), new RegexRequestMatcher("^/datasources.*", null),
					new RegexRequestMatcher("^/gadgets.*", null), new RegexRequestMatcher("^/saml.*", null),
					new RegexRequestMatcher("^/bpm" + ".*", null), new RegexRequestMatcher("^/oauth" + ".*", null),
					new RegexRequestMatcher("^/users/register", null),
					new RegexRequestMatcher("^/users/reset-password", null),
					new RegexRequestMatcher("^/actuator.*", null), new RegexRequestMatcher("^/opendata.*", null),
					new RegexRequestMatcher("^/modelsmanager.*", null), new RegexRequestMatcher("^/process.*", null),
					new RegexRequestMatcher("^/microservices.*", null),
					new RegexRequestMatcher("^/codeproject.*", null), new RegexRequestMatcher("^/mapsproject.*", null),
					new RegexRequestMatcher("^/forms.*", null), new RegexRequestMatcher("^/themes.*", null),
					new RegexRequestMatcher("^/environments.*", null), new RegexRequestMatcher("^/slo.*", null));

			// When using CsrfProtectionMatcher we need to explicitly declare allowed
			// methods
			private final Pattern allowedMethods = Pattern.compile("^(GET|HEAD|TRACE|OPTIONS)$");

			@Override
			public boolean matches(HttpServletRequest request) {
				if (csrfOn) {
					final boolean matchesMethod = allowedMethods.matcher(request.getMethod()).matches();
					final boolean matchesURL = requestMatchers.stream().anyMatch(r -> r.matches(request));
					return !(matchesURL || matchesMethod);
				} else {
					return false;
				}

			}
		};

		final Integer maxSessionsPerUser = integrationResourcesService.getGlobalConfiguration().getEnv()
				.getControlpanel() != null
				&& integrationResourcesService.getGlobalConfiguration().getEnv().getControlpanel()
						.get("maxSessionsPerUser") != null
								? (Integer) integrationResourcesService.getGlobalConfiguration().getEnv()
										.getControlpanel().get("maxSessionsPerUser")
								: 10;
		http.csrf(c -> {
			c.requireCsrfProtectionMatcher(csrfRequestMatcher);
		});

		http.headers(h -> {
			h.frameOptions(f -> {
				f.disable();
			});
		});

		http.authorizeHttpRequests(r -> {
			r.requestMatchers(new AntPathRequestMatcher("/"), new AntPathRequestMatcher("/slo"),
					new AntPathRequestMatcher("/home"), new AntPathRequestMatcher("/favicon.ico"),
					new AntPathRequestMatcher("/blocked"), new AntPathRequestMatcher("/loginerror")).permitAll()
					.requestMatchers(new AntPathRequestMatcher("/api/applications"),
							new AntPathRequestMatcher("/api/themes/css/**"))
					.permitAll().requestMatchers(new AntPathRequestMatcher("/opendata/register")).permitAll()
					.requestMatchers(new AntPathRequestMatcher("/users/register"),
							new AntPathRequestMatcher("/oauth/authorize"), new AntPathRequestMatcher("/oauth/token"),
							new AntPathRequestMatcher("/oauth/check_token"))
					.permitAll()
					.requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, "/users/reset-password"))
					.permitAll()
					.requestMatchers(new AntPathRequestMatcher("/resources/**"),
							new AntPathRequestMatcher("/static/**"), new AntPathRequestMatcher("/css/**"),
							new AntPathRequestMatcher("/js/**"), new AntPathRequestMatcher("/images/**"),
							new AntPathRequestMatcher("/webjars/**"))
					.permitAll()
					.requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.PUT, "/users/update/**/**"))
					.permitAll()
					.requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/users/update/**/**"))
					.permitAll()
					.requestMatchers(new AntPathRequestMatcher("/health/"), new AntPathRequestMatcher("/info"),
							new AntPathRequestMatcher("/metrics"), new AntPathRequestMatcher("/trace"),
							new AntPathRequestMatcher("/logfile"))
					.permitAll().requestMatchers(new AntPathRequestMatcher("/nodered/auth/**/**")).permitAll()
					.requestMatchers(new AntPathRequestMatcher("/streamsets/auth/**")).permitAll()
					.requestMatchers(new AntPathRequestMatcher("/api/**"),
							new AntPathRequestMatcher("/dashboards/view/**"),
							new AntPathRequestMatcher("/dashboards/model/**"),
							new AntPathRequestMatcher("/dashboards/editfulliframe/**"),
							new AntPathRequestMatcher("/dashboards/viewiframe/**"),
							new AntPathRequestMatcher("/viewers/view/**"),
							new AntPathRequestMatcher("/viewers/viewiframe/**"),
							new AntPathRequestMatcher("/gadgets/**"), new AntPathRequestMatcher("/viewers/**"),
							new AntPathRequestMatcher("/datasources/**"), new AntPathRequestMatcher("/v3/api-docs/"),
							new AntPathRequestMatcher("/v3/api-docs/**"),
							new AntPathRequestMatcher("/swagger-resources/"),
							new AntPathRequestMatcher("/swagger-resources/**"),
							new AntPathRequestMatcher("/users/validateNewUserFromLogin/**"),
							new AntPathRequestMatcher("/users/showGeneratedCredentials/**"),
							new AntPathRequestMatcher("/users/createNewUserFromLogin"),
							new AntPathRequestMatcher("/users/validateResetPassword/**"),
							new AntPathRequestMatcher("/users/resetPasswordFromLogin"),
							new AntPathRequestMatcher("/swagger-ui.html"), new AntPathRequestMatcher("/layer/**"),
							new AntPathRequestMatcher("/notebooks/app/**"), new AntPathRequestMatcher("/403"),
							new AntPathRequestMatcher("/gadgettemplates/getGadgetTemplateByIdentification/**"),
							new AntPathRequestMatcher("/modelsmanager/api/**"),
							new AntPathRequestMatcher("/datamodelsjsonld/**"),
							new AntPathRequestMatcher("/environments/**"))
					.permitAll().requestMatchers(RegexRequestMatcher.regexMatcher("^/actuator(?!/health)"))
					.hasAnyRole("OPERATIONS", "ADMINISTRATOR")
					.requestMatchers(new AntPathRequestMatcher("/login/**"),
							RegexRequestMatcher.regexMatcher("^/cas.*"), RegexRequestMatcher.regexMatcher("^/login*"),
							RegexRequestMatcher.regexMatcher("^/saml*"))
					.permitAll().requestMatchers(new AntPathRequestMatcher("/oauth/")).permitAll()
					.requestMatchers(new AntPathRequestMatcher("/api-ops"), new AntPathRequestMatcher("/api-ops/**"))
					.permitAll()
					.requestMatchers(new AntPathRequestMatcher("/management"),
							new AntPathRequestMatcher("/management/**"))
					.permitAll().requestMatchers(new AntPathRequestMatcher("/actuator/health")).permitAll()
					.requestMatchers(new AntPathRequestMatcher("/notebook-ops"),
							new AntPathRequestMatcher("/notebook-ops/**"))
					.permitAll().requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/files/list"))
					.authenticated().requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.GET, "/files/**"))
					.permitAll()
					.requestMatchers(AntPathRequestMatcher.antMatcher(HttpMethod.POST, "/binary-repository"),
							AntPathRequestMatcher.antMatcher(HttpMethod.POST, "/binary-repository/**"))
					.authenticated()
					.requestMatchers(new AntPathRequestMatcher("/binary-repository"),
							new AntPathRequestMatcher("/binary-repository/**"))
					.permitAll().requestMatchers(new AntPathRequestMatcher("/admin")).hasAnyRole("ADMINISTRATOR")
					.requestMatchers(new AntPathRequestMatcher("/admin/**")).hasAnyRole("ADMINISTRATOR").anyRequest()
					.authenticated();
			;
		});

		if (!oauthLogin) {
			http.formLogin(f -> {
				f.successHandler(successHandler).failureHandler(failureHandler).permitAll();
			});
		}

		http.logout(l -> {
			l.logoutSuccessHandler(logoutSuccessHandler).permitAll();
		});

		http.sessionManagement(sm -> {
			sm.sessionFixation().none().invalidSessionUrl("/").maximumSessions(maxSessionsPerUser).expiredUrl("/")
					.maxSessionsPreventsLogin(false).sessionRegistry(sessionRegistry());
		});
		http.exceptionHandling(eh -> {
			eh.accessDeniedHandler(accessDeniedHandler).authenticationEntryPoint(authenticationEntryPoint);
		});

		http.addFilterBefore(new BearerTokenFilter(), AnonymousAuthenticationFilter.class)
				.addFilterBefore(new XOpAPIKeyFilter(), AnonymousAuthenticationFilter.class)
				.addFilterBefore(new MicrosoftTeamsTokenFilter(), AnonymousAuthenticationFilter.class);
//		if (x509Enabled) {
//			http.addFilterBefore(new X509CertFilter(), AnonymousAuthenticationFilter.class);
//		}
		if (oauthLogin) {
			http.oauth2Login(o -> {
				o.userInfoEndpoint(ui -> {
					ui.userService(oauth2UserService);
					ui.userAuthoritiesMapper(grantedAuthoritiesMapper);
				});
				o.successHandler(successHandler);
				o.failureHandler(failureHandler);
			});
		}
		http.authenticationProvider(authenticationProvider);
		http.sessionManagement(s -> {
			s.invalidSessionStrategy(invalidSessionStrategy);
		});

		http.userDetailsService(userDetailsService);
		return http.build();
	}

	@Bean
	public SessionRegistry sessionRegistry() {
		return new SessionRegistryImpl();
	}

}
