package lk.ousl.alert;
import org.junit.jupiter.api.Test; import java.time.Instant; import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
class DemoRuleTest{
 Vital v(int hr){return new Vital(UUID.randomUUID(),UUID.randomUUID(),Instant.EPOCH,hr,98.0,36.5,120,80);}
 @Test void ordinarySyntheticReading(){assertFalse(DemoRule.flagged(v(80)));}
 @Test void simulatedAnomaly(){assertTrue(DemoRule.flagged(v(150)));}
}
