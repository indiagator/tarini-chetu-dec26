package com.tarini.example;

import com.tarini.example.api.Notes.NoteView;
import com.tarini.shared.ApiException;
import com.tarini.shared.PageResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/** Thin: check the input, call the service, return the answer. */
@RestController
@RequestMapping("/api/v1/example/notes")
class NoteController {

    record CreateNote(@NotBlank @Size(max = 200) String title, @NotNull @PositiveOrZero Long priceMinor) {}

    private final NoteService service;

    NoteController(NoteService service) {
        this.service = service;
    }

    @GetMapping
    PageResponse<NoteView> list(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.list(page, size);
    }

    @GetMapping("/{id}")
    NoteView get(@PathVariable UUID id) {
        return service.find(id).orElseThrow(() -> ApiException.notFound("Note"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    NoteView create(@Valid @RequestBody CreateNote in) {
        return service.create(in.title(), in.priceMinor());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
