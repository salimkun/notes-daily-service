package com.alim.notes.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditLog {

    private Long id;
    private String action;   // CREATE, UPDATE, DELETE, READ
    private String noteId;
    private String noteTitle;
    private LocalDateTime performedAt;
    private String description;
}
