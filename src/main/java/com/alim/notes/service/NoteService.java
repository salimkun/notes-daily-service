package com.alim.notes.service;

import com.alim.notes.dto.NoteRequest;
import com.alim.notes.dto.NoteResponse;
import com.alim.notes.exception.NoteNotFoundException;
import com.alim.notes.model.Note;
import com.alim.notes.repository.AuditLogRepository;
import com.alim.notes.repository.NoteRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service layer yang mengandung business logic.
 * Menggunakan Java Stream untuk transformasi data dan sorting.
 * Spring IoC menginjeksikan NoteRepository (JsonNoteRepository) dan AuditLogRepository.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteRepository noteRepository;
    private final AuditLogRepository auditLogRepository;

    // ---------------------------------------------------------------------------
    // READ
    // ---------------------------------------------------------------------------

    public List<NoteResponse> getAllNotes() {
        // Java Stream: map Note -> NoteResponse, sort by updatedAt DESC
        List<NoteResponse> responses = noteRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Note::getUpdatedAt).reversed())
                .map(this::toResponse)
                .collect(Collectors.toList());

        auditLogRepository.log("READ", "ALL", "-", "Mengambil semua catatan (" + responses.size() + ")");
        return responses;
    }

    public NoteResponse getNoteById(String id) {
        Note note = noteRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException("Catatan dengan id '" + id + "' tidak ditemukan"));

        auditLogRepository.log("READ", id, note.getTitle(), "Mengambil catatan by id");
        return toResponse(note);
    }

    public List<NoteResponse> searchNotes(String keyword) {
        // Java Stream: filter dilakukan di repository, di sini lakukan map
        List<NoteResponse> results = noteRepository.findByKeyword(keyword)
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        auditLogRepository.log("READ", "SEARCH", keyword,
                "Pencarian keyword='" + keyword + "', ditemukan: " + results.size());
        return results;
    }

    // ---------------------------------------------------------------------------
    // CREATE
    // ---------------------------------------------------------------------------

    public NoteResponse createNote(NoteRequest request) {
        Note note = Note.builder()
                .id(UUID.randomUUID().toString())
                .title(request.getTitle().trim())
                .content(request.getContent().trim())
                .category(request.getCategory() != null ? request.getCategory().trim() : "Umum")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Note saved = noteRepository.save(note);
        auditLogRepository.log("CREATE", saved.getId(), saved.getTitle(), "Catatan baru dibuat");
        log.info("Catatan baru: id={}, title={}", saved.getId(), saved.getTitle());
        return toResponse(saved);
    }

    // ---------------------------------------------------------------------------
    // UPDATE
    // ---------------------------------------------------------------------------

    public NoteResponse updateNote(String id, NoteRequest request) {
        Note existing = noteRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException("Catatan dengan id '" + id + "' tidak ditemukan"));

        Note updated = Note.builder()
                .id(existing.getId())
                .title(request.getTitle().trim())
                .content(request.getContent().trim())
                .category(request.getCategory() != null ? request.getCategory().trim() : existing.getCategory())
                .createdAt(existing.getCreatedAt())
                .updatedAt(LocalDateTime.now())
                .build();

        Note saved = noteRepository.update(id, updated);
        auditLogRepository.log("UPDATE", id, saved.getTitle(), "Catatan diperbarui");
        return toResponse(saved);
    }

    // ---------------------------------------------------------------------------
    // DELETE
    // ---------------------------------------------------------------------------

    public void deleteNote(String id) {
        Note existing = noteRepository.findById(id)
                .orElseThrow(() -> new NoteNotFoundException("Catatan dengan id '" + id + "' tidak ditemukan"));

        noteRepository.deleteById(id);
        auditLogRepository.log("DELETE", id, existing.getTitle(), "Catatan dihapus");
        log.info("Catatan dihapus: id={}", id);
    }

    // ---------------------------------------------------------------------------
    // AUDIT
    // ---------------------------------------------------------------------------

    public List<com.alim.notes.model.AuditLog> getAuditLogs() {
        return auditLogRepository.findAll();
    }

    public List<com.alim.notes.model.AuditLog> getAuditByNoteId(String noteId) {
        return auditLogRepository.findByNoteId(noteId);
    }

    // ---------------------------------------------------------------------------
    // Mapper
    // ---------------------------------------------------------------------------

    private NoteResponse toResponse(Note note) {
        return NoteResponse.builder()
                .id(note.getId())
                .title(note.getTitle())
                .content(note.getContent())
                .category(note.getCategory())
                .createdAt(note.getCreatedAt())
                .updatedAt(note.getUpdatedAt())
                .build();
    }
}
