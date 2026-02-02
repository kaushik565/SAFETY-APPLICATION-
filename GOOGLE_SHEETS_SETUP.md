# Google Sheets Integration Setup Guide

## Overview
Your app now saves safety reports to both Firestore AND Google Sheets automatically.

## Setup Steps

### 1. Open Your Google Sheet
Go to: https://docs.google.com/spreadsheets/d/1EZuplfiWafP_iN0db2jeXiuWB1XBUubnBFg-PitOQhk/edit

### 2. Create Apps Script Web App

1. In the Google Sheet, click **Extensions → Apps Script**

2. Delete any existing code and paste this:

```javascript
function doPost(e) {
  try {
    var data = JSON.parse(e.postData.contents);
    
    if (data.action === 'uploadPhoto') {
      // Upload photo to Google Drive
      var folderId = data.folderId;
      var fileName = data.fileName;
      var fileData = data.fileData;
      
      // Decode base64
      var blob = Utilities.newBlob(Utilities.base64Decode(fileData), 'image/jpeg', fileName);
      
      // Get or create folder
      var folder = DriveApp.getFolderById(folderId);
      
      // Create file in Drive
      var file = folder.createFile(blob);
      file.setSharing(DriveApp.Access.ANYONE_WITH_LINK, DriveApp.Permission.VIEW);
      
      return ContentService.createTextOutput(JSON.stringify({
        status: 'success',
        fileUrl: file.getUrl(),
        fileId: file.getId()
      })).setMimeType(ContentService.MimeType.JSON);
    }
    
    if (data.action === 'append') {
      var sheet = SpreadsheetApp.getActiveSpreadsheet().getActiveSheet();
      
      // Check if headers exist, if not create them
      if (sheet.getLastRow() === 0) {
        sheet.appendRow([
          'Report ID', 'Date', 'Reporter Email', 'Finding Type', 
          'Risk Category', 'Site Department', 'Site Location', 
          'Agency/Contractor', 'Responsible Dept', 'Finding Description', 
          'Action Recommended', 'Status', 'Photo URL'
        ]);
      }
      
      // Append the data
      data.data.forEach(function(row) {
        sheet.appendRow(row);
      });
      
      return ContentService.createTextOutput(JSON.stringify({
        status: 'success',
        message: 'Data appended successfully'
      })).setMimeType(ContentService.MimeType.JSON);
    }
    
    return ContentService.createTextOutput(JSON.stringify({
      status: 'error',
      message: 'Invalid action'
    })).setMimeType(ContentService.MimeType.JSON);
    
  } catch (error) {
    return ContentService.createTextOutput(JSON.stringify({
      status: 'error',
      message: error.toString()
    })).setMimeType(ContentService.MimeType.JSON);
  }
}

function doGet(e) {
  return ContentService.createTextOutput("Apps Script is running!");
}
```

3. Click **Save** (disk icon)

4. Click **Deploy → New deployment**

5. Click the gear icon ⚙️ next to "Select type" → Choose **Web app**

6. Fill in:
   - **Description**: Safety Report API
   - **Execute as**: Me (your@email.com)
   - **Who has access**: Anyone

7. Click **Deploy**

8. Click **Authorize access** if prompted
   - **IMPORTANT**: You'll need to authorize **both** Google Sheets AND Google Drive access

9. **COPY THE WEB APP URL** - it looks like:
   ```
   https://script.google.com/macros/s/AKfycbz.../exec
   ```

### 3. Update Your Android App

1. Open `GoogleSheetsManager.kt`

2. Find this line:
   ```kotlin
   private const val SCRIPT_URL = "YOUR_GOOGLE_APPS_SCRIPT_WEB_APP_URL_HERE"
   ```

3. Replace it with your copied URL:
   ```kotlin
   private const val SCRIPT_URL = "https://script.google.com/macros/s/AKfycbz.../exec"
   ```

4. Save the file

### 4. Rebuild & Test

```bash
./gradlew assembleDebug
```

## How It Works

When a user submits a safety report:
1. ✅ Photo converted to Base64 and sent to Apps Script
2. ✅ Apps Script uploads photo to **Google Drive** folder
3. ✅ Report saved to **Firestore** (primary database) with Drive photo URL
4. ✅ Photo also backed up to **Firebase Storage** (fallback)
5. ✅ Report data sent to **Google Sheets** via Apps Script
6. ✅ Dashboard automatically refreshes with new reports

## Photo Storage

- **Primary**: Google Drive folder (https://drive.google.com/drive/folders/1eBcDm_tXKIu2u2oRivzKewhIe7HQYzLX)
- **Backup**: Firebase Storage
- Photos are automatically shared with "Anyone with link" for easy viewing

## Column Headers in Google Sheet

| Report ID | Date | Reporter Email | Finding Type | Risk Category | Site Department | Site Location | Agency/Contractor | Responsible Dept | Finding Description | Action Recommended | Status | Photo URL |
|-----------|------|----------------|--------------|---------------|-----------------|---------------|-------------------|------------------|---------------------|-------------------|--------|-----------|

## Troubleshooting

### Reports not appearing in Google Sheets?
- Check that SCRIPT_URL is set correctly
- Verify the Apps Script deployment is set to "Anyone" access
- Check Logcat for errors: `adb logcat | grep ReportManager`

### Permission errors?
- Re-authorize the Apps Script
- Ensure "Execute as: Me" is selected

### Headers not created?
- The script automatically creates headers on first run
- Delete row 1 manually if needed and submit a new report

## Testing

1. Log into the app
2. Create a new safety report
3. Fill all 4 steps
4. Submit the report
5. Check Firestore → `reports` collection
6. Check Google Sheet → New row should appear

## Data Flow

```
User submits report with photo
      ↓
ReportManager.saveReport()
      ↓
Photo → Base64 encoding
      ↓
GoogleSheetsManager.uploadPhotoToDrive()
      ↓
Apps Script receives Base64 photo
      ↓
Google Drive ← (photo saved with public link)
      ↓
Firebase Storage ← (backup copy)
      ↓
Firestore ← (report with Drive photo URL)
      ↓
GoogleSheetsManager.appendReportToSheet()
      ↓
Google Sheets ← (row with Drive photo link)
```

## Notes

- Google Sheets sync is **non-blocking** - if it fails, the report is still saved to Firestore
- Photos are stored in Google Drive with Firebase Storage as backup
- Apps Script has quotas: https://developers.google.com/apps-script/guides/services/quotas
- Drive folder permissions: Currently set to your account only; photos are individually shared with "Anyone with link"
- For production, consider adding retry logic and error handling
- Photo file size limit: ~50MB (Apps Script payload limit)
