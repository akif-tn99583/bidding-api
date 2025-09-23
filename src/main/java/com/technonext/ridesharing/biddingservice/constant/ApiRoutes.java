package com.technonext.ridesharing.biddingservice.constant;

/**
 * Centralized API route definitions for the application.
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
        public static final String GET_SESSION_DETAILS = "/bidding/sessions/{session_id}";

        /**
         * Cancel an active bidding session by session ID.
         */
        public static final String CANCEL_SESSION = "/bidding/sessions/{session_id}/cancel";

        /**
         * Extend the duration of a bidding session by session ID.
         */
        public static final String EXTEND_SESSION = "/bidding/sessions/{session_id}/extend";

        /**
         * Add drivers of a bidding session by session ID.
         */
        public static final String ADD_DRIVERS = "/bidding/sessions/{session_id}/add-drivers";

        /**
         * End session by session ID.
         */
        public static final String END_SESSION = "/bidding/sessions/{session_id}/end-session";
    }

    /** Routes for managing bids. */
    public static class BidController {

        /** Fetch all active bids for a given participant. */
        public static final String GET_ACTIVE_BIDS = "/bidding/active-bids";

        /** Create a new bid for a session. */
        public static final String CREATE_BID = "/bidding/bids";

        /** Act on a bid (accept/reject/counter). */
        public static final String ACT_ON_BID = "/bidding/{bid_id}";
    }

}
