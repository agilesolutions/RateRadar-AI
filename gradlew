#!/usr/bin/env sh
set -eu
GRADLE_VERSION="9.9.4"
DIST_NAME="gradle-${GRADLE_VERSION}-bin"
BASE="${GRADLE_USER_HOME:-$HOME/.gradle}/rateradar-bootstrap"
INSTALL_DIR="${BASE}/${DIST_NAME}"
ZIP="${BASE}/${DIST_NAME}.zip"
if [ ! -x "${INSTALL_DIR}/gradle-${GRADLE_VERSION}/bin/gradle" ]; then
  mkdir -p "${BASE}"
  if [ ! -f "${ZIP}" ]; then
    if command -v curl >/dev/null 2>&1; then
      curl -fL "https://services.gradle.org/distributions/${DIST_NAME}.zip" -o "${ZIP}"
    elif command -v wget >/dev/null 2>&1; then
      wget "https://services.gradle.org/distributions/${DIST_NAME}.zip" -O "${ZIP}"
    else
      echo "Please install curl or wget to bootstrap Gradle." >&2
      exit 1
    fi
  fi
  command -v unzip >/dev/null 2>&1 || { echo "Please install unzip." >&2; exit 1; }
  unzip -q -o "${ZIP}" -d "${INSTALL_DIR}"
fi
exec "${INSTALL_DIR}/gradle-${GRADLE_VERSION}/bin/gradle" "$@"
