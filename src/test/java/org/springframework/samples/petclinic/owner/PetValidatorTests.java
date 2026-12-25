package org.springframework.samples.petclinic.owner;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.validation.BeanPropertyBindingResult;

import static org.assertj.core.api.Assertions.assertThat;

class PetValidatorTests {

	private BeanPropertyBindingResult validateName(String name) {
		Pet pet = new Pet();
		pet.setBirthDate(LocalDate.of(2020, 1, 1));
		pet.setType(new PetType());
		pet.setName(name);
		BeanPropertyBindingResult errors = new BeanPropertyBindingResult(pet, "pet");
		new PetValidator().validate(pet, errors);
		return errors;
	}

	@Test
	void acceptsANameAtTheColumnLimit() {
		assertThat(validateName("A".repeat(30)).hasErrors()).isFalse();
	}

	@Test
	void rejectsLongerNamesBeforePersistence() {
		BeanPropertyBindingResult errors = validateName("A".repeat(31));
		assertThat(errors.getErrorCount()).isEqualTo(1);
		assertThat(errors.hasFieldErrors("name")).isTrue();
	}

}
