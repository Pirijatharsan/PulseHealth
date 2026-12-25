package lk.ousl.notification;
 import java.util.UUID; import java.time.Instant; import jakarta.validation.constraints.*;
 public record Vital(@NotNull UUID eventId,@NotNull UUID patientId,@NotNull Instant recordedAt,
 @NotNull @Min(0) @Max(400) Integer heartRate,@NotNull @DecimalMin("0") @DecimalMax("100") Double oxygenSaturation,
 @NotNull @DecimalMin("0") @DecimalMax("60") Double temperatureC,@NotNull @Min(0) @Max(400) Integer systolic,
 @NotNull @Min(0) @Max(400) Integer diastolic) {}
