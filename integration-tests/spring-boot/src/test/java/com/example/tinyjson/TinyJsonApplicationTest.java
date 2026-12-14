package com.example.tinyjson;

import java.util.LinkedHashMap;
import java.util.Map;

import am.ik.json.JsonObject;
import am.ik.json.spring.TinyJsonHttpMessageConverter;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.resttestclient.autoconfigure.RestTestClientBuilderCustomizer;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class TinyJsonApplicationTest {

	@Autowired
	RestTestClient client;

	@Test
	void respondsWithTinyJson() {
		this.client.post()
			.uri("/hello")
			.contentType(MediaType.APPLICATION_JSON)
			.body(new JsonObject().put("name", "tiny"))
			.exchange()
			.expectStatus()
			.isOk()
			.expectHeader()
			.contentType(MediaType.APPLICATION_JSON)
			.expectBody(JsonObject.class)
			.value(body -> assertThat(body.get("message").asString()).isEqualTo("Hello tiny!"));
	}

	@Test
	void readsAndWritesAMap() {
		Map<String, Object> request = new LinkedHashMap<>();
		request.put("name", "tiny");
		request.put("count", 2);

		this.client.post()
			.uri("/echo")
			.contentType(MediaType.APPLICATION_JSON)
			.body(request)
			.exchange()
			.expectStatus()
			.isOk()
			.expectBody(JsonObject.class)
			.value(body -> {
				assertThat(body.get("name").asString()).isEqualTo("tiny");
				assertThat(body.get("count").asInteger()).isEqualTo(2);
			});
	}

	@Test
	void sendsAndReceivesRawJson() {
		this.client.post()
			.uri("/echo")
			.contentType(MediaType.APPLICATION_JSON)
			.body("{\"name\":\"tiny\",\"count\":2}")
			.exchange()
			.expectStatus()
			.isOk()
			.expectBody(String.class)
			.value(body -> assertThat(body).isEqualTo("{\"name\":\"tiny\",\"count\":2}"));
	}

	@TestConfiguration(proxyBeanMethods = false)
	static class TinyJsonClientConfiguration {

		@Bean
		RestTestClientBuilderCustomizer tinyJsonMessageConverter() {
			return builder -> builder.configureMessageConverters(
					converters -> converters.withJsonConverter(new TinyJsonHttpMessageConverter()));
		}

	}

}
