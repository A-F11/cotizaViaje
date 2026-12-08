FROM nginx:alpine

RUN apk add --no-cache gettext openssl

COPY nginx.conf /etc/nginx/templates/default.conf.template
COPY entrypoint.sh /usr/local/bin/entrypoint.sh
RUN chmod +x /usr/local/bin/entrypoint.sh
RUN mkdir -p /var/www/certbot

EXPOSE 80 443
ENTRYPOINT ["/usr/local/bin/entrypoint.sh"]
