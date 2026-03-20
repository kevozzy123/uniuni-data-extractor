package com.fangyi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SealsCodeBizData {

    private final List<UniTransitSegment> uniTransitSegments;
    private final List<UniTransitBol> uniTransitBols;

    public SealsCodeBizData(@JsonProperty("uni_transit_segments") List<UniTransitSegment> uniTransitSegments,
                            @JsonProperty("uni_transit_bols") List<UniTransitBol> uniTransitBols) {
        this.uniTransitSegments = uniTransitSegments;
        this.uniTransitBols = uniTransitBols;
    }

    public List<UniTransitSegment> getUniTransitSegments() {
        return uniTransitSegments;
    }

    public List<UniTransitBol> getUniTransitBols() {
        return uniTransitBols;
    }
}
