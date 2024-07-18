# REQUIRED CONFIGURATION
VUE_APP_APPLICATION = ${application}
VUE_APP_PROJECT = ${project}
VUE_APP_PLATFORM = ${platform}
VUE_APP_PLATFORM_I18n = ${i18n}
VUE_APP_PLATFORM_CONFIGURATION = ${configuration}
VUE_APP_LOGIN_TYPE = realm
VUE_APP_AUTH_TYPE = KEYCLOAK
VUE_APP_KEYCLOAK_REALMID = ${keycloakrealmid}
VUE_APP_KEYCLOAK_CLIENTID = ${keycloakclientid}
VUE_APP_THEME = ${theme}

# ADDITIONAL CONFIGURATION
VUE_APP_I18N_LOCALE = en
VUE_APP_I18N_FALLBACK_LOCALE = en

# APP ENDPOINTS
VUE_APP_USERINFO = '/controlpanel/api/users'
VUE_APP_USERINFO_REALM = '/controlpanel/api/realms'
VUE_APP_USERINFO_REALM_ELEMENTS = '/controlpanel/api/projects'
VUE_APP_CONFIGURATION = '/controlpanel/api/configurations/'
VUE_APP_USER_AVAILABLE_APPS = '/controlpanel/api/realms/member'
VUE_APP_APPDS = ''
VUE_APP_USERDS = ''