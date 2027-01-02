package com.agriplatform.documents;

import com.agriplatform.DatabaseTest;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** docs/contracts.md, section 6: Documents' sample answers. */
@DatabaseTest
class SampleDocumentsWebTest {

    @Autowired private MockMvc web;

    @Test
    void ordTwosChecklist_hasOneUploadedAndFourMissing() throws Exception {
        web.perform(get("/api/v1/documents/trade-documents?orderId=00000004-0000-4000-8000-000000000302&status=MISSING")
                        .header("X-Company-Id", "00000005-0000-4000-8000-000000000201"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(4))
                .andExpect(jsonPath("$.items[0].fileName").isEmpty());
    }

    @Test
    void theFiveDocumentTypes() throws Exception {
        web.perform(get("/api/v1/documents/document-types"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.items[0].code").value("PACKING_LIST"))
                .andExpect(jsonPath("$.total").value(5));
    }

    @Test
    void anUploadedDocumentsFile_opensAsPdf() throws Exception {
        // ORD-000002's packing list (UPLOADED), seen by the buyer's chosen company
        web.perform(get("/api/v1/documents/trade-documents/00000001-0000-4000-8000-000000000206/file")
                        .header("X-Company-Id", "00000005-0000-4000-8000-000000000201"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/pdf"))
                .andExpect(header().string("Content-Disposition", containsString("packing-list-ORD-000002.pdf")));
    }

    @Test
    void aMissingDocumentsFile_isNotFound() throws Exception {
        // ORD-000002's certificate of origin (MISSING)
        web.perform(get("/api/v1/documents/trade-documents/00000001-0000-4000-8000-000000000207/file")
                        .header("X-Company-Id", "00000005-0000-4000-8000-000000000201"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NOT_FOUND"));
    }

    @Test
    @Transactional
    void providerUploadsAndBuyerReviews() throws Exception {
        String path = "/api/v1/documents/trade-documents/00000001-0000-4000-8000-000000000209";
        String seller = "00000005-0000-4000-8000-000000000201";
        String buyer = "00000005-0000-4000-8000-000000000202";
        var file = new org.springframework.mock.web.MockMultipartFile("file", "export.pdf",
                "application/pdf", DocumentService.PLACEHOLDER_PDF);
        web.perform(multipart(path + "/file").file(file).header("X-Company-Id", seller))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UPLOADED"));
        web.perform(get(path + "/file").header("X-Company-Id", buyer))
                .andExpect(status().isOk()).andExpect(content().bytes(file.getBytes()));
        web.perform(post(path + "/accept").header("X-Company-Id", seller)).andExpect(status().isForbidden());
        web.perform(post(path + "/accept").header("X-Company-Id", buyer))
                .andExpect(status().isOk()).andExpect(jsonPath("$.status").value("ACCEPTED"));
        web.perform(multipart(path + "/file").file(file).header("X-Company-Id", seller))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.error").value("DOCUMENTS_DOCUMENT_STATE"));
    }
}
