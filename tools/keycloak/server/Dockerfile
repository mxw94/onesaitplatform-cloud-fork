FROM registry.access.redhat.com/ubi9 AS ubi-micro-build
RUN mkdir -p /mnt/rootfs
RUN dnf install --installroot /mnt/rootfs wget unzip --releasever 9 --setopt install_weak_deps=false --nodocs -y && \
    dnf --installroot /mnt/rootfs clean all && \
    rpm --root /mnt/rootfs -e --nodeps setup

FROM quay.io/keycloak/keycloak:21.1.1

COPY --from=ubi-micro-build /mnt/rootfs /

USER root

ADD *.jar /opt/keycloak/providers/onesaitplatform-keycloak-storage-provider.jar
COPY theme/base /opt/keycloak/themes/base
COPY theme/keycloak /opt/keycloak/themes/keycloak
COPY theme/keycloak.v2 /opt/keycloak/themes/keycloak.v2
COPY vertical-choice.ftl /opt/keycloak/themes/base/login/vertical-choice.ftl
COPY keystore.jks /opt/keycloak/conf/keystore.jks
COPY keycloak.conf /opt/keycloak/conf/keycloak.conf
COPY quarkus.properties /opt/keycloak/conf/quarkus.properties
COPY login.css /opt/keycloak/themes/keycloak/login/resources/css/login.css
COPY tile.css /opt/keycloak/themes/keycloak/login/resources/css/tile.css
COPY template.ftl /opt/keycloak/themes/base/login/template.ftl
COPY login.ftl /opt/keycloak/themes/base/login/login.ftl
COPY ldap-v-selector.ftl /opt/keycloak/themes/base/login/ldap-v-selector.ftl
#RUN mkdir -p /opt/keycloak/themes/keycloak/login/resources/font
COPY font /opt/keycloak/themes/keycloak/login/resources/font
COPY theme.properties /opt/keycloak/themes/keycloak/login/theme.properties
COPY IM.png /opt/keycloak/themes/keycloak/login/resources/img/IM.png
COPY bars.svg /opt/keycloak/themes/keycloak/login/resources/img/bars.svg
COPY messages_es.properties /opt/keycloak/themes/base/login/messages/messages_es.properties
COPY docker-entrypoint.sh /opt/keycloak/docker-entrypoint.sh
RUN chmod +x /opt/keycloak/docker-entrypoint.sh
#opentelemetry
COPY agents/opentelemetry-javaagent-1.27.0.jar /usr/local/opentelemetry-javaagent-1.27.0.jar



RUN mkdir -p /var/log/platform-logs
RUN chown -R keycloak:keycloak /var/log/platform-logs
#RUN chown -R keycloak:keycloak /var/log/platform-logs
USER keycloak

ENV KEYCLOAK_ADMIN=admin \
    KEYCLOAK_ADMIN_PASSWORD=admin \
    KC_DB_USERNAME=root \
    KC_DB_PASSWORD=changeIt! \
    KC_DB=mariadb \
    KC_DB_URL=jdbc:mariadb://configdb:3306/keycloak?createDatabaseIfNotExist=true&useSSL=false&characterEncoding=UTF-8&serverTimezone=UTC&autoReconnect=true&useUnicode=true \
    JDBC_MASTER_URL=jdbc:mariadb://configdb:3306/onesaitplatform_master_config?createDatabaseIfNotExist=true&useSSL=false&characterEncoding=UTF-8&serverTimezone=UTC&autoReconnect=true&useUnicode=true \
    JDBC_CONFIG_URL=jdbc:mariadb://configdb:3306/onesaitplatform_config?createDatabaseIfNotExist=true&useSSL=false&characterEncoding=UTF-8&serverTimezone=UTC&autoReconnect=true&useUnicode=true \
    KEYCLOAK_FRONTEND_URL=https://development.onesaitplatform.com/auth \
    ROUTER_URL=http://auditrouter:20002 \
    KC_LOG=console,file \
    KC_CONSOLE_LOG_LEVEL=WARN \
    KC_LOG_LEVEL=INFO,com.minsait:INFO \
    KC_LOG_GELF_HOST=log-centralizer \
    KC_LOG_GELF_PORT=12201 \
    GRAYLOG_APP_NAME=keycloak \
    FORCE_PSSW_CHANGE=false \
    DS_MAX_ACTIVE=100 \
    DS_TENANT_MAX_ACTIVE=10 \
    ENABLE_AUDIT=false \
    API_KEY=e76d3f29ac774e368dd9fb1dccbc25e2 \
    OTEL_JAVAAGENT_ENABLED=false \
  	OTEL_EXPORTER_OTLP_ENDPOINT=http://jaeger-service:4317 \
  	OTEL_SERVICE_NAME=keycloak \
  	OTEL_METRICS_EXPORTER=none \
    JAVA_OPTS_APPEND=-javaagent:/usr/local/opentelemetry-javaagent-1.27.0.jar \
    PASSWORD_PATTERN=(?=^.{10,255}$)((?=.*\\d)|(?=.*\\W+))(?![.\\n])(?=.*[A-Z])(?=.*[a-z])(?=.*[-@#!;_?¿$%^&+=.]).*$ \
    MAX_FAILED_ATTEMPTS=5 \
    CONTROLPANEL_URL=http://controlpanelservice:18000 \
    AUDIT_LOG_FORMAT=%d{yyyy-MM-dd_HH:mm:ss}#%X{clientIp}#%X{username}#usuario#keycloak#login#%s#0000-0000000%n \
    AUDIT_LOG_ENABLE=false \
    AUDIT_LOG_MAX_FILE_SIZE=5M \
    AUDIT_MAX_FILES=300




ENTRYPOINT ["/opt/keycloak/docker-entrypoint.sh"]
