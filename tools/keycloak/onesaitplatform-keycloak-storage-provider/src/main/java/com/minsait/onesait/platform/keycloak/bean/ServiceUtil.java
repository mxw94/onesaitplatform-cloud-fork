package com.minsait.onesait.platform.keycloak.bean;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import javax.ejb.Local;
import javax.ejb.Singleton;
import javax.ejb.TransactionManagement;
import javax.ejb.TransactionManagementType;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import javax.transaction.HeuristicMixedException;
import javax.transaction.HeuristicRollbackException;
import javax.transaction.NotSupportedException;
import javax.transaction.RollbackException;
import javax.transaction.SystemException;

import org.jboss.logging.Logger;
import org.keycloak.connections.jpa.JpaConnectionProvider;
import org.keycloak.models.KeycloakSession;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.minsait.onesait.platform.keycloak.database.MultitenancyContextHolder;
import com.minsait.onesait.platform.keycloak.model.master.MasterUser;
import com.minsait.onesait.platform.keycloak.model.master.Tenant;
import com.minsait.onesait.platform.keycloak.model.master.Vertical;
import com.minsait.onesait.platform.keycloak.model.onesait.App;
import com.minsait.onesait.platform.keycloak.model.onesait.AppRole;
import com.minsait.onesait.platform.keycloak.model.onesait.AppUser;
import com.minsait.onesait.platform.keycloak.model.onesait.User;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@Singleton
@Local(ServiceUtil.class)
@TransactionManagement(TransactionManagementType.BEAN)
public class ServiceUtil {

	private static final String REGEX_REALM = ".*\\/realms\\/([a-z-_]+).*";
	private static final Pattern PATTERN_REALM = Pattern.compile(REGEX_REALM);
	private static final String DEFAULT_TENANT = "development_onesaitplatform";
	private static final String BEARER_PREFIX = "bearer ";
	private static final String API_KEY = System.getenv("API_KEY");

	@PersistenceContext(unitName = "master")
	protected EntityManager masterEM;
	private static final Logger logger = Logger.getLogger(ServiceUtil.class);

	private final KeycloakSession session;

	private final OkHttpClient client = new OkHttpClient();

	public ServiceUtil(KeycloakSession session) {
		this.session = session;
		masterEM = session.getProvider(JpaConnectionProvider.class, "master").getEntityManager();

	}

	public List<Vertical> getAllVerticals() {
		final TypedQuery<Vertical> query = masterEM.createNamedQuery("findAllVerticals", Vertical.class);
		return query.getResultList();
	}

	public List<AppRole> getAppRoles(String userId, String clientId) {
		final TypedQuery<AppUser> query = session.getProvider(JpaConnectionProvider.class, "onesaitplatform")
				.getEntityManager().createNamedQuery("findAppUserListByUserAndIdentification", AppUser.class);
		query.setParameter("user", userId);
		query.setParameter("id", clientId);
		final List<AppUser> roles = query.getResultList();
		return roles.stream().map(AppUser::getRole).collect(Collectors.toList());
	}

	public Map<String, Set<String>> getChildRoles(List<AppRole> roles) {

		final Map<String, Set<String>> retorno = new HashMap<>();
		roles.forEach((AppRole role) -> retorno.putAll(getChildRoles(role, retorno)));

		return retorno;
	}

	public Map<String, Set<String>> getChildRoles(AppRole role, Map<String, Set<String>> relationshipMap) {
		final Map<String, Set<String>> retorno = new HashMap<>();
		final TypedQuery<AppRole> query = session.getProvider(JpaConnectionProvider.class, "onesaitplatform")
				.getEntityManager().createNamedQuery("findChildAppRoleListById", AppRole.class);
		query.setParameter("id", role.getId());
		final List<AppRole> childs = query.getResultList();
		childs.forEach(childRole -> {
			final String appId = childRole.getApp().getIdentification();
			if (!retorno.containsKey(appId) && relationshipMap.containsKey(appId)) {
				retorno.put(appId, relationshipMap.get(appId));
			} else if (retorno.containsKey(appId) && relationshipMap.containsKey(appId)) {
				retorno.put(appId, Stream.of(relationshipMap.get(appId), retorno.get(appId)).flatMap(Collection::stream)
						.collect(Collectors.toSet()));

			} else if (!retorno.containsKey(appId) && !relationshipMap.containsKey(appId)) {
				retorno.put(appId, new HashSet<>());
			}

			retorno.get(appId).add(childRole.getName());
		});

		return retorno;
	}

	public User getUserByUserId(String userId) {
		try {
			final TypedQuery<User> query = session.getProvider(JpaConnectionProvider.class, "onesaitplatform")
					.getEntityManager().createNamedQuery("findByUserId", User.class);
			query.setParameter("userId", userId);
			return query.getSingleResult();
		} catch (final Exception e) {
			throw new RuntimeException("User not found in vertical");
		}
	}

	public User getUserByUserIdNoException(String userId) {
		try {
			final TypedQuery<User> query = session.getProvider(JpaConnectionProvider.class, "onesaitplatform")
					.getEntityManager().createNamedQuery("findByUserId", User.class);
			query.setParameter("userId", userId);
			return query.getSingleResult();
		} catch (final Exception e) {
			return null;
		}
	}

	public void addUserToRealm(String userId, String clientId, String role) {
		try {
			if (getAppRoles(userId, clientId).isEmpty()) {

				final TypedQuery<App> query = session.getProvider(JpaConnectionProvider.class, "onesaitplatform")
						.getEntityManager().createNamedQuery("findAppByIdentification", App.class);
				query.setParameter("identification", clientId);
				final App app = query.getSingleResult();

				final List<AppRole> appRoles = new ArrayList<>(app.getAppRoles());
				final AppRole appRole = appRoles.stream().filter(r -> r.getName().equals(role)).findFirst().get();
				final int index = appRoles.indexOf(appRole);

				final AppUser appUser = new AppUser();
				appUser.setUser(getUserByUserId(userId));
				appUser.setRole(appRole);
				appUser.setCreatedAt(new Date());
				appUser.setUpdatedAt(new Date());

				appRole.getAppUsers().add(appUser);

				appRoles.set(index, appRole);

				// TO-DO move to REST API
				session.getProvider(JpaConnectionProvider.class, "onesaitplatform").getEntityManager().merge(app);

			} else {
				logger.infov("User {0} already exists in realm {1}", userId, clientId);
			}

		} catch (final Exception e) {
			throw new RuntimeException("User not added to realm. Error: " + e);
		}
	}

	public MasterUser getMasterUserByUserIdNoException(String userId) {
		try {
			final TypedQuery<MasterUser> query = masterEM.createNamedQuery("getUserByUsername", MasterUser.class);
			query.setParameter("username", userId);
			return query.getSingleResult();
		} catch (final Exception e) {
			return null;
		}
	}

	public String extractVerticalFromHeader(String header) throws IOException {
		if (header.toLowerCase().startsWith(BEARER_PREFIX)) {
			return extractVerticalFromJWT(header.substring(BEARER_PREFIX.length()).trim());
		}
		return "onesaitplatform";
	}

	public String extractVerticalFromJWT(String token) throws IOException {
		final String[] jwtSegments = token.split("\\.");
		final String jwtBody = jwtSegments[1];
		final String parsedBody = new String(Base64.getDecoder().decode(jwtBody));
		final ObjectMapper mapper = new ObjectMapper();
		JsonNode jsonBody = mapper.createObjectNode();
		jsonBody = mapper.readValue(parsedBody, JsonNode.class);
		if (!jsonBody.path("vertical").isMissingNode()) {
			return jsonBody.path("vertical").asText();
		} else if (!jsonBody.path("iss").isMissingNode()) {
			final String issuer = jsonBody.get("iss").asText();
			final Matcher matcher = PATTERN_REALM.matcher(issuer);
			String realm = "onesaitplatform";
			if (matcher.find()) {
				realm = matcher.group(1);
			}
			return realm;
		}
		return "onesaitplatform";
	}

	public void replicate(String userId, String vertical, Tenant tenant) {
		User user = null;
		MultitenancyContextHolder.setVertical(vertical);
		try {
			user = getUserByUserId(userId);
		} catch (final Exception e) {
			// NO-OP
		}
		if (user == null) {
			final String url = "http://controlpanelservice:18000/controlpanel/api/multitenant/users/" + userId
					+ "/replicate?vertical=" + vertical + "&tenant=" + tenant.getName();

			final Request request = new Request.Builder().url(url).post(RequestBody.create("", null))
					.header("X-OP-APIKey", API_KEY).build();
			try {
				final Response response = client.newCall(request).execute();
				response.body().string();
			} catch (final Exception e) {
				logger.errorv("Error on request replicate {0}", e.getMessage(), e);
			}
		}
	}

	public void createUser(User user) throws NotSupportedException, SystemException, SecurityException,
			IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException {
		if (getUserByUserIdNoException(user.getUserId()) == null) {
			// TO-DO move to REST API
			session.getProvider(JpaConnectionProvider.class, "onesaitplatform").getEntityManager().persist(user);
			createUserToken(user.getUserId());
		}
	}

	public void updateUser(User user) throws NotSupportedException, SystemException, SecurityException,
			IllegalStateException, RollbackException, HeuristicMixedException, HeuristicRollbackException {
		// TO-DO move to REST API
		session.getProvider(JpaConnectionProvider.class, "onesaitplatform").getEntityManager().merge(user);

	}

	public void createUser(MasterUser user, User localUser)
			throws NotSupportedException, SystemException, SecurityException, IllegalStateException, RollbackException,
			HeuristicMixedException, HeuristicRollbackException {
		if (getMasterUserByUserIdNoException(user.getUserId()) == null) {
			// TO-DO MOVE API REST
			final Date date = new Date();
			user.setCreatedAt(date);
			user.setUpdatedAt(date);
			localUser.setCreatedAt(date);
			localUser.setUpdatedAt(date);
			final TypedQuery<Tenant> query = masterEM.createNamedQuery("getByTenantName", Tenant.class);
			query.setParameter("name", DEFAULT_TENANT);
			final Tenant tenant = query.getSingleResult();
			user.setTenant(tenant);
			masterEM.persist(user);
			createUser(localUser);
			createUserToken(user.getUserId());

		}
	}

	public void createUser(MasterUser user, User localUser, String tenantName, String vertical)
			throws NotSupportedException, SystemException, SecurityException, IllegalStateException, RollbackException,
			HeuristicMixedException, HeuristicRollbackException {
		if (getMasterUserByUserIdNoException(user.getUserId()) == null) {
			// TO-DO MOVE TO API REST
			MultitenancyContextHolder.setVertical(vertical);
			final Date date = new Date();
			user.setCreatedAt(date);
			user.setUpdatedAt(date);
			localUser.setCreatedAt(date);
			localUser.setUpdatedAt(date);
			final TypedQuery<Tenant> query = masterEM.createNamedQuery("getByTenantName", Tenant.class);
			query.setParameter("name", tenantName);
			final Tenant tenant = query.getSingleResult();
			user.setTenant(tenant);
			masterEM.persist(user);
			createUser(localUser);
			createUserToken(user.getUserId());

		}
	}

	public void updateUser(MasterUser user, User localUser)
			throws NotSupportedException, SystemException, SecurityException, IllegalStateException, RollbackException,
			HeuristicMixedException, HeuristicRollbackException {
		final Date date = new Date();
		user.setUpdatedAt(date);
		masterEM.merge(user);
		updateUser(localUser);

	}

	public void setLastUpdateDate(String username) {
		final MasterUser mUser = getMasterUserByUserIdNoException(username);
//		final User user = getUserByUserIdNoException(username);
		if (mUser != null /* && user != null */) {
			mUser.setUpdatedAt(new Date());
			mUser.setLastLogin(new Date());
//			user.setUpdatedAt(new Date());
			masterEM.merge(mUser);
//			session.getProvider(JpaConnectionProvider.class, "onesaitplatform").getEntityManager().merge(user);
		}
	}

	public Long count(String userId) {
		final TypedQuery<Long> query = masterEM.createNamedQuery("countByName", Long.class);
		query.setParameter("username", userId);
		return query.getSingleResult();
	}

	public void createUserToken(String username) {
		try {
			final RequestBody body = RequestBody.create(new ObjectMapper().writeValueAsString("{}"),
					MediaType.parse("application/json"));
			final Request request = new Request.Builder()
					.url(System.getenv("CONTROLPANEL_URL") + "/controlpanel/api/apis/api/token/" + username).post(body)
					.header("X-OP-APIKey", API_KEY).build();
			final Response response = client.newCall(request).execute();
			response.body().string();
			logger.info(response);
		} catch (final Exception e) {
			logger.errorv("Could not create api token for user {0}, message {1}", username, e.getMessage(), e);
		}
	}
}
