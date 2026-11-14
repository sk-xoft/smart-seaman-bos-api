package com.seaman.repository;

import com.seaman.model.request.DocumentInspectionItemRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DocumentRequestRepositoryTest {

    @Mock
    private NamedParameterJdbcTemplate template;

    private DocumentRequestRepository repository;

    @BeforeEach
    void setUp() {
        repository = new DocumentRequestRepository();
        ReflectionTestUtils.setField(repository, "template", template);
    }

    @Test
    void updateInspectionResultsCountsAnUnchangedExistingItemAsProcessed() {
        DocumentInspectionItemRequest inspection = new DocumentInspectionItemRequest();
        inspection.setSortOrder(1);
        inspection.setCheckResult("fix");
        inspection.setCheckNote("tt");

        when(template.queryForObject(
                anyString(),
                any(MapSqlParameterSource.class),
                eq(Integer.class)
        )).thenReturn(1);
        when(template.update(anyString(), any(MapSqlParameterSource.class))).thenReturn(0);

        int processedRows = repository.updateInspectionResults("MOCK-DR-20260831-04", List.of(inspection));

        assertEquals(1, processedRows);
        verify(template).update(anyString(), any(MapSqlParameterSource.class));
    }

    @Test
    void findAllSortsCancelledRequestsByLatestCancellationTime() {
        when(template.queryForList(anyString(), any(MapSqlParameterSource.class))).thenReturn(List.of());

        repository.findAll(0, 20, "ยกเลิก", null, null, null);

        ArgumentCaptor<String> sqlCaptor = ArgumentCaptor.forClass(String.class);
        verify(template).queryForList(sqlCaptor.capture(), any(MapSqlParameterSource.class));
        assertTrue(sqlCaptor.getValue().contains(
                "ORDER BY cancelled_at DESC, dr.submitted_at DESC, dr.created_at DESC"
        ));
    }

    @Test
    void insertTransactionStoresCodesInsteadOfIds() {
        when(template.queryForList(anyString(), any(MapSqlParameterSource.class), eq(String.class)))
                .thenReturn(List.of("PENDING_DOCUMENT_REVIEW"), List.of("PENDING_MARINE_DEPARTMENT_RESULT"));
        repository.insertDocumentTransaction("request", "SUBMIT_TO_DEPT", "old-id", "new-id", null, null);
        ArgumentCaptor<MapSqlParameterSource> parameters = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(template).update(anyString(), parameters.capture());
        assertEquals("PENDING_DOCUMENT_REVIEW", parameters.getValue().getValue("FROM_STATUS"));
        assertEquals("PENDING_MARINE_DEPARTMENT_RESULT", parameters.getValue().getValue("TO_STATUS"));
        assertEquals("ส่งคำขอไปยังกรมเจ้าท่าแล้ว", parameters.getValue().getValue("NOTE"));
        assertEquals("ส่งคำขอไปยังกรมเจ้าท่าแล้ว", parameters.getValue().getValue("NOTE_WEB"));
        assertEquals("อยู่ระหว่างรอผลจากกรมเจ้าท่า", parameters.getValue().getValue("NOTE_MOBILE"));
    }

    @Test
    void insertTransactionPreservesNullSourceStatus() {
        when(template.queryForList(anyString(), any(MapSqlParameterSource.class), eq(String.class)))
                .thenReturn(List.of("PENDING_MARINE_DEPARTMENT_RESULT"));
        repository.insertDocumentTransaction("request", "SUBMIT_TO_DEPT", null, "new-id", null, null);
        ArgumentCaptor<MapSqlParameterSource> parameters = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(template).update(anyString(), parameters.capture());
        org.junit.jupiter.api.Assertions.assertNull(parameters.getValue().getValue("FROM_STATUS"));
    }

    @Test
    void insertTransactionRejectsMissingOrBlankCode() {
        when(template.queryForList(anyString(), any(MapSqlParameterSource.class), eq(String.class)))
                .thenReturn(List.of(), List.of(" "));
        for (int i = 0; i < 2; i++) {
            org.junit.jupiter.api.Assertions.assertThrows(com.seaman.exception.BusinessException.class,
                    () -> repository.insertDocumentTransaction("request", "SUBMIT_TO_DEPT", null, "id", null, null));
        }
        org.mockito.Mockito.verify(template, org.mockito.Mockito.never())
                .update(anyString(), any(MapSqlParameterSource.class));
    }
    @Test
    void insertTransactionAcceptsAllStandardCodesWithUnchangedStatus() {
        for (String code : List.of("PAYMENT_PENDING", "PENDING_DOCUMENT_REVIEW",
                "PENDING_APPLICANT_CORRECTION", "PENDING_MARINE_DEPARTMENT_RESULT",
                "PENDING_DEPARTMENT_DOCUMENT_PICKUP", "DELIVERING", "DELIVERED", "CANCELLED")) {
            org.mockito.Mockito.reset(template);
            when(template.queryForList(anyString(), any(MapSqlParameterSource.class), eq(String.class)))
                    .thenReturn(List.of(code));
            repository.insertDocumentTransaction("request", "ACTION", "id", "id", null, null);
            ArgumentCaptor<MapSqlParameterSource> parameters = ArgumentCaptor.forClass(MapSqlParameterSource.class);
            verify(template).update(anyString(), parameters.capture());
            assertEquals(code, parameters.getValue().getValue("FROM_STATUS"));
            assertEquals(code, parameters.getValue().getValue("TO_STATUS"));
        }
    }

    @Test
    void insertTransactionRejectsUnknownSourceAndTargetCodes() {
        when(template.queryForList(anyString(), any(MapSqlParameterSource.class), eq(String.class)))
                .thenReturn(List.of("CHECK_DOCS"));
        for (String source : java.util.Arrays.asList(null, "old-id")) {
            org.junit.jupiter.api.Assertions.assertThrows(com.seaman.exception.BusinessException.class,
                    () -> repository.insertDocumentTransaction("request", "ACTION", source, "id", null, null));
        }
        org.mockito.Mockito.verify(template, org.mockito.Mockito.never())
                .update(anyString(), any(MapSqlParameterSource.class));
    }

    @Test
    void insertTransactionRejectsNullTarget() {
        org.junit.jupiter.api.Assertions.assertThrows(com.seaman.exception.BusinessException.class,
                () -> repository.insertDocumentTransaction("request", "ACTION", null, null, null, null));
        org.mockito.Mockito.verifyNoInteractions(template);
    }
    @Test
    void insertTransactionSeparatesMobileMessageFromWebMetadata() {
        when(template.queryForList(anyString(), any(MapSqlParameterSource.class), eq(String.class)))
                .thenReturn(List.of("DELIVERING"));
        repository.insertDocumentTransaction("request", "RECORD_DELIVERY", "DELIVERING", "DELIVERING",
                "trackingNo=ABC; shippedDate=2026-11-14", "admin");
        ArgumentCaptor<MapSqlParameterSource> parameters = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        ArgumentCaptor<String> sql = ArgumentCaptor.forClass(String.class);
        verify(template).update(sql.capture(), parameters.capture());
        assertTrue(sql.getValue().contains("note_mobile, note_web"));
        assertEquals("เอกสารของท่านอยู่ระหว่างจัดส่ง", parameters.getValue().getValue("NOTE_MOBILE"));
        assertEquals("trackingNo=ABC; shippedDate=2026-11-14", parameters.getValue().getValue("NOTE_WEB"));
        assertEquals(parameters.getValue().getValue("NOTE_WEB"), parameters.getValue().getValue("NOTE"));
    }
    @Test
    void submitTransactionPreservesExplicitWebNote() {
        when(template.queryForList(anyString(), any(MapSqlParameterSource.class), eq(String.class)))
                .thenReturn(List.of("PENDING_MARINE_DEPARTMENT_RESULT"));
        repository.insertDocumentTransaction("request", "SUBMIT_TO_DEPT", null, "status-id", "เลขรับเรื่อง ABC", "admin");
        ArgumentCaptor<MapSqlParameterSource> parameters = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(template).update(anyString(), parameters.capture());
        assertEquals("เลขรับเรื่อง ABC", parameters.getValue().getValue("NOTE"));
        assertEquals("เลขรับเรื่อง ABC", parameters.getValue().getValue("NOTE_WEB"));
        assertEquals("อยู่ระหว่างรอผลจากกรมเจ้าท่า", parameters.getValue().getValue("NOTE_MOBILE"));
    }

    @Test
    void submitTransactionDefaultsBlankNote() {
        when(template.queryForList(anyString(), any(MapSqlParameterSource.class), eq(String.class)))
                .thenReturn(List.of("PENDING_MARINE_DEPARTMENT_RESULT"));
        repository.insertDocumentTransaction("request", "SUBMIT_TO_DEPT", null, "status-id", "  ", "admin");
        ArgumentCaptor<MapSqlParameterSource> parameters = ArgumentCaptor.forClass(MapSqlParameterSource.class);
        verify(template).update(anyString(), parameters.capture());
        assertEquals("ส่งคำขอไปยังกรมเจ้าท่าแล้ว", parameters.getValue().getValue("NOTE"));
        assertEquals("ส่งคำขอไปยังกรมเจ้าท่าแล้ว", parameters.getValue().getValue("NOTE_WEB"));
    }
}