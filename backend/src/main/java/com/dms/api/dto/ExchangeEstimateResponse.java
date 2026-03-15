package com.dms.api.dto;

import java.math.BigDecimal;

public class ExchangeEstimateResponse {
    private BigDecimal estimatedExchangeValue;
    private BigDecimal estimatedOnRoadPrice;
    private BigDecimal estimatedNetPayable;

    public ExchangeEstimateResponse(BigDecimal estimatedExchangeValue, BigDecimal estimatedOnRoadPrice, BigDecimal estimatedNetPayable) {
        this.estimatedExchangeValue = estimatedExchangeValue;
        this.estimatedOnRoadPrice = estimatedOnRoadPrice;
        this.estimatedNetPayable = estimatedNetPayable;
    }

    public BigDecimal getEstimatedExchangeValue() { return estimatedExchangeValue; }
    public BigDecimal getEstimatedOnRoadPrice() { return estimatedOnRoadPrice; }
    public BigDecimal getEstimatedNetPayable() { return estimatedNetPayable; }
}
