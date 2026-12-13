package com.sonora.analytics;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class AnalyticsJobTest {
  @TempDir Path temp;

  @Test void localModeAggregatesPlaysAndExcludesSkipsFromSongCounts() throws Exception {
    Path input=temp.resolve("events.jsonl");
    Files.writeString(input,
      "{\"songId\":\"s1\",\"userId\":\"u1\",\"eventType\":\"play\"}\n"+
      "{\"songId\":\"s1\",\"userId\":\"u2\",\"eventType\":\"play\"}\n"+
      "{\"songId\":\"s2\",\"userId\":\"u1\",\"eventType\":\"skip\"}\n");
    Path output=temp.resolve("song-output");
    assertTrue(AnalyticsJob.run("song",input.toString(),output.toString()));
    String result=Files.readString(output.resolve("part-r-00000"));
    assertTrue(result.contains("song:s1") && result.contains("2"));
    assertFalse(result.contains("song:s2"));
  }

  @Test void eventModeCountsPlayAndSkip() throws Exception {
    Path input=temp.resolve("events.jsonl");
    Files.writeString(input,
      "{\"songId\":\"s1\",\"userId\":\"u1\",\"eventType\":\"play\"}\n"+
      "{\"songId\":\"s1\",\"userId\":\"u1\",\"eventType\":\"skip\"}\n");
    Path output=temp.resolve("event-output");
    assertTrue(AnalyticsJob.run("event",input.toString(),output.toString()));
    String result=Files.readString(output.resolve("part-r-00000"));
    assertTrue(result.contains("event:play") && result.contains("event:skip"));
  }
}
