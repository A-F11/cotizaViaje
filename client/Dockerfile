FROM node:22-alpine AS build

ARG VITE_BASE=/
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN VITE_BASE=$VITE_BASE npm run build

FROM nginx:alpine

RUN apk add --no-cache gettext

COPY frontend.conf /etc/nginx/templates/default.conf.template
COPY docker-entrypoint.sh /usr/local/bin/docker-entrypoint.sh
RUN chmod +x /usr/local/bin/docker-entrypoint.sh
COPY --from=build /app/dist /usr/share/nginx/html

EXPOSE 80
ENTRYPOINT ["/usr/local/bin/docker-entrypoint.sh"]
