/*
 * SPDX-FileCopyrightText: 2023-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.json.spring;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import am.ik.json.Json;
import am.ik.json.JsonArray;
import am.ik.json.JsonLexerException;
import am.ik.json.JsonNode;
import am.ik.json.JsonObject;
import am.ik.json.JsonParseException;
import org.jspecify.annotations.Nullable;

import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.AbstractHttpMessageConverter;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;

/**
 * Reads and writes {@code application/json} with tiny-json: its own {@link JsonObject},
 * {@link JsonArray} and {@link JsonNode}, and a {@code Map} or a {@code List} of plain
 * Java values -- a {@code String}, a {@code Boolean}, a number, {@code null}, a
 * {@code Map}, a {@code List} or a tiny-json value -- as a JSON object or array.
 * <p>
 * Nothing maps an application class to JSON by reflection: the converter claims no other
 * class, so another converter, such as Jackson's, may take the rest. A {@code Map} and a
 * {@code List} are claimed by their class alone, since the converter never sees what they
 * hold: register this converter after one that handles your own classes, or construct it
 * with {@code new TinyJsonHttpMessageConverter(false)} to leave {@code Map} and
 * {@code List} to that converter altogether.
 * <p>
 * Generic type arguments are not seen either, so a {@code Map<String, Integer>} read
 * comes back with each number as the plain Java value it is -- an {@code Integer}, a
 * {@code Long}, a {@code BigInteger} or a {@code Double} by size -- not as the declared
 * value type.
 * <p>
 * A {@code Double} or a {@code Float} that is not finite is refused, since JSON has no
 * NaN or Infinity.
 * <p>
 * This package needs {@code spring-web}, an optional dependency of tiny-json: add it to
 * the application's own dependencies.
 */
public class TinyJsonHttpMessageConverter extends AbstractHttpMessageConverter<Object> {

	private final boolean mapAndList;

	/**
	 * A converter that also reads and writes a {@code Map} and a {@code List}.
	 */
	public TinyJsonHttpMessageConverter() {
		this(true);
	}

	/**
	 * @param mapAndList whether to read and write a {@code Map} and a {@code List} of
	 * plain values as a JSON object and array; {@code false} leaves them to another
	 * converter
	 */
	public TinyJsonHttpMessageConverter(boolean mapAndList) {
		super(MediaType.APPLICATION_JSON);
		this.mapAndList = mapAndList;
	}

	@Override
	protected boolean supports(Class<?> clazz) {
		return clazz == JsonObject.class || clazz == JsonArray.class || clazz == JsonNode.class
				|| (this.mapAndList && (Map.class.isAssignableFrom(clazz) || List.class.isAssignableFrom(clazz)));
	}

	// A Map is read as a LinkedHashMap and a List as an ArrayList: only into a type they
	// are.
	@Override
	public boolean canRead(Class<?> clazz, @Nullable MediaType mediaType) {
		if (this.mapAndList && Map.class.isAssignableFrom(clazz)) {
			return clazz.isAssignableFrom(LinkedHashMap.class) && canRead(mediaType);
		}
		if (this.mapAndList && List.class.isAssignableFrom(clazz)) {
			return clazz.isAssignableFrom(ArrayList.class) && canRead(mediaType);
		}
		return super.canRead(clazz, mediaType);
	}

	// A body that is no JSON, or JSON of another kind than the class asked for, is a 400.
	@Override
	protected Object readInternal(Class<?> clazz, HttpInputMessage inputMessage) throws IOException {
		String text = new String(inputMessage.getBody().readAllBytes(), StandardCharsets.UTF_8);
		Object value;
		try {
			JsonNode node = Json.parse(text);
			value = (clazz == JsonObject.class) ? node.asObject()
					: (clazz == JsonArray.class) ? node.asArray() : (clazz == JsonNode.class) ? node : plain(node);
		}
		catch (JsonParseException | JsonLexerException | IllegalStateException | NumberFormatException ex) {
			throw new HttpMessageNotReadableException("JSON parse error: " + ex.getMessage(), ex, inputMessage);
		}
		if (!clazz.isInstance(value)) {
			throw new HttpMessageNotReadableException(
					"JSON parse error: " + ((value != null) ? "no " + clazz.getSimpleName() : "null"), inputMessage);
		}
		return value;
	}

	@Override
	protected void writeInternal(Object value, HttpOutputMessage outputMessage) throws IOException {
		outputMessage.getBody().write(node(value).toString().getBytes(StandardCharsets.UTF_8));
	}

	// A JSON value as plain Java values, the numbers as Jackson binds them to an Object:
	// an integer as the first of Integer, Long and BigInteger that holds it, any other
	// number as a Double. A Double is made from the number's text, so java.math is
	// reached only by an integer no long holds.
	private static @Nullable Object plain(JsonNode node) {
		if (node.isObject()) {
			Map<String, Object> map = new LinkedHashMap<>();
			JsonObject object = Objects.requireNonNull(node.asObject());
			object.asMap().forEach((name, member) -> map.put(name, plain(member)));
			return map;
		}
		if (node.isArray()) {
			List<Object> list = new ArrayList<>();
			JsonArray array = Objects.requireNonNull(node.asArray());
			for (JsonNode element : array.values()) {
				list.add(plain(element));
			}
			return list;
		}
		if (node.isInteger()) {
			return node.asInteger();
		}
		if (node.isLong()) {
			return node.asLong();
		}
		if (node.isBigInteger()) {
			return node.asBigInteger();
		}
		if (node.isDecimal()) {
			return Double.valueOf(node.toString());
		}
		if (node.isString()) {
			return node.asString();
		}
		return node.isBoolean() ? node.asBoolean() : null;
	}

	// Plain Java values, or tiny-json's, as a JSON value.
	private static JsonNode node(@Nullable Object value) {
		if (value instanceof Map<?, ?> map) {
			JsonObject object = new JsonObject();
			map.forEach((name, member) -> object.put(String.valueOf(name), node(member)));
			return object.toNode();
		}
		if (value instanceof List<?> list) {
			JsonArray array = new JsonArray();
			list.forEach(element -> array.add(node(element)));
			return array.toNode();
		}
		if (value instanceof JsonObject object) {
			return object.toNode();
		}
		if (value instanceof JsonArray array) {
			return array.toNode();
		}
		if (value instanceof JsonNode node) {
			return node;
		}
		if (value instanceof Double number && !Double.isFinite(number)) {
			throw new HttpMessageNotWritableException("No JSON for the non-finite number " + number);
		}
		if (value instanceof Float number && !Float.isFinite(number)) {
			throw new HttpMessageNotWritableException("No JSON for the non-finite number " + number);
		}
		if (value == null || value instanceof String || value instanceof Boolean || value instanceof Number) {
			return new JsonNode(value);
		}
		throw new HttpMessageNotWritableException("No JSON for a " + value.getClass().getName());
	}

}
