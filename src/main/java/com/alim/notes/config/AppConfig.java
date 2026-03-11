package com.alim.notes.config;

import com.alim.notes.repository.JsonNoteRepository;
import com.alim.notes.repository.NoteRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Konfigurasi Spring IoC secara eksplisit.
 * - ObjectMapper dikonfigurasi dengan JavaTimeModule untuk LocalDateTime
 * - NoteRepository diinstansiasi sebagai JsonNoteRepository
 *   (dependency injection via constructor)
 */
@Configuration
public class AppConfig {

    /**
     * Bean ObjectMapper dengan dukungan Java 8 Date/Time (LocalDateTime).
     * Diinjeksikan ke JsonNoteRepository oleh Spring IoC.
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    /**
     * Bean NoteRepository — Spring IoC menggunakan implementasi JsonNoteRepository.
     * NoteService tidak perlu tahu detail implementasinya.
     */
    @Bean
    public NoteRepository noteRepository(ObjectMapper objectMapper,
                                          @Value("${notes.storage.file-path}") String filePath) {
        return new JsonNoteRepository(objectMapper, filePath);
    }
}
