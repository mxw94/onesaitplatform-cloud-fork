FROM onesaitplatform/baseimage:latest-17-319

# Metadata
LABEL platform.image.name="keycloak-manager"

ADD *.jar app.jar

# logs folder
RUN mkdir -p /var/log && \
    mkdir -p /var/log/platform-logs && \
	  mkdir ./target


# create user
RUN addgroup -S onesait -g 433 && adduser -u 431 -S -g onesait -h /usr/local -s /sbin/nologin onesait

RUN  chown -R onesait:onesait /var/log && \
	   chmod -R 777 /var/log && \
	   chown onesait:onesait app.jar && \
	   chown -R onesait:onesait ./target && \
	   chown -R onesait:onesait /usr/local/bin && \
     chmod -R 777 ./target

VOLUME ["/var/log/platform-logs"]

USER onesait

EXPOSE 15500

ENV SERVER_NAME=localhost \
    KEYCLOAK_USERNAME=admin \
    KEYCLOAK_PASSWORD=admin \
    PLATFORM_ADMIN_APIKEY=6757 \
    GRAYLOG_ENABLED=false \
    GRAYLOG_HOST=log-centralizer \
    SBA_USERNAME=operations \
    SBA_SECRET=changeIt2019! \
    GRAYLOG_PORT=12201

ENTRYPOINT java $JAVA_OPTS -Dspring.profiles.active=docker -Dspring.application.json=$ONESAIT_PROPERTIES -jar /app.jar
