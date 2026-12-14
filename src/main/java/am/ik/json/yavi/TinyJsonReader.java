/*
 * SPDX-FileCopyrightText: 2023-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.json.yavi;

import java.util.Map;
import java.util.Objects;

import am.ik.json.JsonNode;
import am.ik.json.JsonObject;
import am.ik.yavi.core.CoercibleInputReader;
import org.jspecify.annotations.Nullable;

/**
 * Reads the tree model of tiny-json for a yavi validator, whose scalars are the JDK types
 * that a reader returns:
 *
 * <pre>{@code
 * ValueValidator<JsonNode, BigDecimal> price = Yavi._bigDecimal()
 *     .readingWith(TinyJsonReader.INSTANCE);
 * Validated<BigDecimal> validated = price.validate(Json.parse("0.10"));
 * }</pre>
 * <p>
 * This package needs {@code yavi}, an optional dependency of tiny-json: add it to the
 * application's own dependencies.
 */
public final class TinyJsonReader implements CoercibleInputReader<JsonNode> {

	/** A reader that holds no state and serves every validator. */
	public static final TinyJsonReader INSTANCE = new TinyJsonReader();

	private TinyJsonReader() {
	}

	@Override
	public boolean isNull(JsonNode node) {
		return node.isNull();
	}

	@Override
	public Object value(JsonNode node) {
		return Objects.requireNonNull(node.value());
	}

	@Override
	public boolean isObject(JsonNode node) {
		return node.isObject();
	}

	@Override
	public @Nullable JsonNode property(JsonNode object, String name) {
		final JsonObject properties = Objects.requireNonNull(object.asObject());
		return properties.containsKey(name) ? properties.get(name) : null;
	}

	@Override
	public Iterable<Map.Entry<String, JsonNode>> properties(JsonNode object) {
		return Objects.requireNonNull(object.asObject()).asMap().entrySet();
	}

	@Override
	public boolean isArray(JsonNode node) {
		return node.isArray();
	}

	@Override
	public Iterable<JsonNode> elements(JsonNode array) {
		return Objects.requireNonNull(array.asArray()).values();
	}

}
