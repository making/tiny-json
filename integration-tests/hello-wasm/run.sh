#!/bin/sh
# Compiles the tiny-json consumer to WebAssembly with rontolisp's Maven plugin and runs
# the module with wasmtime. tiny-json is installed from this checkout and read from its
# sources jar, so the test fails when the library stops fitting rontolisp's Java front
# end.
set -eu

DIR=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
ROOT=$(CDPATH= cd -- "$DIR/../.." && pwd)
OUTPUT="$DIR/target/main.wasm"

if ! command -v wasmtime >/dev/null 2>&1; then
	echo "wasmtime not found: install it from https://wasmtime.dev" >&2
	exit 1
fi

# The version the dependency below names, so this checkout is what gets compiled.
VERSION=$(awk -F'[<>]' '
	/<artifactId>tiny-json<\/artifactId>/ { found = 1 }
	found && /<version>/ { print $3; exit }
' "$ROOT/pom.xml")

# The plugin resolves a library's sources jar from the local repository.
"$ROOT/mvnw" -q -f "$ROOT/pom.xml" -Dmaven.test.skip=true -Dmaven.javadoc.skip=true install

"$ROOT/mvnw" -q -f "$DIR/pom.xml" -Dtiny-json.version="$VERSION" rontolisp:wasm

RESPONSE=$(echo '{"body":"WASM"}' | wasmtime "$OUTPUT")
EXPECTED='{
  "data": "Hello WASM!",
  "status": 200,
  "base64": false,
  "headers": {
    "X-Generated-By": "wasm-workers-server"
  },
  "kv": {},
  "tags": ["wasm", "json"]
}'
if [ "$RESPONSE" = "$EXPECTED" ]; then
	echo "SUCCESS: $RESPONSE"
	exit 0
fi
echo "FAILURE: $RESPONSE" >&2
exit 1
