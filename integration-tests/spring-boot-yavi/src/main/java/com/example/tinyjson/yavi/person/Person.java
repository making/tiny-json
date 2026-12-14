package com.example.tinyjson.yavi.person;

import am.ik.yavi.input.ObjectInputValidator;
import am.ik.yavi.validator.Yavi;

public record Person(String name, int age) {

	public static final ObjectInputValidator.Reversible<Person> VALIDATOR = Yavi.reversibleSchema()
		._string("name", c -> c.notBlank())
		._integer("age", c -> c.positive())
		.fromMapReversible(Person::new, Person::name, Person::age);

}
