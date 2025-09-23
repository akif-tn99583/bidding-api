package com.technonext.ridesharing.biddingservice.constant;

public class KafkaTopics {

    // Trip Finder -> Bidding Service (Commands)
    public static final String SESSION_CREATE = "ridesharing.bidding.session.create";
    public static final String SESSION_CANCEL = "ridesharing.bidding.session.cancel";
    public static final String SESSION_EXTEND = "ridesharing.bidding.session.extend";
    public static final String SESSION_END = "ridesharing.bidding.session.end";
    public static final String SESSION_ADD_DRIVERS = "ridesharing.bidding.session.add-drivers";

    // Bidding Service -> Trip Finder (Events)
    public static final String BIDDING_SESSION_EVENTS = "ridesharing.bidding.session.events";
    public static final String BIDDING_BID_EVENTS = "ridesharing.bidding.bid.events";
    public static final String BIDDING_ERROR_EVENTS = "ridesharing.bidding.error.events";

    // WebSocket Service -> Bidding Service (Commands)
    public static final String BID_ACTION = "ridesharing.bidding.bid.action";

    // Bidding Service -> WebSocket Service (Events)
    public static final String WEBSOCKET_SESSION_EVENTS = "ridesharing.websocket.session.events";
    public static final String WEBSOCKET_BID_EVENTS = "ridesharing.websocket.bid.events";
    public static final String WEBSOCKET_ERROR_EVENTS = "ridesharing.websocket.error.events";

    private KafkaTopics() {}
}