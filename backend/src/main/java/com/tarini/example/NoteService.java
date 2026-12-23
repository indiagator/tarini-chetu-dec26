package com.tarini.example;

import com.tarini.example.api.Notes;
import com.tarini.shared.ApiException;
import com.tarini.shared.PageResponse;
import com.tarini.shared.SearchProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/** The rules live here, not in the controller. */
@Service
class NoteService implements Notes, SearchProvider {

    private final NoteRepository notes;

    NoteService(NoteRepository notes) {
        this.notes = notes;
    }

    @Transactional
    NoteView create(String title, long priceMinor) {
        return view(notes.save(new Note(title.strip(), priceMinor)));
    }

    @Transactional(readOnly = true)
    PageResponse<NoteView> list(int page, int size) {
        return PageResponse.of(notes.findByDeletedFalse(PageResponse.newestFirst(page, size)), NoteService::view);
    }

    @Transactional
    void delete(UUID id) {
        notes.findByIdAndDeletedFalse(id).orElseThrow(() -> ApiException.notFound("Note")).delete();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<NoteView> find(UUID id) {
        return notes.findByIdAndDeletedFalse(id).map(NoteService::view);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Hit> search(String text, int limit) {
        return notes.findByDeletedFalseAndTitleContainingIgnoreCase(text, PageResponse.newestFirst(0, limit)).stream()
                .map(n -> new Hit("NOTE", n.getId(), n.getTitle(), "Example note", "/example")).toList();
    }

    private static NoteView view(Note n) {
        return new NoteView(n.getId(), n.getTitle(), n.getPriceMinor(), n.getCurrency());
    }
}
