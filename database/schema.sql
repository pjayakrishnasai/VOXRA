-- VOXRA PostgreSQL Database Schema
-- Run this script in the Supabase SQL Editor

-- 1. Users Table
CREATE TABLE IF NOT EXISTS users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email TEXT UNIQUE NOT NULL,
  name TEXT,
  avatar_url TEXT,
  plan TEXT DEFAULT 'free',
  videos_used INTEGER DEFAULT 0,
  videos_limit INTEGER DEFAULT 5,
  pexels_key_encrypted TEXT,
  anthropic_key_encrypted TEXT,
  elevenlabs_key_encrypted TEXT,
  google_id TEXT,
  github_id TEXT,
  phone TEXT,
  email_verified BOOLEAN DEFAULT false,
  created_at TIMESTAMPTZ DEFAULT now(),
  last_seen TIMESTAMPTZ
);

-- 2. Jobs Table
CREATE TABLE IF NOT EXISTS jobs (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID REFERENCES users(id) ON DELETE CASCADE,
  filename TEXT NOT NULL,
  original_path TEXT,
  status TEXT DEFAULT 'pending',
  progress INTEGER DEFAULT 0,
  current_step TEXT,
  total_steps INTEGER DEFAULT 15,
  selected_character TEXT,
  background_type TEXT,
  background_value TEXT,
  person_click_x INTEGER,
  person_click_y INTEGER,
  selected_languages TEXT[],
  voice_mode TEXT DEFAULT 'edge-tts',
  output_style TEXT DEFAULT 'auto',
  enable_lipsync BOOLEAN DEFAULT true,
  enable_intro BOOLEAN DEFAULT true,
  enable_outro BOOLEAN DEFAULT true,
  enable_info_images BOOLEAN DEFAULT true,
  output_files JSONB,
  error_log TEXT,
  started_at TIMESTAMPTZ,
  completed_at TIMESTAMPTZ,
  created_at TIMESTAMPTZ DEFAULT now()
);

-- 3. Translations Cache Table
CREATE TABLE IF NOT EXISTS translations_cache (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  source_hash TEXT NOT NULL,
  language_code TEXT NOT NULL,
  translated_text TEXT NOT NULL,
  created_at TIMESTAMPTZ DEFAULT now(),
  UNIQUE(source_hash, language_code)
);

-- 4. Payments Table
CREATE TABLE IF NOT EXISTS payments (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID REFERENCES users(id),
  razorpay_order_id TEXT UNIQUE,
  razorpay_payment_id TEXT,
  amount INTEGER,
  currency TEXT DEFAULT 'INR',
  status TEXT DEFAULT 'pending',
  plan TEXT,
  created_at TIMESTAMPTZ DEFAULT now()
);

-- Create optimal indexes
CREATE INDEX IF NOT EXISTS idx_jobs_user ON jobs(user_id);
CREATE INDEX IF NOT EXISTS idx_jobs_status ON jobs(status);
CREATE INDEX IF NOT EXISTS idx_cache_lookup ON translations_cache(source_hash, language_code);

-- Enable Row Level Security (RLS)
ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE jobs ENABLE ROW LEVEL SECURITY;

-- Set up security policies
CREATE POLICY "Users see own data" ON users
  FOR ALL USING (auth.uid() = id);

CREATE POLICY "Users see own jobs" ON jobs
  FOR ALL USING (auth.uid() = user_id);
