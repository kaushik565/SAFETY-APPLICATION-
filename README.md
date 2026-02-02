# Safety Report App - Android

Modern Android app for reporting and tracking safety issues with Firebase Authentication and real-time sync.

## Project Structure

```
SafetyReportApp/
├── app/
│   ├── src/
│   │   └── main/
│   │       ├── java/com/example/safetyreport/
│   │       │   ├── MainActivity.kt              # App entry point
│   │       │   ├── AuthScreen.kt               # Login/Sign-up screens
│   │       │   ├── DashboardScreen.kt          # Dashboard view
│   │       │   ├── FirebaseAuthManager.kt      # Auth logic
│   │       └── res/
│   │           ├── values/
│   │           └── layout/
│   ├── build.gradle                            # App dependencies
│   └── google-services.json                    # Firebase config
├── build.gradle                                # Project build config
└── settings.gradle                             # Gradle settings
```

## Features Built

✅ **Firebase Authentication**
- Email/Password registration
- Login with error handling
- Password reset
- User session management

✅ **Dashboard**
- Safety statistics cards
- Critical issues counter
- Open/Closed issues tracking
- Recent reports list

✅ **UI/UX**
- Material Design 3
- Jetpack Compose
- Responsive layouts

## Next Steps

1. **Firebase Project Setup**
   - Go to https://console.firebase.google.com
   - Create a new project
   - Enable Email/Password authentication
   - Download google-services.json
   - Replace the placeholder file

2. **Create Report Feature**
   - Report form with title, description, severity
   - Photo capture/upload to Firebase Storage
   - Form validation

3. **Real-Time Sync**
   - Firestore integration for reports
   - Cosmos DB backend API setup
   - Data sync across all users

4. **Excel Export**
   - Report filtering
   - Excel generation with Apache POI
   - File download

## Firebase Setup Instructions

### Step 1: Create Firebase Project
1. Go to https://console.firebase.google.com/
2. Click "Create a project"
3. Enter project name: "SafetyReport"
4. Click "Create project"

### Step 2: Add Android App
1. Click Android icon
2. Enter package name: `com.example.safetyreport`
3. Enter app nickname: `Safety Report`
4. Download google-services.json
5. Place it in `app/` directory

### Step 3: Enable Authentication
1. Go to Authentication
2. Click "Get started"
3. Enable "Email/Password" provider
4. Click "Save"

### Step 4: Create Firestore Database
1. Go to Firestore Database
2. Click "Create database"
3. Choose "Production mode"
4. Select location closest to you
5. Click "Enable"

### Step 5: Set Security Rules
```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{uid} {
      allow read, write: if request.auth.uid == uid;
    }
    match /reports/{reportId} {
      allow read: if request.auth != null;
      allow create: if request.auth != null;
      allow update, delete: if request.auth.uid == resource.data.createdBy;
    }
  }
}
```

## Installation & Running

### Prerequisites
- Android Studio (latest version)
- JDK 11+
- Firebase account (free tier)

### Steps
1. Open Android Studio
2. File → Open → Select SafetyReportApp folder
3. Wait for Gradle sync
4. Replace `app/google-services.json` with your Firebase config
5. Run on emulator or device

## Dependencies

### Firebase
- firebase-auth-ktx
- firebase-firestore-ktx
- firebase-storage-ktx

### UI
- Jetpack Compose
- Material Design 3

### Backend
- Retrofit2 (for API calls)
- OkHttp3

### Export
- Apache POI (Excel files)

## Backend Architecture (To Be Built)

```
Android App
    ↓
Firebase Auth ← Cosmos DB
    ↓
Azure Functions API
    ↓
Cosmos DB (Reports)
Blob Storage (Photos)
```

## Security Features

- Firebase Authentication
- Firestore Security Rules
- User session management
- Role-based access (Admin/Manager/User)
- Encrypted data transmission

## Next Development Phase

1. Create Report Screen
2. Photo capture & upload
3. Firestore integration
4. Real-time report updates
5. Dashboard statistics
6. Report filtering & search
7. Excel export
8. Multi-user sync
9. Cosmos DB backend
10. Admin dashboard

---

**Ready to build the next feature?** 🚀
