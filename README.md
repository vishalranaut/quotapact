# quotapact

Explain plan eligibility at a historical instant.

A rule has separate business validity and recording intervals. For each query, project the visible history at the requested knowledge time, then resolve competing grants by priority and the latest recording. If priority and recording time both tie, denial wins. The final tiebreaker is the rule ID. Return the winning rule and ordered alternatives as evidence.

## Run the checks

Use JDK 21 and Maven 3.9. From the repository root run the same checks as CI.

```sh
bash verify.sh
```

## HTTP example

Start the local service with `mvn spring-boot:run`. In a second terminal run the following command.

```sh
curl -H "Content-Type: application/json" --data-binary @example.json http://localhost:8080/evaluate
```

The sample returns `allowed` equal to `true`.

## Executable example

[Source](src/main/java/dev/ranaut/Engine.java) · [Full test suite](src/test/java/dev/ranaut/EngineTest.java) · [Design decision](docs/design.md)

Vary the knowledge time independently of business time. Check which policy is visible and which one wins. The following example is the full contents of `src/test/java/dev/ranaut/EngineTest.java`.

```java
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
```

## Limits

Evaluate a single entitlement per request. Time intervals are half-open and represented as integer ticks. The caller authenticates the subject and supplies the applicable policy history.

## Further work

Preview conflicts. See [contribution notes](CONTRIBUTING.md) and [license](LICENSE).
