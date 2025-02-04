FROM ollama/ollama

COPY entrypoint.sh entrypoint.sh

RUN chmod +x entrypoint.sh

RUN groupadd -r -g 65532 ollama && useradd --create-home --shell /bin/bash --uid 65532 -g ollama ollama && \
    chown 65532:65532 entrypoint.sh

USER 65532:65532

EXPOSE 11434

ENTRYPOINT ["/bin/sh", "/entrypoint.sh"]
