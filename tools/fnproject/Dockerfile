# build stage
FROM fnproject/fnserver
RUN mkdir logs
RUN apk update
RUN apk add tzdata logrotate wget
COPY fnproject /etc/logrotate.d/fnproject
COPY rotate-logs.sh rotate-logs.sh
ENV TZ=Europe/Paris
COPY entrypoint.sh entrypoint.sh
RUN chmod +x entrypoint.sh
RUN chmod +x rotate-logs.sh
RUN wget https://download.docker.com/linux/static/stable/x86_64/docker-20.10.10.tgz && \
    tar -xvf docker-20.10.10.tgz && \
    mv docker/* /usr/local/bin/
CMD ["/app/entrypoint.sh"]
EXPOSE 8080
