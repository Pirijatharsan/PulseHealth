package lk.ousl.telemetry;

import java.util.*;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/telemetry")
public class Controller {
 private static final Logger log = LoggerFactory.getLogger(Controller.class);
 private final Store store;
 private final Peer peer;
 private final String patient, history, alert;

 public Controller(
   Store store,
   Peer peer,
   @Value("${PATIENT_URL:http://patient-service:8081}") String patient,
   @Value("${HISTORY_URL:http://history-service:8084}") String history,
   @Value("${ALERT_URL:http://alert-service:8083}") String alert) {
  this.store = store;
  this.peer = peer;
  this.patient = patient;
  this.history = history;
  this.alert = alert;
 }

 @PostMapping
 public ResponseEntity<Map<String, Object>> ingest(@Valid @RequestBody Vital v) {
  try {
   peer.get(patient + "/api/patients/" + v.patientId());
  } catch (HttpClientErrorException.NotFound ex) {
   throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Unknown patient");
  } catch (RuntimeException ex) {
   throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Patient service unavailable");
  }
  boolean created = store.save(v);
  return ResponseEntity.status(created ? 202 : 200).body(Map.of("eventId", v.eventId(), "accepted", true));
 }

 @GetMapping("/{patientId}")
 public List<Vital> list(@PathVariable UUID patientId) {
  return store.list(patientId);
 }

 @Scheduled(fixedDelay = 250)
 public void dispatchHistory() {
  for (var v : store.pendingHistory()) {
   try {
    peer.post(history + "/api/history/events", v);
    store.markHistorySent(v.eventId());
   } catch (RuntimeException ex) {
    log.warn("Failed to dispatch event {} to history-service; will retry: {}", v.eventId(), ex.getMessage());
    break;
   }
  }
 }

 @Scheduled(fixedDelay = 250)
 public void dispatchAlert() {
  for (var v : store.pendingAlerts()) {
   try {
    peer.post(alert + "/api/alerts/events", v);
    store.markAlertSent(v.eventId());
   } catch (RuntimeException ex) {
    log.warn("Failed to dispatch event {} to alert-service; will retry: {}", v.eventId(), ex.getMessage());
    break;
   }
  }
 }
}

