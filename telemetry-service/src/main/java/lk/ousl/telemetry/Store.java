package lk.ousl.telemetry;

import java.sql.*; import java.time.*; import java.time.temporal.ChronoUnit; import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate; import org.springframework.stereotype.Repository; import org.springframework.dao.DuplicateKeyException; import org.springframework.web.server.ResponseStatusException; import org.springframework.http.HttpStatus;
@Repository public class Store {
 final JdbcTemplate db; public Store(JdbcTemplate db){this.db=db;}
 static Vital row(ResultSet r,int i)throws SQLException{return new Vital(r.getObject("event_id",UUID.class),r.getObject("patient_id",UUID.class),r.getObject("recorded_at",OffsetDateTime.class).toInstant(),r.getInt("heart_rate"),r.getDouble("oxygen_saturation"),r.getDouble("temperature_c"),r.getInt("systolic"),r.getInt("diastolic"));}
 public boolean save(Vital input){var v=new Vital(input.eventId(),input.patientId(),input.recordedAt().truncatedTo(ChronoUnit.MICROS),input.heartRate(),input.oxygenSaturation(),input.temperatureC(),input.systolic(),input.diastolic());
 try{db.update("INSERT INTO events(event_id,patient_id,recorded_at,heart_rate,oxygen_saturation,temperature_c,systolic,diastolic) VALUES(?,?,?,?,?,?,?,?)",v.eventId(),v.patientId(),v.recordedAt().atOffset(ZoneOffset.UTC),v.heartRate(),v.oxygenSaturation(),v.temperatureC(),v.systolic(),v.diastolic());return true;}
 catch(DuplicateKeyException ex){var old=db.query("SELECT * FROM events WHERE event_id=?",Store::row,v.eventId());if(old.size()==1&&old.get(0).equals(v))return false;throw new ResponseStatusException(HttpStatus.CONFLICT,"Conflicting event ID");}}
 public List<Vital> list(UUID patient){return db.query("SELECT * FROM events WHERE patient_id=? ORDER BY recorded_at DESC,event_id DESC LIMIT 100",Store::row,patient);}

  public List<Vital> pendingHistory() {
  return db.query("SELECT * FROM events WHERE history_sent=FALSE ORDER BY recorded_at LIMIT 50", Store::row);
 }

 public void markHistorySent(UUID eventId) {
  db.update("UPDATE events SET history_sent=TRUE WHERE event_id=?", eventId);
 }

 public List<Vital> pendingAlerts() {
  return db.query("SELECT * FROM events WHERE alert_sent=FALSE ORDER BY recorded_at LIMIT 50", Store::row);
 }

 public void markAlertSent(UUID eventId) {
  db.update("UPDATE events SET alert_sent=TRUE WHERE event_id=?", eventId);
 }

}

