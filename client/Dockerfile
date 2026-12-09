# ===== Dependencias =====
FROM node:22-alpine AS deps
WORKDIR /app
COPY package*.json ./
RUN npm ci

# ===== Pruebas (vitest): el pipeline construye hasta aquí con --target test =====
FROM deps AS test
COPY . .
RUN npm test

# ===== Compilar =====
FROM deps AS build
COPY . .
# Ruta pública de la app y de la API detrás de edge-proxy (las fija el compose según el ambiente).
ARG VITE_BASE=/
ARG VITE_API_URL=
ENV VITE_BASE=$VITE_BASE VITE_API_URL=$VITE_API_URL
RUN npm run build

# ===== Servir =====
# edge-proxy quita el prefijo (/cotiza-test/ o /cotiza/), así que nginx sirve la app en "/".
FROM nginx:alpine
COPY frontend.conf /etc/nginx/conf.d/default.conf
COPY --from=build /app/dist /usr/share/nginx/html
EXPOSE 80
