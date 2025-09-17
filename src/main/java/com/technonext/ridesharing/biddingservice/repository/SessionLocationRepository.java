package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.SessionLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionLocationRepository extends JpaRepository<SessionLocation, String> {
}