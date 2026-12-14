package com.example.tinyjson.yavi;

import am.ik.json.JsonArray;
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
class TinyJsonYaviApplicationTest {

	@Autowired
	RestTestClient client;

	@Test
	void instantiatesWithYaviAndWritesBack() {
		this.client.post()
			.uri("/person")
			.contentType(MediaType.APPLICATION_JSON)
			.body("{\"name\":\"tiny\",\"age\":3}")
			.exchange()
			.expectStatus()
			.isOk()
			.expectHeader()
			.contentType(MediaType.APPLICATION_JSON)
			.expectBody(JsonObject.class)
			.value(body -> {
				assertThat(body.get("name").asString()).isEqualTo("tiny");
				assertThat(body.get("age").asInteger()).isEqualTo(3);
			});
	}

	@Test
	void rejectsInvalidInput() {
		this.client.post()
			.uri("/person")
			.contentType(MediaType.APPLICATION_JSON)
			.body("{\"name\":\" \",\"age\":0}")
			.exchange()
			.expectStatus()
			.isBadRequest()
			.expectBody(JsonArray.class)
			.value(body -> {
				assertThat(body.values()).extracting(node -> node.asObject().get("name").asString())
					.containsExactly("name", "age");
				assertThat(body.values()).extracting(node -> node.asObject().get("messageKey").asString())
					.containsExactly("charSequence.notBlank", "numeric.positive");
			});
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
