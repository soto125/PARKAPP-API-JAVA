-- V1: Esquema base para ParkApp
-- Ejecutado por Flyway al iniciar la app

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- USERS
CREATE TABLE IF NOT EXISTS users (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  name VARCHAR(120) NOT NULL,
  email VARCHAR(160) NOT NULL UNIQUE,
  phone VARCHAR(40),
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL CHECK (role IN ('USER','OWNER')),
  created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

-- PARKINGS
CREATE TABLE IF NOT EXISTS parkings (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  owner_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  name VARCHAR(160) NOT NULL,
  address VARCHAR(255) NOT NULL,
  municipality VARCHAR(80) NOT NULL,
  zone VARCHAR(40),
  type VARCHAR(20) NOT NULL CHECK (type IN ('public','private')),
  price_per_hour INTEGER NOT NULL CHECK (price_per_hour >= 0),
  total_spots INTEGER NOT NULL CHECK (total_spots >= 0),
  available_spots INTEGER NOT NULL CHECK (available_spots >= 0),
  schedule VARCHAR(120),
  restrictions VARCHAR(255),
  description TEXT,
  lat DOUBLE PRECISION,
  lng DOUBLE PRECISION,
  created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

-- PARKING FEATURES (N-N simplificado)
CREATE TABLE IF NOT EXISTS parking_features (
  parking_id UUID NOT NULL REFERENCES parkings(id) ON DELETE CASCADE,
  feature VARCHAR(32) NOT NULL,
  PRIMARY KEY (parking_id, feature)
);

-- RESERVATIONS
CREATE TABLE IF NOT EXISTS reservations (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  parking_id UUID NOT NULL REFERENCES parkings(id) ON DELETE CASCADE,
  start_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
  end_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
  hours INTEGER NOT NULL CHECK (hours > 0),
  total_amount INTEGER NOT NULL CHECK (total_amount >= 0),
  status VARCHAR(20) NOT NULL CHECK (status IN ('pending','paid','cancelled')),
  access_code VARCHAR(24) NOT NULL,
  created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

-- REVIEWS
CREATE TABLE IF NOT EXISTS reviews (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  parking_id UUID NOT NULL REFERENCES parkings(id) ON DELETE CASCADE,
  rating INTEGER NOT NULL CHECK (rating BETWEEN 1 AND 5),
  comment TEXT,
  created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

-- NOTIFICATIONS
CREATE TABLE IF NOT EXISTS notifications (
  id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
  user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  type VARCHAR(20) NOT NULL CHECK (type IN ('success','warning','info')),
  title VARCHAR(140) NOT NULL,
  message TEXT NOT NULL,
  read BOOLEAN NOT NULL DEFAULT FALSE,
  created_at TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT NOW()
);

-- Índices recomendados
CREATE INDEX IF NOT EXISTS idx_parkings_basic ON parkings (municipality, zone, type);
CREATE INDEX IF NOT EXISTS idx_parkings_price ON parkings (price_per_hour);
CREATE INDEX IF NOT EXISTS idx_reservations_user ON reservations (user_id);
CREATE INDEX IF NOT EXISTS idx_reservations_parking ON reservations (parking_id);
