package com.pujitha.tomato.dto;

import java.math.BigDecimal;

public class PaymentWebhookData {

    private Long order_id;
    private BigDecimal amount;

    public PaymentWebhookData() {
    }

    public Long getOrder_id() {
        return order_id;
    }

    public void setOrder_id(Long order_id) {
        this.order_id = order_id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}