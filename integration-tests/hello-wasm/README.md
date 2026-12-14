# Hello WASM (Java)

Compiles a tiny-json consumer to WebAssembly with
[rontolisp](https://github.com/making/rontolisp)'s Maven plugin and runs the module with
[wasmtime](https://wasmtime.dev). It shows that tiny-json stays inside the subset of Java
that rontolisp's Java front end compiles and that it works without a JDK.

## Requirements

- Java 25+ and the rontolisp Maven plugin (SNAPSHOT), resolved from Maven Central's
  snapshot repository as declared in [`pom.xml`](pom.xml)
- wasmtime 47+

## Run

```bash
./run.sh
```

`run.sh` runs `rontolisp:wasm` over `src/main/java`. The plugin is also bound to
`package`:

```bash
./mvnw rontolisp:wasm    # or ./mvnw package
```

```bash
$ echo '{"body":"WASM"}' | wasmtime target/main.wasm
{
  "data": "Hello WASM!",
  "status": 200,
  "base64": false,
  "headers": {
    "X-Generated-By": "wasm-workers-server"
  },
  "kv": {},
  "tags": ["wasm", "json"]
}
```
