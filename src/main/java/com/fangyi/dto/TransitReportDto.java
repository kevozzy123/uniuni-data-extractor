package com.fangyi.dto;

import java.time.Instant;

// DTO class that contains all fields you need for Excel
public class TransitReportDto {
    // Fields from first API
    private Long requestId;
    private String requestNo;
    private String originalWhs;
    private String destWhs;
    private Instant creationTime;

    // Fields from second API
    private String sealCode;

    // Fields from third API
    private String loadedBundles;
    private String loadedShipments;
    private String unloadedBundles;
    private String unloadedShipments;
    private Instant closedTime;

    // You can also add status or other fields as needed
    private String status;
    private String errorMessage;

    // Constructors
    public TransitReportDto() {}

    // Getters and setters for all fields
    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }

    public String getRequestNo() { return requestNo; }
    public void setRequestNo(String requestNo) { this.requestNo = requestNo; }

    public String getOriginalWhs() { return originalWhs; }
    public void setOriginalWhs(String originalWhs) { this.originalWhs = originalWhs; }

    public String getDestWhs() { return destWhs; }
    public void setDestWhs(String destWhs) { this.destWhs = destWhs; }

    public Instant  getCreationTime() { return creationTime; }
    public void setCreationTime(Instant creationTime) { this.creationTime = creationTime; }

    public String getSealCode() { return sealCode; }
    public void setSealCode(String sealCode) { this.sealCode = sealCode; }

    public String getLoadedBundles() { return loadedBundles; }
    public void setLoadedBundles(String loadedBundles) { this.loadedBundles = loadedBundles; }

    public String getLoadedShipments() { return loadedShipments; }
    public void setLoadedShipments(String loadedShipments) { this.loadedShipments = loadedShipments; }

    public String getUnloadedBundles() { return unloadedBundles; }
    public void setUnloadedBundles(String unloadedBundles) { this.unloadedBundles = unloadedBundles; }

    public String getUnloadedShipments() { return unloadedShipments; }
    public void setUnloadedShipments(String unloadedShipments) { this.unloadedShipments = unloadedShipments; }

    public Instant getClosedTime() { return closedTime; }
    public void setClosedTime(Instant closedTime) { this.closedTime = closedTime; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
