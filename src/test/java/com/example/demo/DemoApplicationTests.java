package com.example.demo;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.controller.ApiExceptionHandler;
import com.example.demo.exception.ListingDataUnavailableException;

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
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("maxPrice must be greater than minPrice"));
	}

	@Test
	void rejectsEqualPriceBounds() throws Exception {
		mockMvc.perform(get("/api/listings")
						.param("minPrice", "500000")
						.param("maxPrice", "500000"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("maxPrice must be greater than minPrice"));
	}

	@Test
	void rejectsZeroPrices() throws Exception {
		mockMvc.perform(get("/api/listings").param("minPrice", "0"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Prices must be greater than 0"));
	}

	@Test
	void rejectsZeroMaximumPrice() throws Exception {
		mockMvc.perform(get("/api/listings").param("maxPrice", "0"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Prices must be greater than 0"));
	}

	@Test
	void rejectsZeroMinimumBedrooms() throws Exception {
		mockMvc.perform(get("/api/listings").param("minBedrooms", "0"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("minBedrooms must be greater than 0"));
	}

	@Test
	void rejectsPricesWithMoreThanTwoDecimalPlaces() throws Exception {
		mockMvc.perform(get("/api/listings").param("maxPrice", "500000.001"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Number format not correct"));
	}

	@Test
	void rejectsMalformedNumberFiltersWithTheExpectedMessage() throws Exception {
		mockMvc.perform(get("/api/listings").param("minPrice", "not-a-number"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Number format not correct"));
	}

	@Test
	void rejectsNonIntegerBedroomFiltersWithTheExpectedMessage() throws Exception {
		mockMvc.perform(get("/api/listings").param("minBedrooms", "2.5"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.message").value("Number format not correct"));
	}

	@Test
	void reportsWhenListingDataIsUnavailable() {
		ResponseEntity<?> response = new ApiExceptionHandler()
				.handleUnavailableData(new ListingDataUnavailableException("Listing data is missing", null));

		assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
		assertEquals(Map.of("message", "System not available now"), response.getBody());
	}
}
