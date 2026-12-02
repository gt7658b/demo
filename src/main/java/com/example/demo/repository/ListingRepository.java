package com.example.demo.repository;

import java.util.List;

import com.example.demo.model.Listing;

public interface ListingRepository {

	List<Listing> findAll();
}
