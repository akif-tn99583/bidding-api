package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.FareDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FareDetailsRepository extends JpaRepository<FareDetails, String> {
}