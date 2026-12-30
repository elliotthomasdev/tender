package org.thomas.tender.card.cards;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CardController.class)
class CardControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CardService cardService;

    @Test
    void postCards_ValidRequest_Returns201WithCard() throws Exception {
        UUID id = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-11-21T10:15:30Z");

        when(cardService.issue(any())).thenReturn(new CardResponse(id, new BigDecimal("25.00"), "USD", createdAt));

        mockMvc.perform(post("/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"initialBalance": 25.00, "currency": "USD"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/cards/" + id)))
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.currency").value("USD"))
                .andExpect(jsonPath("$.balance").value(25.00))
                .andExpect(jsonPath("$.createdAt").value("2026-11-21T10:15:30Z"));

        verify(cardService).issue(new IssueCardRequest(new BigDecimal("25.00"), "USD"));
    }

    @Test
    void postCards_InvalidBody_Returns400() throws Exception {
        mockMvc.perform(post("/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"initialBalance": 25.00, "currency": "usa"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Invalid request content."))
                .andExpect(jsonPath("$.instance").value("/cards"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.errors[0].field").value("currency"))
                .andExpect(jsonPath("$.errors[0].message").exists());

        verify(cardService, never()).issue(any());
    }

    @Test
    void postCards_MalformedJson_Returns400() throws Exception {
        mockMvc.perform(post("/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"initialBalance": 25.00,
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("Failed to read request"))
                .andExpect(jsonPath("$.instance").value("/cards"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.title").value("Bad Request"))
                .andExpect(jsonPath("$.errors").doesNotExist());

        verify(cardService, never()).issue(any());
    }

    @Test
    void postCards_UnexpectedError_Returns500WithoutLeakingDetails() throws Exception {
        when(cardService.issue(any())).thenThrow(new RuntimeException("db password=hunter2"));

        mockMvc.perform(post("/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"initialBalance": 25.00, "currency": "EUR"}
                                """))
                .andExpect(status().isInternalServerError())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("An error has occurred"))
                .andExpect(jsonPath("$.instance").value("/cards"))
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.title").value("Internal Server Error"))
                .andExpect(jsonPath("$.errors").doesNotExist())
                .andExpect(content().string(not(containsString("hunter2"))));
    }
}
