package com.technonext.ridesharing.biddingservice.constant;

/**
 * Centralized API route definitions for the application.
 * <p>
 * This class holds the base API version and organizes route paths
 * for different controllers to ensure consistency across the project.
 */
public class ApiRoutes {

    private ApiRoutes() {}

    /**
     * Base API version prefix for all endpoints.
     */
    public static final String API_VERSION_V1 = "/api/v1";

    /**
     * Routes for managing bidding sessions.
     */
    public static class BiddingSessionController {

        /**
         * Create a new bidding session.
         */
        public static final String CREATE_SESSION = "/bidding/sessions";

        /**
         * Get details of a bidding session by session ID.
         */
        public static final String GET_SESSION_DETAILS = "/bidding/sessions/{sessionId}";

        /**
         * Cancel an active bidding session by session ID.
         */
        public static final String CANCEL_SESSION = "/bidding/sessions/{sessionId}/cancel";

        /**
         * Extend the duration of a bidding session by session ID.
         */
        public static final String EXTEND_SESSION = "/bidding/sessions/{sessionId}/extend";
    }

    /**
     * Bid Routes
     */
    public static final class BidController {
        private BidController() {}

        /**
         * @method GET
         * @description Get participant’s active bids
         * Example: GET /bidding/active-bids?participantId=123
         */
        public static final String GET_ACTIVE_BIDS = "/bidding/active-bids";

        /**
         * @method POST
         * @description Create a new bid
         * Example: POST /bidding/bids?participantId=123
         */
        public static final String CREATE_BID = "/bidding/bids";

        /**
         * @method PUT
         * @description Perform actions on an existing bid (accept/counter/etc.)
         * Example: PUT /bidding/{bidId}?participantId=123
         */
        public static final String UPDATE_BID = "/bidding/{bidId}";
    }
}
