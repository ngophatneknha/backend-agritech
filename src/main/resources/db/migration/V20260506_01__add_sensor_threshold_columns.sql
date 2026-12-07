ALTER TABLE u_sensor
    ADD COLUMN IF NOT EXISTS threshold_soil_ec DECIMAL(8,2) NULL AFTER status,
    ADD COLUMN IF NOT EXISTS threshold_soil_moisture DECIMAL(5,2) NULL AFTER threshold_soil_ec,
    ADD COLUMN IF NOT EXISTS threshold_soil_temperature DECIMAL(6,2) NULL AFTER threshold_soil_moisture,
    ADD COLUMN IF NOT EXISTS threshold_soil_ph DECIMAL(4,2) NULL AFTER threshold_soil_temperature,
    ADD COLUMN IF NOT EXISTS threshold_nito DECIMAL(8,3) NULL AFTER threshold_soil_ph,
    ADD COLUMN IF NOT EXISTS threshold_photpho DECIMAL(8,3) NULL AFTER threshold_nito,
    ADD COLUMN IF NOT EXISTS threshold_kali DECIMAL(8,3) NULL AFTER threshold_photpho,
    ADD COLUMN IF NOT EXISTS threshold_battery_level DECIMAL(5,2) NULL AFTER threshold_kali,
    ADD COLUMN IF NOT EXISTS threshold_air_temperature DECIMAL(6,2) NULL AFTER threshold_battery_level,
    ADD COLUMN IF NOT EXISTS threshold_air_humidity DECIMAL(6,2) NULL AFTER threshold_air_temperature;

ALTER TABLE u_sensor_status_history
    ADD COLUMN IF NOT EXISTS threshold_soil_ec DECIMAL(8,2) NULL AFTER soil_ec,
    ADD COLUMN IF NOT EXISTS threshold_soil_moisture DECIMAL(5,2) NULL AFTER soil_moisture,
    ADD COLUMN IF NOT EXISTS threshold_soil_temperature DECIMAL(6,2) NULL AFTER soil_temperature,
    ADD COLUMN IF NOT EXISTS threshold_soil_ph DECIMAL(4,2) NULL AFTER soil_ph,
    ADD COLUMN IF NOT EXISTS threshold_nito DECIMAL(8,3) NULL AFTER nito,
    ADD COLUMN IF NOT EXISTS threshold_photpho DECIMAL(8,3) NULL AFTER photpho,
    ADD COLUMN IF NOT EXISTS threshold_kali DECIMAL(8,3) NULL AFTER kali,
    ADD COLUMN IF NOT EXISTS threshold_battery_level DECIMAL(5,2) NULL AFTER battery_level,
    ADD COLUMN IF NOT EXISTS threshold_air_temperature DECIMAL(6,2) NULL AFTER air_temperature,
    ADD COLUMN IF NOT EXISTS threshold_air_humidity DECIMAL(6,2) NULL AFTER air_humidity;

UPDATE u_sensor_status_history h
JOIN u_sensor s ON s.id_sensor = h.id_sensor
SET
    h.threshold_soil_ec = COALESCE(h.threshold_soil_ec, s.threshold_soil_ec),
    h.threshold_soil_moisture = COALESCE(h.threshold_soil_moisture, s.threshold_soil_moisture),
    h.threshold_soil_temperature = COALESCE(h.threshold_soil_temperature, s.threshold_soil_temperature),
    h.threshold_soil_ph = COALESCE(h.threshold_soil_ph, s.threshold_soil_ph),
    h.threshold_nito = COALESCE(h.threshold_nito, s.threshold_nito),
    h.threshold_photpho = COALESCE(h.threshold_photpho, s.threshold_photpho),
    h.threshold_kali = COALESCE(h.threshold_kali, s.threshold_kali),
    h.threshold_battery_level = COALESCE(h.threshold_battery_level, s.threshold_battery_level),
    h.threshold_air_temperature = COALESCE(h.threshold_air_temperature, s.threshold_air_temperature),
    h.threshold_air_humidity = COALESCE(h.threshold_air_humidity, s.threshold_air_humidity);
