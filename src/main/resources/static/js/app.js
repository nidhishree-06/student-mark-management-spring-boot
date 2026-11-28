/**
 * Student Mark Management System — Frontend Application
 *
 * Uses fetch() for API communication (G1, G14).
 * Client-side validation mirrors backend rules (G5).
 * All user data is rendered safely via textContent or escapeHtml (G11).
 */

'use strict';

// ---- Constants ----

const API_BASE = '/api/v1/marks';

// Badge thresholds (frontend only, documented in README)
const DISTINCTION_THRESHOLD = 75;
const PASS_THRESHOLD = 40;

// ---- State ----

let allMarks = [];          // Full list from the API (or report results)
let currentPage = 1;        // Current pagination page
let pageSize = 10;          // Entries per page
let activeReport = null;    // { type, label } or null for full list
let isTopReport = false;    // Whether the current view is a Top Scorers report
let deleteTargetId = null;  // ID queued for deletion

// ---- DOM References ----

const marksTableBody = document.getElementById('marksTableBody');
const loadingSpinner = document.getElementById('loadingSpinner');
const emptyState = document.getElementById('emptyState');
const entriesInfo = document.getElementById('entriesInfo');
const paginationEl = document.getElementById('pagination');
const pageSizeSelect = document.getElementById('pageSize');
const colRank = document.getElementById('colRank');

// Summary cards
const totalRecordsEl = document.getElementById('totalRecords');
const highestMarksEl = document.getElementById('highestMarks');
const averageMarksEl = document.getElementById('averageMarks');
const passPercentageEl = document.getElementById('passPercentage');

// Report controls
const minMarksInput = document.getElementById('minMarksInput');
const subjectInput = document.getElementById('subjectInput');
const topLimitInput = document.getElementById('topLimitInput');
const subjectList = document.getElementById('subjectList');
const activeReportLabel = document.getElementById('activeReportLabel');
const activeReportText = document.getElementById('activeReportText');

// Modal elements
const markModal = new bootstrap.Modal(document.getElementById('markModal'));
const markForm = document.getElementById('markForm');
const markModalLabel = document.getElementById('markModalLabel');
const editStudentId = document.getElementById('editStudentId');
const studentNameInput = document.getElementById('studentName');
const subjectFormInput = document.getElementById('subject');
const marksInput = document.getElementById('marks');
const examDateInput = document.getElementById('examDate');

const deleteModal = new bootstrap.Modal(document.getElementById('deleteModal'));
const deleteInfo = document.getElementById('deleteInfo');

// Toast
const appToast = new bootstrap.Toast(document.getElementById('appToast'), { delay: 4000 });
const toastHeader = document.getElementById('toastHeader');
const toastTitle = document.getElementById('toastTitle');
const toastBody = document.getElementById('toastBody');

// ---- Utility Functions ----

/**
 * Escapes HTML special characters to prevent XSS when rendering user data.
 */
function escapeHtml(str) {
    if (str === null || str === undefined) return '';
    const div = document.createElement('div');
    div.textContent = String(str);
    return div.innerHTML;
}

/**
 * Shows a toast notification.
 * @param {string} title - Toast title
 * @param {string} message - Toast body
 * @param {string} type - 'success', 'danger', or 'warning'
 */
function showToast(title, message, type) {
    toastTitle.textContent = title;
    toastBody.textContent = message;
    toastHeader.className = 'toast-header';
    if (type === 'success') {
        toastHeader.classList.add('bg-success', 'text-white');
    } else if (type === 'danger') {
        toastHeader.classList.add('bg-danger', 'text-white');
    } else if (type === 'warning') {
        toastHeader.classList.add('bg-warning');
    }
    appToast.show();
}

/**
 * Central API request helper (G14).
 * - Sets JSON headers
 * - Returns null for 204 (never calls .json() on empty body)
 * - On non-OK responses, parses the error body and throws with message + fieldErrors
 */
async function apiRequest(url, options) {
    const defaults = {
        headers: { 'Content-Type': 'application/json' }
    };
    const config = { ...defaults, ...options };

    const response = await fetch(url, config);

    // 204 No Content: return null, do NOT call .json()
    if (response.status === 204) {
        return null;
    }

    if (response.ok) {
        return await response.json();
    }

    // Non-OK: try to parse the error body
    let errorData = {};
    try {
        errorData = await response.json();
    } catch (e) {
        // If the error body isn't JSON, use a generic message
        errorData = { message: 'Request failed with status ' + response.status };
    }

    const error = new Error(errorData.message || 'An error occurred');
    error.status = response.status;
    error.fieldErrors = errorData.fieldErrors || null;
    throw error;
}

// ---- Badge Rendering ----

/**
 * Returns the result badge based on marks thresholds.
 * Distinction >= 75 (green), Pass 40-74 (blue), Fail < 40 (red)
 */
function getResultBadge(marks) {
    if (marks >= DISTINCTION_THRESHOLD) {
        return '<span class="badge badge-distinction">Distinction</span>';
    } else if (marks >= PASS_THRESHOLD) {
        return '<span class="badge badge-pass">Pass</span>';
    } else {
        return '<span class="badge badge-fail">Fail</span>';
    }
}

// ---- Summary Cards ----

/**
 * Updates the summary cards based on the full marks list (not filtered).
 * Uses the allMarks data loaded from the full list endpoint.
 */
function updateSummaryCards(data) {
    const total = data.length;
    totalRecordsEl.textContent = total;

    if (total === 0) {
        highestMarksEl.textContent = '0';
        averageMarksEl.textContent = '0';
        passPercentageEl.textContent = '0%';
        return;
    }

    const highest = Math.max(...data.map(m => m.marks));
    const average = (data.reduce((sum, m) => sum + m.marks, 0) / total).toFixed(1);
    const passCount = data.filter(m => m.marks >= PASS_THRESHOLD).length;
    const passPercent = ((passCount / total) * 100).toFixed(1);

    highestMarksEl.textContent = highest;
    averageMarksEl.textContent = average;
    passPercentageEl.textContent = passPercent + '%';
}

// ---- Subject Datalist ----

/**
 * Populates the subject datalist for the report filter.
 */
function updateSubjectDatalist(data) {
    const subjects = [...new Set(data.map(m => m.subject))].sort();
    subjectList.innerHTML = '';
    subjects.forEach(s => {
        const option = document.createElement('option');
        option.value = s;
        subjectList.appendChild(option);
    });
}

// ---- Table Rendering ----

/**
 * Renders the marks table with client-side pagination.
 */
function renderTable() {
    const totalItems = allMarks.length;
    const totalPages = Math.max(1, Math.ceil(totalItems / pageSize));

    // Clamp current page
    if (currentPage > totalPages) currentPage = totalPages;
    if (currentPage < 1) currentPage = 1;

    const startIndex = (currentPage - 1) * pageSize;
    const endIndex = Math.min(startIndex + pageSize, totalItems);
    const pageItems = allMarks.slice(startIndex, endIndex);

    // Show/hide rank column for Top report
    if (isTopReport) {
        colRank.classList.remove('d-none');
    } else {
        colRank.classList.add('d-none');
    }

    // Clear table body
    marksTableBody.innerHTML = '';

    if (totalItems === 0) {
        emptyState.classList.remove('d-none');
        document.getElementById('marksTable').classList.add('d-none');
        entriesInfo.textContent = 'Showing 0 of 0 entries';
        paginationEl.innerHTML = '';
        return;
    }

    emptyState.classList.add('d-none');
    document.getElementById('marksTable').classList.remove('d-none');

    // Render rows safely using textContent (never raw innerHTML with user data)
    pageItems.forEach((mark, index) => {
        const tr = document.createElement('tr');

        // Rank column (only for Top report)
        if (isTopReport) {
            const rankTd = document.createElement('td');
            const rankSpan = document.createElement('span');
            rankSpan.className = 'rank-badge';
            rankSpan.textContent = startIndex + index + 1;
            rankTd.appendChild(rankSpan);
            tr.appendChild(rankTd);
        }

        // ID
        const idTd = document.createElement('td');
        idTd.textContent = mark.studentId;
        tr.appendChild(idTd);

        // Student Name
        const nameTd = document.createElement('td');
        nameTd.textContent = mark.studentName;
        tr.appendChild(nameTd);

        // Subject
        const subjectTd = document.createElement('td');
        subjectTd.textContent = mark.subject;
        tr.appendChild(subjectTd);

        // Marks
        const marksTd = document.createElement('td');
        marksTd.textContent = mark.marks;
        tr.appendChild(marksTd);

        // Exam Date
        const dateTd = document.createElement('td');
        dateTd.textContent = mark.examDate;
        tr.appendChild(dateTd);

        // Result badge (safe: only uses numeric marks value, no user strings in innerHTML)
        const resultTd = document.createElement('td');
        resultTd.innerHTML = getResultBadge(mark.marks);
        tr.appendChild(resultTd);

        // Action buttons
        const actionsTd = document.createElement('td');
        actionsTd.innerHTML =
            '<button class="btn btn-outline-primary btn-action btn-edit" title="Edit" aria-label="Edit ' +
            escapeHtml(mark.studentName) + '" data-id="' + mark.studentId + '">' +
            '<i class="bi bi-pencil-fill"></i></button>' +
            '<button class="btn btn-outline-danger btn-action btn-delete" title="Delete" aria-label="Delete ' +
            escapeHtml(mark.studentName) + '" data-id="' + mark.studentId +
            '" data-name="' + escapeHtml(mark.studentName) +
            '" data-subject="' + escapeHtml(mark.subject) + '">' +
            '<i class="bi bi-trash-fill"></i></button>';
        tr.appendChild(actionsTd);

        marksTableBody.appendChild(tr);
    });

    // Entries info
    entriesInfo.textContent = 'Showing ' + (startIndex + 1) + '–' + endIndex + ' of ' + totalItems + ' entries';

    // Render pagination
    renderPagination(totalPages);

    // Attach edit/delete event listeners
    attachRowEventListeners();
}

/**
 * Renders pagination controls.
 */
function renderPagination(totalPages) {
    paginationEl.innerHTML = '';

    // Previous button
    const prevLi = document.createElement('li');
    prevLi.className = 'page-item' + (currentPage === 1 ? ' disabled' : '');
    const prevLink = document.createElement('a');
    prevLink.className = 'page-link';
    prevLink.href = '#';
    prevLink.textContent = '«';
    prevLink.addEventListener('click', function (e) {
        e.preventDefault();
        if (currentPage > 1) {
            currentPage--;
            renderTable();
        }
    });
    prevLi.appendChild(prevLink);
    paginationEl.appendChild(prevLi);

    // Page numbers
    for (let i = 1; i <= totalPages; i++) {
        const li = document.createElement('li');
        li.className = 'page-item' + (i === currentPage ? ' active' : '');
        const link = document.createElement('a');
        link.className = 'page-link';
        link.href = '#';
        link.textContent = i;
        link.addEventListener('click', function (e) {
            e.preventDefault();
            currentPage = i;
            renderTable();
        });
        li.appendChild(link);
        paginationEl.appendChild(li);
    }

    // Next button
    const nextLi = document.createElement('li');
    nextLi.className = 'page-item' + (currentPage === totalPages ? ' disabled' : '');
    const nextLink = document.createElement('a');
    nextLink.className = 'page-link';
    nextLink.href = '#';
    nextLink.textContent = '»';
    nextLink.addEventListener('click', function (e) {
        e.preventDefault();
        if (currentPage < totalPages) {
            currentPage++;
            renderTable();
        }
    });
    nextLi.appendChild(nextLink);
    paginationEl.appendChild(nextLi);
}

/**
 * Attaches click handlers for edit and delete buttons in the current page of rows.
 */
function attachRowEventListeners() {
    // Edit buttons
    document.querySelectorAll('.btn-edit').forEach(function (btn) {
        btn.addEventListener('click', function () {
            openEditModal(parseInt(this.getAttribute('data-id')));
        });
    });

    // Delete buttons
    document.querySelectorAll('.btn-delete').forEach(function (btn) {
        btn.addEventListener('click', function () {
            const id = parseInt(this.getAttribute('data-id'));
            const name = this.getAttribute('data-name');
            const subject = this.getAttribute('data-subject');
            openDeleteModal(id, name, subject);
        });
    });
}

// ---- Data Loading ----

/**
 * Loads all marks from the API and refreshes the table and summary cards.
 */
async function loadAllMarks() {
    loadingSpinner.classList.remove('d-none');
    emptyState.classList.add('d-none');

    try {
        const data = await apiRequest(API_BASE);
        allMarks = data;
        isTopReport = false;
        activeReport = null;
        hideActiveReportLabel();
        updateSummaryCards(data);
        updateSubjectDatalist(data);
        currentPage = 1;
        renderTable();
    } catch (error) {
        showToast('Error', 'Failed to load marks: ' + error.message, 'danger');
    } finally {
        loadingSpinner.classList.add('d-none');
    }
}

// ---- Form Validation (Client-Side, G5) ----

/**
 * Validates the form fields and shows Bootstrap validation feedback.
 * Returns true if valid, false otherwise.
 */
function validateForm() {
    let isValid = true;

    // Clear previous validation states
    clearFormValidation();

    // Student Name: required, non-blank
    const name = studentNameInput.value.trim();
    if (!name) {
        setFieldError('studentName', 'studentNameError', 'Student name is required');
        isValid = false;
    } else if (name.length > 100) {
        setFieldError('studentName', 'studentNameError', 'Student name must not exceed 100 characters');
        isValid = false;
    }

    // Subject: required, non-blank
    const subj = subjectFormInput.value.trim();
    if (!subj) {
        setFieldError('subject', 'subjectError', 'Subject is required');
        isValid = false;
    } else if (subj.length > 50) {
        setFieldError('subject', 'subjectError', 'Subject must not exceed 50 characters');
        isValid = false;
    }

    // Marks: required, integer, 0–100
    const marksVal = marksInput.value.trim();
    if (marksVal === '') {
        setFieldError('marks', 'marksError', 'Marks are required');
        isValid = false;
    } else {
        const marksNum = parseInt(marksVal, 10);
        if (isNaN(marksNum) || marksNum < 0 || marksNum > 100 || marksVal !== String(marksNum)) {
            setFieldError('marks', 'marksError', 'Marks must be a whole number between 0 and 100');
            isValid = false;
        }
    }

    // Exam Date: required
    if (!examDateInput.value) {
        setFieldError('examDate', 'examDateError', 'Exam date is required');
        isValid = false;
    }

    return isValid;
}

function setFieldError(inputId, errorId, message) {
    document.getElementById(inputId).classList.add('is-invalid');
    document.getElementById(errorId).textContent = message;
}

function clearFieldError(inputId) {
    document.getElementById(inputId).classList.remove('is-invalid');
}

function clearFormValidation() {
    ['studentName', 'subject', 'marks', 'examDate'].forEach(function (id) {
        clearFieldError(id);
    });
}

/**
 * Maps server-side fieldErrors onto the form fields.
 */
function showServerFieldErrors(fieldErrors) {
    if (!fieldErrors) return;

    const fieldMap = {
        'studentName': 'studentNameError',
        'subject': 'subjectError',
        'marks': 'marksError',
        'examDate': 'examDateError'
    };

    Object.keys(fieldErrors).forEach(function (field) {
        if (fieldMap[field]) {
            setFieldError(field, fieldMap[field], fieldErrors[field]);
        }
    });
}

// ---- Modal Operations ----

/**
 * Resets the form and sets it up for adding a new record.
 */
function openAddModal() {
    markModalLabel.textContent = 'Add Student Mark';
    editStudentId.value = '';
    markForm.reset();
    clearFormValidation();
}

/**
 * Fetches a record by ID and opens the form in edit mode.
 * This exercises the MarkGetById endpoint from the UI (G14).
 */
async function openEditModal(studentId) {
    try {
        const data = await apiRequest(API_BASE + '/' + studentId);

        markModalLabel.textContent = 'Edit Student Mark (ID: ' + data.studentId + ')';
        editStudentId.value = data.studentId;
        studentNameInput.value = data.studentName;
        subjectFormInput.value = data.subject;
        marksInput.value = data.marks;
        examDateInput.value = data.examDate;
        clearFormValidation();

        markModal.show();
    } catch (error) {
        showToast('Error', 'Failed to load mark details: ' + error.message, 'danger');
    }
}

/**
 * Opens the delete confirmation modal showing the student's name and subject.
 */
function openDeleteModal(id, name, subject) {
    deleteTargetId = id;
    deleteInfo.textContent = name + ' — ' + subject + ' (ID: ' + id + ')';
    deleteModal.show();
}

// ---- CRUD Operations ----

/**
 * Saves a new or updated mark record.
 */
async function saveMark() {
    if (!validateForm()) return;

    const dto = {
        studentName: studentNameInput.value.trim(),
        subject: subjectFormInput.value.trim(),
        marks: parseInt(marksInput.value, 10),
        examDate: examDateInput.value
    };

    const isEdit = editStudentId.value !== '';

    try {
        if (isEdit) {
            // PUT /api/v1/marks/{studentId}
            await apiRequest(API_BASE + '/' + editStudentId.value, {
                method: 'PUT',
                body: JSON.stringify(dto)
            });
            showToast('Success', 'Student mark updated successfully', 'success');
        } else {
            // POST /api/v1/marks
            await apiRequest(API_BASE, {
                method: 'POST',
                body: JSON.stringify(dto)
            });
            showToast('Success', 'Student mark added successfully', 'success');
        }

        markModal.hide();
        await loadAllMarks();
    } catch (error) {
        if (error.fieldErrors) {
            showServerFieldErrors(error.fieldErrors);
        }
        showToast('Error', error.message, 'danger');
    }
}

/**
 * Deletes the record queued in deleteTargetId.
 * Handles 204 by checking response.ok and not calling .json() (G14).
 */
async function confirmDelete() {
    if (deleteTargetId === null) return;

    try {
        await apiRequest(API_BASE + '/' + deleteTargetId, { method: 'DELETE' });
        showToast('Success', 'Student mark deleted successfully', 'success');
        deleteModal.hide();
        deleteTargetId = null;
        await loadAllMarks();
    } catch (error) {
        showToast('Error', 'Failed to delete: ' + error.message, 'danger');
    }
}

// ---- Report Operations ----

function showActiveReportLabel(text) {
    activeReportText.textContent = text;
    activeReportLabel.classList.remove('d-none');
}

function hideActiveReportLabel() {
    activeReportLabel.classList.add('d-none');
    activeReportText.textContent = '';
}

/**
 * Minimum Marks report: GET /api/v1/marks/reports/threshold?minMarks=
 */
async function runReportThreshold() {
    const val = minMarksInput.value.trim();
    if (val === '' || isNaN(parseInt(val)) || parseInt(val) < 0 || parseInt(val) > 100) {
        showToast('Warning', 'Please enter a valid minimum marks value (0–100)', 'warning');
        return;
    }

    try {
        const params = new URLSearchParams({ minMarks: val });
        const data = await apiRequest(API_BASE + '/reports/threshold?' + params.toString());
        allMarks = data;
        isTopReport = false;
        currentPage = 1;
        updateSummaryCards(data);
        showActiveReportLabel('Showing: Marks \u2265 ' + val + ' (' + data.length + ' records)');
        renderTable();
    } catch (error) {
        showToast('Error', 'Report failed: ' + error.message, 'danger');
    }
}

/**
 * Subject report: GET /api/v1/marks/reports/subject?subject=
 */
async function runReportSubject() {
    const val = subjectInput.value.trim();
    if (!val) {
        showToast('Warning', 'Please enter a subject', 'warning');
        return;
    }

    try {
        const params = new URLSearchParams({ subject: val });
        const data = await apiRequest(API_BASE + '/reports/subject?' + params.toString());
        allMarks = data;
        isTopReport = false;
        currentPage = 1;
        updateSummaryCards(data);
        showActiveReportLabel('Showing: Subject = "' + val + '" (' + data.length + ' records)');
        renderTable();
    } catch (error) {
        showToast('Error', 'Report failed: ' + error.message, 'danger');
    }
}

/**
 * Top Scorers report: GET /api/v1/marks/reports/top?limit=
 * Shows a Rank column.
 */
async function runReportTop() {
    const val = topLimitInput.value.trim();
    if (val === '' || isNaN(parseInt(val)) || parseInt(val) < 1 || parseInt(val) > 100) {
        showToast('Warning', 'Please enter a valid limit (1–100)', 'warning');
        return;
    }

    try {
        const params = new URLSearchParams({ limit: val });
        const data = await apiRequest(API_BASE + '/reports/top?' + params.toString());
        allMarks = data;
        isTopReport = true;
        currentPage = 1;
        updateSummaryCards(data);
        showActiveReportLabel('Showing: Top ' + val + ' Scorers (' + data.length + ' records)');
        renderTable();
    } catch (error) {
        showToast('Error', 'Report failed: ' + error.message, 'danger');
    }
}

// ---- Event Listeners ----

// Add New button (opens modal in add mode)
document.getElementById('btnAddNew').addEventListener('click', openAddModal);

// Save button
document.getElementById('btnSave').addEventListener('click', saveMark);

// Reset button in modal
document.getElementById('btnResetForm').addEventListener('click', function () {
    markForm.reset();
    clearFormValidation();
});

// Delete confirmation button
document.getElementById('btnConfirmDelete').addEventListener('click', confirmDelete);

// Report buttons
document.getElementById('btnReportThreshold').addEventListener('click', runReportThreshold);
document.getElementById('btnReportSubject').addEventListener('click', runReportSubject);
document.getElementById('btnReportTop').addEventListener('click', runReportTop);

// Clear / Show All
document.getElementById('btnClearReport').addEventListener('click', function () {
    minMarksInput.value = '';
    subjectInput.value = '';
    topLimitInput.value = '5';
    loadAllMarks();
});

// Page size change
pageSizeSelect.addEventListener('change', function () {
    pageSize = parseInt(this.value, 10);
    currentPage = 1;
    renderTable();
});

// Allow Enter key on report inputs
minMarksInput.addEventListener('keydown', function (e) {
    if (e.key === 'Enter') runReportThreshold();
});
subjectInput.addEventListener('keydown', function (e) {
    if (e.key === 'Enter') runReportSubject();
});
topLimitInput.addEventListener('keydown', function (e) {
    if (e.key === 'Enter') runReportTop();
});

// Clear validation on input
['studentName', 'subject', 'marks', 'examDate'].forEach(function (id) {
    document.getElementById(id).addEventListener('input', function () {
        clearFieldError(id);
    });
});

// ---- Initialize ----

loadAllMarks();
