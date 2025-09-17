package com.technonext.ridesharing.biddingservice.repository;

import com.technonext.ridesharing.biddingservice.model.entity.SessionParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SessionParticipantRepository extends JpaRepository<SessionParticipant, String> {
}