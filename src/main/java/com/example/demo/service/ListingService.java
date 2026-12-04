package com.example.demo.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;

import com.example.demo.exception.ListingValidationException;
import com.example.demo.model.Listing;
import com.example.demo.model.SearchCriteria;
import com.example.demo.repository.ListingRepository;
import com.example.demo.utils.Ranking;

@Service
public class ListingService {

	private final ListingRepository listingRepository;

	public ListingService(ListingRepository listingRepository) {
		this.listingRepository = listingRepository;
	}

	public List<Listing> findListings(
			String minPrice,
			String maxPrice,
			String minBedrooms,
			String city,
			String keyword) {
		BigDecimal parsedMinPrice = parseDecimal(minPrice);
		BigDecimal parsedMaxPrice = parseDecimal(maxPrice);
		Integer parsedMinBedrooms = parseInteger(minBedrooms);

		if ((parsedMinPrice != null && parsedMinPrice.signum() <= 0)
				|| (parsedMaxPrice != null && parsedMaxPrice.signum() <= 0)) {
			throw new ListingValidationException("Prices must be greater than 0");
		}
		if (parsedMinPrice != null && parsedMaxPrice != null
				&& parsedMaxPrice.compareTo(parsedMinPrice) <= 0) {
			throw new ListingValidationException("maxPrice must be greater than minPrice");
		}
		if (parsedMinBedrooms != null && parsedMinBedrooms <= 0) {
			throw new ListingValidationException("minBedrooms must be greater than 0");
		}

		SearchCriteria searchCriteria = new SearchCriteria(
				parsedMinPrice, parsedMaxPrice, parsedMinBedrooms, city, keyword);
		String normalizedCity = normalize(city);
		String normalizedKeyword = normalize(keyword);

		List<Listing> listings = listingRepository.findAll().stream()
				.filter(listing -> searchCriteria.minPrice() == null
						|| listing.price().compareTo(searchCriteria.minPrice()) >= 0)
				.filter(listing -> searchCriteria.maxPrice() == null
						|| listing.price().compareTo(searchCriteria.maxPrice()) <= 0)
				.filter(listing -> searchCriteria.minBedrooms() == null
						|| listing.bedrooms() >= searchCriteria.minBedrooms())
				.filter(listing -> normalizedCity == null || listing.city().equalsIgnoreCase(normalizedCity))
				.filter(listing -> normalizedKeyword == null
						|| listing.description().toLowerCase(Locale.ROOT).contains(normalizedKeyword))
				.toList();

		List<LocalDate> dateBucket = Ranking.getListingDatesRecencyBucket(listings);

		return listings.stream()
				.map(listing -> listing.withRankingScore(
						Ranking.calculateRankingScore(listing, searchCriteria, dateBucket)))
				.toList();
	}

	private BigDecimal parseDecimal(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}

		try {
			BigDecimal number = new BigDecimal(value.trim());
			if (number.stripTrailingZeros().scale() > 2) {
				throw new ListingValidationException("Number format not correct");
			}
			return number;
		} catch (NumberFormatException exception) {
			throw new ListingValidationException("Number format not correct");
		}
	}

	private Integer parseInteger(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}

		try {
			return Integer.valueOf(value.trim());
		} catch (NumberFormatException exception) {
			throw new ListingValidationException("Number format not correct");
		}
	}

	private String normalize(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim().toLowerCase(Locale.ROOT);
	}
}
