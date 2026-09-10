#!/usr/bin/env bash
set -euo pipefail
OFFER_PROJECT_ROOT="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
if [[ -x "$OFFER_PROJECT_ROOT/.tooling/jdk/bin/java" ]]; then
  export JAVA_HOME="$OFFER_PROJECT_ROOT/.tooling/jdk"
  export PATH="$JAVA_HOME/bin:$PATH"
fi
cd "$OFFER_PROJECT_ROOT"
if [[ -x "$OFFER_PROJECT_ROOT/.tooling/gradle-8.11.1/bin/gradle" ]]; then
  exec "$OFFER_PROJECT_ROOT/.tooling/gradle-8.11.1/bin/gradle" "$@"
fi
exec "$OFFER_PROJECT_ROOT/gradlew" "$@"
