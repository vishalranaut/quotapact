package dev.ranaut;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class EngineTest {
  @Autowired MockMvc mvc;
  @Autowired Engine engine;

  @Test
  void endpoint() throws Exception {
    mvc.perform(
            post("/evaluate")
                .contentType("application/json")
                .content(
                    "{\"effective\":5,\"known\":10,\"rules\":[{\"id\":\"plus\",\"start\":1,\"end\":8,\"recorded\":3,\"superseded\":30,\"priority\":2,\"allow\":true}]}"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.allowed").value(true));
    mvc.perform(post("/evaluate").contentType("application/json").content("[]"))
        .andExpect(status().isBadRequest());
  }

  @Test
  void history() {
    var a = new Engine.Rule("before", 0, 12, 1, 8, 1, true);
    var b = new Engine.Rule("after", 0, 12, 8, 90, 1, false);
    var c = new Engine.Rule("tie", 0, 12, 8, 90, 1, true);
    var rules = List.of(c, a, b);
    for (int t = 1; t < 90; t++) {
      var decision = engine.evaluate(new Engine.Query(5, t, rules));
      assertEquals(t < 8, decision.allowed());
    }
    assertNull(engine.evaluate(new Engine.Query(12, 4, rules)).winner());
    assertThrows(
        IllegalArgumentException.class,
        () -> engine.evaluate(new Engine.Query(2, 2, List.of(a, a))));
  }
}
