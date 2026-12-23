package com.tarini.example.api;

import java.util.Optional;
import java.util.UUID;

/** The interface other modules call. They never see the entity, the repository or the table. */
public interface Notes {

    Optional<NoteView> find(UUID id);

    /** Money is a whole number of paise. */
    record NoteView(UUID id, String title, long priceMinor, String currency) {}
}
