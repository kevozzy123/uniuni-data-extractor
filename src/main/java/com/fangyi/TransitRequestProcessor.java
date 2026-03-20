package com.fangyi;

import com.fangyi.dto.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

public class TransitRequestProcessor {
    private static final String BASE_URL = "https://dispatch-api.uniuni.com";
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final List<TransitReportDto> excelItems = new ArrayList<>();

    public TransitRequestProcessor() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public static void main(String[] args) {
        TransitRequestProcessor processor = new TransitRequestProcessor();
        processor.processTransitRequests();
    }

    public void processTransitRequests() {
        try {
            // Build query parameters dynamically
            Map<String, String> queryParams = new HashMap<>();
            queryParams.put("per_page", "50");
            queryParams.put("page", "1");
            queryParams.put("state", "[5,6]");
            queryParams.put("created_at_from", "2026-03-17+04:00:00");
            queryParams.put("created_at_to", "2026-03-18+03:59:59");

            // Step 1: Call the first API with dynamic URL
            List<TransitRequestListDataItem> transitRequests = fetchTransitRequests(queryParams);

            // Step 2: Loop through each item and process
            for (TransitRequestListDataItem item : transitRequests) {
                TransitReportDto excelItem = new TransitReportDto();
                excelItem.setRequestId(item.getId());
                excelItem.setRequestNo(item.getRequestNo());
                excelItem.setOriginalWhs(item.getOriginalWhs());
                excelItem.setDestWhs(item.getDestWhs());
                excelItem.setCreationTime(item.getCreationTime());

                // Fetch seal code for each transit request
                String uni_transits_id = fetchTransitId(excelItem, item.getId());

                // Fetch seal codes data for each transit ID
                if (uni_transits_id != null && !uni_transits_id.isEmpty()) {
                    fetchSealCodesData(excelItem, uni_transits_id);
                }

                excelItems.add(excelItem);
            }

            if (!excelItems.isEmpty()) {
                String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
                String filename = "transit_report_" + timestamp + ".xlsx";
                String exportPath = "C:\\Users\\wangy\\OneDrive\\Desktop\\unimap\\" + filename;

                ExcelExporter.exportToExcel(excelItems, exportPath);
                System.out.println("\n✅ Processing complete!");
                System.out.println("   Total items processed: " + excelItems.size());
                System.out.println("   File saved as: " + filename);
            } else {
                System.out.println("No items to export");
            }

        } catch (Exception e) {
            System.err.println("Error processing transit requests: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private String buildUrlWithParams(String basePath, Map<String, String> params) {
        String queryString = params.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining("&"));

        return BASE_URL + basePath + "?" + queryString;
    }

    private List<TransitRequestListDataItem> fetchTransitRequests(Map<String, String> queryParams) throws Exception {
        String url = buildUrlWithParams("/transitrequests", queryParams);
        System.out.println("Calling URL: " + url);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("API call failed with status: " + response.statusCode() +
                    "\nResponse: " + response.body());
        }

        TransitRequestListResponse transitRequestListResponse = objectMapper
                .readValue(response.body(), TransitRequestListResponse.class);
        List<TransitRequestListDataItem> transitRequestListDataItems = Optional.of(transitRequestListResponse)
                .map(TransitRequestListResponse::getBizData)
                .map(TransitRequestListBizData::getTransitRequestListData)
                .orElse(null);
        if (transitRequestListDataItems == null) {
            throw new RuntimeException("Nothing in data items");
        }

        return transitRequestListDataItems;
    }

    // Method to fetch seal code for a specific ID
    public String fetchTransitId(TransitReportDto excelItem, Long transitId) throws Exception {
        String url = BASE_URL + "/transitrequests/" + transitId;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            System.err.println("Failed to fetch seal code for ID " + transitId + ": " + response.statusCode());
            return null;
        }

        JsonNode rootNode = objectMapper.readTree(response.body());
        excelItem.setSealCode(
                rootNode.path("biz_data").path("uni_transits_seal_code").asText(null));
        return rootNode.path("biz_data").path("uni_transits_id").asText(null);
    }

    // Method to fetch seal codes data
    public void fetchSealCodesData(TransitReportDto excelItem, String transitId) throws Exception {
        String url = BASE_URL + "/sealcodes/" + transitId;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(30))
                .header("Content-Type", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            System.err.println("Failed to fetch seal codes data for ID " + transitId + ": " + response.statusCode());
            return;
        }


        SealsCodeResponse sealsCodeResponse = objectMapper
                .readValue(response.body(), SealsCodeResponse.class);
        UniTransitSegment segment = sealsCodeResponse.getBizData().getUniTransitSegments().get(0);
        excelItem.setLoadedBundles(segment.getTotalLoadedBundles());
        excelItem.setLoadedShipments(segment.getTotalLoadedShipments());
        excelItem.setUnloadedBundles(segment.getTotalUnloadedBundles());
        excelItem.setUnloadedShipments(segment.getTotalUnloadedShipments());
        excelItem.setClosedTime(sealsCodeResponse.getBizData().getUniTransitBols().get(1).getUpdatedAt());
    }

}