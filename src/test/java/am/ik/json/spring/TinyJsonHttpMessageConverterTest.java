/*
 * SPDX-FileCopyrightText: 2023-2026 Toshiaki Maki <makingx@gmail.com>
 * SPDX-License-Identifier: Apache-2.0
 */
package am.ik.json.spring;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import am.ik.json.JsonObject;
import org.junit.jupiter.api.Test;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpInputMessage;
import org.springframework.http.HttpOutputMessage;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TinyJsonHttpMessageConverterTest {

	private final TinyJsonHttpMessageConverter converter = new TinyJsonHttpMessageConverter();

	@Test
	void writesMapAndList() throws IOException {
		Map<String, Object> value = new LinkedHashMap<>();
		value.put("name", "tiny");
		value.put("count", 2);
		value.put("tags", List.of("json", 1.5));

		assertThat(write(value)).isEqualTo("{\"name\":\"tiny\",\"count\":2,\"tags\":[\"json\",1.5]}");
	}

	@Test
	void readsMapAsPlainValues() throws IOException {
		Object value = read(Map.class, "{\"name\":\"tiny\",\"count\":2,\"big\":2147483648,\"none\":null}");

		assertThat(value).isInstanceOf(LinkedHashMap.class);
		Map<?, ?> map = (Map<?, ?>) value;
		assertThat(map.get("name")).isEqualTo("tiny");
		assertThat(map.get("count")).isEqualTo(2);
		assertThat(map.get("big")).isEqualTo(2147483648L);
		assertThat(map.get("none")).isNull();
	}

	@Test
	void readsJsonObjectAndRejectsAnotherKind() throws IOException {
		assertThat(read(JsonObject.class, "{\"name\":\"tiny\"}")).isInstanceOf(JsonObject.class);
		assertThatThrownBy(() -> read(JsonObject.class, "[1]")).isInstanceOf(HttpMessageNotReadableException.class);
		assertThatThrownBy(() -> read(JsonObject.class, "{")).isInstanceOf(HttpMessageNotReadableException.class);
	}

	@Test
	void refusesNonFiniteNumbers() {
		assertThatThrownBy(() -> write(Map.of("value", Double.NaN)))
			.isInstanceOf(HttpMessageNotWritableException.class);
		assertThatThrownBy(() -> write(List.of(Float.POSITIVE_INFINITY)))
			.isInstanceOf(HttpMessageNotWritableException.class);
	}

	@Test
	void leavesMapAndListToAnotherConverter() throws IOException {
		TinyJsonHttpMessageConverter jsonOnly = new TinyJsonHttpMessageConverter(false);

		assertThat(jsonOnly.canRead(Map.class, MediaType.APPLICATION_JSON)).isFalse();
		assertThat(jsonOnly.canWrite(List.class, MediaType.APPLICATION_JSON)).isFalse();
		assertThat(jsonOnly.canWrite(JsonObject.class, MediaType.APPLICATION_JSON)).isTrue();
	}

	private Object read(Class<?> clazz, String json) throws IOException {
		return this.converter.read(clazz, new HttpInputMessage() {
			@Override
			public InputStream getBody() {
				return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
			}

			@Override
			public HttpHeaders getHeaders() {
				return new HttpHeaders();
			}
		});
	}

	private String write(Object value) throws IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		this.converter.write(value, MediaType.APPLICATION_JSON, new HttpOutputMessage() {
			@Override
			public OutputStream getBody() {
				return out;
			}

			@Override
			public HttpHeaders getHeaders() {
				return new HttpHeaders();
			}
		});
		return out.toString(StandardCharsets.UTF_8);
	}

}
