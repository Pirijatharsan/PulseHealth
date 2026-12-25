package lk.ousl.history;

import java.util.*;
import java.time.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/history")
public class Controller {
 private final Store store;

 public Controller(Store store) {
  this.store = store;
 }

 @PostMapping("/events")
 public ResponseEntity<Map<String, Object>> ingest(@Valid @RequestBody Vital v) {
  boolean created = store.save(v);
  return ResponseEntity.status(created ? 201 : 200).body(Map.of("eventId", v.eventId(), "created", created));
 }

 @GetMapping("/patients/{id}")
 public List<Vital> list(
   @PathVariable UUID id,
   @RequestParam(defaultValue = "1970-01-01T00:00:00Z") Instant from,
   @RequestParam(defaultValue = "2100-01-01T00:00:00Z") Instant until,
   @RequestParam(defaultValue = "50") int limit,
   @RequestParam(defaultValue = "0") int offset) {
  if (!from.isBefore(until) || limit < 1 || limit > 200 || offset < 0 || offset > 10000) {
   throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
  }
  return store.list(id, from, until, limit, offset);
 }
}
