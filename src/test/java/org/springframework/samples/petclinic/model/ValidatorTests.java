/*
 * Copyright 2012-2019 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.springframework.samples.petclinic.model;

import java.util.List;
import java.util.Locale;
import java.util.Set;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;

import org.junit.jupiter.api.Test;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Michael Isvy Simple test to make sure that Bean Validation is working (useful
 * when upgrading to a new version of Hibernate Validator/ Bean Validation)
 */
class ValidatorTests {

	private Validator createValidator() {
		LocalValidatorFactoryBean localValidatorFactoryBean = new LocalValidatorFactoryBean();
		localValidatorFactoryBean.afterPropertiesSet();
		return localValidatorFactoryBean;
	}

	@Test
	void shouldNotValidateWhenFirstNameEmpty() {

		LocaleContextHolder.setLocale(Locale.ENGLISH);
		Person person = new Person();
		person.setFirstName("");
		person.setLastName("smith");

		Validator validator = createValidator();
		Set<ConstraintViolation<Person>> constraintViolations = validator.validate(person);

		assertThat(constraintViolations).hasSize(1);
		ConstraintViolation<Person> violation = constraintViolations.iterator().next();
		assertThat(violation.getPropertyPath().toString()).isEqualTo("firstName");
		assertThat(violation.getMessage()).isEqualTo("must not be blank");
	}

	private Owner sampleOwner() {
		Owner owner = new Owner();
		owner.setFirstName("A".repeat(30));
		owner.setLastName("B".repeat(30));
		owner.setAddress("C".repeat(255));
		owner.setCity("D".repeat(80));
		owner.setTelephone("00000000001234567890");
		return owner;
	}

	private void assertAllFieldsRejected(Owner owner) {
		Set<ConstraintViolation<Owner>> violations = createValidator().validate(owner);
		List<String> fields = violations.stream().map(v -> v.getPropertyPath().toString()).toList();
		assertThat(fields).containsExactlyInAnyOrder("firstName", "lastName", "address", "city", "telephone");
	}

	@Test
	void acceptsValuesAtTheOwnerColumnLimits() {
		assertThat(createValidator().validate(sampleOwner())).isEmpty();
	}

	@Test
	void rejectsFieldsThatExceedTheOwnerColumns() {
		Owner owner = sampleOwner();
		owner.setFirstName("A".repeat(31));
		owner.setLastName("B".repeat(31));
		owner.setAddress("C".repeat(256));
		owner.setCity("D".repeat(81));
		owner.setTelephone("0".repeat(21));

		assertAllFieldsRejected(owner);
	}

	@Test
	void rejectsWhitespaceAndNonTelephoneNumbers() {
		Owner owner = sampleOwner();
		String blank = "   ";
		owner.setFirstName(blank);
		owner.setLastName(blank);
		owner.setAddress(blank);
		owner.setCity(blank);
		owner.setTelephone("1E5");

		assertAllFieldsRejected(owner);
	}

}
