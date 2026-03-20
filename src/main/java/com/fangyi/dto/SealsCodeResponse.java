package com.fangyi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SealsCodeResponse {

    private final SealsCodeBizData bizData;

    public SealsCodeResponse(@JsonProperty("biz_data") SealsCodeBizData bizData) {
        this.bizData = bizData;
    }

    public SealsCodeBizData getBizData() {
        return bizData;
    }
}
