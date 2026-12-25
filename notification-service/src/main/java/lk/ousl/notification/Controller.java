package lk.ousl.notification;

import java.util.*; import java.time.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.JdbcTemplate; import org.springframework.dao.DuplicateKeyException; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/notifications")
public class Controller {
 private final JdbcTemplate db; public Controller(JdbcTemplate db){this.db=db;}
 public record Notice(@NotNull UUID eventId,@NotNull UUID patientId,@NotNull Instant recordedAt,@NotBlank @Size(max=200) String message){}
 @PostMapping("/events")public Map<String,Object> ingest(@Valid @RequestBody Notice n){boolean created=true;try{db.update("INSERT INTO notices(event_id,patient_id,recorded_at,message,received_at) VALUES(?,?,?,?,?)",n.eventId(),n.patientId(),n.recordedAt().atOffset(ZoneOffset.UTC),n.message(),OffsetDateTime.now(ZoneOffset.UTC));}catch(DuplicateKeyException ex){created=false;}return Map.of("eventId",n.eventId(),"created",created);}
 @GetMapping("/{id}")public List<Map<String,Object>> list(@PathVariable UUID id){return db.query("SELECT * FROM notices WHERE patient_id=? ORDER BY received_at DESC LIMIT 100",(rs,i)->Map.of("eventId",rs.getObject("event_id"),"patientId",rs.getObject("patient_id"),"recordedAt",rs.getObject("recorded_at",OffsetDateTime.class).toInstant(),"message",rs.getString("message"),"receivedAt",rs.getObject("received_at",OffsetDateTime.class).toInstant()),id);}
}
