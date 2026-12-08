# AI Fashion Stylist

A cute-but-premium AI wardrobe companion. The repo contains a FastAPI backend
and a native Android client (Kotlin + Jetpack Compose).

## Android app

Requirements: JDK 17+ and Android SDK Platform 35.

```powershell
cd android
$env:JAVA_HOME="C:\Program Files\Java\jdk-18.0.1.1"   # or your JDK 17+ path
.\gradlew.bat assembleDebug
```

The APK is written to `android/app/build/outputs/apk/debug/app-debug.apk`.

By default the app talks to `http://10.0.2.2:8000/`, which reaches the host
machine from an Android emulator. The onboarding screen also has a
**Server** link where the address can be changed at runtime and tested, so the
same APK works on an emulator, a USB device, or a phone on Wi-Fi.

Common addresses:

- Emulator: `http://10.0.2.2:8000/`
- USB device with `adb reverse tcp:8000 tcp:8000`: `http://127.0.0.1:8000/`
- Phone and PC on the same Wi-Fi: `http://<PC-LAN-IP>:8000/`

For a USB device:

```powershell
adb reverse tcp:8000 tcp:8000
```

The backend must listen on `0.0.0.0` (the command below does), and the PC
firewall must allow port 8000 for Wi-Fi access.

To bake a default address into the APK instead:

```powershell
.\gradlew.bat assembleDebug -PAPI_BASE_URL=http://192.168.1.20:8000/
```

### App structure

- `feature/onboarding` – guest welcome, optional profile/measurements, style prefs
- `feature/home` – greeting, weather, daily suggestion, quick actions
- `feature/wardrobe` – wardrobe grid, filters, item editor, catalog entry point
- `feature/catalog` – curated catalog with add-to-wardrobe
- `feature/stylist` – AI outfit generation, save, feedback, per-slot replacement
- `feature/tryon` – virtual try-on with consent, polling, history, save/delete
- `feature/profile` – profile, measurements, preferences, privacy, sign out
- `feature/collections` / `feature/outfit` – saved looks and outfit detail
- `core/` – theme, shared UI components, networking, repositories, DI container

Guest Mode is the only auth mode. The guest token is stored on-device in
DataStore, no API keys are shipped in the APK, and media URLs are signed by the
backend and expanded at render time.

## Backend

```powershell
cd backend
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
Copy-Item .env.example .env
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

Tables and demo seed data are created on startup. With `DEMO_MODE=true` a new
guest receives a seeded wardrobe, catalog items, and a demo profile/avatar.
`WEATHER_PROVIDER=mock` and `TRYON_PROVIDER=mock` keep the prototype fully
offline. See `backend/.env.example` for all options.

API docs: http://localhost:8000/docs
