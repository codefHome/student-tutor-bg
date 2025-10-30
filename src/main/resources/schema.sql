-- Ensure the schema exists
CREATE SCHEMA IF NOT EXISTS "st-tutor";

-- Drop existing constraint if it exists and recreate with all enum values
ALTER TABLE IF EXISTS "st-tutor".users DROP CONSTRAINT IF EXISTS users_education_level_check;

-- Create users table
CREATE TABLE IF NOT EXISTS "st-tutor".users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    education_level VARCHAR(50) NOT NULL CHECK (education_level IN ('PRIMARY', 'SECONDARY', 'HIGH_SCHOOL', 'UNDERGRADUATE', 'GRADUATE', 'POSTGRADUATE', 'PROFESSIONAL', 'OTHER')),
    role_id UUID,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES "st-tutor".roles(id) ON DELETE SET NULL
);

-- Create roles table
CREATE TABLE IF NOT EXISTS "st-tutor".roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name VARCHAR(64) NOT NULL UNIQUE,
    description VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- Create user_subjects table for subjects of interest
CREATE TABLE IF NOT EXISTS "st-tutor".user_subjects (
    user_id UUID NOT NULL,
    subject VARCHAR(255) NOT NULL,
    FOREIGN KEY (user_id) REFERENCES "st-tutor".users(id) ON DELETE CASCADE,
    PRIMARY KEY (user_id, subject)
);

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_users_email ON "st-tutor".users(email);
CREATE INDEX IF NOT EXISTS idx_roles_name ON "st-tutor".roles(name);
CREATE INDEX IF NOT EXISTS idx_users_role_id ON "st-tutor".users(role_id);

-- Add the education level check constraint with all enum values
ALTER TABLE "st-tutor".users ADD CONSTRAINT users_education_level_check 
CHECK (education_level IN ('PRIMARY', 'SECONDARY', 'HIGH_SCHOOL', 'UNDERGRADUATE', 'GRADUATE', 'POSTGRADUATE', 'PROFESSIONAL', 'OTHER'));
