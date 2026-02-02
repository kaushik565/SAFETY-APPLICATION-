// ===== INTEGRATED GOOGLE APPS SCRIPT FOR SAFETY REPORT APP =====
// 
// This combines your existing script with the new closure feature
// Replace ALL code in Apps Script editor with this complete script
//
// ================================================================

// Configuration
const DRIVE_FOLDER_ID = '1eBcDm_tXKIu2u2oRivzKewhIe7HQYzLX';
const DATA_SHEET_NAME = 'DATA';
// Explicit Spreadsheet ID to avoid relying on active spreadsheet binding
const SPREADSHEET_ID = '1EZuplfiWafP_iN0db2jeXiuWB1XBUubnBFg-PitOQhk';

// NEW column structure with Report ID (A-N):
// A: Report ID (NEW - Unique identifier)
// B: Date
// C: Reported by name
// D: Email id
// E: Finding type
// F: Category of risk
// G: site Department
// H: site location
// I: agency/contractor
// J: Responsible Department
// K: Finding Description
// L: Action Recommended
// M: Images URL
// N: Status

// Closure columns (O-S):
// O: Actions Taken
// P: Remarks
// Q: Closure Image Link
// R: Date of Closure
// S: Person Who Closed

const REPORT_ID_COLUMN = 1; // Column A (NEW)
const DATE_COLUMN = 2; // Column B
const STATUS_COLUMN = 14; // Column N (Status)
const ACTIONS_TAKEN_COLUMN = 15; // Column O
const REMARKS_COLUMN = 16; // Column P
const CLOSURE_IMAGE_COLUMN = 17; // Column Q
const CLOSURE_DATE_COLUMN = 18; // Column R
const PERSON_CLOSED_COLUMN = 19; // Column S

/**
 * Main doPost handler - Handles ALL requests
 */
function doPost(e) {
    try {
        if (!e || !e.postData || !e.postData.contents) {
            Logger.log('doPost invoked without postData. Event payload: ' + JSON.stringify(e));
            return sendResponse(false, 'No post data received');
        }

        var data = JSON.parse(e.postData.contents);

        // Handle photo upload to Drive
        if (data.action === 'uploadPhoto') {
            return handlePhotoUpload(data);
        }

        // Handle fetching data from sheet
        if (data.action === 'fetch') {
            return handleFetch(data);
        }

        // Handle sheet append
        if (data.action === 'append') {
            return handleAppend(data);
        }

        // Handle close report with details (NEW)
        if (data.action === 'closeReportWithDetails') {
            return handleCloseReportWithDetails(data);
        }

        // Handle simple status update (NEW)
        if (data.action === 'updateStatus') {
            return handleUpdateStatus(data);
        }

        return sendResponse(false, 'Invalid action');

    } catch (error) {
        Logger.log('Error in doPost: ' + error);
        return sendResponse(false, 'Error: ' + error.toString());
    }
}

/**
 * Handle photo upload to Google Drive
 */
function handlePhotoUpload(data) {
    try {
        var folderId = data.folderId || DRIVE_FOLDER_ID;
        var folder = DriveApp.getFolderById(folderId);
        var fileName = data.fileName || 'photo_' + new Date().getTime() + '.jpg';
        var fileData = data.fileData;

        var blob = Utilities.newBlob(Utilities.base64Decode(fileData), 'image/jpeg', fileName);
        var file = folder.createFile(blob);
        file.setSharing(DriveApp.Access.ANYONE_WITH_LINK, DriveApp.Permission.VIEW);

        return ContentService.createTextOutput(JSON.stringify({
            status: 'success',
            fileUrl: file.getUrl(),
            fileId: file.getId()
        })).setMimeType(ContentService.MimeType.JSON);
    } catch (error) {
        Logger.log('Error in handlePhotoUpload: ' + error);
        return sendResponse(false, 'Photo upload error: ' + error.toString());
    }
}

/**
 * Handle fetching data from sheet
 */
function handleFetch(data) {
    try {
        var ss = SpreadsheetApp.openById(SPREADSHEET_ID);
        var sheetName = data.sheetName || DATA_SHEET_NAME;
        var sheet = ss.getSheetByName(sheetName);

        // Create sheet if missing and lay headers
        if (!sheet) {
            sheet = ss.insertSheet(sheetName);
            ensureClosureColumnsExist(sheet);
        } else {
            ensureClosureColumnsExist(sheet);
        }

        var dataRange = sheet.getDataRange();
        var values = dataRange.getValues();

        return ContentService.createTextOutput(JSON.stringify({
            status: 'success',
            data: values
        })).setMimeType(ContentService.MimeType.JSON);
    } catch (error) {
        Logger.log('Error in handleFetch: ' + error);
        return sendResponse(false, 'Fetch error: ' + error.toString());
    }
}

/**
 * Handle appending data to sheet
 */
function handleAppend(data) {
    try {
        var ss = SpreadsheetApp.openById(SPREADSHEET_ID);
        var sheetName = data.sheetName || DATA_SHEET_NAME;
        var sheet = ss.getSheetByName(sheetName);

        if (!sheet) {
            sheet = ss.insertSheet(sheetName);
        }

        var lastRow = sheet.getLastRow();

        // Add headers if sheet is empty
        if (lastRow === 0) {
            sheet.appendRow([
                'Report ID',
                'Date',
                'Reported by name',
                'Email id',
                'Finding type',
                'Category of risk',
                'site Department',
                'site location',
                'agency/contractor',
                'Responsible Department',
                'Finding Description',
                'Action Recommended',
                'Images URL',
                'Status',
                'Actions Taken',
                'Remarks',
                'Closure Image Link',
                'Date of Closure',
                'Person Who Closed'
            ]);
        }

        // Ensure closure columns exist
        ensureClosureColumnsExist(sheet);

        if (data.data && data.data.length > 0) {
            data.data.forEach(function(row) {
                sheet.appendRow(row);
            });
        }

        return ContentService.createTextOutput(JSON.stringify({
            status: 'success',
            message: 'Data appended successfully. Total rows: ' + sheet.getLastRow()
        })).setMimeType(ContentService.MimeType.JSON);
    } catch (error) {
        Logger.log('Error in handleAppend: ' + error);
        return sendResponse(false, 'Append error: ' + error.toString());
    }
}

/**
 * NEW: Close report with all closure details
 */
function handleCloseReportWithDetails(data) {
    try {
        Logger.log('=== CLOSE REPORT REQUEST ===');
        Logger.log('Request data: ' + JSON.stringify(data));

        var ss = SpreadsheetApp.openById(SPREADSHEET_ID);
        var sheet = ss.getSheetByName(DATA_SHEET_NAME);

        if (!sheet) {
            Logger.log('ERROR: DATA sheet not found');
            return sendResponse(false, 'DATA sheet not found');
        }

        Logger.log('Sheet found: ' + sheet.getName());

        // Ensure closure columns exist
        ensureClosureColumnsExist(sheet);

        // Get all data from sheet
        var range = sheet.getDataRange();
        var values = range.getValues();
        var rowIndex = -1;

        var searchKey = (data.reportId || '').toString().trim();
        Logger.log('Searching for report ID: ' + searchKey);
        Logger.log('Total rows in sheet: ' + values.length);

        // Search by Report ID in column A
        for (var i = 1; i < values.length; i++) {
            var reportId = values[i][0]; // Column A (Report ID)
            var rowStatus = values[i][13]; // Column N (Status)
            var reportIdStr = reportId ? reportId.toString().trim() : '';

            Logger.log('Row ' + (i + 1) + ' - Report ID: "' + reportIdStr + '" | Status: "' + rowStatus + '"');

            // Skip if already closed
            if (rowStatus && rowStatus.toString().toLowerCase() === 'closed') {
                Logger.log('Skipping row ' + (i + 1) + ' - already closed');
                continue;
            }

            if (reportIdStr === searchKey) {
                rowIndex = i + 1; // Sheet rows are 1-indexed
                Logger.log('MATCH FOUND at row ' + rowIndex);
                break;
            }
        }

        if (rowIndex === -1) {
            Logger.log('ERROR: Report not found. Report ID: ' + searchKey);
            return sendResponse(false, 'Report not found with ID: ' + searchKey);
        }

        Logger.log('Updating row ' + rowIndex + ' with closure data');
        Logger.log('Actions Taken: ' + (data.actionsTaken || ''));
        Logger.log('Remarks: ' + (data.remarks || ''));

        // Update closure columns
        sheet.getRange(rowIndex, ACTIONS_TAKEN_COLUMN).setValue(data.actionsTaken || '');
        sheet.getRange(rowIndex, REMARKS_COLUMN).setValue(data.remarks || '');
        sheet.getRange(rowIndex, CLOSURE_IMAGE_COLUMN).setValue(data.closureImageUri || '');
        sheet.getRange(rowIndex, CLOSURE_DATE_COLUMN).setValue(data.dateOfClosure || new Date().toLocaleString());
        sheet.getRange(rowIndex, PERSON_CLOSED_COLUMN).setValue(data.personWhoClosed || 'Unknown');

        // Update Status to Closed (Column N)
        sheet.getRange(rowIndex, STATUS_COLUMN).setValue('Closed');

        Logger.log('SUCCESS: Report closed at row ' + rowIndex);
        return sendResponse(true, 'Report closed successfully');

    } catch (error) {
        Logger.log('ERROR in handleCloseReportWithDetails: ' + error);
        return sendResponse(false, 'Close report error: ' + error.toString());
    }
}

/**
 * NEW: Simple status update
 */
function handleUpdateStatus(data) {
    try {
        var ss = SpreadsheetApp.openById(SPREADSHEET_ID);
        var sheet = ss.getSheetByName(DATA_SHEET_NAME);

        if (!sheet) {
            return sendResponse(false, 'Sheet not found');
        }

        var range = sheet.getDataRange();
        var values = range.getValues();

        for (var i = 1; i < values.length; i++) {
            // Match by reportId (adjust matching logic as needed)
            if (values[i][0].toString().includes(data.reportId) ||
                values[i][1].toString().includes(data.reportId) ||
                values[i][3].toString().includes(data.reportId)) {
                sheet.getRange(i + 1, STATUS_COLUMN).setValue(data.status);
                return sendResponse(true, 'Status updated successfully');
            }
        }

        return sendResponse(false, 'Report not found');
    } catch (error) {
        Logger.log('Error in handleUpdateStatus: ' + error);
        return sendResponse(false, 'Update status error: ' + error.toString());
    }
}

/**
 * Ensure all closure columns exist in the sheet
 */
function ensureClosureColumnsExist(sheet) {
    try {
        if (!sheet) {
            Logger.log('ensureClosureColumnsExist called with no sheet');
            return;
        }
        // If sheet is empty, lay down full header row including closure columns
        if (sheet.getLastRow() === 0 || sheet.getLastColumn() === 0) {
            sheet.appendRow([
                'Report ID',
                'Date',
                'Reported by name',
                'Email id',
                'Finding type',
                'Category of risk',
                'site Department',
                'site location',
                'agency/contractor',
                'Responsible Department',
                'Finding Description',
                'Action Recommended',
                'Images URL',
                'Status',
                'Actions Taken',
                'Remarks',
                'Closure Image Link',
                'Date of Closure',
                'Person Who Closed'
            ]);
            return;
        }

        var lastColumn = sheet.getLastColumn();
        var headers = sheet.getRange(1, 1, 1, Math.max(lastColumn, PERSON_CLOSED_COLUMN)).getValues()[0];

        // Add Report ID column if missing
        if (!headers.includes('Report ID')) {
            sheet.getRange(1, REPORT_ID_COLUMN).setValue('Report ID');
        }
        // Add missing closure column headers if needed
        if (!headers.includes('Actions Taken')) {
            sheet.getRange(1, ACTIONS_TAKEN_COLUMN).setValue('Actions Taken');
        }
        if (!headers.includes('Remarks')) {
            sheet.getRange(1, REMARKS_COLUMN).setValue('Remarks');
        }
        if (!headers.includes('Closure Image Link')) {
            sheet.getRange(1, CLOSURE_IMAGE_COLUMN).setValue('Closure Image Link');
        }
        if (!headers.includes('Date of Closure')) {
            sheet.getRange(1, CLOSURE_DATE_COLUMN).setValue('Date of Closure');
        }
        if (!headers.includes('Person Who Closed')) {
            sheet.getRange(1, PERSON_CLOSED_COLUMN).setValue('Person Who Closed');
        }
    } catch (error) {
        Logger.log('Error ensuring columns: ' + error);
    }
}

/**
 * Helper function to send JSON response
 */
function sendResponse(success, message, data = null) {
    var response = {
        status: success ? 'success' : 'error',
        message: message,
        data: data
    };
    return ContentService.createTextOutput(JSON.stringify(response))
        .setMimeType(ContentService.MimeType.JSON);
}

/**
 * doGet handler - Test endpoint
 */
function doGet(e) {
    return ContentService.createTextOutput("Apps Script is running! Closure feature integrated.");
}

/**
 * Test function - Run this to verify the script works
 */
function testCloseReportWithDetails() {
    var testData = {
        action: 'closeReportWithDetails',
        reportId: '1/27/2026', // Use actual date or unique ID from your sheet
        actionsTaken: 'Equipment repaired and tested',
        remarks: 'No further issues found',
        closureImageUri: 'https://example.com/closure.jpg',
        dateOfClosure: new Date().toLocaleString(),
        personWhoClosed: 'Test User',
        sheetName: 'DATA'
    };

    var result = handleCloseReportWithDetails(testData);
    Logger.log(result.getContent());
}

/**
 * IMPORTANT NOTES:
 * 
 * 1. REPORT MATCHING:
 *    Currently the script searches for reports by matching reportId with Date, 
 *    Reported by, or Finding type columns. You may need to adjust this logic
 *    based on how your app generates and stores unique report IDs.
 * 
 * 2. RECOMMENDED: Add a unique "Report ID" column as the first column (A)
 *    and shift all other columns to the right. This makes matching much easier.
 * 
 * 3. COLUMN STRUCTURE:
 *    Current: A-M (13 columns) + N-R (5 closure columns) = 18 columns total
 *    
 *    A: Date
 *    B: Reported by name
 *    C: Email id
 *    D: Finding type
 *    E: Category of risk
 *    F: site Department
 *    G: site location
 *    H: agency/contractor
 *    I: Responsible Department
 *    J: Finding Description
 *    K: Action Recommended
 *    L: Images URL
 *    M: Status
 *    N: Actions Taken (NEW)
 *    O: Remarks (NEW)
 *    P: Closure Image Link (NEW)
 *    Q: Date of Closure (NEW)
 *    R: Person Who Closed (NEW)
 * 
 * 4. DEPLOYMENT:
 *    After pasting this code:
 *    - Click "Deploy" → "New deployment"
 *    - Select "Web app"
 *    - Execute as: Your account
 *    - Allow: Anyone
 *    - Copy deployment URL and update in GoogleSheetsManager.kt
 */