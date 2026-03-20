package com.fangyi.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UniTransitBol {

    private final Instant updatedAt;

    public UniTransitBol(@JsonProperty("updated_at") Instant  updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant  getUpdatedAt() {
        return updatedAt;
    }
}
