-- V3: Corrección de tipos de datos para compatibilidad con JPA
-- Solucionar incompatibilidades de tipos de columnas

-- Corregir tipo de dato de price_per_hour en parkings
ALTER TABLE parkings ALTER COLUMN price_per_hour TYPE DECIMAL(10,2);

-- Corregir tipo de dato de total_amount en reservations
ALTER TABLE reservations ALTER COLUMN total_amount TYPE DECIMAL(10,2);

-- Asegurarse de que todos los tipos de datos sean consistentes
ALTER TABLE parkings ALTER COLUMN latitude TYPE DECIMAL(10,8);
ALTER TABLE parkings ALTER COLUMN longitude TYPE DECIMAL(11,8);

-- Migrar datos existentes para asegurar compatibilidad
UPDATE parkings SET 
    price_per_hour = COALESCE(price_per_hour, 0),
    latitude = COALESCE(latitude, 0),
    longitude = COALESCE(longitude, 0),
    total_spaces = COALESCE(total_spaces, 0),
    available_spaces = COALESCE(available_spaces, 0),
    is_active = COALESCE(is_active, true)
WHERE price_per_hour IS NULL OR latitude IS NULL OR longitude IS NULL 
   OR total_spaces IS NULL OR available_spaces IS NULL OR is_active IS NULL;

UPDATE reservations SET 
    total_amount = COALESCE(total_amount, 0),
    status = COALESCE(status, 'PENDING'),
    payment_status = COALESCE(payment_status, 'PENDING')
WHERE total_amount IS NULL OR status IS NULL OR payment_status IS NULL;

-- Asegurar que las columnas NOT NULL no tengan valores nulos
UPDATE users SET 
    user_type = COALESCE(user_type, 'USER'),
    is_active = COALESCE(is_active, true)
WHERE user_type IS NULL OR is_active IS NULL;
