#!/bin/sh
: "${SERVICE_KEY:?Set SERVICE_KEY to your URL-decoded ePost service key}"
export SERVICE_KEY
cd "$(dirname "$0")" || exit 1
exec ./mvnw -Pfailsafe clean verify "$@"
