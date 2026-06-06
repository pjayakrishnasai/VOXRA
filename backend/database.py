import sqlite3
import hashlib
import json
from typing import Dict, Any, Optional, List
from supabase import create_client, Client
from backend import config

# Initialize Supabase Client
supabase: Optional[Client] = None
if config.SUPABASE_URL and config.SUPABASE_SERVICE_ROLE_KEY:
    try:
        supabase = create_client(config.SUPABASE_URL, config.SUPABASE_SERVICE_ROLE_KEY)
        print("🔗 [DATABASE] Connected to Supabase Service Role successfully.")
    except Exception as e:
        print(f"⚠️ [DATABASE] Error connecting to Supabase: {e}")
else:
    print("⚠️ [DATABASE] Supabase URL or Service Role key is missing. Sync disabled.")

# SQLite Local Database Configuration (Stores cache and offline-first jobs)
SQLITE_DB_FILE = config.WORK_DIR / "voxra_local.db"

def init_sqlite_db():
    """Initializes local translation cache and offline jobs database."""
    try:
        conn = sqlite3.connect(str(SQLITE_DB_FILE))
        cursor = conn.cursor()
        
        # Cache table
        cursor.execute("""
            CREATE TABLE IF NOT EXISTS cache (
                source_hash TEXT NOT NULL,
                language_code TEXT NOT NULL,
                translated TEXT NOT NULL,
                PRIMARY KEY (source_hash, language_code)
            )
        """)
        
        # Jobs database matching Supabase schema details
        cursor.execute("""
            CREATE TABLE IF NOT EXISTS jobs (
                id TEXT PRIMARY KEY,
                user_id TEXT,
                filename TEXT,
                original_path TEXT,
                status TEXT,
                progress INTEGER,
                current_step TEXT,
                selected_languages TEXT,
                selected_character TEXT,
                background_type TEXT,
                background_value TEXT,
                total_steps INTEGER,
                output_files TEXT,
                error_log TEXT,
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            )
        """)
        conn.commit()
        conn.close()
        print("💾 [DATABASE] Local SQLite database initialized successfully.")
    except Exception as e:
        print(f"❌ [DATABASE] Error initializing local SQLite database: {e}")

# Initialize the offline / fallback database tables
init_sqlite_db()

def get_cached_translation(text: str, lang: str) -> Optional[str]:
    """Retrieves cached translation by hashing standard source text."""
    source_hash = hashlib.sha256(text.strip().encode("utf-8")).hexdigest()
    try:
        conn = sqlite3.connect(str(SQLITE_DB_FILE))
        cursor = conn.cursor()
        cursor.execute("SELECT translated FROM cache WHERE source_hash=? AND language_code=?", (source_hash, lang))
        row = cursor.fetchone()
        conn.close()
        if row:
            return row[0]
    except Exception as e:
        print(f"❌ [SQLite Cache] Read Error: {e}")
    return None

def set_cached_translation(text: str, lang: str, translated: str):
    """Stores text translation into local cache database to prevent redundant translate calls."""
    source_hash = hashlib.sha256(text.strip().encode("utf-8")).hexdigest()
    try:
        conn = sqlite3.connect(str(SQLITE_DB_FILE))
        cursor = conn.cursor()
        cursor.execute("INSERT OR REPLACE INTO cache (source_hash, language_code, translated) VALUES (?, ?, ?)",
                       (source_hash, lang, translated))
        conn.commit()
        conn.close()
    except Exception as e:
        print(f"❌ [SQLite Cache] Write Error: {e}")

# ==================== OFFLINE-FIRST JOB PERSISTENCE MANAGEMENT ====================

def insert_job(job_data: Dict[str, Any]):
    """Inserts a new job into either Supabase or local SQLite securely."""
    if supabase:
        try:
            supabase.table("jobs").insert(job_data).execute()
            print(f"💾 [Supabase] Job {job_data['id']} inserted successfully.")
            return
        except Exception as e:
            print(f"⚠️ Supabase job insert failed: {e}. Falling back to SQLite.")

    # SQLite local insert
    try:
        conn = sqlite3.connect(str(SQLITE_DB_FILE))
        cursor = conn.cursor()
        cursor.execute("""
            INSERT INTO jobs (
                id, user_id, filename, original_path, status, progress, current_step,
                selected_languages, selected_character, background_type, background_value, total_steps, output_files
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
        """, (
            job_data.get("id"),
            job_data.get("user_id"),
            job_data.get("filename"),
            job_data.get("original_path"),
            job_data.get("status", "pending"),
            job_data.get("progress", 0),
            job_data.get("current_step", "Queued"),
            json.dumps(job_data.get("selected_languages", [])),
            job_data.get("selected_character", "Maya"),
            job_data.get("background_type", "blur"),
            job_data.get("background_value", "#1a1a2e"),
            job_data.get("total_steps", 15),
            json.dumps(job_data.get("output_files", {})) if job_data.get("output_files") else None
        ))
        conn.commit()
        conn.close()
        print(f"💾 [SQLite] Job {job_data['id']} inserted locally.")
    except Exception as e:
        print(f"❌ [SQLite] Job Insert Error: {e}")

def get_job_by_id(job_id: str) -> Dict[str, Any]:
    """Fetches job metadata from Supabase or local SQLite."""
    if supabase:
        try:
            res = supabase.table("jobs").select("*").eq("id", job_id).execute()
            if res.data:
                return res.data[0]
        except Exception as e:
            print(f"⚠️ Supabase fetch fallback to SQLite: {e}")
            
    # SQLite local fetch
    try:
        conn = sqlite3.connect(str(SQLITE_DB_FILE))
        conn.row_factory = sqlite3.Row
        cursor = conn.cursor()
        cursor.execute("SELECT * FROM jobs WHERE id=?", (job_id,))
        row = cursor.fetchone()
        conn.close()
        if row:
            job = dict(row)
            # Parse json / list fields stored as text formatted parameters
            for json_field in ["selected_languages", "output_files"]:
                if job.get(json_field):
                    try:
                        job[json_field] = json.loads(job[json_field])
                    except Exception:
                        pass
            return job
    except Exception as e:
        print(f"❌ [SQLite] Fetch Error for job {job_id}: {e}")
    return {}

def update_job_progress(job_id: str, progress: int, current_step: str, error_log: str = ""):
    """Updates job progress metrics and current actions in Supabase or local SQLite."""
    if supabase:
        try:
            data = {
                "progress": progress,
                "current_step": current_step
            }
            if error_log:
                data["error_log"] = error_log
            supabase.table("jobs").update(data).eq("id", job_id).execute()
            return
        except Exception as e:
            print(f"⚠️ Supabase progress update failed: {e}. Falling back to SQLite.")
            
    # SQLite local update
    try:
        conn = sqlite3.connect(str(SQLITE_DB_FILE))
        cursor = conn.cursor()
        if error_log:
            cursor.execute("UPDATE jobs SET progress=?, current_step=?, error_log=? WHERE id=?", (progress, current_step, error_log, job_id))
        else:
            cursor.execute("UPDATE jobs SET progress=?, current_step=? WHERE id=?", (progress, current_step, job_id))
        conn.commit()
        conn.close()
        print(f"🔄 [SQLite] Progress updated: {progress}% ({current_step})")
    except Exception as e:
        print(f"❌ [SQLite] Progress Update Error: {e}")

def update_job_status(job_id: str, status: str, output_files: Optional[Dict[str, Any]] = None):
    """Sets final status (done, failed) of job and output asset references in Supabase or local SQLite."""
    if supabase:
        try:
            data = {"status": status}
            if output_files:
                data["output_files"] = output_files
            supabase.table("jobs").update(data).eq("id", job_id).execute()
            return
        except Exception as e:
            print(f"⚠️ Supabase status update failed: {e}. Falling back to SQLite.")
            
    # SQLite local update
    try:
        conn = sqlite3.connect(str(SQLITE_DB_FILE))
        cursor = conn.cursor()
        if output_files:
            cursor.execute("UPDATE jobs SET status=?, output_files=? WHERE id=?", (status, json.dumps(output_files), job_id))
        else:
            cursor.execute("UPDATE jobs SET status=? WHERE id=?", (status, job_id))
        conn.commit()
        conn.close()
        print(f"🏁 [SQLite] Job status set to {status}.")
    except Exception as e:
        print(f"❌ [SQLite] Status Update Error: {e}")

def get_jobs_by_user(user_id: str) -> List[Dict[str, Any]]:
    """Lists all pipeline projects corresponding to the current user."""
    if supabase:
        try:
            res = supabase.table("jobs").select("*").eq("user_id", user_id).order("created_at", desc=True).execute()
            return res.data
        except Exception as e:
            print(f"⚠️ Supabase list projects failed: {e}. Falling back to SQLite.")
            
    # SQLite local query
    try:
        conn = sqlite3.connect(str(SQLITE_DB_FILE))
        conn.row_factory = sqlite3.Row
        cursor = conn.cursor()
        cursor.execute("SELECT * FROM jobs WHERE user_id=? ORDER BY created_at DESC", (user_id,))
        rows = cursor.fetchall()
        conn.close()
        
        jobs = []
        for row in rows:
            job = dict(row)
            for json_field in ["selected_languages", "output_files"]:
                if job.get(json_field):
                    try:
                        job[json_field] = json.loads(job[json_field])
                    except Exception:
                        pass
            jobs.append(job)
        return jobs
    except Exception as e:
        print(f"❌ [SQLite] List jobs Error for user {user_id}: {e}")
    return []
