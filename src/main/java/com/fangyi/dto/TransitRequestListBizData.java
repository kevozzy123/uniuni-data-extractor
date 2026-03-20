package com.fangyi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TransitRequestListBizData {

    private final List<TransitRequestListDataItem> TransitRequestListData;

    public TransitRequestListBizData(@JsonProperty("data") List<TransitRequestListDataItem> transitRequestListData) {
        TransitRequestListData = transitRequestListData;
    }

    public List<TransitRequestListDataItem> getTransitRequestListData() {
        return TransitRequestListData;
    }
}
