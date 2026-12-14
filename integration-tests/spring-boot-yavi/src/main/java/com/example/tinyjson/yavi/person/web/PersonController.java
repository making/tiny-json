package com.example.tinyjson.yavi.person.web;

import am.ik.json.JsonNode;
import am.ik.json.yavi.TinyJsonReader;
import am.ik.json.yavi.TinyJsonWriter;
import am.ik.yavi.core.ValueValidator;
import com.example.tinyjson.yavi.person.Person;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PersonController {

	private static final Logger log = LoggerFactory.getLogger(PersonController.class);

	private static final ValueValidator<JsonNode, Person> INPUT_VALIDATOR = Person.VALIDATOR
		.readingWith(TinyJsonReader.INSTANCE);

	@PostMapping("/person")
	public JsonNode create(@RequestBody JsonNode request) {
		Person person = INPUT_VALIDATOR.validated(request);
		log.info("Instantiated {}", person);
		return TinyJsonWriter.INSTANCE.write(Person.VALIDATOR.toMap(person));
	}

}
