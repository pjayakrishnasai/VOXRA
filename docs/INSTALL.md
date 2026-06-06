# VOXRA Installation & Setup Guide (Windows 11)

Follow these direct steps to deploy, configure, and operate your local VOXRA AI video processing platform setup.

---

## 📋 PREREQUISITES
Verify you have the following installed on your machine:
1. **Python 3.13** (Already installed on your system)
2. **FFmpeg** (Already installed and verified in your PATH)
3. **Node.js 20 LTS** (If missing, install via Terminal):
   ```cmd
   winget install OpenJS.NodeLTS
   ```
4. **Git** (Already installed)

---

## 🛠️ ENVIRONMENT & SUPABASE BACKUP
1. Extract your `voxra.zip` code archive to **`C:\voxra`**.
2. Create a free PostgreSQL bucket at [supabase.com](https://supabase.com).
3. Create a new database project named **"voxra"**.
4. Navigate to the **SQL Editor** tab inside the Supabase console, paste the schema content detailed inside **`database/schema.sql`**, and click **`Run`** to spawn tables and row policies.
5. Extract parameters from **Settings > API**:
   * Copy the `Project URL`
   * Copy the `anon public key`
   * Copy the `service_role secret key` (Keep securely vaulted)
6. Enable Email/Password or third party authenticators inside **Authentication > Providers** as needed.

---

## 🔑 CONFIGURING CREDENTIALS
Duplicate the placeholder `.env.example` file to create your active `.env` file at the root folder path:
```cmd
copy .env.example .env
```
Fill in the parameters securely:
```env
SUPABASE_URL=https://your_sub_domain.supabase.co
SUPABASE_ANON_KEY=your_anon_key_here
SUPABASE_SERVICE_ROLE_KEY=your_service_role_key_here

PEXELS_API_KEY=get_free_at_pexels_api
ANTHROPIC_API_KEY=your_claude_sonnet_credentials_token
ELEVENLABS_API_KEY=your_premium_voices_token
RAZORPAY_KEY_ID=your_razorpay_key
RAZORPAY_KEY_SECRET=your_razorpay_secret
```

---

## 🚀 LAUNCHING THE STUDIO ENGiNES

### Choice A: Double-Click Local Launcher (Recommended)
Simply double click **`start.bat`** inside your workspace.
This will:
1. Fire up Python FastAPI backends listening on `127.0.0.1:8000`.
2. Start the Vite React client compilations.
3. Automatically load `http://localhost:5173` inside your defaults browser!

### Choice B: Manual CMD deployment
If you prefer running manual command terminals:
1. **Launch Python Backend**:
   ```cmd
   cd C:\voxra
   pip install -r backend/requirements.txt --user
   python backend/main.py
   ```
2. **Launch React Frontend**:
   ```cmd
   cd C:\voxra\frontend
   npm install
   npm run dev
   ```
   Open `http://localhost:5173` in your browser.

---

## 💻 RUNNING AS A DESKTOP SYSTEM (.EXE)
We cover electron wrappers configuration:
```cmd
cd C:\voxra\electron
npm install
npm start
```
This encapsulates your web editing timelines inside a native desktop frame window!
