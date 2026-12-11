
package com.shreya.riskengine.repository;

import com.shreya.riskengine.entity.ProcessedEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProcessedEventRepository
        extends JpaRepository<ProcessedEvent, Long> {

    @Modifying
    @Query(value = """
            INSERT IGNORE INTO processed_events
            (event_id, processed_at)
            VALUES (:eventId, CURRENT_TIMESTAMP)
            """, nativeQuery = true)
    int insertIfAbsent(@Param("eventId") Long eventId);
}
