DROP PROCEDURE IF EXISTS migrate_sensor_threshold_min_max;

DELIMITER //
CREATE PROCEDURE migrate_sensor_threshold_min_max()
BEGIN
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_soil_ec')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_soil_ec_max') THEN
        ALTER TABLE u_sensor RENAME COLUMN threshold_soil_ec TO threshold_soil_ec_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_soil_moisture')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_soil_moisture_max') THEN
        ALTER TABLE u_sensor RENAME COLUMN threshold_soil_moisture TO threshold_soil_moisture_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_soil_temperature')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_soil_temperature_max') THEN
        ALTER TABLE u_sensor RENAME COLUMN threshold_soil_temperature TO threshold_soil_temperature_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_soil_ph')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_soil_ph_max') THEN
        ALTER TABLE u_sensor RENAME COLUMN threshold_soil_ph TO threshold_soil_ph_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_nito')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_nito_max') THEN
        ALTER TABLE u_sensor RENAME COLUMN threshold_nito TO threshold_nito_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_photpho')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_photpho_max') THEN
        ALTER TABLE u_sensor RENAME COLUMN threshold_photpho TO threshold_photpho_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_kali')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_kali_max') THEN
        ALTER TABLE u_sensor RENAME COLUMN threshold_kali TO threshold_kali_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_battery_level')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_battery_level_max') THEN
        ALTER TABLE u_sensor RENAME COLUMN threshold_battery_level TO threshold_battery_level_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_air_temperature')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_air_temperature_max') THEN
        ALTER TABLE u_sensor RENAME COLUMN threshold_air_temperature TO threshold_air_temperature_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_air_humidity')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor' AND COLUMN_NAME = 'threshold_air_humidity_max') THEN
        ALTER TABLE u_sensor RENAME COLUMN threshold_air_humidity TO threshold_air_humidity_max;
    END IF;

    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_soil_ec')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_soil_ec_max') THEN
        ALTER TABLE u_sensor_status_history RENAME COLUMN threshold_soil_ec TO threshold_soil_ec_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_soil_moisture')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_soil_moisture_max') THEN
        ALTER TABLE u_sensor_status_history RENAME COLUMN threshold_soil_moisture TO threshold_soil_moisture_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_soil_temperature')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_soil_temperature_max') THEN
        ALTER TABLE u_sensor_status_history RENAME COLUMN threshold_soil_temperature TO threshold_soil_temperature_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_soil_ph')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_soil_ph_max') THEN
        ALTER TABLE u_sensor_status_history RENAME COLUMN threshold_soil_ph TO threshold_soil_ph_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_nito')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_nito_max') THEN
        ALTER TABLE u_sensor_status_history RENAME COLUMN threshold_nito TO threshold_nito_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_photpho')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_photpho_max') THEN
        ALTER TABLE u_sensor_status_history RENAME COLUMN threshold_photpho TO threshold_photpho_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_kali')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_kali_max') THEN
        ALTER TABLE u_sensor_status_history RENAME COLUMN threshold_kali TO threshold_kali_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_battery_level')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_battery_level_max') THEN
        ALTER TABLE u_sensor_status_history RENAME COLUMN threshold_battery_level TO threshold_battery_level_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_air_temperature')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_air_temperature_max') THEN
        ALTER TABLE u_sensor_status_history RENAME COLUMN threshold_air_temperature TO threshold_air_temperature_max;
    END IF;
    IF EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_air_humidity')
        AND NOT EXISTS (SELECT 1 FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'u_sensor_status_history' AND COLUMN_NAME = 'threshold_air_humidity_max') THEN
        ALTER TABLE u_sensor_status_history RENAME COLUMN threshold_air_humidity TO threshold_air_humidity_max;
    END IF;
END //
DELIMITER ;

CALL migrate_sensor_threshold_min_max();
DROP PROCEDURE IF EXISTS migrate_sensor_threshold_min_max;

ALTER TABLE u_sensor
    ADD COLUMN IF NOT EXISTS threshold_soil_ec_max DECIMAL(8,2) NULL AFTER status,
    ADD COLUMN IF NOT EXISTS threshold_soil_ec_min DECIMAL(8,2) NULL AFTER threshold_soil_ec_max,
    ADD COLUMN IF NOT EXISTS threshold_soil_moisture_max DECIMAL(5,2) NULL AFTER threshold_soil_ec_min,
    ADD COLUMN IF NOT EXISTS threshold_soil_moisture_min DECIMAL(5,2) NULL AFTER threshold_soil_moisture_max,
    ADD COLUMN IF NOT EXISTS threshold_soil_temperature_max DECIMAL(6,2) NULL AFTER threshold_soil_moisture_min,
    ADD COLUMN IF NOT EXISTS threshold_soil_temperature_min DECIMAL(6,2) NULL AFTER threshold_soil_temperature_max,
    ADD COLUMN IF NOT EXISTS threshold_soil_ph_max DECIMAL(4,2) NULL AFTER threshold_soil_temperature_min,
    ADD COLUMN IF NOT EXISTS threshold_soil_ph_min DECIMAL(4,2) NULL AFTER threshold_soil_ph_max,
    ADD COLUMN IF NOT EXISTS threshold_nito_max DECIMAL(8,3) NULL AFTER threshold_soil_ph_min,
    ADD COLUMN IF NOT EXISTS threshold_nito_min DECIMAL(8,3) NULL AFTER threshold_nito_max,
    ADD COLUMN IF NOT EXISTS threshold_photpho_max DECIMAL(8,3) NULL AFTER threshold_nito_min,
    ADD COLUMN IF NOT EXISTS threshold_photpho_min DECIMAL(8,3) NULL AFTER threshold_photpho_max,
    ADD COLUMN IF NOT EXISTS threshold_kali_max DECIMAL(8,3) NULL AFTER threshold_photpho_min,
    ADD COLUMN IF NOT EXISTS threshold_kali_min DECIMAL(8,3) NULL AFTER threshold_kali_max,
    ADD COLUMN IF NOT EXISTS threshold_battery_level_max DECIMAL(5,2) NULL AFTER threshold_kali_min,
    ADD COLUMN IF NOT EXISTS threshold_battery_level_min DECIMAL(5,2) NULL AFTER threshold_battery_level_max,
    ADD COLUMN IF NOT EXISTS threshold_air_temperature_max DECIMAL(6,2) NULL AFTER threshold_battery_level_min,
    ADD COLUMN IF NOT EXISTS threshold_air_temperature_min DECIMAL(6,2) NULL AFTER threshold_air_temperature_max,
    ADD COLUMN IF NOT EXISTS threshold_air_humidity_max DECIMAL(6,2) NULL AFTER threshold_air_temperature_min,
    ADD COLUMN IF NOT EXISTS threshold_air_humidity_min DECIMAL(6,2) NULL AFTER threshold_air_humidity_max;

ALTER TABLE u_sensor_status_history
    ADD COLUMN IF NOT EXISTS threshold_soil_ec_max DECIMAL(8,2) NULL AFTER soil_ec,
    ADD COLUMN IF NOT EXISTS threshold_soil_ec_min DECIMAL(8,2) NULL AFTER threshold_soil_ec_max,
    ADD COLUMN IF NOT EXISTS threshold_soil_moisture_max DECIMAL(5,2) NULL AFTER soil_moisture,
    ADD COLUMN IF NOT EXISTS threshold_soil_moisture_min DECIMAL(5,2) NULL AFTER threshold_soil_moisture_max,
    ADD COLUMN IF NOT EXISTS threshold_soil_temperature_max DECIMAL(6,2) NULL AFTER soil_temperature,
    ADD COLUMN IF NOT EXISTS threshold_soil_temperature_min DECIMAL(6,2) NULL AFTER threshold_soil_temperature_max,
    ADD COLUMN IF NOT EXISTS threshold_soil_ph_max DECIMAL(4,2) NULL AFTER soil_ph,
    ADD COLUMN IF NOT EXISTS threshold_soil_ph_min DECIMAL(4,2) NULL AFTER threshold_soil_ph_max,
    ADD COLUMN IF NOT EXISTS threshold_nito_max DECIMAL(8,3) NULL AFTER nito,
    ADD COLUMN IF NOT EXISTS threshold_nito_min DECIMAL(8,3) NULL AFTER threshold_nito_max,
    ADD COLUMN IF NOT EXISTS threshold_photpho_max DECIMAL(8,3) NULL AFTER photpho,
    ADD COLUMN IF NOT EXISTS threshold_photpho_min DECIMAL(8,3) NULL AFTER threshold_photpho_max,
    ADD COLUMN IF NOT EXISTS threshold_kali_max DECIMAL(8,3) NULL AFTER kali,
    ADD COLUMN IF NOT EXISTS threshold_kali_min DECIMAL(8,3) NULL AFTER threshold_kali_max,
    ADD COLUMN IF NOT EXISTS threshold_battery_level_max DECIMAL(5,2) NULL AFTER battery_level,
    ADD COLUMN IF NOT EXISTS threshold_battery_level_min DECIMAL(5,2) NULL AFTER threshold_battery_level_max,
    ADD COLUMN IF NOT EXISTS threshold_air_temperature_max DECIMAL(6,2) NULL AFTER air_temperature,
    ADD COLUMN IF NOT EXISTS threshold_air_temperature_min DECIMAL(6,2) NULL AFTER threshold_air_temperature_max,
    ADD COLUMN IF NOT EXISTS threshold_air_humidity_max DECIMAL(6,2) NULL AFTER air_humidity,
    ADD COLUMN IF NOT EXISTS threshold_air_humidity_min DECIMAL(6,2) NULL AFTER threshold_air_humidity_max;
