# tiny-json Spring Boot + yavi

A standalone Spring Boot application that parses JSON with tiny-json, instantiates an
object with a yavi reversible schema, and writes the object back to JSON with tiny-json.
Jackson is excluded from the web starter, and `TinyJsonHttpMessageConverter` handles the
request and the response bodies.

`Person` holds its yavi reversible schema in `VALIDATOR`. `POST /person` takes a
`JsonNode`, reads it with `TinyJsonReader` through that schema, logs the instantiated
`Person`, and writes it back with `TinyJsonWriter`. A request that violates the schema
(`name` blank or `age` not positive) is answered with a 400 and the violations as a JSON
array, from the common `TinyJsonExceptionHandler`.

## Run

`run.sh` installs tiny-json from this checkout and runs the test:

```bash
./run.sh
```
