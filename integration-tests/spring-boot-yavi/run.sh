#!/bin/sh
# Runs a Spring Boot application that validates JSON with yavi through tiny-json and
# checks the request and the response. tiny-json is installed from this checkout.
set -eu

DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
ROOT=$(CDPATH= cd -- "$DIR/../.." && pwd)

# The version the dependency below names, so this checkout is what gets tested.
VERSION=$(awk -F'[<>]' '
	/<artifactId>tiny-json<\/artifactId>/ { found = 1 }
	found && /<version>/ { print $3; exit }
' "$ROOT/pom.xml")

"$ROOT/mvnw" -q -f "$ROOT/pom.xml" -Dmaven.test.skip=true -Dmaven.javadoc.skip=true install
"$ROOT/mvnw" -q -f "$DIR/pom.xml" -Dtiny-json.version="$VERSION" test
