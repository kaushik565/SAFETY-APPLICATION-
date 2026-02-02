# Report Closure Feature - FAQ & Visual Guide

## Frequently Asked Questions

### General Questions

**Q: What happens to old reports when they're closed?**
A: The status changes to "Closed" in the original row. Optionally, they can be archived to an ARCHIVE sheet. All historical data is preserved.

**Q: Can I reopen a closed report?**
A: Currently, no. The feature is designed for one-way closure. To reopen, you would need to manually update the Google Sheet or create a new feature.

**Q: What if I close a report by mistake?**
A: Check your Google Sheet's version history (File → Version history) to see who made the change and when. You can revert if needed.

**Q: Do closed reports appear in the app?**
A: Yes. They appear in "All Reports" and Home screen but with "Closed" status badge instead of "Open". They don't show the "days open" counter.

### Technical Questions

**Q: Where does the closure photo go?**
A: The photo URI (not the actual photo) is stored in the Google Sheet in column AC. The actual photo remains on the device in the Pictures directory. For production, consider uploading to Google Drive or Firebase Storage.

**Q: Can multiple people close the same report?**
A: Yes, but the last person to close it will overwrite the previous closure data. Consider adding timestamp and revision tracking if needed.

**Q: What if the network fails during submission?**
A: The form data is not saved to the app. User needs to submit again. Consider adding local caching if this is problematic.

**Q: How long does closure take?**
A: Usually 1-2 seconds (network dependent). The form stays open during submission and shows completion when done.

**Q: Can I edit closure details after closing?**
A: Currently, no. The feature is read-only once closed. To edit, you would need a separate "Edit Closure" feature.

### Data Questions

**Q: What does "Person Who Closed" field contain?**
A: Currently, the device model name (e.g., "Pixel 6 Pro"). To track actual user names, modify the code to use logged-in username.

**Q: Can I track who made changes in Google Sheet?**
A: Yes. Enable "Suggesting" mode or check View → Revision history for automatic tracking.

**Q: Are there any data limits?**
A: Google Sheets allows ~10 million cells. Photo URIs are text, so storage is minimal.

**Q: Can I export closure data?**
A: Yes. Create a Google Sheet pivot table or query the closure columns (AA-AF) directly.

### User Experience Questions

**Q: Why do I need to fill "Actions Taken"?**
A: It ensures that every closure is documented. This is a compliance requirement for safety reports.

**Q: Can I save a draft and close later?**
A: Currently, no. The form must be submitted immediately. Consider adding draft saving if needed.

**Q: What if I want to add more closure information?**
A: You can add columns to the Google Sheet. Modify the Apps Script to include the new fields.

**Q: Can I close reports in bulk?**
A: Currently, only one at a time through the app. For bulk operations, manually edit the Google Sheet directly.

## Visual Flow Diagrams

### User Journey - Report Closure

```
┌─────────────────────────────────────────────────────────┐
│                    Safety Report App                     │
└─────────────────────────────────────────────────────────┘
                          │
                          ▼
                    ┌──────────────┐
                    │ View Reports │
                    └──────────────┘
                          │
                    Report has
                    "Open" status?
                     │         │
                   Yes         No
                     │         │
                     ▼         ▼
              ┌──────────┐  ┌──────────┐
              │ "Take    │  │ "Closed" │
              │ Action"  │  │ Badge    │
              │ Button   │  │ shown    │
              └──────────┘  └──────────┘
                     │
                     ▼
         ┌────────────────────────────┐
         │  TakeActionFormDialog      │
         │                            │
         │ ┌──────────────────────┐   │
         │ │ Actions Taken (*)    │   │ (*) = Required
         │ │ [Text field]         │   │
         │ └──────────────────────┘   │
         │                            │
         │ ┌──────────────────────┐   │
         │ │ Remarks              │   │
         │ │ [Text field]         │   │
         │ └──────────────────────┘   │
         │                            │
         │ ┌──────────────────────┐   │
         │ │ Closure Photo        │   │
         │ │ [Camera] [Gallery]   │   │
         │ └──────────────────────┘   │
         │                            │
         │ [Cancel] [Close Report]    │
         └────────────────────────────┘
                     │
         Is "Actions Taken"
         filled?
          │        │
         Yes      No
          │        │
          ▼        ▼
      ┌────────┐ ┌───────────┐
      │ Submit │ │Error Toast│
      └────────┘ └───────────┘
          │            │
          │            └──► [Try Again]
          ▼
    ┌─────────────────┐
    │ Send to Google  │
    │ Sheets via Apps │
    │ Script          │
    └─────────────────┘
          │
          ▼
    ┌─────────────────┐
    │ Update Columns: │
    │ AA-AF + Status  │
    └─────────────────┘
          │
          ▼
    ┌─────────────────┐
    │ Show "Report    │
    │ Closed"         │
    │ Notification    │
    └─────────────────┘
          │
          ▼
    ┌─────────────────┐
    │ Return to       │
    │ Previous View   │
    └─────────────────┘
          │
          ▼
    ┌─────────────────┐
    │ Dashboard       │
    │ Updates Report  │
    │ to "Closed"     │
    └─────────────────┘
```

### Data Flow - Closure Details

```
┌────────────────────────────┐
│    Android Application     │
│   TakeActionFormDialog     │
└────────────────────────────┘
              │
              │ [Submit]
              ▼
┌────────────────────────────┐
│   GoogleSheetsManager      │
│ closeReportWithDetails()   │
└────────────────────────────┘
              │
              │ [HTTP POST]
              │ Content-Type: application/json
              │ {
              │   action: "closeReportWithDetails",
              │   reportId: "RPT001",
              │   actionsTaken: "...",
              │   remarks: "...",
              │   closureImageUri: "...",
              │   dateOfClosure: "...",
              │   personWhoClosed: "..."
              │ }
              ▼
┌────────────────────────────┐
│  Google Apps Script        │
│  doPost() Handler          │
└────────────────────────────┘
              │
              │ [Route to function]
              ▼
┌────────────────────────────┐
│ closeReportWithDetails()   │
│ - Find report by ID        │
│ - Ensure columns exist     │
│ - Update row with data     │
│ - Change status to Closed  │
└────────────────────────────┘
              │
              │ [Updates]
              ▼
┌────────────────────────────┐
│    Google Sheets           │
│   Safety Reports Sheet     │
│                            │
│ Row N:                     │
│ A: RPT001                  │
│ E: Closed (was Open)       │
│ AA: Actions Taken text     │
│ AB: Remarks text           │
│ AC: Image URI              │
│ AD: Current date/time      │
│ AE: Device name            │
└────────────────────────────┘
              │
              │ [Response]
              ▼
┌────────────────────────────┐
│    Android Application     │
│ - Show notification        │
│ - Return to dashboard      │
│ - Refresh report list      │
└────────────────────────────┘
```

### Google Sheet Structure

```
Before Closure:
┌────┬──────────┬─────────────┬───────┬────────┐
│ A  │ B        │ C           │ D     │ E      │
├────┼──────────┼─────────────┼───────┼────────┤
│ID  │ Finding  │ Risk        │Location│Status │
├────┼──────────┼─────────────┼───────┼────────┤
│001 │ Hazard   │ High        │Bldg A │ Open   │
└────┴──────────┴─────────────┴───────┴────────┘

After Closure (Columns AA-AF added):
┌────┬──────────┬─────────────┬───────┬────────┬────────────┬─────────┬──────────┬────────────┬────────────┐
│ A  │ B        │ C           │ D     │ E      │ AA         │ AB      │ AC       │ AD         │ AE         │
├────┼──────────┼─────────────┼───────┼────────┼────────────┼─────────┼──────────┼────────────┼────────────┤
│ID  │ Finding  │ Risk        │Loc    │Status  │Actions     │Remarks  │Photo URI │ClosureDate│Person      │
├────┼──────────┼─────────────┼───────┼────────┼────────────┼─────────┼──────────┼────────────┼────────────┤
│001 │ Hazard   │ High        │BldgA  │Closed  │Equipment   │No       │content://│1/27/2026   │Pixel 6     │
│    │          │             │       │        │replaced    │issues   │.../img   │10:30:45 AM │Pro         │
└────┴──────────┴─────────────┴───────┴────────┴────────────┴─────────┴──────────┴────────────┴────────────┘
```

### Apps Script Execution Flow

```
doPost(e)
  │
  ├─► Parse JSON from request
  │
  ├─► Check "action" field
  │
  ├─► If action == "closeReportWithDetails"
  │   │
  │   └─► closeReportWithDetails(data)
  │       │
  │       ├─► Open Spreadsheet by ID
  │       │
  │       ├─► Get DATA sheet
  │       │
  │       ├─► Search for report by ID in column A
  │       │   │
  │       │   ├─► Found? → Get row number
  │       │   │
  │       │   └─► Not found? → Return "Report not found"
  │       │
  │       ├─► Ensure closure columns exist (AA-AF)
  │       │
  │       ├─► Update row:
  │       │   ├─► AA (Actions Taken)
  │       │   ├─► AB (Remarks)
  │       │   ├─► AC (Closure Image Link)
  │       │   ├─► AD (Date of Closure)
  │       │   ├─► AE (Person Who Closed)
  │       │   └─► E (Status) = "Closed"
  │       │
  │       └─► Return success response
  │
  └─► Return JSON response to Android app
```

## Troubleshooting Decision Tree

```
                    Closure not working?
                              │
                    ┌─────────┴─────────┐
                    ▼                   ▼
            Google Sheet not     App didn't submit
            showing updates      the form
                    │                   │
        ┌───────────┴───────────┐   ┌───┴─────┐
        ▼                       ▼   ▼         ▼
    Check SCRIPT_URL    Check column    Check for    Try again
    matches deployment  numbers AA-AF   validation   later or
    (copy from Apps     (should be       errors      check network
    Script Deploy page) 27-31)
        │                       │           │
        ├─ Still failing?       ├─ Columns  └─ "Please enter
        │ Check Apps Script     │ not there?  Actions Taken"?
        │ logs                  │ Script     │
        │ (Apps Script →        │ creates    └─ Enter required
        │ Executions)           │ them auto  field and retry
        │                       │ Check Apps
        └─ See error?           │ Script logs
          Fix it and redeploy   │
                                └─ Still not working?
                                  Contact support
```

## Column Mapping Reference

```
Android Field          →  Google Sheet Column  →  Type
─────────────────────────────────────────────────────────────
actionsTaken           →  AA (Column 27)      →  Text
remarks                →  AB (Column 28)      →  Text
closureImageUri        →  AC (Column 29)      →  URL/Text
dateOfClosure          →  AD (Column 30)      →  DateTime
personWhoClosed        →  AE (Column 31)      →  Text
Report Status          →  E (Column 5)        →  "Closed"
```

## Sample Closure Data

### Example 1: Simple Closure
```json
{
  "actionsTaken": "Electrical outlet repaired and tested",
  "remarks": "Outlet now working properly",
  "closureImageUri": "",
  "dateOfClosure": "1/27/2026 2:15:30 PM",
  "personWhoClosed": "Pixel 6 Pro"
}
```

### Example 2: Complete Closure with Photo
```json
{
  "actionsTaken": "Ladder stored properly in storage area, training provided to staff",
  "remarks": "Issue resolved, no further hazards identified",
  "closureImageUri": "content://media/external/images/media/12345",
  "dateOfClosure": "1/27/2026 3:45:00 PM",
  "personWhoClosed": "Samsung S22 Ultra"
}
```

## Performance Metrics

| Metric | Expected Value |
|--------|-----------------|
| Form Load Time | < 500ms |
| Submit Time | 1-2 seconds (network dependent) |
| Google Sheet Update | < 500ms |
| Notification Display | < 1 second |
| Dashboard Refresh | < 1 second |
| **Total Time to Close** | **2-5 seconds** |

## Backup & Recovery

### Daily Backups
- [ ] Google Sheet version history enabled
- [ ] Use File → Version history to restore

### Weekly Backups
- [ ] Export Google Sheet as Excel
- [ ] Store in secure location
- [ ] Keep 4 weeks of backups

### Emergency Recovery
If data is corrupted:
1. Go to Google Sheet
2. File → Version history
3. Select date before issue
4. Restore that version

## Version History

| Version | Date | Changes |
|---------|------|---------|
| 1.0 | 1/27/2026 | Initial release |
| - | - | Take Action form |
| - | - | Photo capture/upload |
| - | - | Closure columns (AA-AF) |
| - | - | Auto-closure notifications |

## Future Roadmap

### v1.1 (Next Sprint)
- [ ] Edit closure details after submission
- [ ] Upload photos to Google Drive
- [ ] Bulk closure operations

### v1.2 (Q2 2026)
- [ ] Manager approval workflow
- [ ] Automated follow-up scheduling
- [ ] Closure analytics dashboard

### v2.0 (Q3 2026)
- [ ] Mobile-optimized closure form
- [ ] Offline closure capability
- [ ] Multi-language support

---

**Last Updated**: January 27, 2026
**Questions?** Check the QUICK_SETUP_CHECKLIST.md for step-by-step guidance
