package com.example.tinyjson.yavi;

import am.ik.json.JsonArray;
import am.ik.json.JsonNode;
import am.ik.json.JsonObject;
import am.ik.yavi.core.ConstraintViolationsException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class TinyJsonExceptionHandler {

	@ExceptionHandler(ConstraintViolationsException.class)
	public ResponseEntity<JsonNode> handle(ConstraintViolationsException ex) {
		JsonArray errors = new JsonArray();
		ex.violations()
			.forEach(violation -> errors.add(new JsonObject().put("name", violation.name())
				.put("messageKey", violation.messageKey())
				.toNode()));
		return ResponseEntity.badRequest().body(errors.toNode());
	}

}
