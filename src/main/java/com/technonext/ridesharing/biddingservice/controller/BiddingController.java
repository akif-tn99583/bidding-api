package com.technonext.ridesharing.biddingservice.controller;

import com.technonext.ridesharing.biddingservice.constant.ApiRoutes;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingStatusDictionary;
import com.technonext.ridesharing.biddingservice.exception.BadRequestAlertException;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.common.ApiResponse;
import com.technonext.ridesharing.biddingservice.model.common.MetaData;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidActionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.BiddingResponse;
import com.technonext.ridesharing.biddingservice.service.BiddingService;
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
@Tag(name = "Bid Controller Management")
@RequiredArgsConstructor
@Log4j2
public class BiddingController {

    public static final String ENTITY_NAME = "BIDDING";
    private final BiddingService biddingService;

    @Operation(
            summary = "Get Active Bids",
            description = "Fetch all active bids for a given participant"
    )
    @GetMapping(ApiRoutes.BidController.GET_ACTIVE_BIDS)
    public ResponseEntity<ApiResponse<List<BiddingResponse>>> getActiveBids(
            @RequestParam("participantId") String participantId
    ) {
        try {
            List<BiddingResponse> responses = biddingService.getActiveBids(participantId);
            return ResponseEntity.ok(
                    ApiResponse.<List<BiddingResponse>>builder()
                            .status(BiddingStatusDictionary.ACTIVE_BIDS_FETCHED.getStatusCode())
                            .message(BiddingStatusDictionary.ACTIVE_BIDS_FETCHED.getMessage())
                            .data(responses)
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
            summary = "Create Bid",
            description = "Create a new bid for a participant"
    )
    @PostMapping(ApiRoutes.BidController.CREATE_BID)
    public ResponseEntity<ApiResponse<BiddingResponse>> createBid(
            @RequestParam("participantId") String participantId,
            @Valid @RequestBody BidRequest request
    ) {
        try {
            BiddingResponse response = biddingService.createBid(participantId, request);
            return ResponseEntity.ok(
                    ApiResponse.<BiddingResponse>builder()
                            .status(BiddingStatusDictionary.BID_CREATED_SUCCESS.getStatusCode())
                            .message(BiddingStatusDictionary.BID_CREATED_SUCCESS.getMessage())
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
            summary = "Perform Bid Action",
            description = "Execute an action on an existing bid (accept, counter, cancel, etc.)"
    )
    @PutMapping(ApiRoutes.BidController.UPDATE_BID)
    public ResponseEntity<ApiResponse<BiddingResponse>> performBidAction(
            @PathVariable("bidId") String bidId,
            @RequestParam("participantId") String participantId,
            @Valid @RequestBody BidActionRequest request
    ) {
        try {
            BiddingResponse response = biddingService.performBidAction(bidId, participantId, request);
            return ResponseEntity.ok(
                    ApiResponse.<BiddingResponse>builder()
                            .status(BiddingStatusDictionary.PERFORM_BID_ACTION_SUCCESS.getStatusCode())
                            .message(BiddingStatusDictionary.PERFORM_BID_ACTION_SUCCESS.getMessage())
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

}
