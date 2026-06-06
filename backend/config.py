import os
from pathlib import Path
from dotenv import load_dotenv

# Define workspace directories
BASE_DIR = Path(__file__).resolve().parent.parent
BACKEND_DIR = BASE_DIR / "backend"
WORK_DIR = BASE_DIR / "work"
UPLOAD_DIR = BASE_DIR / "uploads"
OUTPUT_DIR = BASE_DIR / "output"

# Ensure directories exist
for folder in [WORK_DIR, UPLOAD_DIR, OUTPUT_DIR, OUTPUT_DIR / "videos", OUTPUT_DIR / "subtitles", OUTPUT_DIR / "audio", OUTPUT_DIR / "metadata"]:
    folder.mkdir(parents=True, exist_ok=True)

# Load environment variables
load_dotenv(BASE_DIR / ".env")

# Supabase Configurations
SUPABASE_URL = os.getenv("SUPABASE_URL", "")
SUPABASE_ANON_KEY = os.getenv("SUPABASE_ANON_KEY", "")
SUPABASE_SERVICE_ROLE_KEY = os.getenv("SUPABASE_SERVICE_ROLE_KEY", "")

# External Credentials
PEXELS_API_KEY = os.getenv("PEXELS_API_KEY", "")
ANTHROPIC_API_KEY = os.getenv("ANTHROPIC_API_KEY", "")
ELEVENLABS_API_KEY = os.getenv("ELEVENLABS_API_KEY", "")
RAZORPAY_KEY_ID = os.getenv("RAZORPAY_KEY_ID", "")
RAZORPAY_KEY_SECRET = os.getenv("RAZORPAY_KEY_SECRET", "")
JWT_SECRET = os.getenv("JWT_SECRET", "voxra_secure_jwt_secret_token_unbreakable")

# Process Configuration limits
MAX_VIDEO_SIZE_BYTES = 2 * 1024 * 1024 * 1024  # 2 GB
LIPSYNC_MAX_DURATION_SEC = 60
BG_PROCESS_FPS = 5

print("📂 [CONFIG] Loaded all settings successfully from environment.")
