package com.example.demo.utils;

import java.time.LocalDate;

import com.example.demo.model.Listing;
import com.example.demo.model.SearchCriteria;

public final class Ranking {

	private Ranking() {
	}

	public static float calculateRelevanceScore(Listing listing, SearchCriteria searchCriteria) {
		Integer minBedrooms = searchCriteria.minBedrooms();
		if (minBedrooms != null
				&& (listing.bedrooms() == minBedrooms
						|| (long) listing.bedrooms() == (long) minBedrooms + 1)) {
			return 2.0f;
		}
		return 1.0f;
	}

	public static float calculateRecencyScore(String listedDate) {
		LocalDate date = LocalDate.parse(listedDate);
		LocalDate today = LocalDate.now();
		if (!date.isBefore(today.minusWeeks(1))) {
			return 3.0f;
		}
		if (!date.isBefore(today.minusMonths(1))) {
			return 2.0f;
		}
		return 1.0f;
	}

	public static float calculateRankingScore(Listing listing, SearchCriteria searchCriteria) {
		return calculateRelevanceScore(listing, searchCriteria)
				+ calculateRecencyScore(listing.listedDate());
	}
}
