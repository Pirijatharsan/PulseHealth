package lk.ousl.alert;

import java.util.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;

@RestController
@RequestMapping("/api/alerts")
public class Controller {
 private final Store store;
 private final Peer peer;
 private final String notification;

 public Controller(
   Store store,
   Peer peer,
   @Value("${NOTIFICATION_URL:http://notification-service:8085}") String notification) {
  this.store = store;
  this.peer = peer;
  this.notification = notification;
 }

 @PostMapping("/events")
 public Map<String, Object> ingest(@Valid @RequestBody Vital v) {
  boolean flag = DemoRule.flagged(v);
  if (flag) store.save(v);
  return Map.of("flagged", flag, "eventId", v.eventId(), "demoOnly", true);
 }

 @GetMapping("/{id}")
 public List<Vital> list(@PathVariable UUID id) {
  return store.list(id);
 }

 @Scheduled(fixedDelay = 250)
 public void dispatch() {
  for (var v : store.pendingNotifications()) {
   try {
    peer.post(notification + "/api/notifications/events", Map.of(
      "eventId", v.eventId(),
      "patientId", v.patientId(),
      "recordedAt", v.recordedAt(),
      "message", "Synthetic demo rule triggered"));
    store.markNotificationSent(v.eventId());
   } catch (RuntimeException ex) {
    break;
   }
  }
 }
}