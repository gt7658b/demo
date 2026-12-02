package com.example.demo;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.hamcrest.Matchers.containsString;

@SpringBootTest
@AutoConfigureMockMvc
class DemoApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void servesTheListingsUiAtTheApplicationRoot() throws Exception {
		mockMvc.perform(get("/index.html"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("<title>Listing Search</title>")));
	}

	@Test
	void filtersListingsByAllCriteria() throws Exception {
		mockMvc.perform(get("/api/listings")
						.param("minPrice", "500000")
						.param("maxPrice", "530000")
						.param("minBedrooms", "3")
						.param("city", "sPrInGfIeLd")
						.param("keyword", "YARD"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2))
				.andExpect(jsonPath("$[0].id").value("A2"))
				.andExpect(jsonPath("$[1].id").value("B8"));
	}

	@Test
	void returnsAllListingsWhenNoFiltersAreProvided() throws Exception {
		mockMvc.perform(get("/api/listings"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(12));
	}

	@Test
	void rejectsAnInvalidPriceRange() throws Exception {
		mockMvc.perform(get("/api/listings")
						.param("minPrice", "600000")
						.param("maxPrice", "500000"))
				.andExpect(status().isBadRequest());
	}
}
