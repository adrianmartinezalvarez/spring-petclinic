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

package org.springframework.samples.petclinic.owner;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.assertj.core.util.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/**
 * Test class for the {@link PetController}
 *
 * @author Colin But
 */
@WebMvcTest(value = PetController.class,
		includeFilters = @ComponentScan.Filter(value = PetTypeFormatter.class, type = FilterType.ASSIGNABLE_TYPE))
class PetControllerTests {

	private static final String EDIT_ROUTE = "/owners/{ownerId}/pets/{petId}/edit";

	private static final String PET = "pet";

	private static final String HAMSTER = "hamster";

	private static final String PET_FORM = "pets/createOrUpdatePetForm";

	private static final String NAME = "name";

	private static final String PET_NAME = "Betty";

	private static final String TYPE = "type";

	private static final String BIRTH_DATE = "birthDate";

	private static final String SAMPLE_DATE = "2015-02-12";

	private static final int TEST_OWNER_ID = 1;

	private static final int TEST_PET_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private PetRepository pets;

	@MockitoBean
	private OwnerRepository owners;

	@BeforeEach
	void setup() {
		PetType cat = new PetType();
		cat.setId(3);
		cat.setName(HAMSTER);
		given(this.pets.findPetTypes()).willReturn(Lists.newArrayList(cat));
		Owner owner = new Owner();
		owner.setId(TEST_OWNER_ID);
		Pet pet = new Pet();
		pet.setId(TEST_PET_ID);
		pet.setOwner(owner);
		given(this.owners.findById(TEST_OWNER_ID)).willReturn(owner);
		given(this.pets.findByIdAndOwnerId(TEST_PET_ID, TEST_OWNER_ID)).willReturn(pet);

	}

	@Test
	void testInitCreationForm() throws Exception {
		ResultActions result = mockMvc.perform(get("/owners/{ownerId}/pets/new", TEST_OWNER_ID));
		result.andExpect(status().isOk());
		result.andExpect(view().name(PET_FORM));
		result.andExpect(model().attributeExists(PET));
	}

	@Test
	void testProcessCreationFormSuccess() throws Exception {
		MockHttpServletRequestBuilder request = post("/owners/{ownerId}/pets/new", TEST_OWNER_ID);
		request.param(NAME, PET_NAME);
		request.param(TYPE, HAMSTER);
		request.param(BIRTH_DATE, SAMPLE_DATE);
		ResultActions result = mockMvc.perform(request);
		result.andExpect(status().is3xxRedirection());
		result.andExpect(view().name("redirect:/owners/{ownerId}"));
	}

	@Test
	void testProcessCreationFormHasErrors() throws Exception {
		MockHttpServletRequestBuilder request = post("/owners/{ownerId}/pets/new", TEST_OWNER_ID);
		request.param(NAME, PET_NAME);
		request.param(BIRTH_DATE, SAMPLE_DATE);
		ResultActions result = mockMvc.perform(request);
		result.andExpect(model().attributeHasNoErrors("owner"));
		result.andExpect(model().attributeHasErrors(PET));
		result.andExpect(model().attributeHasFieldErrors(PET, TYPE));
		result.andExpect(model().attributeHasFieldErrorCode(PET, TYPE, "required"));
		result.andExpect(status().isOk());
		result.andExpect(view().name(PET_FORM));
	}

	@Test
	void rejectsBlankNames() throws Exception {
		MockHttpServletRequestBuilder request = post("/owners/1/pets/new");
		request.param(NAME, "   ");
		request.param(TYPE, HAMSTER);
		request.param(BIRTH_DATE, SAMPLE_DATE);
		ResultActions result = mockMvc.perform(request);
		result.andExpect(model().attributeHasFieldErrors(PET, NAME));
	}

	@Test
	void cannotEditAPetOutsideTheSelectedOwner() throws Exception {
		mockMvc.perform(get("/owners/1/pets/2/edit")).andExpect(status().isNotFound());
		mockMvc.perform(post("/owners/1/pets/2/edit")).andExpect(status().isNotFound());
	}

	@Test
	void editUsesThePetFromTheRoute() throws Exception {
		MockHttpServletRequestBuilder request = post("/owners/1/pets/1/edit");
		request.param("id", "2");
		request.param(NAME, PET_NAME);
		request.param(TYPE, HAMSTER);
		request.param(BIRTH_DATE, SAMPLE_DATE);
		mockMvc.perform(request).andExpect(status().is3xxRedirection());
		org.mockito.Mockito.verify(this.pets).save(org.mockito.ArgumentMatchers.argThat(pet -> pet.getId() == 1));
	}

	@Test
	void testInitUpdateForm() throws Exception {
		ResultActions result = mockMvc.perform(get(EDIT_ROUTE, TEST_OWNER_ID, TEST_PET_ID));
		result.andExpect(status().isOk());
		result.andExpect(model().attributeExists(PET));
		result.andExpect(view().name(PET_FORM));
	}

	@Test
	void testProcessUpdateFormSuccess() throws Exception {
		MockHttpServletRequestBuilder request = post(EDIT_ROUTE, TEST_OWNER_ID, TEST_PET_ID);
		request.param(NAME, PET_NAME);
		request.param(TYPE, HAMSTER);
		request.param(BIRTH_DATE, SAMPLE_DATE);
		ResultActions result = mockMvc.perform(request);
		result.andExpect(status().is3xxRedirection());
		result.andExpect(view().name("redirect:/owners/{ownerId}"));
	}

	@Test
	void testProcessUpdateFormHasErrors() throws Exception {
		MockHttpServletRequestBuilder request = post(EDIT_ROUTE, TEST_OWNER_ID, TEST_PET_ID);
		request.param(NAME, PET_NAME);
		request.param(BIRTH_DATE, "2015/02/12");
		ResultActions result = mockMvc.perform(request);
		result.andExpect(model().attributeHasNoErrors("owner"));
		result.andExpect(model().attributeHasErrors(PET));
		result.andExpect(status().isOk());
		result.andExpect(view().name(PET_FORM));
	}

}
