package com.minsait.onesait.platform.keycloak.audit.model;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.UUID;

import org.keycloak.events.Event;
import org.keycloak.events.EventType;
import org.keycloak.events.admin.AdminEvent;
import org.keycloak.events.admin.OperationType;
import org.keycloak.storage.StorageId;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.ObjectMapper;

@JsonInclude(Include.NON_NULL)
public class OPKeycloakAuditEvent {

	private static final String SYSADMIN = "sysadmin";

	public enum Module {
		IDENTITY_MANAGER
	}

	public enum ResultOperationType {
		ERROR, SUCCESS
	}

	private String type;

	private String resourceType;

	private String operationType;

	private String realmId;

	private String clientId;

	private String sessionId;

	private String ipAddress;

	private String error;

	protected String message;

	protected String id;

	protected long timeStamp;

	protected String formatedTimeStamp;

	protected String user;

	private String vertical;

	private String loggedUser;

	protected Module module;

	protected ResultOperationType resultOperation;

	private boolean adminEvent = false;

	private String path;

	private Map<String, String> details;

	private final ObjectMapper mapper = new ObjectMapper();

	public OPKeycloakAuditEvent(Event event) {
		clientId = event.getClientId();
		error = event.getError();
		if (event.getError() != null) {
			resultOperation = ResultOperationType.ERROR;
		} else {
			resultOperation = ResultOperationType.SUCCESS;
		}
		formatedTimeStamp = getISODateTime(new Date(event.getTime()));
		timeStamp = event.getTime();
		module = Module.IDENTITY_MANAGER;
		type = event.getType().name();
		operationType = event.getType().name();
		realmId = event.getRealmId();
		vertical = event.getRealmId();
		user = SYSADMIN;
		sessionId = event.getSessionId();
		ipAddress = event.getIpAddress();
		try {
			loggedUser = StorageId.externalId(event.getUserId());
		} catch (final Exception e) {
			loggedUser = null;
		}
		id = UUID.randomUUID().toString();
		details = event.getDetails();
		try {
			message = mapper.writeValueAsString(event.getDetails());
		} catch (final Exception e) {
			// NO-OP
		}
	}

	public OPKeycloakAuditEvent(AdminEvent event) {
		clientId = event.getAuthDetails().getClientId();
		adminEvent = true;
		error = event.getError();
		if (event.getError() != null) {
			resultOperation = ResultOperationType.ERROR;
		} else {
			resultOperation = ResultOperationType.SUCCESS;
		}
		formatedTimeStamp = getISODateTime(new Date(event.getTime()));
		timeStamp = event.getTime();
		module = Module.IDENTITY_MANAGER;
		operationType = event.getOperationType().name();
		type = event.getOperationType().name();
		resourceType = event.getResourceTypeAsString();
		realmId = event.getRealmId();
		if ("master".equals(event.getRealmId())) {
			vertical = "onesaitplatform";
		} else {
			vertical = event.getRealmId();
		}
		user = SYSADMIN;
		ipAddress = event.getAuthDetails().getIpAddress();
		loggedUser = StorageId.externalId(event.getAuthDetails().getUserId());
		id = UUID.randomUUID().toString();
		path = event.getResourcePath();
		message = event.getRepresentation();

	}

	public String getPath() {
		return path;
	}

	public void setPath(String path) {
		this.path = path;
	}

	public String getType() {
		return type;
	}

	public void setType(EventType type) {
		this.type = type.name();
	}

	public String getRealmId() {
		return realmId;
	}

	public void setRealmId(String realmId) {
		this.realmId = realmId;
	}

	public String getClientId() {
		return clientId;
	}

	public void setClientId(String clientId) {
		this.clientId = clientId;
	}

	public String getSessionId() {
		return sessionId;
	}

	public void setSessionId(String sessionId) {
		this.sessionId = sessionId;
	}

	public String getIpAddress() {
		return ipAddress;
	}

	public void setIpAddress(String ipAddress) {
		this.ipAddress = ipAddress;
	}

	public String getError() {
		return error;
	}

	public void setError(String error) {
		this.error = error;
	}

	public String getMessage() {
		return message;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public long getTimeStamp() {
		return timeStamp;
	}

	public void setTimeStamp(long timeStamp) {
		this.timeStamp = timeStamp;
	}

	public String getFormatedTimeStamp() {
		return formatedTimeStamp;
	}

	public void setFormatedTimeStamp(String formatedTimeStamp) {
		this.formatedTimeStamp = formatedTimeStamp;
	}

	public String getUser() {
		return user;
	}

	public void setUser(String user) {
		this.user = user;
	}

	public String getVertical() {
		return vertical;
	}

	public void setVertical(String vertical) {
		this.vertical = vertical;
	}

	public String getLoggedUser() {
		return loggedUser;
	}

	public void setLoggedUser(String loggedUser) {
		this.loggedUser = loggedUser;
	}

	public Module getModule() {
		return module;
	}

	public void setModule(Module module) {
		this.module = module;
	}

	public ResultOperationType getResultOperation() {
		return resultOperation;
	}

	public void setResultOperation(ResultOperationType resultOperation) {
		this.resultOperation = resultOperation;
	}

	public String getResourceType() {
		return resourceType;
	}

	public void setResourceType(String resourceType) {
		this.resourceType = resourceType;
	}

	public String getOperationType() {
		return operationType;
	}

	public void setOperationType(OperationType operationType) {
		this.operationType = operationType.name();
	}

	public boolean isAdminEvent() {
		return adminEvent;
	}

	public void setAdminEvent(boolean adminEvent) {
		this.adminEvent = adminEvent;
	}

	public Map<String, String> getDetails() {
		return details;
	}

	public void setDetails(Map<String, String> details) {
		this.details = details;
	}

	public String getISODateTime(Date date) {
		final TimeZone tz = TimeZone.getTimeZone("UTC");
		final DateFormat df = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'");
		df.setTimeZone(tz);
		return df.format(date);
	}
}
