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

import java.time.LocalDate;
import java.util.Collections;

import org.assertj.core.util.Lists;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.samples.petclinic.visit.Visit;
import org.springframework.samples.petclinic.visit.VisitRepository;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.ResultActions;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasProperty;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

/**
 * Test class for {@link OwnerController}
 *
 * @author Colin But
 */
@WebMvcTest(OwnerController.class)
class OwnerControllerTests {

	private static final String OWNER = "owner";

	private static final String FIRST_NAME = "firstName";

	private static final String LAST_NAME = "lastName";

	private static final String ADDRESS = "address";

	private static final String CITY = "city";

	private static final String TELEPHONE = "telephone";

	private static final String GIVEN_NAME = "Joe";

	private static final String SURNAME = "Bloggs";

	private static final String HOME_CITY = "London";

	private static final String SAMPLE_SURNAME = "Franklin";

	private static final String OWNER_FORM = "owners/createOrUpdateOwnerForm";

	private static final int TEST_OWNER_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private OwnerRepository owners;

	@MockitoBean
	private VisitRepository visits;

	private Owner george;

	@BeforeEach
	void setup() {
		george = new Owner();
		george.setId(TEST_OWNER_ID);
		george.setFirstName("George");
		george.setLastName(SAMPLE_SURNAME);
		george.setAddress("110 W. Liberty St.");
		george.setCity("Madison");
		george.setTelephone("6085551023");
		Pet max = new Pet();
		PetType dog = new PetType();
		dog.setName("dog");
		max.setId(1);
		max.setType(dog);
		max.setName("Max");
		max.setBirthDate(LocalDate.now());
		george.setPetsInternal(Collections.singleton(max));
		given(this.owners.findById(TEST_OWNER_ID)).willReturn(george);
		Visit visit = new Visit();
		visit.setDate(LocalDate.now());
		given(this.visits.findByPetId(max.getId())).willReturn(Collections.singletonList(visit));
	}

	@Test
	void testInitCreationForm() throws Exception {
		ResultActions result = mockMvc.perform(get("/owners/new"));
		result.andExpect(status().isOk());
		result.andExpect(model().attributeExists(OWNER));
		result.andExpect(view().name(OWNER_FORM));
	}

	@Test
	void testProcessCreationFormSuccess() throws Exception {
		MockHttpServletRequestBuilder request = post("/owners/new");
		request.param(FIRST_NAME, GIVEN_NAME);
		request.param(LAST_NAME, SURNAME);
		request.param(ADDRESS, "123 Caramel Street");
		request.param(CITY, HOME_CITY);
		request.param(TELEPHONE, "01316761638");
		ResultActions result = mockMvc.perform(request);
		result.andExpect(status().is3xxRedirection());
	}

	@Test
	void testProcessCreationFormHasErrors() throws Exception {
		MockHttpServletRequestBuilder request = post("/owners/new");
		request.param(FIRST_NAME, GIVEN_NAME);
		request.param(LAST_NAME, SURNAME);
		request.param(CITY, HOME_CITY);
		ResultActions result = mockMvc.perform(request);
		result.andExpect(status().isOk());
		result.andExpect(model().attributeHasErrors(OWNER));
		result.andExpect(model().attributeHasFieldErrors(OWNER, ADDRESS));
		result.andExpect(model().attributeHasFieldErrors(OWNER, TELEPHONE));
		result.andExpect(view().name(OWNER_FORM));
	}

	@Test
	void testInitFindForm() throws Exception {
		ResultActions result = mockMvc.perform(get("/owners/find"));
		result.andExpect(status().isOk());
		result.andExpect(model().attributeExists(OWNER));
		result.andExpect(view().name("owners/findOwners"));
	}

	@Test
	void testProcessFindFormSuccess() throws Exception {
		given(this.owners.findByLastName("")).willReturn(Lists.newArrayList(george, new Owner()));
		ResultActions result = mockMvc.perform(get("/owners"));
		result.andExpect(status().isOk());
		result.andExpect(view().name("owners/ownersList"));
	}

	@Test
	void testProcessFindFormByLastName() throws Exception {
		given(this.owners.findByLastName(george.getLastName())).willReturn(Lists.newArrayList(george));
		MockHttpServletRequestBuilder request = get("/owners");
		request.param(LAST_NAME, SAMPLE_SURNAME);
		ResultActions result = mockMvc.perform(request);
		result.andExpect(status().is3xxRedirection());
		result.andExpect(view().name("redirect:/owners/" + TEST_OWNER_ID));
	}

	@Test
	void testProcessFindFormNoOwnersFound() throws Exception {
		MockHttpServletRequestBuilder request = get("/owners");
		request.param(LAST_NAME, "Unknown Surname");
		ResultActions result = mockMvc.perform(request);
		result.andExpect(status().isOk());
		result.andExpect(model().attributeHasFieldErrors(OWNER, LAST_NAME));
		result.andExpect(model().attributeHasFieldErrorCode(OWNER, LAST_NAME, "notFound"));
		result.andExpect(view().name("owners/findOwners"));
	}

	@Test
	void testInitUpdateOwnerForm() throws Exception {
		ResultActions result = mockMvc.perform(get("/owners/{ownerId}/edit", TEST_OWNER_ID));
		result.andExpect(status().isOk());
		result.andExpect(model().attributeExists(OWNER));
		result.andExpect(model().attribute(OWNER, hasProperty(LAST_NAME, is(SAMPLE_SURNAME))));
		result.andExpect(model().attribute(OWNER, hasProperty(FIRST_NAME, is("George"))));
		result.andExpect(model().attribute(OWNER, hasProperty(ADDRESS, is("110 W. Liberty St."))));
		result.andExpect(model().attribute(OWNER, hasProperty(CITY, is("Madison"))));
		result.andExpect(model().attribute(OWNER, hasProperty(TELEPHONE, is("6085551023"))));
		result.andExpect(view().name(OWNER_FORM));
	}

	@Test
	void testProcessUpdateOwnerFormSuccess() throws Exception {
		MockHttpServletRequestBuilder request = post("/owners/{ownerId}/edit", TEST_OWNER_ID);
		request.param(FIRST_NAME, GIVEN_NAME);
		request.param(LAST_NAME, SURNAME);
		request.param(ADDRESS, "123 Caramel Street");
		request.param(CITY, HOME_CITY);
		request.param(TELEPHONE, "01616291589");
		ResultActions result = mockMvc.perform(request);
		result.andExpect(status().is3xxRedirection());
		result.andExpect(view().name("redirect:/owners/{ownerId}"));
	}

	@Test
	void testProcessUpdateOwnerFormHasErrors() throws Exception {
		MockHttpServletRequestBuilder request = post("/owners/{ownerId}/edit", TEST_OWNER_ID);
		request.param(FIRST_NAME, GIVEN_NAME);
		request.param(LAST_NAME, SURNAME);
		request.param(CITY, HOME_CITY);
		ResultActions result = mockMvc.perform(request);
		result.andExpect(status().isOk());
		result.andExpect(model().attributeHasErrors(OWNER));
		result.andExpect(model().attributeHasFieldErrors(OWNER, ADDRESS));
		result.andExpect(model().attributeHasFieldErrors(OWNER, TELEPHONE));
		result.andExpect(view().name(OWNER_FORM));
	}

	@Test
	void missingOwnerReturnsNotFound() throws Exception {
		mockMvc.perform(get("/owners/999")).andExpect(status().isNotFound());
		mockMvc.perform(get("/owners/999/edit")).andExpect(status().isNotFound());
	}

	@Test
	void testShowOwner() throws Exception {
		ResultActions result = mockMvc.perform(get("/owners/{ownerId}", TEST_OWNER_ID));
		result.andExpect(status().isOk());
		result.andExpect(model().attribute(OWNER, hasProperty(LAST_NAME, is(SAMPLE_SURNAME))));
		result.andExpect(model().attribute(OWNER, hasProperty(FIRST_NAME, is("George"))));
		result.andExpect(model().attribute(OWNER, hasProperty(ADDRESS, is("110 W. Liberty St."))));
		result.andExpect(model().attribute(OWNER, hasProperty(CITY, is("Madison"))));
		result.andExpect(model().attribute(OWNER, hasProperty(TELEPHONE, is("6085551023"))));
		result.andExpect(model().attribute(OWNER, hasProperty("pets", not(empty()))));
		Owner found = (Owner) result.andReturn().getModelAndView().getModel().get(OWNER);
		org.assertj.core.api.Assertions.assertThat(found.getPets().get(0).getVisits()).isNotEmpty();
		result.andExpect(view().name("owners/ownerDetails"));
	}

}
