package dev.ranaut;

import java.util.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
@RestController
public class Engine {
  public static void main(String[] args) {
    SpringApplication.run(Engine.class, args);
  }

  @ExceptionHandler({IllegalArgumentException.class, ArithmeticException.class})
  @ResponseStatus(HttpStatus.BAD_REQUEST)
  public Map<String, String> invalid() {
    return Map.of("error", "Invalid request");
  }

  public record Rule(
      String id,
      long start,
      long end,
      long recorded,
      long superseded,
      int priority,
      boolean allow) {}

  public record Query(long effective, long known, List<Rule> rules) {}

  public record Decision(boolean allowed, String winner, List<String> evidence) {}

  @PostMapping("/evaluate")
  public Decision evaluate(@RequestBody Query q) {
    if (q.rules == null) throw new IllegalArgumentException();
    var seen = new HashSet<String>();
    List<Rule> applicable = new ArrayList<>();
    for (Rule r : q.rules) {
      if (r == null
          || r.id == null
          || r.id.isBlank()
          || !seen.add(r.id)
          || r.end <= r.start
          || r.superseded <= r.recorded) throw new IllegalArgumentException();
      if (r.start <= q.effective
          && q.effective < r.end
          && r.recorded <= q.known
          && q.known < r.superseded) applicable.add(r);
    }
    applicable.sort(
        Comparator.comparingInt(Rule::priority)
            .reversed()
            .thenComparing(Comparator.comparingLong(Rule::recorded).reversed())
            .thenComparing(Rule::allow)
            .thenComparing(Rule::id));
    if (applicable.isEmpty()) return new Decision(false, null, List.of());
    var best = applicable.getFirst();
    return new Decision(best.allow, best.id, applicable.stream().map(Rule::id).toList());
  }
}
