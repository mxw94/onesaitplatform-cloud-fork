FROM maven:3.8.5-openjdk-17-slim

RUN mkdir /var/log/platform-logs && \
    chmod -R 777 /var/log/platform-logs

ENV JAVA_OPTS="$JAVA_OPTS -Xms256M -Xmx700M" \
    GRAYLOG_HOST=localhost \
    GRAYLOG_PORT=12201 \
    CONFIGDBURL="jdbc:mysql://configdb:3306/onesaitplatform_notification_manager?createDatabaseIfNotExist=true&useUnicode=true&characterEncoding=UTF-8&allowMultiQueries=true&useSSL=false&autoReconnect=true&nullDatabaseMeansCurrent=true" \
    CONFIGDBUSER=root \
	CONFIGDBPASS=changeIt! \
	CONFIGDB_DRIVER=com.mysql.cj.jdbc.Driver \
    SHOW_SQL=false \
    MONGODB_URL=mongodb://realtimedb:27017 \
    MONGODB_DB=onesaitplatform_rtdb \
    MAIL_FROM=online@onesaitplatform.com \
    MAIL_HOST=in-v3.mailjet.com \
    MAIL_PORT=587 \
    MAIL_USERNAME=9b48afed94c4fe6e368c84b343b9e954 \
    MAIL_TOKEN=a22667a9783a0a56a931ea35e1529913 \
    MAIL_IS_AUTH=true \
    MAIL_IS_START_TTLS=false \
    MAIL_IS_START_TTLS_REQUIRED=false \
    HUB_NAME=onesaitplatform-hub \
    HUB_CONN_STRING=Endpoint=sb://onesaitplatform-hub.servicebus.windows.net/;SharedAccessKeyName=DefaultFullSharedAccessSignature;SharedAccessKey=3oSyWtB4hYEem+VeRgRCGfAkIpayTB8fd1FEW1Ww1Fs= \
    SERVER_NAME=segittur-dev.onesaitplatform.com \
    NOTIFIER_USERNAME=developer \
    NOTIFIER_API_TOKEN=356dd6952b3f464db0756b091e6d86bf \
    DEVICE_TEMPLATE=NotificationManager \
    DEVICE_TOKEN=1111 \
    REST_CLIENT_TIMEOUT=6000 \
    RETRY_MAX_ATTEMPS=4 \
    RETRY_MAX_MULTIPLIER=2 \
    RETRY_WAIT_DURATION=2000ms \
    BREAKER_RATE_THRESHOLD=50 \
    BREAKER_WINDOW_SIZE=4 \
    BREAKER_MIN_CALLS=2 \
    BREAKER_OPEN_DURATION=5000ms \
    BREAKER_NCALLS_OPEN=2




COPY *.jar app.jar

ENTRYPOINT ["java", "-Dspring.profiles.active=docker", "-jar", "/app.jar"]
