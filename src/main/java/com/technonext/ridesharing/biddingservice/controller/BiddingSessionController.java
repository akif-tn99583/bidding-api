package com.technonext.ridesharing.biddingservice.controller;

import com.technonext.ridesharing.biddingservice.constant.ApiRoutes;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingSessionStatusDictionary;
import com.technonext.ridesharing.biddingservice.exception.BadRequestAlertException;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.common.ApiResponse;
import com.technonext.ridesharing.biddingservice.model.common.MetaData;
import com.technonext.ridesharing.biddingservice.model.dto.request.CreateBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.service.BiddingSessionService;
import com.technonext.ridesharing.biddingservice.util.DateTimeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.technonext.ridesharing.biddingservice.constant.ApiRoutes.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1)
@Tag(name = "Bidding Session Controller Management")
@RequiredArgsConstructor
@Log4j2
public class BiddingSessionController {
    public static final String ENTITY_NAME = "BIDDING_SESSION";
    private final BiddingSessionService biddingSessionService;

    @Operation(
            summary = "Create Bidding Session",
            description = "Create a new bidding session for drivers and users"
    )
    @PostMapping(ApiRoutes.BiddingSessionController.CREATE_SESSION)
    public ResponseEntity<ApiResponse<BiddingSessionResponse>> createBiddingSession(
            @Valid @RequestBody CreateBiddingSessionRequest request
    ) {
        try {
            BiddingSessionResponse response = biddingSessionService.createBiddingSession(request);
            return ResponseEntity.ok(
                    ApiResponse.<BiddingSessionResponse>builder()
                            .status(BiddingSessionStatusDictionary.SESSION_CREATED_SUCCESS.getStatusCode())
                            .message(BiddingSessionStatusDictionary.SESSION_CREATED_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (BiddingException e) {
            throw new BadRequestAlertException(
                    e.getMessage(), ENTITY_NAME, e.getErrorCode()
            );
        }
    }

}