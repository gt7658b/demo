package com.example.demo.utils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import com.example.demo.model.Listing;
import com.example.demo.model.SearchCriteria;

public final class Ranking {
	private static final float RELEVANCE_SCORE_WEIGHT = 0.6f;
	private static final float RECENCY_SCORE_WEIGHT = 1 - RELEVANCE_SCORE_WEIGHT;

	// This value is fixed for now, but can be made configurable in the future if needed, which
	// needs code refactoring.
	private static final int LIST_DATE_RECENCYBUCKET_SIZE = 4;

	private Ranking() {
	}

	public static float calculateRelevanceScore(Listing listing, SearchCriteria searchCriteria) {
		Integer minBedrooms = searchCriteria.minBedrooms();
		if (minBedrooms != null
				&& (listing.bedrooms() == minBedrooms
						|| listing.bedrooms() == minBedrooms + 1)) {
			return 2.0f;
		}
		return 1.0f;
	}

	public static float calculateRecencyScore(String listedDate, List<LocalDate> dateBucket) {
		LocalDate date = LocalDate.parse(listedDate);
		if (date.isAfter(dateBucket.get(0))) {
			return 5.0f;
		}
		if (date.isAfter(dateBucket.get(1))) {
			return 4.0f;
		}
		if (date.isAfter(dateBucket.get(2))) {
			return 3.0f;
		}
		if (date.isAfter(dateBucket.get(3))) {
			return 2.0f;
		}
		return 1.0f;
	}

	public static List<LocalDate> getListingDatesRecencyBucket(List<Listing> listings) {
		List<LocalDate> listDates = listings.stream()
				.map(listing -> LocalDate.parse(listing.listedDate()))
				.sorted(Comparator.reverseOrder())
				.toList();

		List<LocalDate> dateBucket = new ArrayList<>();
		int size = listDates.size();
		for (int i = 1; i <= LIST_DATE_RECENCYBUCKET_SIZE; i++) {
			int index = size / (LIST_DATE_RECENCYBUCKET_SIZE + 1) * i;
			dateBucket.add(listDates.get(index));
		}
		
		return dateBucket;
	}

	public static float calculateRankingScore(
			Listing listing, SearchCriteria searchCriteria, List<LocalDate> dateBucket) {
		return calculateRelevanceScore(listing, searchCriteria) *RELEVANCE_SCORE_WEIGHT
				+ calculateRecencyScore(listing.listedDate(), dateBucket) * RECENCY_SCORE_WEIGHT;
	}
}
