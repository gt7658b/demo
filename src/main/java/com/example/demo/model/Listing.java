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
		BigDecimal bathrooms,
		int sqft,
		BigDecimal latitude,
		BigDecimal longitude,
		String listedDate,
		String status,
		String description) {
}
