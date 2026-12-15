# RENU CLOUD

Android client and backend foundation for a multi-user cloud-phone service.

## Current state
- Android app: initial dashboard only.
- Backend schema: Supabase SQL foundation in `backend/supabase/schema.sql`.
- No Android virtual devices are provisioned yet.
- No remote screen streaming/control is connected yet.

## Intended architecture
1. Android app signs users in through Supabase Auth.
2. A trusted backend provisions an isolated Android 12, 13, or 14 instance.
3. The backend stores provider instance identifiers and session state.
4. The app receives a short-lived connection credential and connects to the device stream.
5. Row Level Security isolates each user's records.

## Important security rules
- Never put the Supabase service-role key in the Android app or public repository.
- Do not let clients choose their own `user_id`, role, provider instance ID, or connection credentials.
- Device provisioning and session mutations must be performed by a trusted backend.
- Admin roles must be assigned only by a trusted operator, not by public signup.

## Setup status
The SQL file is a starting schema, not a live backend. It must be reviewed and applied to a dedicated Supabase project before enabling account features. A real cloud Android provider and streaming gateway are also required.
