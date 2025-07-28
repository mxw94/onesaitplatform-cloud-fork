FROM onesaitplatform/baseimage:latest-17-319

# metadata
LABEL module.maintainer="onesaitplatform@indra.es" \
	  module.name="onesait-platform-gitlab-manager"	

ADD *-exec.jar app.jar

# Install curl and create onesait user/group
RUN apk --no-cache add curl git && \
	addgroup -S onesait -g 433 && adduser -u 431 -S -g onesait -h /usr/local -s /sbin/nologin onesait && \
	mkdir -p /var/log/platform-logs && \
	mkdir /application && \
	mkdir /application/plugins && \
	chown -R onesait:onesait /application/plugins && \
    chown -R onesait:onesait /var/log/platform-logs && \
    chown -R onesait:onesait /usr/local && \
    chown onesait:onesait app.jar
    
USER onesait
    
EXPOSE 10050


ENV JAVA_OPTS="$JAVA_OPTS -Xms128m -Xmx256m" \
    SERVER_NAME=platform-console.onesaitplatform.com \
	CONTROLPANEL_URL=http://controlpanelservice:18000/controlpanel \
	SERVERLESS_URL=http://serverless-manager:8086/serverless-manager \
	SBA_USERNAME=operations \
    SBA_SECRET=ENC(2Xd2AOD2NrMaWs915/st8C4ILo3qlHXv) \
	USE_KEYCLOAK=true

ENTRYPOINT java $JAVA_OPTS -Dspring.application.json=$ONESAIT_PROPERTIES -Djava.security.egd=file:/dev/./urandom -Dspring.profiles.active=docker -jar /app.jar
