package com.seaman.service;

import com.amazonaws.services.s3.AmazonS3;
import com.seaman.exception.BusinessException;
import com.seaman.model.response.DocumentRenewalDetailResponse;
import com.seaman.repository.DocumentRenewalRepository;
import com.seaman.repository.DocumentRenewalRepository.DeliveryEvent;
import com.seaman.repository.DocumentRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Timestamp;
import java.sql.Date;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static com.seaman.constant.AppSys.NOTI_TYPE_DOCUMENT_RENEWAL_DELIVERED;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentRenewalDetailServiceTest {

    @Mock
    private DocumentRenewalRepository repository;
    @Mock
    private DocumentRequestRepository documentRequestRepository;
    @Mock
    private ProfileService profileService;
    @Mock
    private SendNotificationService sendNotificationService;
    @Mock
    private AmazonS3 amazonS3;

    private DocumentRenewalDetailService service;

    @BeforeEach
    void setUp() {
        service = new DocumentRenewalDetailService(
                repository,
                documentRequestRepository,
                profileService,
                sendNotificationService,
                amazonS3
        );
    }

        @Test
        void detailMapsLatestResubmissionSeparatelyFromOriginalSubmission() {
                String requestNo = "260700046";
                String requestId = "request-id";
                Map<String, Object> row = new HashMap<>();
                row.put("id", requestId);
                row.put("request_no", requestNo);
                row.put("document_status_code", "PENDING_DOCUMENT_REVIEW");
                row.put("is_resubmit", 1);
                row.put("submitted_at", Timestamp.valueOf("2026-05-01 08:30:00"));
                row.put("resubmitted_at", Timestamp.valueOf("2026-05-03 09:00:00"));
                row.put("cancelled_at", Timestamp.valueOf("2026-05-04 10:15:00"));
                when(repository.findByRequestNo(requestNo)).thenReturn(row);
                when(repository.findItemsByRequestId(requestId, null)).thenReturn(List.of());
                when(repository.findFilesByRequestId(requestId)).thenReturn(List.of());

                DocumentRenewalDetailResponse response = service.detail(requestNo);

                assertEquals("01/05/2026 08:30", response.getSubmittedAt());
                assertEquals("03/05/2026 09:00", response.getResubmittedAt());
                assertEquals("04/05/2026 10:15", response.getCancelledAt());
                assertEquals(true, response.getIsResubmit());
        }

        @Test
        void detailLeavesResubmissionTimestampNullWhenRequestWasNeverResubmitted() {
                String requestNo = "260700047";
                String requestId = "request-id-2";
                Map<String, Object> row = new HashMap<>();
                row.put("id", requestId);
                row.put("request_no", requestNo);
                row.put("document_status_code", "PENDING_DOCUMENT_REVIEW");
                row.put("is_resubmit", 0);
                row.put("submitted_at", Timestamp.valueOf("2026-05-01 08:30:00"));
                when(repository.findByRequestNo(requestNo)).thenReturn(row);
                when(repository.findItemsByRequestId(requestId, null)).thenReturn(List.of());
                when(repository.findFilesByRequestId(requestId)).thenReturn(List.of());

                DocumentRenewalDetailResponse response = service.detail(requestNo);

                assertNull(response.getResubmittedAt());
        }

        @Test
        void detailIncludesNoteForPassedInspectionItem() {
                String requestNo = "MOCK-BOS-260902-02";
                String requestId = "request-id-pass-note";
                Map<String, Object> row = new HashMap<>();
                row.put("id", requestId);
                row.put("request_no", requestNo);
                row.put("document_code", "DOC007");
                row.put("document_status_code", "PENDING_DOCUMENT_REVIEW");
                Map<String, Object> item = new HashMap<>();
                item.put("id", "item-id");
                item.put("document_master_request_item_code", "MRI001");
                item.put("document_master_items_name", "สำเนาบัตรประชาชน");
                item.put("approve_status", "PASS");
                item.put("check_note", "กก");
                item.put("sort_order", 1);
                when(repository.findByRequestNo(requestNo)).thenReturn(row);
                when(repository.findItemsByRequestId(requestId, "DOC007")).thenReturn(List.of(item));
                when(repository.findFilesByRequestId(requestId)).thenReturn(List.of());

                DocumentRenewalDetailResponse response = service.detail(requestNo);

                assertEquals("pass", response.getItems().get(0).getCheckResult());
                assertEquals("กก", response.getItems().get(0).getCheckNote());
        }

        @Test
        void detailDoesNotApplyBangkokOffsetTwiceToCancellationDatetime() {
                String requestNo = "260700048";
                String requestId = "request-id-3";
                Map<String, Object> row = new HashMap<>();
                row.put("id", requestId);
                row.put("request_no", requestNo);
                row.put("document_status_code", "CANCELLED");
                row.put("cancelled_at", LocalDateTime.of(2026, 9, 1, 23, 41));
                when(repository.findByRequestNo(requestNo)).thenReturn(row);
                when(repository.findItemsByRequestId(requestId, null)).thenReturn(List.of());
                when(repository.findFilesByRequestId(requestId)).thenReturn(List.of());

                DocumentRenewalDetailResponse response = service.detail(requestNo);

                assertEquals("01/09/2026 23:41", response.getCancelledAt());
        }

        @Test
        void detailUsesSelectedShipmentDatetimeFromTransactionNote() {
                String requestNo = "260700049";
                String requestId = "request-id-delivery-time";
                Map<String, Object> row = new HashMap<>();
                row.put("id", requestId);
                row.put("request_no", requestNo);
                row.put("document_status_code", "DELIVERING");
                when(repository.findByRequestNo(requestNo)).thenReturn(row);
                when(repository.findItemsByRequestId(requestId, null)).thenReturn(List.of());
                when(repository.findFilesByRequestId(requestId)).thenReturn(List.of());
                when(repository.findDeliveryByRequestId(requestId)).thenReturn(Map.of(
                        "tracking_no", "ED363095983TH",
                        "shipped_date", Date.valueOf("2026-09-01")
                ));
                when(documentRequestRepository.findLatestDeliveryTransactionInfo(requestId)).thenReturn(Map.of(
                        "note", "trackingNo=ED363095983TH; shippedDate=2026-09-01 14:35:00"
                ));

                DocumentRenewalDetailResponse response = service.detail(requestNo);

                assertEquals("2026-09-01 14:35:00", response.getDelivery().getShippedDate());
                assertEquals("2026-09-01 14:35:00", response.getDelivery().getShippedDateValue());
        }

    @Test
    void trackingReadsStoredEventsWithoutMarkingSuccessfulDelivery() {
        when(repository.findByRequestNo("req")).thenReturn(Map.of("id", "r", "document_status_code", "DELIVERING"));
        when(repository.findDeliveryByRequestId("r")).thenReturn(Map.of("delivery_id", "d", "tracking_no", " ABC "));
        when(repository.findTrackingEvents("d", "ABC")).thenReturn(List.of(
                Map.of("event_time", "2026-12-28T12:00:00+07:00", "status_description", "นำจ่ายสำเร็จ",
                        "location", "Bangkok", "postcode", "10100", "status_code", "501", "recorded_at", 100L),
                Map.of("event_time", "2026-12-27T12:00:00+07:00", "status_description", "รับฝาก",
                        "location", "", "postcode", "", "status_code", "101", "recorded_at", 120L)));

        Map<String, Object> result = service.tracking("req");

        assertEquals("ABC", result.get("trackingNo"));
        assertEquals("Thailand Post", result.get("provider"));
        assertEquals("1970-01-01T00:02:00Z", result.get("lastUpdated"));
        List<?> events = (List<?>) result.get("events");
        assertEquals(Map.of("time", "2026-12-28T12:00:00+07:00", "status", "นำจ่ายสำเร็จ",
                "location", "Bangkok", "postcode", "10100", "statusCode", "501", "current", true), events.getFirst());
        assertEquals(false, ((Map<?, ?>) events.getLast()).get("current"));
        verifyNoInteractions(documentRequestRepository, sendNotificationService);
    }

    @Test
    void trackingReturnsEmptyHistoryWithoutFetchingLiveData() {
        when(repository.findByRequestNo("req")).thenReturn(Map.of("id", "r", "document_status_code", "DELIVERED"));
        when(repository.findDeliveryByRequestId("r")).thenReturn(Map.of("delivery_id", "d", "tracking_no", "ABC"));
        when(repository.findTrackingEvents("d", "ABC")).thenReturn(List.of());

        Map<String, Object> result = service.tracking("req");

        assertEquals(List.of(), result.get("events"));
        assertNull(result.get("lastUpdated"));
        verifyNoInteractions(documentRequestRepository, sendNotificationService);
    }

    @Test
    void storesEveryInTransitEventInBangkokTime() {
        service.applyTrackingResult("req", "ABC", Map.of("events", List.of(
                Map.of("time", "2026-12-28T05:00:00.000Z", "statusCode", 201, "status", "ขนส่ง",
                        "location", "Bangkok", "postcode", "10100", "deliveryDescription", "รายละเอียด"),
                Map.of("time", "2026-12-27 08:30:00+0700", "statusCode", "101", "status", "รับฝาก",
                        "postcode", "-"))));

        verify(repository).saveTrackingEvents("req", "ABC", List.of(
                new DeliveryEvent("201", "ขนส่ง", LocalDateTime.of(2026, 12, 28, 12, 0),
                        "Bangkok", "10100", "รายละเอียด"),
                new DeliveryEvent("101", "รับฝาก", LocalDateTime.of(2026, 12, 27, 8, 30), "", "", null)));
        verifyNoInteractions(documentRequestRepository, sendNotificationService);
    }

    @Test
    void failedHistoryWritePreventsDeliveryCompletion() {
        org.mockito.Mockito.doThrow(new IllegalStateException("write failed"))
                .when(repository).saveTrackingEvents(any(), any(), any());
        assertThrows(IllegalStateException.class, () -> service.applyTrackingResult("req", "ABC",
                Map.of("events", List.of(Map.of("time", "2026-12-28 12:00:00", "statusCode", "501")))));
        verifyNoInteractions(documentRequestRepository, sendNotificationService);
    }

    @Test
    void trackingMarksRequestDeliveredWhenThailandPostReportsSuccessfulDelivery() {
        String requestNo = "260700046";
        String requestId = "request-id";
        when(repository.findByRequestNo(requestNo)).thenReturn(Map.of(
                "id", requestId,
                "document_status_code", "DELIVERING",
                "mobile_user_uuid", "mobile-user-uuid"
        ));
        when(documentRequestRepository.findDocumentStatusIdByCode("DELIVERED"))
                .thenReturn("delivered-status-id");
        when(documentRequestRepository.markDocumentRequestDeliveredIfDelivering(
                requestNo,
                "delivered-status-id"
        )).thenReturn(1);

        when(documentRequestRepository.findDocumentStatusIdByCode("DELIVERING")).thenReturn("delivering-status-id");
        when(documentRequestRepository.insertDocumentTransaction(
                requestId, "DELIVERY_COMPLETE", "delivering-status-id", "delivered-status-id",
                "จัดส่งสำเร็จ", "จัดส่งสำเร็จ", "00000000-0000-0000-0000-000000000000"
        )).thenReturn(1);

        service.applyTrackingResult(requestNo, "ED363095983TH", Map.of(
                "trackingNo", "ED363095983TH",
                "events", List.of(Map.of("status", "นำจ่ายสำเร็จ", "statusCode", "501",
                        "time", "2026-12-28T12:00:00+07:00"))
        ));
        verify(repository).saveTrackingEvents(requestNo, "ED363095983TH", List.of(
                new DeliveryEvent("501", "นำจ่ายสำเร็จ", LocalDateTime.of(2026, 12, 28, 12, 0), "", "", null)));

        verify(documentRequestRepository).markDocumentRequestDeliveredIfDelivering(
                requestNo,
                "delivered-status-id"
        );
        verify(documentRequestRepository).markDeliveryDeliveredByRequestNo(requestNo);
        verify(documentRequestRepository).insertDocumentTransaction(
                requestId, "DELIVERY_COMPLETE", "delivering-status-id", "delivered-status-id",
                "จัดส่งสำเร็จ", "จัดส่งสำเร็จ", "00000000-0000-0000-0000-000000000000"
        );
        verify(sendNotificationService).sendNotification(
                "mobile-user-uuid",
                NOTI_TYPE_DOCUMENT_RENEWAL_DELIVERED,
                "เอกสารของคุณจัดส่งสำเร็จแล้ว\nเลขพัสดุ: ED363095983TH",
                requestNo,
                "Smart Seaman",
                "ED363095983TH"
        );
    }

    @Test
    void recordsSuccessfulDeliveryWithoutMobileUser() {
        when(documentRequestRepository.findDocumentStatusIdByCode("DELIVERED")).thenReturn("new-id");
        when(documentRequestRepository.findDocumentStatusIdByCode("DELIVERING")).thenReturn("old-id");
        when(documentRequestRepository.markDocumentRequestDeliveredIfDelivering("req", "new-id")).thenReturn(1);
        when(repository.findByRequestNo("req")).thenReturn(Map.of("id", "request-id"));
        when(documentRequestRepository.insertDocumentTransaction(
                "request-id", "DELIVERY_COMPLETE", "old-id", "new-id", "จัดส่งสำเร็จ", "จัดส่งสำเร็จ", "00000000-0000-0000-0000-000000000000"
        )).thenReturn(1);

        assertTrue(service.markDeliveredIfSuccessful("req", Map.of("events", List.of(Map.of("status", "นำจ่ายสำเร็จ")))));

        verifyNoInteractions(sendNotificationService);
    }

    @Test
    void missingHistoryInsertFailsBeforeNotification() {
        when(documentRequestRepository.findDocumentStatusIdByCode("DELIVERED")).thenReturn("new-id");
        when(documentRequestRepository.findDocumentStatusIdByCode("DELIVERING")).thenReturn("old-id");
        when(documentRequestRepository.markDocumentRequestDeliveredIfDelivering("req", "new-id")).thenReturn(1);
        when(repository.findByRequestNo("req")).thenReturn(Map.of("id", "request-id", "mobile_user_uuid", "user"));

        assertThrows(BusinessException.class, () -> service.markDeliveredIfSuccessful(
                "req", Map.of("events", List.of(Map.of("statusCode", "501")))
        ));

        verifyNoInteractions(sendNotificationService);
    }

    @Test
    void trackingDoesNotChangeRequestStatusWhileDeliveryIsInTransit() {
        String requestNo = "260700046";
        String requestId = "request-id";
        service.markDeliveredIfSuccessful(requestNo, Map.of(
                "events", List.of(Map.of("status", "อยู่ระหว่างการขนส่ง", "statusCode", "201"))
        ));

        verify(documentRequestRepository, never()).markDocumentRequestDeliveredIfDelivering(
                requestNo,
                "delivered-status-id"
        );
        verify(documentRequestRepository, never()).markDeliveryDeliveredByRequestNo(requestNo);
        verify(documentRequestRepository, never()).insertDocumentTransaction(any(), any(), any(), any(), any(), any(), any());
        verify(sendNotificationService, never()).sendNotification(
                "mobile-user-uuid",
                NOTI_TYPE_DOCUMENT_RENEWAL_DELIVERED,
                "เอกสารของคุณจัดส่งสำเร็จแล้ว",
                requestNo,
                "Smart Seaman",
                "ED363095983TH"
        );
    }

    @Test
    void doesNotSendDeliveryNotificationWhenAnotherRequestAlreadyUpdatedTheStatus() {
        String requestNo = "260700046";
        Map<String, Object> deliveredResult = Map.of(
                "events", List.of(Map.of("statusCode", "501"))
        );
        when(documentRequestRepository.findDocumentStatusIdByCode("DELIVERED"))
                .thenReturn("delivered-status-id");
        when(documentRequestRepository.markDocumentRequestDeliveredIfDelivering(
                requestNo,
                "delivered-status-id"
        )).thenReturn(0);

        service.markDeliveredIfSuccessful(requestNo, deliveredResult);

        verify(documentRequestRepository, never()).markDeliveryDeliveredByRequestNo(requestNo);
        verify(documentRequestRepository, never()).insertDocumentTransaction(any(), any(), any(), any(), any(), any(), any());
        verify(sendNotificationService, never()).sendNotification(
                "mobile-user-uuid",
                NOTI_TYPE_DOCUMENT_RENEWAL_DELIVERED,
                "เอกสารของคุณจัดส่งสำเร็จแล้ว",
                requestNo,
                "Smart Seaman",
                "ED363095983TH"
        );
    }
}