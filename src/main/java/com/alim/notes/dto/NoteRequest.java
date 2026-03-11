package com.alim.notes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class NoteRequest {

    @NotBlank(message = "Judul tidak boleh kosong")
    @Size(max = 255, message = "Judul maksimal 255 karakter")
    private String title;

    @NotBlank(message = "Isi catatan tidak boleh kosong")
    private String content;

    @Size(max = 100, message = "Kategori maksimal 100 karakter")
    private String category;
}
