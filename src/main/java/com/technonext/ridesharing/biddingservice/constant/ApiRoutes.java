package com.technonext.ridesharing.biddingservice.constant;

public class ApiRoutes {
    private ApiRoutes() {}

    public static final String API_VERSION_V1 = "/api/v1";

    /**
     * Bidding Session Routes
     */
    public static final class BiddingSessionController {
        private BiddingSessionController() {}

        /**
         * @method POST
         * @description Create a new bidding session
         */
        public static final String CREATE_SESSION = "/bidding/sessions";

        /**
         * @method GET
         * @description Get details of a specific bidding session
         */
        public static final String GET_SESSION = "/bidding/sessions/{sessionId}";

        /**
         * @method GET
         * @description Get all active bidding sessions
         */
        public static final String GET_ALL_SESSIONS = "/bidding/sessions";

        /**
         * @method POST
         * @description Join an existing bidding session
         */
        public static final String JOIN_SESSION = "/bidding/sessions/{sessionId}/join";

        /**
         * @method POST
         * @description End a bidding session
         */
        public static final String END_SESSION = "/bidding/sessions/{sessionId}/end";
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
