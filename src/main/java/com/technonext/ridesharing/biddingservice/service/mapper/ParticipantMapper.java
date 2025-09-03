package com.technonext.ridesharing.biddingservice.service.mapper;

import com.technonext.ridesharing.biddingservice.model.entity.SessionParticipant;
import com.technonext.ridesharing.biddingservice.model.enums.ParticipantRole;
import com.technonext.ridesharing.biddingservice.model.dto.request.BiddingSessionRequest;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class ParticipantMapper {

    public SessionParticipant mapToUserParticipant(BiddingSessionRequest.User userDto) {
        return SessionParticipant.builder()
                .id(UUID.randomUUID().toString())
                .participantId(userDto.getParticipantId())
                .role(ParticipantRole.USER)
                .fullName(userDto.getFullName())
                .mobileNumber(userDto.getMobileNumber())
                .profilePicturePath(userDto.getProfilePicturePath())
                .rating(userDto.getRating())
                .currentLatitude(userDto.getCurrentLatitude())
                .currentLongitude(userDto.getCurrentLongitude())
                .biddingEnabled(userDto.getBiddingEnabled())
                .autoAccept(userDto.getUserPreference().getAutoAccept())
                .preferredFare(userDto.getUserPreference().getPreferredFare())
                .preferredFareCurrency(userDto.getUserPreference().getPreferredFareCurrency())
                .build();
    }

    public SessionParticipant mapToDriverParticipant(BiddingSessionRequest.Driver driverDto) {
        return SessionParticipant.builder()
                .id(UUID.randomUUID().toString())
                .participantId(driverDto.getParticipantId())
                .role(ParticipantRole.DRIVER)
                .fullName(driverDto.getFullName())
                .mobileNumber(driverDto.getMobileNumber())
                .profilePicturePath(driverDto.getProfilePicturePath())
                .rating(driverDto.getRating())
                .currentLatitude(driverDto.getCurrentLatitude())
                .currentLongitude(driverDto.getCurrentLongitude())
                .biddingEnabled(driverDto.getBiddingEnabled())
                .build();
    }

    public List<SessionParticipant> mapToDriverParticipantList(List<BiddingSessionRequest.Driver> driverDtoList) {
        return driverDtoList.stream()
                .map(this::mapToDriverParticipant)
                .collect(Collectors.toList());
    }

    public String findParticipantName(SessionParticipant userDetails,
                                      List<SessionParticipant> driverDetailsList,
                                      String participantId) {
        // Check if it's the user
        if (userDetails.getParticipantId().equals(participantId)) {
            return userDetails.getFullName();
        }

        // Check if it's one of the drivers
        return driverDetailsList.stream()
                .filter(driver -> driver.getParticipantId().equals(participantId))
                .findFirst()
                .map(SessionParticipant::getFullName)
                .orElse("Unknown Participant");
    }
}