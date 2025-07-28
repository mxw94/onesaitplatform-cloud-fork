FROM ubuntu:20.04

# Metadata
LABEL module.maintainer="onesaitplatform@indra.es" \
	  module.name="data-cleaner"
	  
ENV SERVER_NAME=localhost  

ADD OpenRefine372 /usr/local/OpenRefine372

RUN apt-get update && \
    apt-get upgrade -y && \
    apt install openjdk-17-jdk openjdk-17-jre -y

# create onesait user/group
# RUN addgroup -S onesait -g 433 && adduser -u 431 -S -g onesait -h /usr/local -s /sbin/nologin onesait
RUN groupadd -r onesait -g 433 && useradd -u 431 -r -g onesait -d /usr/local -s /sbin/nologin -c "Data user" onesait
  
RUN apt install wget -y  && \
    mkdir -p /var/log/platform-logs && \
    mkdir /mnt/refine && \
    chown -R onesait:onesait /usr/local && \
    chown -R onesait:onesait /var/log/platform-logs && \
    chown -R onesait:onesait /mnt/refine && \
    chmod 755 /usr/local/OpenRefine372/refine && \
    /usr/local/OpenRefine372/refine build
       
USER onesait    

EXPOSE 3333

VOLUME ["/var/log/platform-logs","/mnt/refine"]

CMD /usr/local/OpenRefine372/refine -i 0.0.0.0 -d /mnt/refine
