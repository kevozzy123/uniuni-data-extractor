package com.fangyi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TransitRequestListResponse {


    private final TransitRequestListBizData bizData;

    public TransitRequestListResponse(@JsonProperty("biz_data") TransitRequestListBizData bizData) {
        this.bizData = bizData;
    }

    public TransitRequestListBizData getBizData() {
        return bizData;
    }
}
