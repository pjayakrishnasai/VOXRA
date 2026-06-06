@echo off
title VOXRA AI Video Processing Studio Launcher
echo =======================================================
echo          VOXRA AI STUDIO LOCAL SERVICE SUITE
echo =======================================================
echo.
echo 1. Launching Fast API voiceovers synthesizer and background worker...
start "VOXRA FastAPI Server" cmd /k "python backend/main.py"
timeout /t 3 /nobreak > nul

echo 2. Launching React/Vite design client compilations...
start "VOXRA React Client" cmd /k "cd frontend && npm run dev"
timeout /t 3 /nobreak > nul

echo 3. Launching browser stage local viewports...
start http://localhost:5173

echo.
echo [✓] All engines are running! Fully localized videos are waiting.
echo Keep this command prompt window active to view logging signals.
echo Close to shut down local development servers.
echo =======================================================
