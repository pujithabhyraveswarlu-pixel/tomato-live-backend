package com.pujitha.tomato.dto;

public class SupportAskResponse {

    private Long orderId;
    private String orderStatus;
    private String answer;
    private String delayReason;
    private Double riderLatitude;
    private Double riderLongitude;

    public SupportAskResponse() {
    }

    public SupportAskResponse(Long orderId, String orderStatus,
                              String answer, String delayReason,
                              Double riderLatitude, Double riderLongitude) {
        this.orderId = orderId;
        this.orderStatus = orderStatus;
        this.answer = answer;
        this.delayReason = delayReason;
        this.riderLatitude = riderLatitude;
        this.riderLongitude = riderLongitude;
    }

    public Long getOrderId() {
        return orderId;
    }

    public String getOrderStatus() {
        return orderStatus;
    }

    public String getAnswer() {
        return answer;
    }

    public String getDelayReason() {
        return delayReason;
    }

    public Double getRiderLatitude() {
        return riderLatitude;
    }

    public Double getRiderLongitude() {
        return riderLongitude;
    }
}