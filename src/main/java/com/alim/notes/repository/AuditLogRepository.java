package com.alim.notes.repository;

import com.alim.notes.model.AuditLog;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Repository untuk audit log menggunakan Native SQL Query dengan H2 in-memory.
 * Menggunakan EntityManager.createNativeQuery() — bukan JPQL.
 */
@Slf4j
@Repository
public class AuditLogRepository {

    @PersistenceContext
    private EntityManager entityManager;

    // ---------------------------------------------------------------------------
    // Write — Native SQL INSERT
    // ---------------------------------------------------------------------------

    @Transactional
    public void log(String action, String noteId, String noteTitle, String description) {
        String sql = "INSERT INTO audit_log (action, note_id, note_title, performed_at, description) " +
                     "VALUES (:action, :noteId, :noteTitle, :performedAt, :description)";

        entityManager.createNativeQuery(sql)
                .setParameter("action", action)
                .setParameter("noteId", noteId)
                .setParameter("noteTitle", noteTitle)
                .setParameter("performedAt", LocalDateTime.now())
                .setParameter("description", description)
                .executeUpdate();

        log.debug("Audit log: action={}, noteId={}", action, noteId);
    }

    // ---------------------------------------------------------------------------
    // Read — Native SQL SELECT
    // ---------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public List<AuditLog> findAll() {
        String sql = "SELECT id, action, note_id, note_title, performed_at, description " +
                     "FROM audit_log " +
                     "ORDER BY performed_at DESC";

        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery(sql).getResultList();

        // Java Stream: transform raw Object[] rows -> AuditLog objects
        return rows.stream()
                .map(row -> AuditLog.builder()
                        .id(((Number) row[0]).longValue())
                        .action((String) row[1])
                        .noteId((String) row[2])
                        .noteTitle((String) row[3])
                        .performedAt(((java.sql.Timestamp) row[4]).toLocalDateTime())
                        .description((String) row[5])
                        .build()
                )
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AuditLog> findByNoteId(String noteId) {
        String sql = "SELECT id, action, note_id, note_title, performed_at, description " +
                     "FROM audit_log " +
                     "WHERE note_id = :noteId " +
                     "ORDER BY performed_at DESC";

        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery(sql)
                .setParameter("noteId", noteId)
                .getResultList();

        return rows.stream()
                .map(row -> AuditLog.builder()
                        .id(((Number) row[0]).longValue())
                        .action((String) row[1])
                        .noteId((String) row[2])
                        .noteTitle((String) row[3])
                        .performedAt(((java.sql.Timestamp) row[4]).toLocalDateTime())
                        .description((String) row[5])
                        .build()
                )
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public long countByAction(String action) {
        String sql = "SELECT COUNT(*) FROM audit_log WHERE action = :action";

        Number result = (Number) entityManager.createNativeQuery(sql)
                .setParameter("action", action)
                .getSingleResult();

        return result.longValue();
    }
}
