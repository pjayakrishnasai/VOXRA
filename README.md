# 🎬 VOXRA — Complete AI Video Processing Platform

VOXRA is an advanced multi-modal AI video studio designed to automate video translation, background removal, custom transparent presenter overlays, and voice synthesis in 20 languages.

Featuring an ultra-optimized client-side rendering simulator and full-blown async processing threads on CPU backends, VOXRA is engineered to deliver enterprise-grade visual experiences with minimal overhead.

---

## 🚀 KEY PLATFORM CHARACTERISTICS
* **Multi-Language Rendering (20 Accent Dialects)**: Edge-tts deep neural dialect models driving native localized speech overlays.
* **5fps Background Matte Extraction**: Efficient CPU-optimized background stripping composite layers (Blur, Solid Colour, custom image, or stock assets search).
* **Click-to-Select face tracking**: Simply tap coordinate boundaries on screen viewport monitors to lock target speakers coordinates.
* **Direct Gemini Prompt Translators**: Input custom textual instructions (e.g. *"Make background blur and switch character to Alex"*) to have the system parse and adapt render options instantly.
* **Multi-Track timeline compositor**: Dynamic timeline bands representing Video clips, transparent character presenters, subtitle outlines, and audio vocals.
* **Razorpay Subscriptions**: Live sandbox subscriptions order creation and secure HMAC hash validations.

---

## 📂 PIPELINE STRUCTURES
VOXRA executes its video processing pipeline across **15 sequential steps** (see details inside `backend/pipeline.py`):
1. **Validate & Lossless Repair**: FFmpeg WAV audio frequencies extraction.
2. **Whisper Transcription**: Local or cloud timestamps-level speech-to-text.
3. **Claude Stylistic Rewrite**: Align transcript text to match character persona profiles.
4. **Speaker Face Pinpointing**: HaarCascade tracker pinpointing coordinates.
5. **Matte Extraction**: rembg background compositor layer.
6. **Presenter Composition**: Overlaying transparent PNG characters.
7. **Wav2Lip Lip-Sync**: Timelines synchronized mouth rendering (CPU-safe).
8. **Illustrative overlays**: Extracted noun keyword searching and Pexels stock popups.
9. **Branded Intro + Outro**: Dynamically styled subtitle title card segments.
10. **20 Language Translation**: SQLite hashed local translations caching cache layer (never translates twice).
11. **Neural Vocals Synthesizer**: edge-tts neural audio.
12. **Audio multiplexing**: ffmpeg video copy and vocals replacement.
13. **Subtitles outline burning**: styled subtitle layouts.
14. **SEO Localization Metadata**: Claude generated YouTube descriptions.
15. **Packaging & cleanup**: Output asset bundling and index database log synchronization.

---

## 📂 DIRECTORY LAYOUT
* **/backend/**: FastAPI sever engines, background workers, and core ffmpeg filters pipelines.
* **/frontend/**: Vite React client, Tailwind styled canvas grids, and global state providers.
* **/electron/**: Chromium container wrappers building native .exe packages.
* **/app/**: Native Kotlin Companion Application with a flawless Material 3 interface.
* **/database/**: SQL backup files containing PostgreSQL schemas.
* **/docs/**: Windows 11 installation manuals.

---

## 🛠️ QUICK Windows 11 DEPLOYMENT
Ensure you have Node.js and Python installed:
1. Double-click **`start.bat`**. This starts both the FastAPI server and the React dev environment, and loads the active workspace inside your browser.
2. Refer to **`docs/INSTALL.md`** for secure Supabase integration steps.
