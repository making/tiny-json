# tiny json

A tiny JSON parser. It stays within the subset of Java that
[rontolisp](https://github.com/making/rontolisp)'s experimental Java front end compiles,
so the same code runs on a JDK and as WebAssembly without one.

```xml
<dependency>
	<groupId>am.ik.json</groupId>
	<artifactId>tiny-json</artifactId>
	<version>0.5.0</version>
</dependency>
```

```java
JsonObject json = Json.parse("{\"foo\": \"bar\"}").asObject();
json.get("foo").asString(); // bar
Json.stringify(json); // {"foo":"bar"}
```

For an indented document, pass a `JsonWriter`:

```java
JsonObject post = new JsonObject().put("method", "POST").put("path", "/post");
Json.stringify(post, JsonWriter.pretty(2));
// {
//   "method": "POST",
//   "path": "/post"
// }
```

`JsonWriter.pretty(2).inlineArrays()` writes arrays on one line (`[1, 2]`) instead of
one element a line, which suits request and response dumps.

A number is read without losing a digit: an integer as an `Integer`, a `Long` or a
`BigInteger`, one with a fraction or an exponent as a `BigDecimal`. A `BigInteger` or a
`BigDecimal` is made when the number is read (`value()`, `optional()`, `asNumber()`,
`asBigInteger()`, `asDecimal()`), not when it is parsed. The `is` tests and the writers make
none, so a program compiled ahead of time that reads no such number holds no `java.math`.

The API is null-marked with [JSpecify](https://jspecify.dev): accessors such as
`asString()` return `@Nullable String`, and the build enforces it with NullAway.

## Spring

`am.ik.json.spring.TinyJsonHttpMessageConverter` reads and writes JSON bodies with
tiny-json from Spring MVC. It needs `spring-web`, an optional dependency that the
application adds itself:

```xml
<dependency>
	<groupId>org.springframework</groupId>
	<artifactId>spring-web</artifactId>
</dependency>
```

```java
@Configuration
class WebConfig implements WebMvcConfigurer {

	@Override
	public void extendMessageConverters(List<HttpMessageConverter<?>> converters) {
		converters.add(new TinyJsonHttpMessageConverter());
	}

}
```

The converter handles `JsonObject`, `JsonArray` and `JsonNode`, and a `Map` or a `List`
of plain Java values. It maps no application class by reflection, so another converter
(such as Jackson's) handles those. Because a `Map` or a `List` is claimed by its class
alone, register this converter after that converter; to leave `Map` and `List` to it
altogether, use `new TinyJsonHttpMessageConverter(false)`. Generic type arguments are not
seen: a `Map<String, Integer>` is read with the numbers as the plain Java values they are
(`Integer`, `Long`, `BigInteger` or `Double` by size). A `Double` or a `Float` that is
not finite is refused, since JSON has no NaN or Infinity.

## Yavi

`am.ik.json.yavi.TinyJsonReader` and `TinyJsonWriter` let a
[yavi](https://github.com/making/yavi) validator read a `JsonNode` and write a tree as
one. They need `yavi`, an optional dependency that the application adds itself:

```xml
<dependency>
	<groupId>am.ik.yavi</groupId>
	<artifactId>yavi</artifactId>
	<version>0.18.3</version>
</dependency>
```

```java
ValueValidator<JsonNode, BigDecimal> price = Yavi._bigDecimal()
	.readingWith(TinyJsonReader.INSTANCE);
price.validate(Json.parse("0.10"));

JsonNode node = TinyJsonWriter.INSTANCE.write(employeeValidator.toMap(employee));
Json.stringify(node);
```

## Requirements

* Java 21.0.8+ or 22+ (NullAway's JSpecify mode reads type annotations)

## Build

```bash
./mvnw verify
```

`integration-tests/hello-wasm` compiles a consumer to WebAssembly; see its README.
`integration-tests/spring-boot` runs a Spring Boot application with tiny-json instead of
Jackson; see its README. `integration-tests/spring-boot-yavi` validates JSON with yavi
through tiny-json in a Spring Boot application; see its README.

## License

Licensed under the Apache License, Version 2.0.
