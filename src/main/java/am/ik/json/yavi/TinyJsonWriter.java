/*
 * SPDX-FileCopyrightText: 2023-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.json.yavi;

import java.util.List;
import java.util.Map;

import am.ik.json.JsonArray;
import am.ik.json.JsonNode;
import am.ik.json.JsonObject;
import am.ik.yavi.core.OutputWriter;

/**
 * Writes the tree model of tiny-json for a yavi validator, which {@link TinyJsonReader}
 * reads back:
 *
 * <pre>{@code
 * JsonNode node = TinyJsonWriter.INSTANCE.write(employeeValidator.toMap(employee));
 * String text = Json.stringify(node);
 * }</pre>
 * <p>
 * This package needs {@code yavi}, an optional dependency of tiny-json: add it to the
 * application's own dependencies.
 */
public final class TinyJsonWriter implements OutputWriter<JsonNode> {

	/** A writer that holds no state and serves every validator. */
	public static final TinyJsonWriter INSTANCE = new TinyJsonWriter();

	private TinyJsonWriter() {
	}

	@Override
	public JsonNode nullNode() {
		return new JsonNode(null);
	}

	@Override
	public JsonNode scalar(Object value) {
		if ((value instanceof Double || value instanceof Float) && !Double.isFinite(((Number) value).doubleValue())) {
			throw new IllegalArgumentException("JSON has no number for " + value);
		}
		return new JsonNode(value);
	}

	@Override
	public JsonNode object(Map<String, JsonNode> properties) {
		final JsonObject object = new JsonObject();
		properties.forEach(object::put);
		return object.toNode();
	}

	@Override
	public JsonNode array(List<JsonNode> elements) {
		final JsonArray array = new JsonArray();
		elements.forEach(array::add);
		return array.toNode();
	}

}
