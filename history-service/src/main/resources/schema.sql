CREATE TABLE IF NOT EXISTS events(event_id UUID PRIMARY KEY,patient_id UUID NOT NULL,recorded_at TIMESTAMP WITH TIME ZONE NOT NULL,heart_rate INT NOT NULL,oxygen_saturation DOUBLE PRECISION NOT NULL,temperature_c DOUBLE PRECISION NOT NULL,systolic INT NOT NULL,diastolic INT NOT NULL);
CREATE INDEX IF NOT EXISTS history_idx ON events(patient_id,recorded_at);
