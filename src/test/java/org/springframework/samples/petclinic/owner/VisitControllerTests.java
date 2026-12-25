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

import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.samples.petclinic.visit.VisitRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Test class for {@link VisitController}
 *
 * @author Colin But
 */
@WebMvcTest(VisitController.class)
class VisitControllerTests {

	private static final String DESCRIPTION = "description";

	private static final int TEST_PET_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private VisitRepository visits;

	@MockitoBean
	private PetRepository pets;

	@BeforeEach
	void init() {
		Pet pet = new Pet();
		pet.setId(TEST_PET_ID);
		given(this.pets.findByIdAndOwnerId(TEST_PET_ID, 1)).willReturn(pet);
	}

	@Test
	void testInitNewVisitForm() throws Exception {
		mockMvc.perform(get("/owners/1/pets/{petId}/visits/new", TEST_PET_ID))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdateVisitForm"));
	}

	@Test
	void testProcessNewVisitFormSuccess() throws Exception {
		var request = post("/owners/1/pets/{petId}/visits/new", TEST_PET_ID);
		request.param("name", "George");
		request.param(DESCRIPTION, "Visit Description");
		ResultActions result = mockMvc.perform(request);
		result.andExpect(status().is3xxRedirection());
		result.andExpect(view().name("redirect:/owners/{ownerId}"));
	}

	@Test
	void visitUsesThePetFromTheRoute() throws Exception {
		var request = post("/owners/1/pets/1/visits/new");
		request.param("petId", "2");
		request.param(DESCRIPTION, "Checkup");
		mockMvc.perform(request).andExpect(status().is3xxRedirection());
		verify(this.visits).save(argThat(visit -> visit.getPetId() == 1));
	}

	@Test
	void requiresANonBlankDescription() throws Exception {
		var request = post("/owners/1/pets/1/visits/new").param(DESCRIPTION, "  ");
		mockMvc.perform(request).andExpect(model().attributeHasFieldErrors("visit", DESCRIPTION));
	}

	@Test
	void rejectsUnrelatedPets() throws Exception {
		mockMvc.perform(get("/owners/2/pets/1/visits/new")).andExpect(status().isNotFound());
		mockMvc.perform(post("/owners/2/pets/1/visits/new")).andExpect(status().isNotFound());
	}

	@Test
	void testProcessNewVisitFormHasErrors() throws Exception {
		var request = post("/owners/1/pets/{petId}/visits/new", TEST_PET_ID);
		request.param("name", "George");
		ResultActions result = mockMvc.perform(request);
		result.andExpect(model().attributeHasErrors("visit"));
		result.andExpect(status().isOk());
		result.andExpect(view().name("pets/createOrUpdateVisitForm"));
	}

}
