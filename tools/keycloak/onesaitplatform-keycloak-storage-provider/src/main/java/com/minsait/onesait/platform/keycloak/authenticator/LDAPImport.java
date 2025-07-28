package com.minsait.onesait.platform.keycloak.authenticator;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import javax.ws.rs.core.Response;

import org.jboss.logging.Logger;
import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.Authenticator;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.keycloak.bean.KeycloakUserAdapter;
import com.minsait.onesait.platform.keycloak.bean.ServiceUtil;
import com.minsait.onesait.platform.keycloak.database.MultitenancyContextHolder;
import com.minsait.onesait.platform.keycloak.model.master.MasterUser;
import com.minsait.onesait.platform.keycloak.model.master.Vertical;
import com.minsait.onesait.platform.keycloak.model.onesait.AppRole;
import com.minsait.onesait.platform.keycloak.model.onesait.Role;
import com.minsait.onesait.platform.keycloak.model.onesait.User;

public class LDAPImport implements Authenticator {

	private static final Logger logger = Logger.getLogger(LDAPImport.class);
	private static final ObjectMapper MAPPER = new ObjectMapper();
	private static final String VERTICAL_PARAM = "vertical";
	private static final String TENANT_PARAM = "tenant";
	public static List<String> AVAILABLE_ROLES = Arrays.asList("ROLE_USER", "ROLE_DEVELOPER", "ROLE_DATAVIEWER",
			"ROLE_DATASCIENTIST");
	private static final String CONFIGURED_FOR_REALM = "onesaitplatform";

	public LDAPImport() {
	}

	@Override
	public void close() {
	}

	@Override
	public void authenticate(AuthenticationFlowContext context) {
		final ServiceUtil serviceUtil = new ServiceUtil(context.getSession());
		final MasterUser masterUser = serviceUtil.getMasterUserByUserIdNoException(context.getUser().getUsername());

		if (!(context.getUser() instanceof KeycloakUserAdapter) && masterUser == null) {
			try {
				logger.infov("User attributes from LDAP are {0}",
						MAPPER.writeValueAsString(context.getUser().getAttributes()));
			} catch (final JsonProcessingException e) {
			}

			List<Vertical> verticals = serviceUtil.getAllVerticals();

			if (!context.getRealm().getId().equals(CONFIGURED_FOR_REALM)) {
				verticals = verticals.stream().filter(v -> v.getName().equals(context.getRealm().getId()))
						.collect(Collectors.toList());
			}

			final Map<String, List<String>> tenantMap = verticals.stream()
					.collect(Collectors.toMap(Vertical::getName, Vertical::getTenantNames));
			final Response challenge = context.form()
					.setAttribute("verticals", verticals.stream().map(v -> v.getName()).collect(Collectors.toList()))
					.setAttribute("tenantMap", tenantMap).createForm("ldap-v-selector.ftl");
			context.challenge(challenge);

		} else if (!(context.getUser() instanceof KeycloakUserAdapter) && masterUser != null) {
			loadAttributes(masterUser, null, context, serviceUtil);
			logger.debug("User will not be imported, already from own database");
			context.success();
		} else {
			context.success();
		}

	}

	@Override
	public void action(AuthenticationFlowContext context) {
		// TO-DO GROUP WHITELIST IMPLEMENTATIOn
		final ServiceUtil serviceUtil = new ServiceUtil(context.getSession());
		try {
			processImportUser(context, serviceUtil);
			context.success();
		} catch (final Exception e) {
			logger.error("Error while importing user", e);
			context.failure(AuthenticationFlowError.INTERNAL_ERROR);
		}

	}

	private void processImportUser(AuthenticationFlowContext context, ServiceUtil serviceUtil) throws Exception {
		final Map<String, String> configMap = context.getAuthenticatorConfig().getConfig();
		final String vertical = context.getHttpRequest().getDecodedFormParameters().getFirst(VERTICAL_PARAM);
		final String tenant = context.getHttpRequest().getDecodedFormParameters().getFirst(TENANT_PARAM);

		final MasterUser user = new MasterUser();
		user.setUserId(context.getUser().getAttributes().get("username").get(0));
		user.setFullName(context.getUser().getAttributes().get("firstName").get(0)
				+ context.getUser().getAttributes().get("lastName").get(0));
		user.setPassword("K" + UUID.randomUUID().toString().substring(0, 10) + "$");
		user.setActive(true);
		user.setExtraFields(MAPPER.writeValueAsString(context.getUser().getAttributes()));
		String email = null;
		if (context.getUser().getAttributes().get("email") == null
				|| !context.getUser().getAttributes().get("email").get(0).contains("@")) {
			email = context.getUser().getAttributes().get("username") + "@placeholder.com";
		} else {
			email = context.getUser().getAttributes().get("email").get(0);
		}
		user.setEmail(email);
		final User u = getLocalUserFromMaster(user,
				Arrays.asList(configMap.get(LDAPImportFactory.ADMIN_WHITELIST).split(",")),
				configMap.get(LDAPImportFactory.DEFAULT_ROLE));
		if (context.getRealm().getId().equals(CONFIGURED_FOR_REALM)) {
			serviceUtil.createUser(user, u, tenant, vertical);
		} else {
			serviceUtil.createUser(user, u, "development_" + context.getRealm().getId(), context.getRealm().getId());
		}
		loadAttributes(user, u, context, serviceUtil);

	}

	@Override
	public boolean requiresUser() {
		return true;
	}

	@Override
	public boolean configuredFor(KeycloakSession session, RealmModel realm, UserModel user) {
		return true;
	}

	@Override
	public void setRequiredActions(KeycloakSession session, RealmModel realm, UserModel user) {
	}

	private User getLocalUserFromMaster(MasterUser user, List<String> adminWhitelist, String defaultRole) {
		logger.infov("Adminwhitelist is {0}", String.join(",", adminWhitelist));
		logger.infov("User id is {0}", user.getUserId());
		final User localUser = new User();
		localUser.setUserId(user.getUserId());
		localUser.setPassword(user.getPassword());
		localUser.setEmail(user.getEmail());
		localUser.setFullName(user.getFullName());
		final Role role = new Role();
		if (adminWhitelist.contains(user.getUserId())) {
			role.setId(Role.Type.ROLE_ADMINISTRATOR.name());
		} else {
			if (defaultRole != null && !"".equals(defaultRole)) {
				if (AVAILABLE_ROLES.contains(defaultRole)) {
					role.setId(defaultRole);
				} else {
					role.setId(Role.Type.ROLE_USER.name());
				}
			} else {
				role.setId(Role.Type.ROLE_USER.name());
			}
		}
		localUser.setRole(role);
		return localUser;
	}

	private void loadAttributes(MasterUser masterUser, User user, AuthenticationFlowContext context,
			ServiceUtil serviceUtil) {
		if (!context.getRealm().getId().equals(CONFIGURED_FOR_REALM)) {
			MultitenancyContextHolder.setVertical(context.getRealm().getId());
			if (user == null) {
				user = serviceUtil.getUserByUserIdNoException(masterUser.getUserId());
				if (user == null) {
					if (masterUser.getTenant().getVerticals().stream()
							.anyMatch(v -> v.getName().equals(context.getRealm().getId()))) {
						serviceUtil.replicate(masterUser.getUserId(), context.getRealm().getId(),
								masterUser.getTenant());
						MultitenancyContextHolder.setVertical(context.getRealm().getId());
						user = serviceUtil.getUserByUserIdNoException(masterUser.getUserId());
					}
				}
			}
			context.getUser().setAttribute("vertical", Arrays.asList(context.getRealm().getId()));
			context.getUser().setAttribute("role", Arrays.asList(user.getRole().getId()));
			String clientId = CONFIGURED_FOR_REALM;
			if (context.getSession() != null && context.getSession().getContext() != null
					&& context.getSession().getContext().getClient() != null) {
				clientId = context.getSession().getContext().getClient().getClientId();
			}
			try {
				if (clientId.equals(CONFIGURED_FOR_REALM)) {
					context.getUser().setAttribute("apps", Arrays.asList());
					context.getUser().setAttribute("authorities",
							Arrays.asList(MAPPER.writeValueAsString(Arrays.asList(user.getRole().getId()))));
				} else {
					final List<AppRole> dbRoles = serviceUtil.getAppRoles(user.getUserId(), clientId);
					context.getUser().setAttribute("apps",
							Arrays.asList(MAPPER.writeValueAsString(serviceUtil.getChildRoles(dbRoles))));
					context.getUser().setAttribute("authorities", Arrays.asList(MAPPER
							.writeValueAsString(dbRoles.stream().map(r -> r.getName()).collect(Collectors.toList()))));
				}

			} catch (final JsonProcessingException e) {
				logger.error("Error while setting attributes", e);
			}

		} else {
			context.getAuthenticationSession().setAuthNote("completeClaims", "true");
		}

		context.getUser().setAttribute("tenant", Arrays.asList(masterUser.getTenant().getName()));
		context.getUser().setAttribute("name", Arrays.asList(masterUser.getUserId()));
		context.getUser().setAttribute("preferred_username", Arrays.asList(masterUser.getUserId()));

		try {
			context.getUser().setAttribute("verticals", Arrays.asList(MAPPER.writeValueAsString(masterUser.getTenant()
					.getVerticals().stream().map(Vertical::getName).collect(Collectors.toList()))));

		} catch (final JsonProcessingException e) {
			logger.error("Error while setting attributes", e);
		}

	}
}
