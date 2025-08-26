package com.technonext.ridesharing.biddingservice.controller;

import com.technonext.ridesharing.biddingservice.constant.ApiRoutes;
import com.technonext.ridesharing.biddingservice.constant.status_dictionary.BiddingStatusDictionary;
import com.technonext.ridesharing.biddingservice.exception.BadRequestAlertException;
import com.technonext.ridesharing.biddingservice.exception.BiddingException;
import com.technonext.ridesharing.biddingservice.model.common.ApiResponse;
import com.technonext.ridesharing.biddingservice.model.common.MetaData;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidActionRequest;
import com.technonext.ridesharing.biddingservice.model.dto.request.BidRequest;
import com.technonext.ridesharing.biddingservice.model.dto.response.ActiveBidsResponse;
import com.technonext.ridesharing.biddingservice.model.dto.response.BidResponse;
import com.technonext.ridesharing.biddingservice.security.constants.AuthorityConstants;
import com.technonext.ridesharing.biddingservice.service.BiddingService;
import com.technonext.ridesharing.biddingservice.util.DateTimeUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.annotation.Secured;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.technonext.ridesharing.biddingservice.constant.ApiRoutes.API_VERSION_V1;

@RestController
@RequestMapping(API_VERSION_V1)
@Tag(name = "Bidding Management")
@RequiredArgsConstructor
@Log4j2
public class BiddingController {

    public static final String ENTITY_NAME = "BIDDING";
    private final BiddingService biddingService;

    @Operation(
            summary = "Get Active Bids",
            description = "Fetch all active bids for a given participant"
    )
    @Secured({AuthorityConstants.ROLE_DRIVER})
    @GetMapping(ApiRoutes.BidController.GET_ACTIVE_BIDS)
    public ResponseEntity<ApiResponse<List<ActiveBidsResponse>>> getActiveBids(
            @RequestParam("participant_id") String participantId
    ) {
        try {
            List<ActiveBidsResponse> responses = biddingService.getActiveBids(participantId);
            return ResponseEntity.ok(
                    ApiResponse.<List<ActiveBidsResponse>>builder()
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
            summary = "Create a New Bid",
            description = "Create a new bid for a session"
    )
    @Secured({AuthorityConstants.ROLE_USER, AuthorityConstants.ROLE_DRIVER})
    @PostMapping(ApiRoutes.BidController.CREATE_BID)
    public ResponseEntity<ApiResponse<BidResponse>> createBid(
            @RequestParam("participant_id") String participantId,
            @RequestBody BidRequest request
    ) {
        try {
            BidResponse response = biddingService.createBid(participantId, request);
            return ResponseEntity.ok(
                    ApiResponse.<BidResponse>builder()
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
            summary = "Act on a Bid",
            description = "Accept, Reject, or Counter a bid"
    )
    @Secured({AuthorityConstants.ROLE_USER, AuthorityConstants.ROLE_DRIVER})
    @PutMapping(ApiRoutes.BidController.ACT_ON_BID)
    public ResponseEntity<ApiResponse<BidResponse>> actOnBid(
            @PathVariable("bid_id") String bidId,
            @RequestParam("participant_id") String participantId,
            @RequestBody BidActionRequest request
    ) {
        try {
            BidResponse response = biddingService.actOnBid(bidId, participantId, request);
            return ResponseEntity.ok(
                    ApiResponse.<BidResponse>builder()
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
