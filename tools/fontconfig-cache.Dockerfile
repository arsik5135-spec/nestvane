FROM ubuntu:20.04@sha256:8feb4d8ca5354def3d8fce243717141ce31e2c428701f6682bd2fafe15388214
RUN apt-get update -qq && DEBIAN_FRONTEND=noninteractive apt-get install -y -qq --no-install-recommends fontconfig=2.13.1-2ubuntu3 \
    && rm -rf /var/lib/apt/lists/* \
    && fc-cache -V 2>&1 | grep -F 'fontconfig version 2.13.1'
ENV FONTCONFIG_FILE=/system/etc/fonts/fonts.conf
