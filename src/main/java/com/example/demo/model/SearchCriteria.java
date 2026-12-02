package com.example.demo.model;

import java.math.BigDecimal;

public record SearchCriteria(
		BigDecimal minPrice,
		BigDecimal maxPrice,
		Integer minBedrooms,
		String city,
		String keyword) {
}
