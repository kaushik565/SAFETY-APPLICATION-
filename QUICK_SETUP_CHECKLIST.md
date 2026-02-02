# Quick Setup Checklist - Report Closure Feature

## Pre-Implementation Checklist

- [ ] Backup your Google Sheet
- [ ] Backup your Google Apps Script (if existing)
- [ ] Have your Spreadsheet ID ready
- [ ] Android Studio project ready to update

## Step-by-Step Implementation

### Phase 1: Google Sheets Setup (15 minutes)

**1. Verify Google Sheet Structure**
- [ ] Open your Google Sheet
- [ ] Check that you have these columns:
  - [ ] Column A: Report ID
  - [ ] Column B: Finding Type
  - [ ] Column C: Risk Category
  - [ ] Column D: Site Location
  - [ ] Column E: Status
- [ ] Note: Columns AA-AF will be auto-created by script

**2. Copy Your Spreadsheet ID**
- [ ] Open your Google Sheet in browser
- [ ] Copy ID from URL: `https://docs.google.com/spreadsheets/d/{ID}/edit`
- [ ] Paste into notepad (you'll need this later)

### Phase 2: Google Apps Script Deployment (10 minutes)

**1. Open Google Apps Script**
- [ ] Go to your Google Sheet
- [ ] Click **Extensions** → **Apps Script**

**2. Replace Code**
- [ ] Select ALL code in the editor (Ctrl+A)
- [ ] Delete all existing code
- [ ] Open `GOOGLE_APPS_SCRIPT_CODE.js` from your project
- [ ] Copy entire content
- [ ] Paste into Apps Script editor

**3. Update Spreadsheet ID**
- [ ] Find this line in the script: `const SPREADSHEET_ID = '...'`
- [ ] Replace with YOUR Spreadsheet ID (keep the quotes)
- [ ] Example: `const SPREADSHEET_ID = '1EZuplfiWafP_iN0db2jeXiuWB1XBUubnBFg-PitOQhk'`

**4. Save the Script**
- [ ] Press Ctrl+S or click **Save**
- [ ] Wait for confirmation

**5. Deploy the Script**
- [ ] Click **Deploy** button (top right)
- [ ] Select **New deployment**
- [ ] Click gear icon, select **Web app**
- [ ] Set:
  - [ ] Execute as: (Select your email)
  - [ ] Who has access: **Anyone**
- [ ] Click **Deploy**
- [ ] Click **Authorize access** if prompted
- [ ] Copy the **Deployment URL** (looks like: `https://script.google.com/macros/s/...usermessage_end`)
- [ ] Paste this URL into notepad (you'll need it next)

**6. Test the Script (Optional but Recommended)**
- [ ] In Apps Script, click **▶ Run** button
- [ ] Select `testCloseReportWithDetails` function
- [ ] Check execution logs for success
- [ ] In Google Sheet, verify test row was updated

### Phase 3: Android App Update (20 minutes)

**1. Update GoogleSheetsManager.kt**
- [ ] Open file: `app/src/main/java/com/example/safetyreport/GoogleSheetsManager.kt`
- [ ] Find line: `private const val SCRIPT_URL = ...`
- [ ] Replace with your deployment URL:
  ```kotlin
  private const val SCRIPT_URL = "YOUR_DEPLOYMENT_URL_HERE"
  ```

**2. Verify Changes Already Made**
The following should already be done:
- [ ] DashboardScreen.kt updated with TakeActionFormDialog
- [ ] "Close" button changed to "Take Action"
- [ ] closeReportWithDetails() method added to GoogleSheetsManager
- [ ] All required imports added

**3. Build and Test**
- [ ] Clean project: **Build** → **Clean Project**
- [ ] Build project: **Build** → **Build Project**
- [ ] Check for compilation errors
- [ ] If errors: Review error messages and fix imports

**4. Run on Device/Emulator**
- [ ] Connect device or start emulator
- [ ] Click **Run** in Android Studio
- [ ] Wait for app to install

### Phase 4: Feature Testing (15 minutes)

**1. Basic Functionality Test**
- [ ] Open app and log in
- [ ] Navigate to Dashboard
- [ ] Find a report with "Open" status
- [ ] Tap on the report to open DetailedReportView
- [ ] Verify "Take Action" button appears (not "Close")
- [ ] Click "Take Action"
- [ ] Verify TakeActionFormDialog appears with three sections:
  - [ ] "Actions Taken" text field (required)
  - [ ] "Remarks" text field (optional)
  - [ ] "Closure Photo" section with Camera/Gallery buttons

**2. Form Validation Test**
- [ ] Click "Close Report" without entering anything
- [ ] Verify toast error: "Please enter actions taken"
- [ ] Enter text in "Actions Taken"
- [ ] Click "Close Report" again
- [ ] Should NOT show error this time

**3. Photo Capture Test**
- [ ] Click "Take Action" again
- [ ] Click "Camera" button
- [ ] Take a photo (or use existing one)
- [ ] Verify photo preview appears
- [ ] Fill "Actions Taken" field
- [ ] Click "Close Report"

**4. Photo Gallery Test**
- [ ] Click "Take Action" again
- [ ] Click "Gallery" button
- [ ] Select a photo from gallery
- [ ] Verify photo preview appears
- [ ] Fill "Actions Taken" field
- [ ] Click "Close Report"

**5. Google Sheet Verification**
- [ ] After clicking "Close Report":
  - [ ] App should show "Report Closed" notification
  - [ ] User should return to previous screen
  - [ ] Dashboard should update showing report as "Closed"
- [ ] Open your Google Sheet
- [ ] Find the report you just closed (Column A)
- [ ] Verify columns AA-AF are now populated:
  - [ ] Column AA: Your "Actions Taken" text ✓
  - [ ] Column AB: Your "Remarks" text (if entered) ✓
  - [ ] Column AC: Photo URI (if uploaded) ✓
  - [ ] Column AD: Current date/time ✓
  - [ ] Column AE: Device name ✓
  - [ ] Column E: Status = "Closed" ✓

**6. Closed Report Test**
- [ ] Go back to the report you just closed
- [ ] Verify "Take Action" button is NO LONGER visible
- [ ] Verify status badge shows "Closed" instead of "Open"

### Phase 5: Troubleshooting (If Needed)

**Problem: Compilation errors in Android**
- [ ] Right-click on error line → **Show Intention Actions**
- [ ] Select option to add missing imports
- [ ] Or manually add imports from DashboardScreen.kt

**Problem: "Report not found" error when closing**
- [ ] Check Report ID in Column A matches exactly
- [ ] Verify SPREADSHEET_ID in Apps Script is correct
- [ ] Check column headers match your sheet structure

**Problem: Columns not updating in Google Sheet**
- [ ] In Apps Script, click **Executions** to see logs
- [ ] Look for error messages
- [ ] Verify deployment URL is correct in GoogleSheetsManager.kt
- [ ] Re-deploy Apps Script with updated code

**Problem: No notification appears**
- [ ] Check if notifications are enabled on device
- [ ] Verify NotificationManager is properly initialized in MainActivity
- [ ] Check Android notification settings for Safety Report app

**Problem: Photo not saving**
- [ ] Check if camera permissions granted
- [ ] Verify FileProvider configuration is correct
- [ ] Check if device has enough storage

### Final Verification Checklist

**User Interface:**
- [ ] "Take Action" appears on open reports
- [ ] "Take Action" missing on closed reports
- [ ] TakeActionFormDialog displays correctly
- [ ] All form fields are editable
- [ ] Buttons work as expected
- [ ] Photo preview shows correctly

**Data:**
- [ ] Actions Taken saved to Column AA
- [ ] Remarks saved to Column AB
- [ ] Photo URI saved to Column AC
- [ ] Date saved to Column AD
- [ ] Device name saved to Column AE
- [ ] Status changed to "Closed" in Column E

**Notifications:**
- [ ] Notification appears when report closed
- [ ] Notification title: "Report Closed"
- [ ] Notification shows finding type
- [ ] Notification is dismissible

**Dashboard:**
- [ ] Closed reports show "Closed" badge
- [ ] Closed reports don't have "Open for X days"
- [ ] Open reports still show "Open for X days"
- [ ] Can search and filter closed reports

## Common Issues & Solutions

| Issue | Solution |
|-------|----------|
| "Unknown action" error | Check SCRIPT_URL matches deployment URL |
| "Report not found" | Verify Report ID matches Column A exactly |
| Columns AA-AF empty | Check column numbers are correct (AA=27, AB=28, etc.) |
| No notification | Enable notifications in Android settings |
| Photo won't load | Check FileProvider authority matches AndroidManifest |
| Form won't submit | Ensure "Actions Taken" is not empty |
| Status stays "Open" | Check status column is E (adjust if different) |

## Rollback Instructions

If something goes wrong:

**To Revert Apps Script:**
1. Go to Apps Script
2. Click **Projects settings** (gear icon)
3. Click **Deployment history**
4. Select previous deployment
5. Click **Promote** or redeploy previous version

**To Revert Android Code:**
1. Open your version control (Git)
2. Revert commits related to this feature
3. Rebuild and redeploy app

## Next Steps (After Successful Setup)

- [ ] Train users on new "Take Action" feature
- [ ] Create documentation for end users
- [ ] Set up automated backups of Google Sheet
- [ ] Monitor closure completion rates
- [ ] Consider optional enhancements (Drive upload, approval workflow, etc.)

## Support Resources

- Android Logs: `adb logcat | grep GoogleSheetsManager`
- Apps Script Logs: View in Apps Script dashboard
- Google Sheets Help: https://support.google.com/sheets
- Firebase Console: https://console.firebase.google.com

## Sign-Off

- [ ] All tests passed
- [ ] Users trained
- [ ] Documentation complete
- [ ] Backup of Google Sheet created
- [ ] Feature is LIVE

---

**Setup Date**: _______________
**Completed By**: _______________
**Verified By**: _______________

**Total Setup Time**: ~60 minutes
