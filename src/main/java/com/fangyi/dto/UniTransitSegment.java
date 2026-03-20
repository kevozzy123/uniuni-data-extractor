package com.fangyi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UniTransitSegment {

    private final String totalLoadedBundles;
    private final String totalLoadedShipments;
    private final String totalUnloadedBundles;
    private final String totalUnloadedShipments;

    public UniTransitSegment(@JsonProperty("total_loaded_bundles") String totalLoadedBundles,
                             @JsonProperty("total_loaded_shipments")String totalLoadedShipments,
                             @JsonProperty("total_unloaded_bundles")String totalUnloadedBundles,
                             @JsonProperty("total_unloaded_shipments")String totalUnloadedShipments) {
        this.totalLoadedBundles = totalLoadedBundles;
        this.totalLoadedShipments = totalLoadedShipments;
        this.totalUnloadedBundles = totalUnloadedBundles;
        this.totalUnloadedShipments = totalUnloadedShipments;
    }


    public String getTotalLoadedBundles() {
        return totalLoadedBundles;
    }

    public String getTotalLoadedShipments() {
        return totalLoadedShipments;
    }

    public String getTotalUnloadedBundles() {
        return totalUnloadedBundles;
    }

    public String getTotalUnloadedShipments() {
        return totalUnloadedShipments;
    }
}
