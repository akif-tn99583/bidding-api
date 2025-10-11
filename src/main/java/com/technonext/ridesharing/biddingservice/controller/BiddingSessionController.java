package com.technonext.ridesharing.biddingservice.controller;

import com.technonext.ridesharing.biddingservice.constant.ApiRoutes;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingSessionStatusDictionary;
import com.technonext.ridesharing.biddingservice.exception.BadRequestAlertException;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.common.ApiResponse;
import com.technonext.ridesharing.biddingservice.model.common.MetaData;
import com.technonext.ridesharing.biddingservice.model.dto.request.BiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.CancelBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.ExtendBiddingSessionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionDetailsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.CancelBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.ExtendBiddingSessionResponse;
import com.technonext.ridesharing.biddingservice.service.BiddingSessionService;
import com.technonext.ridesharing.biddingservice.service.impl.BiddingServiceImpl;
import com.technonext.ridesharing.biddingservice.util.DateTimeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.technonext.ridesharing.biddingservice.constant.ApiRoutes.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1)
@Tag(name = "Bidding Session Management")
@RequiredArgsConstructor
@Log4j2
public class BiddingSessionController {
    public static final String ENTITY_NAME = "BIDDING_SESSION";
    private final BiddingSessionService biddingSessionService;

    @Operation(
            summary = "Create Bidding Session",
            description = "Create a new bidding session for drivers and users"
    )
   // @Secured({AuthorityConstants.ROLE_USER})
    @PostMapping(ApiRoutes.BiddingSessionController.CREATE_SESSION)
    public ResponseEntity<ApiResponse<BiddingSessionResponse>> createBiddingSession(
            @Valid @RequestBody BiddingSessionRequest request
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

    @Operation(
            summary = "Get Bidding Session Details",
            description = "Fetch session details (visibility based on participant role)"
    )
    //@Secured({AuthorityConstants.ROLE_USER})
    @GetMapping(ApiRoutes.BiddingSessionController.GET_SESSION_DETAILS)
    public ResponseEntity<ApiResponse<BiddingSessionDetailsResponse>> getBiddingSessionDetails(
            @PathVariable("session_id") String sessionId,
            @RequestParam("participant_id") String participantId
    ) {
        try {
            BiddingSessionDetailsResponse response =
                    biddingSessionService.getBiddingSessionDetails(sessionId, participantId);

            return ResponseEntity.ok(
                    ApiResponse.<BiddingSessionDetailsResponse>builder()
                            .status(BiddingSessionStatusDictionary.SESSION_FETCHED_SUCCESS.getStatusCode())
                            .message(BiddingSessionStatusDictionary.SESSION_FETCHED_SUCCESS.getMessage())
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

    @Operation(
            summary = "Cancel Bidding Session",
            description = "Cancel an active bidding session (Trip Finder only)"
    )
    @PutMapping(ApiRoutes.BiddingSessionController.CANCEL_SESSION)
    public ResponseEntity<ApiResponse<CancelBiddingSessionResponse>> cancelBiddingSession(
            @PathVariable("session_id") String sessionId,
            @Valid @RequestBody CancelBiddingSessionRequest request
    ) {
        try {
            CancelBiddingSessionResponse response =
                    biddingSessionService.cancelBiddingSession(sessionId, request);

            return ResponseEntity.ok(
                    ApiResponse.<CancelBiddingSessionResponse>builder()
                            .status(BiddingSessionStatusDictionary.SESSION_CANCELLED_SUCCESS.getStatusCode())
                            .message(BiddingSessionStatusDictionary.SESSION_CANCELLED_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (BiddingException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }

    @Operation(
            summary = "Extend Bidding Session Timeout",
            description = "Extend the timeout of an active bidding session (Trip Finder only)"
    )
    @PutMapping(ApiRoutes.BiddingSessionController.EXTEND_SESSION)
    public ResponseEntity<ApiResponse<ExtendBiddingSessionResponse>> extendBiddingSession(
            @PathVariable("session_id") String sessionId,
            @Valid @RequestBody ExtendBiddingSessionRequest request
    ) {
        try {
            ExtendBiddingSessionResponse response =
                    biddingSessionService.extendBiddingSession(sessionId, request);

            return ResponseEntity.ok(
                    ApiResponse.<ExtendBiddingSessionResponse>builder()
                            .status(BiddingSessionStatusDictionary.SESSION_EXTENDED_SUCCESS.getStatusCode())
                            .message(BiddingSessionStatusDictionary.SESSION_EXTENDED_SUCCESS.getMessage())
                            .data(response)
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (BiddingException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }

    @Operation(
            summary = "Add Drivers to Session",
            description = "Add additional drivers to an existing bidding session"
    )
    @PutMapping(ApiRoutes.BiddingSessionController.ADD_DRIVERS)
    public ResponseEntity<ApiResponse<Void>> addDriversToSession(
            @PathVariable("session_id") String sessionId,
            @Valid @RequestBody List<BiddingSessionRequest.Driver> drivers
    ) {
        try {
            biddingSessionService.addDriversToSession(sessionId, drivers);
            return ResponseEntity.ok(
                    ApiResponse.<Void>builder()
                            .status(BiddingSessionStatusDictionary.DRIVERS_ADDED_SUCCESS.getStatusCode())
                            .message(BiddingSessionStatusDictionary.DRIVERS_ADDED_SUCCESS.getMessage())
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (BiddingException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }

    @Operation(
            summary = "End session by session Id",
            description = "End the bidding session by session Id"
    )
    @PostMapping(ApiRoutes.BiddingSessionController.END_SESSION)
    public  ResponseEntity<ApiResponse<Void>> endSessionEndpoint(@PathVariable("session_id") String sessionId) {
        try {
            biddingSessionService.endSession(sessionId);
            return ResponseEntity.ok(
                    ApiResponse.<Void>builder()
                            .status(BiddingSessionStatusDictionary.SESSION_ENDED_SUCCESS.getStatusCode())
                            .message(BiddingSessionStatusDictionary.SESSION_ENDED_SUCCESS.getMessage())
                            .meta(MetaData.builder()
                                    .timestamp(DateTimeUtils.getIsoTimestamp())
                                    .build())
                            .build()
            );
        } catch (BiddingException e) {
            throw new BadRequestAlertException(e.getMessage(), ENTITY_NAME, e.getErrorCode());
        }
    }


}