#!/bin/sh
set -e

BASE_PATH="${BASE_PATH:-/}"
export BASE_PATH

envsubst '${BASE_PATH}' < /etc/nginx/templates/default.conf.template > /etc/nginx/conf.d/default.conf
exec nginx -g 'daemon off;'
