// ===== GOOGLE APPS SCRIPT CODE FOR SAFETY REPORT APP =====
// 
// INSTRUCTIONS:
// 1. Open your Google Sheet: https://docs.google.com/spreadsheets/d/1EZuplfiWafP_iN0db2jeXiuWB1XBUubnBFg-PitOQhk/edit
// 2. Go to Extensions → Apps Script
// 3. Replace ALL code with this complete script
// 4. Save and deploy
//
// ============================================================

// Spreadsheet ID - Update this with your actual Google Sheet ID
const SPREADSHEET_ID = '1EZuplfiWafP_iN0db2jeXiuWB1XBUubnBFg-PitOQhk';
const DATA_SHEET = 'DATA';
const ARCHIVE_SHEET = 'ARCHIVE'; // For closed reports

// Closure columns to be added to the sheet
const CLOSURE_COLUMNS = {
    'Actions Taken': 'AA', // Column 27
    'Remarks': 'AB', // Column 28
    'Closure Image Link': 'AC', // Column 29
    'Date of Closure': 'AD', // Column 30
    'Person Who Closed': 'AE', // Column 31
    'Closure Status': 'AF' // Column 32 - "Closed" or "Open"
};

/**
 * Main doPost handler for all requests
 */
function doPost(e) {
    try {
        const data = JSON.parse(e.postData.contents);

        if (data.action === 'closeReportWithDetails') {
            return closeReportWithDetails(data);
        } else if (data.action === 'updateStatus') {
            return updateStatus(data);
        } else if (data.action === 'fetchReports') {
            return fetchReports(data);
        } else if (data.action === 'saveReport') {
            return saveReport(data);
        }

        return sendResponse(false, 'Unknown action');
    } catch (error) {
        Logger.log('Error in doPost: ' + error);
        return sendResponse(false, 'Error: ' + error.toString());
    }
}

/**
 * Close report with details - Update row with closure information
 */
function closeReportWithDetails(data) {
    try {
        const ss = SpreadsheetApp.openById(SPREADSHEET_ID);
        const sheet = ss.getSheetByName(DATA_SHEET);

        if (!sheet) {
            return sendResponse(false, 'DATA sheet not found');
        }

        // Find the report by ID
        const range = sheet.getDataRange();
        const values = range.getValues();
        const reportIdColumn = 1; // Column A (Report ID)

        let rowIndex = -1;
        for (let i = 1; i < values.length; i++) {
            if (values[i][reportIdColumn - 1] === data.reportId) {
                rowIndex = i + 1; // Sheet rows are 1-indexed
                break;
            }
        }

        if (rowIndex === -1) {
            return sendResponse(false, 'Report not found');
        }

        // Ensure closure columns exist
        ensureClosureColumnsExist(sheet);

        // Update closure columns
        const updates = [];

        // Update Actions Taken (Column AA)
        sheet.getRange('AA' + rowIndex).setValue(data.actionsTaken || '');

        // Update Remarks (Column AB)
        sheet.getRange('AB' + rowIndex).setValue(data.remarks || '');

        // Update Closure Image Link (Column AC)
        sheet.getRange('AC' + rowIndex).setValue(data.closureImageUri || '');

        // Update Date of Closure (Column AD)
        sheet.getRange('AD' + rowIndex).setValue(data.dateOfClosure || new Date().toLocaleString());

        // Update Person Who Closed (Column AE)
        sheet.getRange('AE' + rowIndex).setValue(data.personWhoClosed || 'Unknown');

        // Update Status to Closed (Last column)
        const statusColumn = 5; // Assuming Status is in column E (adjust if needed)
        sheet.getRange(rowIndex, statusColumn).setValue('Closed');

        // Optional: Move to ARCHIVE sheet
        // archiveClosedReport(ss, sheet, rowIndex, data.reportId);

        return sendResponse(true, 'Report closed successfully with all details');
    } catch (error) {
        Logger.log('Error in closeReportWithDetails: ' + error);
        return sendResponse(false, 'Error: ' + error.toString());
    }
}

/**
 * Ensure all closure columns exist in the sheet
 */
function ensureClosureColumnsExist(sheet) {
    try {
        const lastColumn = sheet.getLastColumn();

        // Check if we need to add headers
        if (lastColumn < 32) { // AF is column 32
            const headers = sheet.getRange(1, 1, 1, lastColumn).getValues()[0];

            // Add missing closure column headers if needed
            if (!headers.includes('Actions Taken')) {
                sheet.getRange(1, 27).setValue('Actions Taken'); // Column AA
            }
            if (!headers.includes('Remarks')) {
                sheet.getRange(1, 28).setValue('Remarks'); // Column AB
            }
            if (!headers.includes('Closure Image Link')) {
                sheet.getRange(1, 29).setValue('Closure Image Link'); // Column AC
            }
            if (!headers.includes('Date of Closure')) {
                sheet.getRange(1, 30).setValue('Date of Closure'); // Column AD
            }
            if (!headers.includes('Person Who Closed')) {
                sheet.getRange(1, 31).setValue('Person Who Closed'); // Column AE
            }
            if (!headers.includes('Closure Status')) {
                sheet.getRange(1, 32).setValue('Closure Status'); // Column AF
            }
        }
    } catch (error) {
        Logger.log('Error ensuring columns: ' + error);
    }
}

/**
 * Update report status
 */
function updateStatus(data) {
    try {
        const ss = SpreadsheetApp.openById(SPREADSHEET_ID);
        const sheet = ss.getSheetByName(DATA_SHEET);

        if (!sheet) {
            return sendResponse(false, 'Sheet not found');
        }

        // Find the report
        const range = sheet.getDataRange();
        const values = range.getValues();

        for (let i = 1; i < values.length; i++) {
            if (values[i][0] === data.reportId) { // Column A is Report ID
                // Column E is Status (adjust if your Status column is different)
                sheet.getRange(i + 1, 5).setValue(data.status);
                return sendResponse(true, 'Status updated successfully');
            }
        }

        return sendResponse(false, 'Report not found');
    } catch (error) {
        Logger.log('Error in updateStatus: ' + error);
        return sendResponse(false, 'Error: ' + error.toString());
    }
}

/**
 * Fetch all reports
 */
function fetchReports(data) {
    try {
        const ss = SpreadsheetApp.openById(SPREADSHEET_ID);
        const sheet = ss.getSheetByName(DATA_SHEET);

        if (!sheet) {
            return sendResponse(false, 'Sheet not found');
        }

        const range = sheet.getDataRange();
        const values = range.getValues();

        // Skip header row and convert to JSON
        const reports = [];
        for (let i = 1; i < values.length; i++) {
            reports.push({
                id: values[i][0],
                findingType: values[i][1],
                riskCategory: values[i][2],
                siteLocation: values[i][3],
                status: values[i][4],
                // Add more fields as needed
            });
        }

        return sendResponse(true, 'Reports fetched successfully', reports);
    } catch (error) {
        Logger.log('Error in fetchReports: ' + error);
        return sendResponse(false, 'Error: ' + error.toString());
    }
}

/**
 * Save new report
 */
function saveReport(data) {
    try {
        const ss = SpreadsheetApp.openById(SPREADSHEET_ID);
        const sheet = ss.getSheetByName(DATA_SHEET);

        if (!sheet) {
            return sendResponse(false, 'Sheet not found');
        }

        const newRow = [
            data.reportId,
            data.findingType,
            data.riskCategory,
            data.siteLocation,
            data.status || 'Open',
            // Add more fields as needed
        ];

        sheet.appendRow(newRow);
        return sendResponse(true, 'Report saved successfully');
    } catch (error) {
        Logger.log('Error in saveReport: ' + error);
        return sendResponse(false, 'Error: ' + error.toString());
    }
}

/**
 * Archive closed report to ARCHIVE sheet
 */
function archiveClosedReport(ss, sourceSheet, rowIndex, reportId) {
    try {
        let archiveSheet = ss.getSheetByName(ARCHIVE_SHEET);

        // Create ARCHIVE sheet if it doesn't exist
        if (!archiveSheet) {
            archiveSheet = ss.insertSheet(ARCHIVE_SHEET);
            // Copy headers
            const headers = sourceSheet.getRange(1, 1, 1, sourceSheet.getLastColumn()).getValues();
            archiveSheet.getRange(1, 1, 1, headers[0].length).setValues(headers);
        }

        // Copy the row to archive
        const rowData = sourceSheet.getRange(rowIndex, 1, 1, sourceSheet.getLastColumn()).getValues();
        archiveSheet.appendRow(rowData[0]);

        Logger.log('Report ' + reportId + ' archived successfully');
    } catch (error) {
        Logger.log('Error archiving report: ' + error);
    }
}

/**
 * Helper function to send response
 */
function sendResponse(success, message, data = null) {
    const response = {
        success: success,
        message: message,
        data: data
    };
    return ContentService.createTextOutput(JSON.stringify(response))
        .setMimeType(ContentService.MimeType.JSON);
}

/**
 * Test function - Run this to verify the script works
 */
function testCloseReportWithDetails() {
    const testData = {
        action: 'closeReportWithDetails',
        reportId: 'TEST001',
        actionsTaken: 'Equipment repaired and tested',
        remarks: 'No further issues found',
        closureImageUri: 'https://example.com/closure.jpg',
        dateOfClosure: new Date().toLocaleString(),
        personWhoClosed: 'John Doe',
        sheetName: 'DATA'
    };

    const result = closeReportWithDetails(testData);
    Logger.log(result);
}

/**
 * IMPORTANT: After adding this code:
 * 1. Click "Deploy" → "New deployment"
 * 2. Select "Web app"
 * 3. Execute as your account
 * 4. Allow anyone to call
 * 5. Copy the deployment URL and update SCRIPT_URL in AndroidMain
 * 
 * GOOGLE SHEET SETUP:
 * Ensure these columns exist in your DATA sheet:
 * A - Report ID
 * B - Finding Type
 * C - Risk Category
 * D - Site Location
 * E - Status
 * ... (other existing columns)
 * AA - Actions Taken (will be auto-created)
 * AB - Remarks (will be auto-created)
 * AC - Closure Image Link (will be auto-created)
 * AD - Date of Closure (will be auto-created)
 * AE - Person Who Closed (will be auto-created)
 * AF - Closure Status (will be auto-created)
 */