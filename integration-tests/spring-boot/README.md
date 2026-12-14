# tiny-json Spring Boot

A standalone Spring Boot application that reads and writes JSON with tiny-json instead of
Jackson. `spring-boot-starter-jackson` is excluded from the web starter, and
`TinyJsonHttpMessageConverter` is added to the message converters.

The test starts the application on a random port and sends real HTTP requests. Its
`RestTestClient` also uses `TinyJsonHttpMessageConverter`, so both the request body and
the response body are tiny-json values:

- `POST /hello` binds a `JsonObject` request and writes a `JsonObject` response
- `POST /echo` binds and writes a `Map<String, Object>`
- `POST /echo` with a `String` body checks the raw JSON text without any conversion on
  the client side

## Run

`run.sh` installs tiny-json from this checkout and runs the tests:

```bash
./run.sh
```
