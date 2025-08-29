-- V2: Alineación del esquema con entidades JPA
-- Agregar columnas faltantes y ajustar tipos de datos

-- Agregar columnas faltantes a users
ALTER TABLE users ADD COLUMN IF NOT EXISTS user_type VARCHAR(20) NOT NULL DEFAULT 'USER';
ALTER TABLE users ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE users ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP WITHOUT TIME ZONE;

-- Renombrar columna role a user_type si existe
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name = 'users' AND column_name = 'role') THEN
        ALTER TABLE users DROP COLUMN role;
    END IF;
END $$;

-- Ajustar constraint de user_type
ALTER TABLE users DROP CONSTRAINT IF EXISTS users_user_type_check;
ALTER TABLE users ADD CONSTRAINT users_user_type_check CHECK (user_type IN ('USER','OWNER','ADMIN'));

-- Agregar columnas faltantes a parkings
ALTER TABLE parkings ADD COLUMN IF NOT EXISTS description TEXT;
ALTER TABLE parkings ADD COLUMN IF NOT EXISTS latitude DECIMAL(10,8);
ALTER TABLE parkings ADD COLUMN IF NOT EXISTS longitude DECIMAL(11,8);
ALTER TABLE parkings ADD COLUMN IF NOT EXISTS price_per_hour DECIMAL(10,2) NOT NULL DEFAULT 0;
ALTER TABLE parkings ADD COLUMN IF NOT EXISTS total_spaces INTEGER;
ALTER TABLE parkings ADD COLUMN IF NOT EXISTS available_spaces INTEGER;
ALTER TABLE parkings ADD COLUMN IF NOT EXISTS opening_time TIME;
ALTER TABLE parkings ADD COLUMN IF NOT EXISTS closing_time TIME;
ALTER TABLE parkings ADD COLUMN IF NOT EXISTS image_url VARCHAR(500);
ALTER TABLE parkings ADD COLUMN IF NOT EXISTS is_active BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE parkings ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP WITHOUT TIME ZONE;

-- Migrar datos existentes de parkings
UPDATE parkings SET 
    latitude = lat,
    longitude = lng,
    total_spaces = total_spots,
    available_spaces = available_spots
WHERE latitude IS NULL OR longitude IS NULL OR total_spaces IS NULL OR available_spaces IS NULL;

-- Eliminar columnas obsoletas de parkings
ALTER TABLE parkings DROP COLUMN IF EXISTS lat;
ALTER TABLE parkings DROP COLUMN IF EXISTS lng;
ALTER TABLE parkings DROP COLUMN IF EXISTS total_spots;
ALTER TABLE parkings DROP COLUMN IF EXISTS available_spots;
ALTER TABLE parkings DROP COLUMN IF EXISTS municipality;
ALTER TABLE parkings DROP COLUMN IF EXISTS zone;
ALTER TABLE parkings DROP COLUMN IF EXISTS type;
ALTER TABLE parkings DROP COLUMN IF EXISTS schedule;
ALTER TABLE parkings DROP COLUMN IF EXISTS restrictions;

-- Crear tabla features separada (para replace parking_features simple)
CREATE TABLE IF NOT EXISTS features (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    name VARCHAR(100) NOT NULL UNIQUE,
    description TEXT,
    icon VARCHAR(50),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

-- Migrar datos de parking_features a features
INSERT INTO features (name, created_at)
SELECT DISTINCT feature, NOW()
FROM parking_features
ON CONFLICT (name) DO NOTHING;

-- Recrear tabla parking_features con referencias UUID
DROP TABLE IF EXISTS parking_features;
CREATE TABLE parking_features (
    parking_id UUID NOT NULL REFERENCES parkings(id) ON DELETE CASCADE,
    feature_id UUID NOT NULL REFERENCES features(id) ON DELETE CASCADE,
    PRIMARY KEY (parking_id, feature_id)
);

-- Ajustar tabla reservations
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS start_time TIMESTAMP WITHOUT TIME ZONE;
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS end_time TIMESTAMP WITHOUT TIME ZONE;
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS total_amount DECIMAL(10,2);
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS status VARCHAR(20) DEFAULT 'PENDING';
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS payment_status VARCHAR(20) DEFAULT 'PENDING';
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS payment_method VARCHAR(50);
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS vehicle_plate VARCHAR(20);
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS special_requests TEXT;
ALTER TABLE reservations ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP WITHOUT TIME ZONE;

-- Migrar datos de reservations
UPDATE reservations SET 
    start_time = start_at,
    end_time = end_at
WHERE start_time IS NULL OR end_time IS NULL;

-- Eliminar columnas obsoletas de reservations
ALTER TABLE reservations DROP COLUMN IF EXISTS start_at;
ALTER TABLE reservations DROP COLUMN IF EXISTS end_at;
ALTER TABLE reservations DROP COLUMN IF EXISTS hours;
ALTER TABLE reservations DROP COLUMN IF EXISTS access_code;

-- Ajustar constraints de reservations
ALTER TABLE reservations DROP CONSTRAINT IF EXISTS reservations_status_check;
ALTER TABLE reservations ADD CONSTRAINT reservations_status_check 
    CHECK (status IN ('PENDING','CONFIRMED','ACTIVE','COMPLETED','CANCELLED','EXPIRED'));

ALTER TABLE reservations ADD CONSTRAINT reservations_payment_status_check 
    CHECK (payment_status IN ('PENDING','PAID','FAILED','REFUNDED'));

-- Ajustar tabla reviews
ALTER TABLE reviews ADD COLUMN IF NOT EXISTS is_anonymous BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE reviews ADD COLUMN IF NOT EXISTS reservation_id UUID REFERENCES reservations(id);

-- Ajustar tabla notifications
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS read_at TIMESTAMP WITHOUT TIME ZONE;
ALTER TABLE notifications ADD COLUMN IF NOT EXISTS related_reservation_id UUID REFERENCES reservations(id);

-- Ajustar constraint de notifications
ALTER TABLE notifications DROP CONSTRAINT IF EXISTS notifications_type_check;
ALTER TABLE notifications ADD CONSTRAINT notifications_type_check 
    CHECK (type IN ('RESERVATION_CONFIRMED','RESERVATION_CANCELLED','RESERVATION_REMINDER','PAYMENT_RECEIVED','PAYMENT_FAILED','PARKING_UNAVAILABLE','SYSTEM_MAINTENANCE','PROMOTIONAL','GENERAL'));

-- Actualizar índices
CREATE INDEX IF NOT EXISTS idx_parkings_location ON parkings (latitude, longitude);
CREATE INDEX IF NOT EXISTS idx_parkings_owner ON parkings (owner_id);
CREATE INDEX IF NOT EXISTS idx_parkings_active ON parkings (is_active);
CREATE INDEX IF NOT EXISTS idx_reservations_time ON reservations (start_time, end_time);
CREATE INDEX IF NOT EXISTS idx_reservations_status ON reservations (status);
CREATE INDEX IF NOT EXISTS idx_reviews_rating ON reviews (rating);
CREATE INDEX IF NOT EXISTS idx_notifications_unread ON notifications (user_id, read);
