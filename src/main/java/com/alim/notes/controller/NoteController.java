package com.alim.notes.controller;

import com.alim.notes.dto.ApiResponse;
import com.alim.notes.dto.NoteRequest;
import com.alim.notes.dto.NoteResponse;
import com.alim.notes.model.AuditLog;
import com.alim.notes.service.NoteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller untuk operasi CRUD catatan harian.
 * Spring IoC menginjeksikan NoteService.
 */
@RestController
@RequestMapping("/api/notes")
@RequiredArgsConstructor
public class NoteController {

    private final NoteService noteService;

    // -------------------------------------------------------------------------
    // GET semua catatan
    // -------------------------------------------------------------------------

    @GetMapping
    public ResponseEntity<ApiResponse<List<NoteResponse>>> getAllNotes() {
        List<NoteResponse> notes = noteService.getAllNotes();
        return ResponseEntity.ok(ApiResponse.success(
                "Berhasil mengambil " + notes.size() + " catatan", notes));
    }

    // -------------------------------------------------------------------------
    // GET catatan by ID
    // -------------------------------------------------------------------------

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NoteResponse>> getNoteById(@PathVariable String id) {
        NoteResponse note = noteService.getNoteById(id);
        return ResponseEntity.ok(ApiResponse.success("Catatan ditemukan", note));
    }

    // -------------------------------------------------------------------------
    // GET search by keyword
    // -------------------------------------------------------------------------

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<NoteResponse>>> searchNotes(
            @RequestParam String keyword) {
        List<NoteResponse> results = noteService.searchNotes(keyword);
        return ResponseEntity.ok(ApiResponse.success(
                "Ditemukan " + results.size() + " hasil untuk keyword: " + keyword, results));
    }

    // -------------------------------------------------------------------------
    // POST buat catatan baru
    // -------------------------------------------------------------------------

    @PostMapping
    public ResponseEntity<ApiResponse<NoteResponse>> createNote(
            @Valid @RequestBody NoteRequest request) {
        NoteResponse created = noteService.createNote(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Catatan berhasil dibuat", created));
    }

    // -------------------------------------------------------------------------
    // PUT update catatan
    // -------------------------------------------------------------------------

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<NoteResponse>> updateNote(
            @PathVariable String id,
            @Valid @RequestBody NoteRequest request) {
        NoteResponse updated = noteService.updateNote(id, request);
        return ResponseEntity.ok(ApiResponse.success("Catatan berhasil diperbarui", updated));
    }

    // -------------------------------------------------------------------------
    // DELETE hapus catatan
    // -------------------------------------------------------------------------

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteNote(@PathVariable String id) {
        noteService.deleteNote(id);
        return ResponseEntity.ok(ApiResponse.success("Catatan berhasil dihapus", null));
    }

    // -------------------------------------------------------------------------
    // GET audit log
    // -------------------------------------------------------------------------

    @GetMapping("/audit")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditLogs() {
        List<AuditLog> logs = noteService.getAuditLogs();
        return ResponseEntity.ok(ApiResponse.success(
                "Audit log (" + logs.size() + " entri)", logs));
    }

    @GetMapping("/{id}/audit")
    public ResponseEntity<ApiResponse<List<AuditLog>>> getAuditByNoteId(@PathVariable String id) {
        List<AuditLog> logs = noteService.getAuditByNoteId(id);
        return ResponseEntity.ok(ApiResponse.success(
                "Audit log untuk catatan " + id, logs));
    }
}
