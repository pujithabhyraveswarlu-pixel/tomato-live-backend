package com.pujitha.tomato.dto;

public class PaymentWebhookRequest {

    private String id;
    private String type;
    private PaymentWebhookData data;

    public PaymentWebhookRequest() {
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public PaymentWebhookData getData() {
        return data;
    }

    public void setData(PaymentWebhookData data) {
        this.data = data;
    }
}