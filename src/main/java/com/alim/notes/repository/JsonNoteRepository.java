package com.alim.notes.repository;

import com.alim.notes.exception.NoteNotFoundException;
import com.alim.notes.model.Note;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Implementasi NoteRepository yang menyimpan data di file JSON.
 * Menggunakan Java Stream untuk semua operasi pencarian dan filtering.
 *
 * Diregistrasikan sebagai Spring Bean melalui AppConfig (Spring IoC).
 */
@Slf4j
public class JsonNoteRepository implements NoteRepository {

    private final ObjectMapper objectMapper;
    private final File storageFile;

    public JsonNoteRepository(ObjectMapper objectMapper, String filePath) {
        this.objectMapper = objectMapper;
        this.storageFile = new File(filePath);
        initStorageFile();
    }

    // ---------------------------------------------------------------------------
    // Init
    // ---------------------------------------------------------------------------

    private void initStorageFile() {
        try {
            if (!storageFile.exists()) {
                storageFile.getParentFile().mkdirs();
                objectMapper.writeValue(storageFile, new ArrayList<>());
                log.info("Storage file dibuat: {}", storageFile.getAbsolutePath());
            }
        } catch (IOException e) {
            throw new RuntimeException("Gagal membuat storage file: " + storageFile.getAbsolutePath(), e);
        }
    }

    // ---------------------------------------------------------------------------
    // Read
    // ---------------------------------------------------------------------------

    @Override
    public List<Note> findAll() {
        return readAll();
    }

    @Override
    public Optional<Note> findById(String id) {
        // Java Stream: findFirst setelah filter by id
        return readAll().stream()
                .filter(note -> note.getId().equals(id))
                .findFirst();
    }

    @Override
    public List<Note> findByKeyword(String keyword) {
        String lowerKeyword = keyword.toLowerCase();

        // Java Stream: filter title ATAU content mengandung keyword, sort by updatedAt
        // DESC
        return readAll().stream()
                .filter(note -> note.getTitle().toLowerCase().contains(lowerKeyword)
                        || note.getContent().toLowerCase().contains(lowerKeyword)
                        || (note.getCategory() != null
                                && note.getCategory().toLowerCase().contains(lowerKeyword)))
                .sorted((a, b) -> b.getUpdatedAt().compareTo(a.getUpdatedAt()))
                .collect(Collectors.toList());
    }

    @Override
    public boolean existsById(String id) {
        // Java Stream: anyMatch untuk cek keberadaan
        return readAll().stream()
                .anyMatch(note -> note.getId().equals(id));
    }

    // ---------------------------------------------------------------------------
    // Write
    // ---------------------------------------------------------------------------

    @Override
    public Note save(Note note) {
        List<Note> notes = readAll();
        notes.add(note);
        writeAll(notes);
        log.debug("Note disimpan: id={}, title={}", note.getId(), note.getTitle());
        return note;
    }

    @Override
    public Note update(String id, Note updatedNote) {
        List<Note> notes = readAll();

        // Java Stream: map untuk replace note yang cocok dengan id
        List<Note> updatedList = notes.stream()
                .map(existing -> existing.getId().equals(id) ? updatedNote : existing)
                .collect(Collectors.toList());

        writeAll(updatedList);
        log.debug("Note diupdate: id={}", id);
        return updatedNote;
    }

    @Override
    public void deleteById(String id) {
        List<Note> notes = readAll();

        // Java Stream: filter untuk exclude note dengan id yang dihapus
        List<Note> remaining = notes.stream()
                .filter(note -> !note.getId().equals(id))
                .collect(Collectors.toList());

        if (remaining.size() == notes.size()) {
            throw new NoteNotFoundException("Note dengan id '" + id + "' tidak ditemukan");
        }

        writeAll(remaining);
        log.debug("Note dihapus: id={}", id);
    }

    // ---------------------------------------------------------------------------
    // Internal helpers
    // ---------------------------------------------------------------------------

    private List<Note> readAll() {
        try {
            return objectMapper.readValue(storageFile, new TypeReference<List<Note>>() {
            });
        } catch (IOException e) {
            log.error("Gagal membaca storage file", e);
            return new ArrayList<>();
        }
    }

    private void writeAll(List<Note> notes) {
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(storageFile, notes);
        } catch (IOException e) {
            throw new RuntimeException("Gagal menulis ke storage file", e);
        }
    }
}
