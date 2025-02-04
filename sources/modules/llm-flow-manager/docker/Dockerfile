# Step1 - nodejs binaries
FROM node:20.17-alpine3.19 AS nodebase

# Step2 - openjdk base image
FROM onesaitplatform/baseimage:latest-17-319

# Metadata
LABEL module.maintainer="onesaitplatform@indra.es" \
	  module.name="llm-flow-manager"

#HZ_SERVICE_DISCOVERY_STRATEGY can take values: service or zookeeper

# distribute tracing with opentelemetry agent
RUN cd /usr/local \
    && wget https://repo1.maven.org/maven2/io/opentelemetry/javaagent/opentelemetry-javaagent/1.27.0/opentelemetry-javaagent-1.27.0.jar


ENV JAVA_OPTS="$JAVA_OPTS -Xms1G -Xmx2G -javaagent:/usr/local/aspectjweaver-$ASPECTJ_VERSION.jar -javaagent:/usr/local/opentelemetry-javaagent-1.27.0.jar" \
	SERVERNAME=localhost \
	PROTOCOL=https \
    REALTIMEDBSERVERS=realtimedb:27017 \
    CONFIGDBMASTERURL="jdbc:mysql://configdb:3306/onesaitplatform_master_config?useUnicode=true&characterEncoding=UTF-8&allowMultiQueries=true&useSSL=false&autoReconnect=true" \
	CONFIGDBURL="jdbc:mysql://configdb:3306/onesaitplatform_config?useUnicode=true&characterEncoding=UTF-8&allowMultiQueries=true&useSSL=false&autoReconnect=true&nullDatabaseMeansCurrent=true" \
    CONFIGDBUSER=root \
    CONFIGDBPASS=changeIt! \
    CONFIGDB_MAX_ACTIVE=2 \
    CONFIGDB_MAX_IDLE=2 \
    JDBCPROTOCOL="jdbc:mysql:" \
    DBADDPROPS="" \
	CONFIGDB_DRIVER=com.mysql.cj.jdbc.Driver \
    ELASTICDBHOST=elasticdb \
    ELASTICDBPORT=9200 \
    AUDITGLOBALNOTIFY=true \
    QUASARHOST=quasar \
    QUASARPORT=10800 \
    HZ_SERVICE_DISCOVERY_STRATEGY=service \
    HZ_ZOOKEEPER_URL=zookeeper:2181 \
    REALTIMEDBNAME=onesaitplatform_rtdb \
    ENABLE_LLM_FLOW_LOG=true \
    LLM_FLOW_LOG_PATH=/var/log/platform-logs \
    LLM_FLOW_LOG_RETAIN_DAYS=5 \
    HTTPREQUESTTIMEOUT=20000 \
    ONESAITPLATFORMQUERYTIMEOUT=30000 \
    SOCKETTIMEOUT=22000 \
    GRAYLOG_ENABLED=false \
    GRAYLOG_HOST=log-centralizer \
    GRAYLOG_PORT=12201 \
	SBA_USERNAME=operations \
	SBA_SECRET=changeIt2019! \
	TIMESCALE_ENABLED=false \
	TIMESCALE_URL=jdbc:postgresql://timeseriesdb:5432/?currentSchema=public \
	TIMESCALE_USER=ENC(0K1krO/jgwq+DCymHZDLYDFMfI8tJRot) \
    TIMESCALE_PASS=ENC(DdyKkq1kRMvaC1p4RlThA/MkXjE5QU4c) \
    PROMETHEUS_ENABLED=false \
    FLOW_SECRET=n0-s3cr3T \
    HTTP_LOG_LEVEL=INFO \
    OTEL_JAVAAGENT_ENABLED=false \
	OTEL_EXPORTER_OTLP_ENDPOINT=http://jaeger-service:4317 \
	OTEL_SERVICE_NAME=flow-engine \
	OTEL_METRICS_EXPORTER=none \
    FLOWENGINESERVICE=flowengine \
    PUPPETEER_DOWNLOAD_BASE_URL="https://storage.googleapis.com/chrome-for-testing-public"

COPY --from=nodebase /usr/local/bin/node /bin
COPY --from=nodebase /usr/lib /usr/lib
COPY --from=nodebase /usr/local/share /usr/local/share
COPY --from=nodebase /usr/local/lib /usr/local/lib
COPY --from=nodebase /usr/local/include /usr/local/include
COPY --from=nodebase /usr/local/bin /usr/local/bin
# Download tzdata for Timezone support and aspectj library
RUN apk add --no-cache \
    tzdata \
    gcc \
    build-base \
    libc6-compat \
    git \
    openssh 

#RUN apk add --no-cache --repository=http://dl-cdn.alpinelinux.org/alpine/v3.15/community/ --allow-untrusted openjdk17-jre-headless=17.0.6_p10-r0

#RUN apk add --no-cache python2

RUN mkdir -p /opt/flowise && \
    mkdir -p /data/flowise && \
    echo '[]' > /data/flowise/localInstancesStatus.txt && \
    mkdir -p /var/log/platform-logs && \
    cd /usr/local && \
    wget https://repo1.maven.org/maven2/org/aspectj/aspectjweaver/$ASPECTJ_VERSION/aspectjweaver-$ASPECTJ_VERSION.jar

ADD *-exec.jar app.jar
# copy manager sources
ADD flowise_manager/* /opt/flowise/

# create onesait user/group
RUN addgroup -S onesait -g 433 && adduser -u 431 -S -g onesait -h /usr/local -s /sbin/nologin onesait && chown onesait:onesait app.jar


# Build the project    
WORKDIR /opt/flowise
RUN npm config rm proxy && \
    npm config rm https-proxy && \
    npm cache clear --force && \
    npm config set registry https://registry.npmjs.org && \
    npm install --verbose && \
    rm -fr /opt/flowise/node_modules/flowise-ui/build/*

# Add custom flowise-ui build
COPY replace_on_manager/flowise-ui/original_build/ /opt/flowise/node_modules/flowise-ui/build/
ADD replace_on_manager/flowise-ui/vite.config.js /opt/flowise/node_modules/flowise-ui/vite.config.js
ADD modules_sources/flowise/index.js /opt/flowise/node_modules/flowise/dist/index.js

RUN chown -R onesait:onesait /usr/local && \
    chown -R onesait:onesait /var/log/platform-logs && \
    chown -R onesait:onesait /opt/flowise && \
    chown -R onesait:onesait /data/flowise/ && \
    chmod -R 777 /var/log && \
    chmod -R 777 /usr/local && \
    chmod -R 777 /data/flowise/ && \
    chmod -R 777 /opt/flowise

VOLUME ["/data/flowise", "/var/log/platform-logs"]

USER onesait

EXPOSE 11000 20400 5051

COPY docker-entrypoint.sh /usr/local/bin/
ENTRYPOINT ["docker-entrypoint.sh"]
