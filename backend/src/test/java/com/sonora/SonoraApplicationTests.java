package com.sonora;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SonoraApplicationTests {
  @Autowired MockMvc mvc;

  @Test void healthAndCatalogAreAvailable() throws Exception {
    mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.ok").value(true));
    mvc.perform(get("/api/songs")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").exists());
  }

  @Test void listeningEventsAreRecordedAndAggregated() throws Exception {
    mvc.perform(post("/api/events/listen").contentType(MediaType.APPLICATION_JSON)
      .content("{\"songId\":\"s1\",\"userId\":\"test-user\",\"durationSeconds\":45,\"eventType\":\"play\"}"))
      .andExpect(status().isCreated()).andExpect(jsonPath("$.eventType").value("play"));
    mvc.perform(get("/api/analytics/summary")).andExpect(status().isOk())
      .andExpect(jsonPath("$.totalPlays").value(1))
      .andExpect(jsonPath("$.eventsByType.play").value(1));
  }

  @Test void unknownSongReturnsNotFound() throws Exception {
    mvc.perform(get("/api/songs/not-a-song")).andExpect(status().isNotFound())
      .andExpect(jsonPath("$.error").value("Song not found"));
  }

  @Test void playlistCanBeCreated() throws Exception {
    mvc.perform(post("/api/playlists").contentType(MediaType.APPLICATION_JSON)
      .content("{\"name\":\"Test Mix\"}"))
      .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Test Mix"));
  }
}
