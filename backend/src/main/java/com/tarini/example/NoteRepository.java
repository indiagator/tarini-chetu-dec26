package com.tarini.example;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

interface NoteRepository extends JpaRepository<Note, UUID> {

    Page<Note> findByDeletedFalse(Pageable page);

    Optional<Note> findByIdAndDeletedFalse(UUID id);

    List<Note> findByDeletedFalseAndTitleContainingIgnoreCase(String text, Pageable page);
}
