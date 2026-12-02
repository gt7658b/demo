package com.example.demo.repository;

import java.io.IOException;
import java.util.List;

import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Listing;
import tools.jackson.databind.ObjectMapper;

@Repository
public class JsonListingRepository implements ListingRepository {

	private final List<Listing> listings;

	public JsonListingRepository(ObjectMapper objectMapper) {
		try (var inputStream = new ClassPathResource("static/sample_listings.json").getInputStream()) {
			this.listings = List.of(objectMapper.readValue(inputStream, Listing[].class));
		} catch (IOException exception) {
			throw new IllegalStateException("Could not load static/sample_listings.json", exception);
		}
	}

	@Override
	public List<Listing> findAll() {
		return listings;
	}
}
