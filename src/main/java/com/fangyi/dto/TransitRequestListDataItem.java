package com.fangyi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TransitRequestListDataItem {

    private final Long id;
    private final String requestNo;
    private final String originalWhs;
    private final String destWhs;
    private final Instant creationTime;

    public TransitRequestListDataItem(@JsonProperty("id") Long id,
                                      @JsonProperty("request_no") String requestNo,
                                      @JsonProperty("from_warehouse_short_name")String originalWhs,
                                      @JsonProperty("to_warehouse_short_name") String destWhs,
                                      @JsonProperty("created_at") Instant  creationTime) {
        this.id = id;
        this.requestNo = requestNo;
        this.originalWhs = originalWhs;
        this.destWhs = destWhs;
        this.creationTime = creationTime;
    }

    public Long getId() { return id; }

    public String getRequestNo() { return requestNo; }

    public String getOriginalWhs() { return originalWhs; }

    public String getDestWhs() { return destWhs; }

    public Instant  getCreationTime() { return creationTime; }
}
