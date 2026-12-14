/*
 * SPDX-FileCopyrightText: 2023-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.json.yavi;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import am.ik.json.Json;
import am.ik.json.JsonNode;
import am.ik.yavi.core.ValueValidator;
import am.ik.yavi.validator.Yavi;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TinyJsonTest {

	@Test
	void roundTripsATreeAsJsonText() {
		Map<String, Object> tree = new LinkedHashMap<>();
		tree.put("name", "tiny");
		tree.put("count", 2);
		String text = Json.stringify(TinyJsonWriter.INSTANCE.write(tree));
		assertThat(text).isEqualTo("{\"name\":\"tiny\",\"count\":2}");

		ValueValidator<JsonNode, Item> validator = Yavi.schema()
			._string("name")
			._integer("count")
			.from(TinyJsonReader.INSTANCE, Item::new);
		assertThat(validator.validated(Json.parse(text))).isEqualTo(new Item("tiny", 2));
		assertThat(Yavi._bigDecimal().readingWith(TinyJsonReader.INSTANCE).validated(Json.parse("0.10")))
			.isEqualTo(new BigDecimal("0.10"));
	}

	@Test
	void writesAndReadsArrays() {
		assertThat(Json.stringify(TinyJsonWriter.INSTANCE.write(Map.of("tags", List.of("a", "b")))))
			.isEqualTo("{\"tags\":[\"a\",\"b\"]}");
		assertThat(TinyJsonReader.INSTANCE.elements(Json.parse("[1,2]"))).extracting(JsonNode::asInteger)
			.containsExactly(1, 2);
	}

	@Test
	void readsNullAndAbsentProperties() {
		JsonNode object = Json.parse("{\"a\":null}");
		JsonNode a = TinyJsonReader.INSTANCE.property(object, "a");
		assertThat(a).isNotNull();
		assertThat(TinyJsonReader.INSTANCE.isNull(Objects.requireNonNull(a))).isTrue();
		assertThat(TinyJsonReader.INSTANCE.property(object, "b")).isNull();
	}

	@Test
	void refusesNonFiniteNumbers() {
		assertThatThrownBy(() -> TinyJsonWriter.INSTANCE.scalar(Double.NaN))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessageContaining("NaN");
		assertThatThrownBy(() -> TinyJsonWriter.INSTANCE.scalar(Float.POSITIVE_INFINITY))
			.isInstanceOf(IllegalArgumentException.class);
	}

	record Item(String name, int count) {
	}

}
