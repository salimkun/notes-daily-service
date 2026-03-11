package com.alim.notes.repository;

import com.alim.notes.model.Note;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface untuk operasi CRUD pada Note.
 * Spring IoC akan menginjeksikan implementasi JsonNoteRepository via AppConfig.
 */
public interface NoteRepository {

    List<Note> findAll();

    Optional<Note> findById(String id);

    List<Note> findByKeyword(String keyword);

    Note save(Note note);

    Note update(String id, Note note);

    void deleteById(String id);

    boolean existsById(String id);
}
