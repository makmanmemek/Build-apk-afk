-- RENU CLOUD database foundation (Supabase / PostgreSQL)
-- This creates account profiles, isolated virtual-device records, and sessions.
-- It does NOT create or run Android virtual machines.

create table if not exists public.profiles (
  id uuid primary key references auth.users(id) on delete cascade,
  display_name text,
  role text not null default 'user' check (role in ('user', 'admin')),
  created_at timestamptz not null default now()
);

create table if not exists public.cloud_devices (
  id uuid primary key default gen_random_uuid(),
  user_id uuid not null references auth.users(id) on delete cascade,
  device_name text not null default 'My Cloud Phone',
  android_version text not null check (android_version in ('12', '13', '14')),
  status text not null default 'provisioning'
    check (status in ('provisioning', 'stopped', 'running', 'error')),
  provider_instance_id text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

create table if not exists public.cloud_sessions (
  id uuid primary key default gen_random_uuid(),
  device_id uuid not null references public.cloud_devices(id) on delete cascade,
  user_id uuid not null references auth.users(id) on delete cascade,
  status text not null default 'created'
    check (status in ('created', 'active', 'ended', 'error')),
  started_at timestamptz,
  ended_at timestamptz,
  created_at timestamptz not null default now()
);

create index if not exists cloud_devices_user_id_idx on public.cloud_devices(user_id);
create index if not exists cloud_sessions_user_id_idx on public.cloud_sessions(user_id);
create index if not exists cloud_sessions_device_id_idx on public.cloud_sessions(device_id);

alter table public.profiles enable row level security;
alter table public.cloud_devices enable row level security;
alter table public.cloud_sessions enable row level security;

-- A signed-in user can read and update only their own basic profile.
drop policy if exists "profile_read_self" on public.profiles;
create policy "profile_read_self" on public.profiles
  for select to authenticated using (auth.uid() = id);
drop policy if exists "profile_update_self" on public.profiles;
create policy "profile_update_self" on public.profiles
  for update to authenticated using (auth.uid() = id)
  with check (auth.uid() = id and role = 'user');

-- Each user sees only their own device records.
drop policy if exists "devices_read_self" on public.cloud_devices;
create policy "devices_read_self" on public.cloud_devices
  for select to authenticated using (auth.uid() = user_id);

-- Users can see only sessions belonging to their account.
drop policy if exists "sessions_read_self" on public.cloud_sessions;
create policy "sessions_read_self" on public.cloud_sessions
  for select to authenticated using (auth.uid() = user_id);

-- Device creation, provisioning, and session lifecycle must be performed by
-- a trusted backend using the service role key. Never place that key in the APK.
