package com.example.tinyjson.greeting.web;

import java.util.Map;
import java.util.Objects;

import am.ik.json.JsonObject;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GreetingController {

	@PostMapping("/hello")
	public JsonObject hello(@RequestBody JsonObject request) {
		String name = Objects.requireNonNull(request.get("name").asString(), "name is required");
		return new JsonObject().put("message", "Hello " + name + "!");
	}

	@PostMapping("/echo")
	public Map<String, Object> echo(@RequestBody Map<String, Object> request) {
		return request;
	}

}
