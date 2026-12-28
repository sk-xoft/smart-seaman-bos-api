package com.seaman.service;

import com.seaman.model.response.DeliveryTrackingRunResponse;
import com.seaman.repository.DocumentRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentDeliveryTrackingService {

    private static final int MAX_TRACKING_NUMBERS_PER_REQUEST = 100;

    private final DocumentRequestRepository documentRequestRepository;
    private final DocumentRenewalDetailService documentRenewalDetailService;
    private final ThailandPostTrackingService thailandPostTrackingService;
    private final AtomicBoolean running = new AtomicBoolean();

    public Optional<DeliveryTrackingRunResponse> tryRun() {
        if (!running.compareAndSet(false, true)) {
            log.info("Thailand Post delivery tracking already running");
            return Optional.empty();
        }
        try {
            return Optional.of(updateDeliveryStatuses());
        } finally {
            running.set(false);
        }
    }

    private DeliveryTrackingRunResponse updateDeliveryStatuses() {
        List<Map<String, Object>> deliveries = documentRequestRepository.findDeliveringRequestsWithTrackingNo();
        Map<String, List<String>> requests = groupRequestNosByTrackingNo(deliveries);
        List<String> trackingNos = new ArrayList<>(requests.keySet());
        int total = requests.values().stream().mapToInt(List::size).sum();
        int checked = 0;
        int delivered = 0;
        log.info("Thailand Post delivery tracking started: {} requests, {} tracking numbers", total, trackingNos.size());

        for (int start = 0; start < trackingNos.size(); start += MAX_TRACKING_NUMBERS_PER_REQUEST) {
            List<String> batch = trackingNos.subList(start,
                    Math.min(start + MAX_TRACKING_NUMBERS_PER_REQUEST, trackingNos.size()));
            Map<String, Map<String, Object>> results;
            try {
                results = thailandPostTrackingService.track(batch);
            } catch (RuntimeException ex) {
                log.error("Thailand Post tracking batch failed for {} tracking numbers", batch.size(), ex);
                continue;
            }
            for (String trackingNo : batch) {
                Map<String, Object> result = results.get(trackingNo);
                if (result == null) {
                    continue;
                }
                for (String requestNo : requests.get(trackingNo)) {
                    try {
                        if (documentRenewalDetailService.applyTrackingResult(requestNo, trackingNo, result)) {
                            delivered++;
                        }
                        checked++;
                    } catch (RuntimeException ex) {
                        log.error("Unable to update delivery status for a document request", ex);
                    }
                }
            }
        }
        log.info("Thailand Post delivery tracking finished: checked {}, delivered {}, failed {}",
                checked, delivered, total - checked);
        return new DeliveryTrackingRunResponse(checked, delivered, total - checked);
    }

    private Map<String, List<String>> groupRequestNosByTrackingNo(List<Map<String, Object>> deliveries) {
        Map<String, List<String>> requestNosByTrackingNo = new LinkedHashMap<>();
        for (Map<String, Object> delivery : deliveries) {
            String requestNo = value(delivery.get("request_no"));
            String trackingNo = value(delivery.get("tracking_no"));
            if (requestNo == null || trackingNo == null || "0".equals(trackingNo)) {
                continue;
            }

            requestNosByTrackingNo.computeIfAbsent(trackingNo, ignored -> new ArrayList<>()).add(requestNo);
        }
        return requestNosByTrackingNo;
    }

    private String value(Object value) {
        if (value == null || String.valueOf(value).trim().isEmpty()) {
            return null;
        }
        return String.valueOf(value).trim();
    }
}
