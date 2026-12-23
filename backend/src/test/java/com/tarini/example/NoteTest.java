package com.tarini.example;

import com.tarini.DatabaseTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** The main path, and the things that can go wrong. */
@DatabaseTest
class NoteTest {

    @Autowired private MockMvc web;
    @Autowired private NoteService service;

    @Test
    void createListAndDelete() throws Exception {
        web.perform(post("/api/v1/example/notes").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Onions, 500 KG\",\"priceMinor\":1250000}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.priceMinor").value(1250000))
                .andExpect(jsonPath("$.currency").value("INR"));
        web.perform(get("/api/v1/example/notes?size=500"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.size").value(50));

        UUID id = service.create("To be deleted", 100).id();
        web.perform(delete("/api/v1/example/notes/" + id)).andExpect(status().isNoContent());
        web.perform(get("/api/v1/example/notes/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void aBlankTitleIsRefusedInTheAgreedShape() throws Exception {
        web.perform(post("/api/v1/example/notes").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\" \",\"priceMinor\":1}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    void aMissingPriceSaysWhichFieldIsMissing() throws Exception {
        web.perform(post("/api/v1/example/notes").contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"Onions\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("priceMinor must not be null"));
    }

    @Test
    void aBadIdOrAnUnknownAddressUsesTheAgreedShape() throws Exception {
        web.perform(get("/api/v1/example/notes/not-an-id"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.error").value("BAD_VALUE"));
        web.perform(get("/api/v1/nothing-here"))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    void anUnknownNoteIsNotFound() throws Exception {
        web.perform(get("/api/v1/example/notes/" + UUID.randomUUID()))
                .andExpect(status().isNotFound()).andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }
}
