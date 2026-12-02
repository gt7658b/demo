package com.example.demo.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.Listing;
import com.example.demo.service.ListingService;

@RestController
@RequestMapping("/api/listings")
public class ListingController {

	private final ListingService listingService;

	public ListingController(ListingService listingService) {
		this.listingService = listingService;
	}

	@GetMapping
	public List<Listing> findListings(
			@RequestParam(required = false) BigDecimal minPrice,
			@RequestParam(required = false) BigDecimal maxPrice,
			@RequestParam(required = false) Integer minBedrooms,
			@RequestParam(required = false) String city,
			@RequestParam(required = false) String keyword) {
		return listingService.findListings(minPrice, maxPrice, minBedrooms, city, keyword);
	}
}
