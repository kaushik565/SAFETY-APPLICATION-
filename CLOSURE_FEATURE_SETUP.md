# Report Closure Feature - Setup Guide

## Overview
This feature allows users to properly close reports with detailed closure information including actions taken, remarks, closure photo, and automatic status updates in Google Sheets.

## Android App Changes

### 1. Updated Composables
- **DetailedReportView**: Changed "Close" button to "Take Action"
- **TakeActionFormDialog**: New form for collecting closure details

### 2. New Form Fields
When user clicks "Take Action" on an open report, they see:
1. **Actions Taken** (Required) - Multi-line text describing what actions were taken
2. **Remarks** - Optional additional comments
3. **Closure Photo** - Capture from camera or upload from gallery
4. **Close Report Button** - Submits all data

### 3. Form Features
- Camera capture with FileProvider integration
- Gallery photo selection
- Photo preview before submission
- Validation to ensure "Actions Taken" is filled
- Real-time status updates to Google Sheets
- Notification when report is closed

## Google Sheets Configuration

### New Columns to Add
Add these columns to your DATA sheet (starting at column AA):

| Column | Header | Purpose |
|--------|--------|---------|
| AA | Actions Taken | Description of actions taken to resolve the finding |
| AB | Remarks | Additional comments or notes |
| AC | Closure Image Link | URL/link to the closure photo |
| AD | Date of Closure | Timestamp of when report was closed |
| AE | Person Who Closed | Device/person who closed the report |
| AF | Closure Status | "Closed" or "Open" |

### Google Sheets Structure
Your DATA sheet should have columns like:
- A: Report ID
- B: Finding Type
- C: Risk Category
- D: Site Location
- E: Status (Open/Closed)
- ... (other existing columns)
- AA-AF: New closure columns (will be auto-created by script)

## Google Apps Script Setup

### Step 1: Open Google Apps Script
1. Go to your Google Sheet
2. Click **Extensions** → **Apps Script**
3. Clear all existing code

### Step 2: Add the Script Code
Copy the entire contents from `GOOGLE_APPS_SCRIPT_CODE.js` and paste it into the Apps Script editor.

### Step 3: Update Spreadsheet ID
In the Apps Script, update this line with YOUR actual spreadsheet ID:
```javascript
const SPREADSHEET_ID = '1EZuplfiWafP_iN0db2jeXiuWB1XBUubnBFg-PitOQhk';
```

To find your spreadsheet ID:
- Open your Google Sheet in browser
- Look at the URL: `https://docs.google.com/spreadsheets/d/{SPREADSHEET_ID}/edit`

### Step 4: Deploy the Script
1. Click **Deploy** → **New deployment**
2. Select type: **Web app**
3. Execute as: Your account
4. Allow access to: **Anyone**
5. Click **Deploy**
6. Copy the deployment URL (it will look like: `https://script.google.com/macros/s/SCRIPT_ID/usermessage_end`)

### Step 5: Update Android Code
In `GoogleSheetsManager.kt`, update the SCRIPT_URL:
```kotlin
private const val SCRIPT_URL = "YOUR_DEPLOYMENT_URL_HERE"
```

Replace `YOUR_DEPLOYMENT_URL_HERE` with the URL from Step 4.

## How the Feature Works

### User Workflow
1. Open a report with "Open" status
2. Click "Take Action" button
3. Fill in required "Actions Taken" field
4. Optionally add remarks
5. Optionally capture or upload a closure photo
6. Click "Close Report"
7. App sends all data to Google Sheets
8. Google Sheets updates the row with:
   - Actions taken
   - Remarks
   - Closure image link
   - Date of closure
   - Person who closed
   - Status changed to "Closed"
9. User receives notification confirming closure
10. Dashboard updates to show report as closed

### Data Flow
```
Android App (TakeActionFormDialog)
    ↓
GoogleSheetsManager.closeReportWithDetails()
    ↓
Google Apps Script (doPost → closeReportWithDetails)
    ↓
Updates Google Sheet row
    ↓
App receives success confirmation
    ↓
Notification sent to user
```

## Testing

### Test 1: Basic Closure
1. Open the app and navigate to a report with "Open" status
2. Click "Take Action"
3. Enter "Test closure actions" in Actions Taken
4. Click "Close Report"
5. Check Google Sheet - row should update with status "Closed"

### Test 2: With Photo
1. Repeat Test 1 but also capture/upload a photo
2. Verify photo appears in the closure photo preview
3. Check Google Sheet - Closure Image Link column should have image URI

### Test 3: Validation
1. Click "Take Action"
2. Leave Actions Taken empty
3. Click "Close Report"
4. Should show toast error "Please enter actions taken"

## Troubleshooting

### Issue: "Unknown action" error
**Solution**: Check if the Google Apps Script `doPost` function is properly configured and has `closeReportWithDetails` case.

### Issue: "Report not found" error
**Solution**: Verify the Report ID in column A matches exactly (case-sensitive).

### Issue: Columns not updating
**Solution**: 
1. Check SPREADSHEET_ID is correct
2. Verify the script has proper permissions
3. Check that column references (AA, AB, etc.) are correct

### Issue: Status not changing to "Closed"
**Solution**: Verify column E (or whichever column has Status) is correct in the Apps Script.

## Optional: Archive Closed Reports

The script includes code to archive closed reports to an "ARCHIVE" sheet. To enable:

1. Uncomment this line in `closeReportWithDetails()`:
```javascript
archiveClosedReport(ss, sheet, rowIndex, data.reportId);
```

2. The script will automatically create an ARCHIVE sheet and copy closed reports there.

## Future Enhancements

1. **Photo Upload to Drive**: Modify script to upload closure photos to Google Drive
2. **Email Notifications**: Send email when report is closed
3. **Approval Workflow**: Add manager approval before closure
4. **Metrics Dashboard**: Add sheet to track closure times, actions, etc.
5. **QR Code Generation**: Create QR codes for quick access to closure details

## Support

For issues or questions:
1. Check the troubleshooting section above
2. Review the Google Apps Script execution logs (Apps Script → Executions)
3. Check Android logcat: `adb logcat | grep GoogleSheetsManager`

---

**Last Updated**: January 27, 2026
**Version**: 1.0
