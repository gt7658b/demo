package com.example.demo.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.example.demo.model.Listing;
import com.example.demo.repository.ListingRepository;

@Service
public class ListingService {

	private final ListingRepository listingRepository;

	public ListingService(ListingRepository listingRepository) {
		this.listingRepository = listingRepository;
	}

	public List<Listing> findListings(
			BigDecimal minPrice,
			BigDecimal maxPrice,
			Integer minBedrooms,
			String city,
			String keyword) {
		if ((minPrice != null && minPrice.signum() < 0)
				|| (maxPrice != null && maxPrice.signum() < 0)
				|| (minBedrooms != null && minBedrooms < 0)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Filter values cannot be negative");
		}
		if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "minPrice cannot be greater than maxPrice");
		}

		String normalizedCity = normalize(city);
		String normalizedKeyword = normalize(keyword);

		return listingRepository.findAll().stream()
				.filter(listing -> minPrice == null || listing.price().compareTo(minPrice) >= 0)
				.filter(listing -> maxPrice == null || listing.price().compareTo(maxPrice) <= 0)
				.filter(listing -> minBedrooms == null || listing.bedrooms() >= minBedrooms)
				.filter(listing -> normalizedCity == null || listing.city().equalsIgnoreCase(normalizedCity))
				.filter(listing -> normalizedKeyword == null
						|| listing.description().toLowerCase(Locale.ROOT).contains(normalizedKeyword))
				.toList();
	}

	private String normalize(String value) {
		if (value == null || value.isBlank()) {
			return null;
		}
		return value.trim().toLowerCase(Locale.ROOT);
	}
}
