package lk.ousl.patient;

import java.util.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*;
import org.springframework.jdbc.core.JdbcTemplate; import org.springframework.web.bind.annotation.*; import org.springframework.http.*; import org.springframework.web.server.ResponseStatusException;
@RestController @RequestMapping("/api/patients")
public class Controller {
 private final JdbcTemplate db; public Controller(JdbcTemplate db){this.db=db;}
 public record Registration(@NotBlank @Size(max=100) String name,@NotBlank @Size(max=100) String deviceId){}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Map<String,Object> create(@Valid @RequestBody Registration p){
 var id=UUID.randomUUID();db.update("INSERT INTO patients(id,name,device_id) VALUES(?,?,?)",id,p.name(),p.deviceId());return Map.of("id",id,"name",p.name(),"deviceId",p.deviceId());}
 @GetMapping public List<Map<String,Object>> all(){return db.query("SELECT id,name,device_id FROM patients ORDER BY name LIMIT 200",(rs,i)->Map.of("id",rs.getObject(1),"name",rs.getString(2),"deviceId",rs.getString(3)));}
 @GetMapping("/{id}") public Map<String,Object> one(@PathVariable UUID id){return db.query("SELECT id,name,device_id FROM patients WHERE id=?",(rs,i)->Map.<String,Object>of("id",rs.getObject(1),"name",rs.getString(2),"deviceId",rs.getString(3)),id).stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));}
}
