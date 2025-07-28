package com.minsait.onesait.platform.keycloak.authenticator;

import static java.util.Arrays.asList;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.CANONICAL_DN;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.CERTIFICATE_EXTENDED_KEY_USAGE;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.CERTIFICATE_KEY_USAGE;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.CONFIRMATION_PAGE_DISALLOWED;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.CRL_RELATIVE_PATH;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.CUSTOM_ATTRIBUTE_NAME;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.DEFAULT_ATTRIBUTE_NAME;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.ENABLE_CRL;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.ENABLE_CRLDP;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.ENABLE_OCSP;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.MAPPING_SOURCE_CERT_CERTIFICATE_PEM;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.MAPPING_SOURCE_CERT_ISSUERDN;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.MAPPING_SOURCE_CERT_SERIALNUMBER;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.MAPPING_SOURCE_CERT_SERIALNUMBER_ISSUERDN;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.MAPPING_SOURCE_CERT_SHA256_THUMBPRINT;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.MAPPING_SOURCE_CERT_SUBJECTALTNAME_EMAIL;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.MAPPING_SOURCE_CERT_SUBJECTALTNAME_OTHERNAME;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.MAPPING_SOURCE_CERT_SUBJECTDN;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.MAPPING_SOURCE_CERT_SUBJECTDN_CN;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.MAPPING_SOURCE_CERT_SUBJECTDN_EMAIL;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.MAPPING_SOURCE_SELECTION;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.OCSPRESPONDER_CERTIFICATE;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.OCSPRESPONDER_URI;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.REGULAR_EXPRESSION;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.SERIALNUMBER_HEX;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.TIMESTAMP_VALIDATION;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.USERNAME_EMAIL_MAPPER;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.USER_ATTRIBUTE_MAPPER;
import static org.keycloak.authentication.authenticators.x509.AbstractX509ClientCertificateAuthenticator.USER_MAPPER_SELECTION;
import static org.keycloak.provider.ProviderConfigProperty.BOOLEAN_TYPE;
import static org.keycloak.provider.ProviderConfigProperty.MULTIVALUED_STRING_TYPE;
import static org.keycloak.provider.ProviderConfigProperty.STRING_TYPE;
import static org.keycloak.provider.ProviderConfigProperty.TEXT_TYPE;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

import org.keycloak.Config.Scope;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.AuthenticatorFactory;
import org.keycloak.models.AuthenticationExecutionModel.Requirement;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.provider.ProviderConfigProperty;
import org.keycloak.services.ServicesLogger;

public class X509AuthenticatorFactory implements AuthenticatorFactory {

	public static final String IMPORT_USER = "import_user";
	public static final String DEFAULT_ROLE_VALUE = "ROLE_DEVELOPER";
	public static final String REGEX_SEPARATOR = ";;";
	public static final String EMAIL = "email";
	public static final String EMAIL_SUFFIX = "email_suffix";
	public static final String FULL_NAME = "full_name";
	public static final String IMPORT_DN_AS_EXTRAFIELDS = "import_dn_as_extrafields";
	public static final String ADMIN_WHITELIST = "admin_whitelist";
	public static final String DEFAULT_ROLE = "default_role";
	public static final String DEFAULT_PASS_WORD = "PassW0rd!!?";
	public static X509Authenticator SINGLETON;
	public static final String PROVIDER_ID = "auth-x509-onesaitplatform";
	static final String DEFAULT_MATCH_ALL_EXPRESSION = "(.*?)(?:$)";

	protected static ServicesLogger logger = ServicesLogger.LOGGER;

	private static final String[] mappingSources = { MAPPING_SOURCE_CERT_SUBJECTDN, MAPPING_SOURCE_CERT_SUBJECTDN_EMAIL,
			MAPPING_SOURCE_CERT_SUBJECTALTNAME_EMAIL, MAPPING_SOURCE_CERT_SUBJECTALTNAME_OTHERNAME,
			MAPPING_SOURCE_CERT_SUBJECTDN_CN, MAPPING_SOURCE_CERT_ISSUERDN, MAPPING_SOURCE_CERT_SERIALNUMBER,
			MAPPING_SOURCE_CERT_SERIALNUMBER_ISSUERDN, MAPPING_SOURCE_CERT_SHA256_THUMBPRINT,
			MAPPING_SOURCE_CERT_CERTIFICATE_PEM };

	private static final String[] userModelMappers = { USER_ATTRIBUTE_MAPPER, USERNAME_EMAIL_MAPPER };

	protected static final List<ProviderConfigProperty> configProperties;
	static {
		final List<String> mappingSourceTypes = new LinkedList<>();
		Collections.addAll(mappingSourceTypes, mappingSources);
		final ProviderConfigProperty mappingMethodList = new ProviderConfigProperty();
		mappingMethodList.setType(ProviderConfigProperty.LIST_TYPE);
		mappingMethodList.setName(MAPPING_SOURCE_SELECTION);
		mappingMethodList.setLabel("User Identity Source");
		mappingMethodList.setHelpText(
				"Choose how to extract user identity from X509 certificate or the certificate fields. For example, SubjectDN will match the custom regular expression specified below to the value of certificate's SubjectDN field.");
		mappingMethodList.setDefaultValue(mappingSources[0]);
		mappingMethodList.setOptions(mappingSourceTypes);

		final ProviderConfigProperty email = new ProviderConfigProperty();
		email.setName(EMAIL);
		email.setLabel(EMAIL);
		email.setType(ProviderConfigProperty.STRING_TYPE);
		email.setHelpText("RegeEx for email from DN");

		final ProviderConfigProperty fullName = new ProviderConfigProperty();
		fullName.setName(FULL_NAME);
		fullName.setLabel("Full user name");
		fullName.setType(ProviderConfigProperty.STRING_TYPE);
		fullName.setHelpText("RegeEx for full name from DN. Multiple RegEx separated by double character ';;'");

		final ProviderConfigProperty emailSuffix = new ProviderConfigProperty();
		emailSuffix.setName(EMAIL_SUFFIX);
		emailSuffix.setLabel("Email suffix");
		emailSuffix.setType(ProviderConfigProperty.STRING_TYPE);
		emailSuffix.setDefaultValue("minsait.com");
		emailSuffix.setHelpText("Email suffix if no RegEx is set to extract the user's email");

		final ProviderConfigProperty dnToExtraFields = new ProviderConfigProperty();
		dnToExtraFields.setName(IMPORT_DN_AS_EXTRAFIELDS);
		dnToExtraFields.setLabel("Import DN as extrafields");
		dnToExtraFields.setType(ProviderConfigProperty.BOOLEAN_TYPE);
		dnToExtraFields.setDefaultValue(Boolean.toString(true));
		dnToExtraFields.setHelpText("RegeEx for full name from DN");

		final ProviderConfigProperty adminWhiteList = new ProviderConfigProperty();
		adminWhiteList.setName(ADMIN_WHITELIST);
		adminWhiteList.setLabel("Administrators whitelist");
		adminWhiteList.setType(ProviderConfigProperty.STRING_TYPE);
		adminWhiteList.setHelpText("List of users separated by commas that will be granted ROLE_ADMINISTRATOR");

		final ProviderConfigProperty defaultRole = new ProviderConfigProperty();
		defaultRole.setName(DEFAULT_ROLE);
		defaultRole.setLabel("Default import Role");
		defaultRole.setType(ProviderConfigProperty.STRING_TYPE);
		defaultRole.setDefaultValue(DEFAULT_ROLE_VALUE);
		defaultRole.setHelpText(
				"Sets the default role for imported users (non whitelisted admins). Available roles are: ROLE_USER, ROLE_DEVELOPER, ROLE_DATAVIEWER, ROLE_DATASCIENTIST");

		final ProviderConfigProperty importUser = new ProviderConfigProperty();
		importUser.setType(BOOLEAN_TYPE);
		importUser.setName(IMPORT_USER);
		importUser.setLabel("Import User after first log in");
		importUser.setDefaultValue(Boolean.toString(true));
		importUser.setHelpText("Import User after first log in");

		final ProviderConfigProperty canonicalDn = new ProviderConfigProperty();
		canonicalDn.setType(BOOLEAN_TYPE);
		canonicalDn.setName(CANONICAL_DN);
		canonicalDn.setLabel("Canonical DN representation enabled");
		canonicalDn.setDefaultValue(Boolean.toString(false));
		canonicalDn.setHelpText(
				"Use the canonical format to determine the distinguished name. This option is relevant for authenticators using a distinguished name.");

		final ProviderConfigProperty serialnumberHex = new ProviderConfigProperty();
		serialnumberHex.setType(BOOLEAN_TYPE);
		serialnumberHex.setName(SERIALNUMBER_HEX);
		serialnumberHex.setLabel("Enable Serial Number hexadecimal representation");
		serialnumberHex.setDefaultValue(Boolean.toString(false));
		serialnumberHex.setHelpText(
				"Use the hex representation of the serial number. This option is relevant for authenticators using serial number.");

		final ProviderConfigProperty regExp = new ProviderConfigProperty();
		regExp.setType(STRING_TYPE);
		regExp.setName(REGULAR_EXPRESSION);
		regExp.setLabel("User ID");
		regExp.setDefaultValue(DEFAULT_MATCH_ALL_EXPRESSION);
		regExp.setHelpText(
				"The regular expression to extract a user identity. The expression must contain a single group. For example, 'uniqueId=(.*?)(?:,|$)' will match 'uniqueId=somebody@company.org, CN=somebody' and give somebody@company.org");

		final List<String> mapperTypes = new LinkedList<>();
		Collections.addAll(mapperTypes, userModelMappers);

		final ProviderConfigProperty userMapperList = new ProviderConfigProperty();
		userMapperList.setType(ProviderConfigProperty.LIST_TYPE);
		userMapperList.setName(USER_MAPPER_SELECTION);
		userMapperList.setHelpText("Choose how to map extracted user identities to users");
		userMapperList.setLabel("User mapping method");
		userMapperList.setDefaultValue(userModelMappers[0]);
		userMapperList.setOptions(mapperTypes);

		final ProviderConfigProperty attributeOrPropertyValue = new ProviderConfigProperty();
		attributeOrPropertyValue.setType(MULTIVALUED_STRING_TYPE);
		attributeOrPropertyValue.setName(CUSTOM_ATTRIBUTE_NAME);
		attributeOrPropertyValue.setDefaultValue(DEFAULT_ATTRIBUTE_NAME);
		attributeOrPropertyValue.setLabel("A name of user attribute");
		attributeOrPropertyValue.setHelpText(
				"A name of user attribute to map the extracted user identity to existing user. The name must be a valid, existing user attribute if User Mapping Method is set to Custom Attribute Mapper. "
						+ "Multiple values are relevant when attribute mapping is related to multiple values, e.g. 'Certificate Serial Number and IssuerDN'");

		final ProviderConfigProperty timestampValidationValue = new ProviderConfigProperty();
		timestampValidationValue.setType(BOOLEAN_TYPE);
		timestampValidationValue.setName(TIMESTAMP_VALIDATION);
		timestampValidationValue.setLabel("Check certificate validity");
		timestampValidationValue.setDefaultValue(Boolean.toString(true));
		timestampValidationValue.setHelpText(
				"Will verify that the certificate has not expired yet and is already valid by checking the attributes 'notBefore' and 'notAfter'.");

		final ProviderConfigProperty crlCheckingEnabled = new ProviderConfigProperty();
		crlCheckingEnabled.setType(BOOLEAN_TYPE);
		crlCheckingEnabled.setName(ENABLE_CRL);
		crlCheckingEnabled.setHelpText("Enable Certificate Revocation Checking using CRL");
		crlCheckingEnabled.setLabel("CRL Checking Enabled");

		final ProviderConfigProperty crlDPEnabled = new ProviderConfigProperty();
		crlDPEnabled.setType(BOOLEAN_TYPE);
		crlDPEnabled.setName(ENABLE_CRLDP);
		crlDPEnabled.setDefaultValue(Boolean.toString(false));
		crlDPEnabled.setLabel("Enable CRL Distribution Point to check certificate revocation status");
		crlDPEnabled.setHelpText(
				"CRL Distribution Point is a starting point for CRL. If this is ON, then CRL checking will be done based on the CRL distribution points included"
						+ " in the checked certificates. CDP is optional, but most PKI authorities include CDP in their certificates.");

		final ProviderConfigProperty cRLRelativePath = new ProviderConfigProperty();
		cRLRelativePath.setType(MULTIVALUED_STRING_TYPE);
		cRLRelativePath.setName(CRL_RELATIVE_PATH);
		cRLRelativePath.setDefaultValue("crl.pem");
		cRLRelativePath.setLabel("CRL Path");
		cRLRelativePath.setHelpText(
				"Applied just if CRL checking is ON and CRL Distribution point is OFF. It contains the URL (typically 'http' or 'ldap') "
						+ "where the CRL is available. Alternatively it can contain the path to a CRL file that contains a list of revoked certificates. Paths are assumed to be relative to $jboss.server.config.dir. "
						+ "Multiple CRLs can be included, however it can affect performance as the certificate will be checked against all listed CRLs.");

		final ProviderConfigProperty oCspCheckingEnabled = new ProviderConfigProperty();
		oCspCheckingEnabled.setType(BOOLEAN_TYPE);
		oCspCheckingEnabled.setName(ENABLE_OCSP);
		oCspCheckingEnabled.setHelpText("Enable Certificate Revocation Checking using OCSP");
		oCspCheckingEnabled.setLabel("OCSP Checking Enabled");

		final ProviderConfigProperty ocspResponderUri = new ProviderConfigProperty();
		ocspResponderUri.setType(STRING_TYPE);
		ocspResponderUri.setName(OCSPRESPONDER_URI);
		ocspResponderUri.setLabel("OCSP Responder Uri");
		ocspResponderUri.setHelpText("Clients use OCSP Responder Uri to check certificate revocation status.");

		final ProviderConfigProperty ocspResponderCert = new ProviderConfigProperty();
		ocspResponderCert.setType(TEXT_TYPE);
		ocspResponderCert.setName(OCSPRESPONDER_CERTIFICATE);
		ocspResponderCert.setLabel("OCSP Responder Certificate");
		ocspResponderCert.setHelpText(
				"Optional certificate used by the responder to sign the responses. The certificate should be in PEM format without BEGIN and END tags. It is only used if the OCSP Responder URI is set. By default, the certificate of the OCSP responder is that of the issuer of the certificate being validated or one with the OCSPSigning extension and also issued by the same CA. This option identifies the certificate of the OCSP responder when the defaults do not apply.");

		final ProviderConfigProperty keyUsage = new ProviderConfigProperty();
		keyUsage.setType(STRING_TYPE);
		keyUsage.setName(CERTIFICATE_KEY_USAGE);
		keyUsage.setLabel("Validate Key Usage");
		keyUsage.setHelpText(
				"Validates that the purpose of the key contained in the certificate (encipherment, signature, etc.) matches its intended purpose. Leaving the field blank will disable Key Usage validation. For example, 'digitalSignature, keyEncipherment' will check if the digitalSignature and keyEncipherment bits (bit 0 and bit 2 respectively) are set in certificate's X509 Key Usage extension. See RFC 5280 for a detailed definition of X509 Key Usage extension.");

		final ProviderConfigProperty extendedKeyUsage = new ProviderConfigProperty();
		extendedKeyUsage.setType(STRING_TYPE);
		extendedKeyUsage.setName(CERTIFICATE_EXTENDED_KEY_USAGE);
		extendedKeyUsage.setLabel("Validate Extended Key Usage");
		extendedKeyUsage.setHelpText(
				"Validates the extended purposes of the certificate's key using certificate's Extended Key Usage extension. Leaving the field blank will disable Extended Key Usage validation. See RFC 5280 for a detailed definition of X509 Extended Key Usage extension.");

		final ProviderConfigProperty identityConfirmationPageDisallowed = new ProviderConfigProperty();
		identityConfirmationPageDisallowed.setType(BOOLEAN_TYPE);
		identityConfirmationPageDisallowed.setName(CONFIRMATION_PAGE_DISALLOWED);
		identityConfirmationPageDisallowed.setLabel("Bypass identity confirmation");
		identityConfirmationPageDisallowed.setHelpText(
				"By default, the users are prompted to confirm their identity extracted from X509 client certificate. The identity confirmation prompt is skipped if the option is switched on.");

		configProperties = asList(importUser, mappingMethodList, regExp, email, emailSuffix, fullName, dnToExtraFields,
				adminWhiteList, defaultRole, canonicalDn, serialnumberHex, userMapperList, attributeOrPropertyValue,
				timestampValidationValue, crlCheckingEnabled, crlDPEnabled, cRLRelativePath, oCspCheckingEnabled,
				ocspResponderUri, ocspResponderCert, keyUsage, extendedKeyUsage, identityConfirmationPageDisallowed);
	}

	@Override
	public Authenticator create(KeycloakSession session) {
		if (SINGLETON == null) {
			SINGLETON = new X509Authenticator();
		}
		return SINGLETON;
	}

	@Override
	public void init(Scope config) {
	}

	@Override
	public void postInit(KeycloakSessionFactory factory) {
	}

	@Override
	public void close() {

	}

	@Override
	public String getId() {
		return PROVIDER_ID;
	}

	@Override
	public String getDisplayType() {
		return "X509 onesait platform";
	}

	@Override
	public String getReferenceCategory() {
		return null;
	}

	@Override
	public boolean isConfigurable() {
		return true;
	}

	@Override
	public Requirement[] getRequirementChoices() {
		return REQUIREMENT_CHOICES;
	}

	@Override
	public boolean isUserSetupAllowed() {
		return false;
	}

	@Override
	public String getHelpText() {
		return "Onesaitplatform Validates username and password from X509 client certificate received as a part of mutual SSL handshake.";
	}

	@Override
	public List<ProviderConfigProperty> getConfigProperties() {
		return configProperties;
	}

}
