package com.seaman.repository;

import com.seaman.repository.DocumentRenewalRepository.DeliveryEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class DocumentRenewalRepositoryTest {
    @Test
    void repeatedTrackingUsesDuplicateKeyGuardAndCurrentDeliveryId() {
        DocumentRenewalRepository repository = new DocumentRenewalRepository();
        repository.template = mock(NamedParameterJdbcTemplate.class);
        when(repository.template.queryForObject(anyString(), any(MapSqlParameterSource.class), eq(String.class)))
                .thenReturn("delivery-id");
        DeliveryEvent event = new DeliveryEvent("101", "รับฝาก", LocalDateTime.of(2026, 12, 27, 8, 30),
                "Bangkok", "10100", null);

        repository.saveTrackingEvents("req", "ABC", List.of(event));
        repository.saveTrackingEvents("req", "ABC", List.of(event));

        var sql = ArgumentCaptor.forClass(String.class);
        var batch = ArgumentCaptor.forClass(MapSqlParameterSource[].class);
        verify(repository.template, times(2)).batchUpdate(sql.capture(), batch.capture());
        assertTrue(sql.getValue().contains("INSERT INTO m_delivery_transaction"));
        assertTrue(sql.getValue().contains("ON DUPLICATE KEY UPDATE id = id"));
        for (var rows : batch.getAllValues()) {
            assertEquals(1, rows.length);
            assertEquals("delivery-id", rows[0].getValue("deliveryId"));
            assertEquals("ABC", rows[0].getValue("trackingNo"));
            assertEquals(event.time(), rows[0].getValue("time"));
            assertEquals("101", rows[0].getValue("code"));
        }
    }
}
