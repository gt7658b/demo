package com.example.demo.model;

import java.math.BigDecimal;

public record Listing(
		String id,
		String source,
		String address,
		String city,
		String state,
		String zip,
		BigDecimal price,
		int bedrooms,
		float bathrooms,
		int sqft,
		float latitude,
		float longitude,
		String listedDate,
		String status,
		String description,
		Float rankingScore) {

	public Listing withRankingScore(float rankingScore) {
		return new Listing(id, source, address, city, state, zip, price, bedrooms, bathrooms,
				sqft, latitude, longitude, listedDate, status, description, rankingScore);
	}
}
