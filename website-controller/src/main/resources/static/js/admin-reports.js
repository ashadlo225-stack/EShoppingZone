/**
 * EShoppingZone - Admin Reports JavaScript Utility
 * Client-side dynamic filtering, searching, date ranges, and CSV/Excel/PDF exports
 */

document.addEventListener('DOMContentLoaded', function () {
    initReportFilters();
});

function initReportFilters() {
    const searchInput = document.getElementById('reportSearchInput');
    const statusSelect = document.getElementById('reportStatusSelect');
    const datePresetSelect = document.getElementById('reportDatePreset');
    const startDateInput = document.getElementById('reportStartDate');
    const endDateInput = document.getElementById('reportEndDate');
    const clearBtn = document.getElementById('reportClearBtn');

    if (searchInput) {
        searchInput.addEventListener('input', applyReportFilters);
    }
    if (statusSelect) {
        statusSelect.addEventListener('change', applyReportFilters);
    }
    if (datePresetSelect) {
        datePresetSelect.addEventListener('change', function () {
            handleDatePresetChange(this.value);
            applyReportFilters();
        });
    }
    if (startDateInput) {
        startDateInput.addEventListener('change', applyReportFilters);
    }
    if (endDateInput) {
        endDateInput.addEventListener('change', applyReportFilters);
    }
    if (clearBtn) {
        clearBtn.addEventListener('click', clearReportFilters);
    }
}

function handleDatePresetChange(preset) {
    const startInput = document.getElementById('reportStartDate');
    const endInput = document.getElementById('reportEndDate');
    if (!startInput || !endInput) return;

    const today = new Date();
    const formatDate = (d) => d.toISOString().split('T')[0];

    if (preset === 'today') {
        startInput.value = formatDate(today);
        endInput.value = formatDate(today);
    } else if (preset === 'week') {
        const weekAgo = new Date();
        weekAgo.setDate(today.getDate() - 7);
        startInput.value = formatDate(weekAgo);
        endInput.value = formatDate(today);
    } else if (preset === 'month') {
        const firstDayOfMonth = new Date(today.getFullYear(), today.getMonth(), 1);
        startInput.value = formatDate(firstDayOfMonth);
        endInput.value = formatDate(today);
    } else if (preset === 'last_month') {
        const firstDayLastMonth = new Date(today.getFullYear(), today.getMonth() - 1, 1);
        const lastDayLastMonth = new Date(today.getFullYear(), today.getMonth(), 0);
        startInput.value = formatDate(firstDayLastMonth);
        endInput.value = formatDate(lastDayLastMonth);
    } else if (preset === 'all') {
        startInput.value = '';
        endInput.value = '';
    }
}

function applyReportFilters() {
    const searchVal = (document.getElementById('reportSearchInput')?.value || '').toLowerCase().trim();
    const statusVal = (document.getElementById('reportStatusSelect')?.value || '').toLowerCase().trim();
    const startDateVal = document.getElementById('reportStartDate')?.value || '';
    const endDateVal = document.getElementById('reportEndDate')?.value || '';

    const table = document.getElementById('reportDataTable');
    if (!table) return;

    const tbody = table.querySelector('tbody');
    if (!tbody) return;

    const rows = tbody.querySelectorAll('tr[data-report-row]');
    const emptyRow = document.getElementById('reportEmptyStateRow');
    let visibleCount = 0;

    rows.forEach(row => {
        const text = row.innerText.toLowerCase();
        const rowStatus = (row.getAttribute('data-status') || '').toLowerCase();
        const rowDate = row.getAttribute('data-date') || '';

        let matchSearch = !searchVal || text.includes(searchVal);
        let matchStatus = !statusVal || statusVal === 'all' || rowStatus.includes(statusVal);
        let matchDate = true;

        if (rowDate) {
            if (startDateVal && rowDate < startDateVal) matchDate = false;
            if (endDateVal && rowDate > endDateVal) matchDate = false;
        }

        if (matchSearch && matchStatus && matchDate) {
            row.style.display = '';
            visibleCount++;
        } else {
            row.style.display = 'none';
        }
    });

    if (emptyRow) {
        emptyRow.style.display = visibleCount === 0 ? '' : 'none';
    }

    const counterElem = document.getElementById('reportFilteredCount');
    if (counterElem) {
        counterElem.innerText = visibleCount;
    }
}

function clearReportFilters() {
    const searchInput = document.getElementById('reportSearchInput');
    const statusSelect = document.getElementById('reportStatusSelect');
    const datePresetSelect = document.getElementById('reportDatePreset');
    const startDateInput = document.getElementById('reportStartDate');
    const endDateInput = document.getElementById('reportEndDate');

    if (searchInput) searchInput.value = '';
    if (statusSelect) statusSelect.value = 'all';
    if (datePresetSelect) datePresetSelect.value = 'all';
    if (startDateInput) startDateInput.value = '';
    if (endDateInput) endDateInput.value = '';

    applyReportFilters();
}

// ================= EXPORT FUNCTIONS =================

function exportReport(format, baseFilename) {
    const table = document.getElementById('reportDataTable');
    if (!table) {
        alert('No data table found to export.');
        return;
    }

    const dateStamp = new Date().toISOString().slice(0, 10);
    const filename = `${baseFilename}_${dateStamp}`;

    if (format === 'csv') {
        exportTableToCSV(table, `${filename}.csv`);
    } else if (format === 'excel') {
        exportTableToExcel(table, `${filename}.xls`);
    } else if (format === 'pdf') {
        exportReportToPDF();
    }
}

function exportTableToCSV(table, filename) {
    const rows = [];
    
    // Headers
    const headers = [];
    table.querySelectorAll('thead th').forEach(th => {
        // Exclude action columns if any
        if (!th.innerText.toLowerCase().includes('action')) {
            headers.push(`"${th.innerText.replace(/"/g, '""').trim()}"`);
        }
    });
    rows.push(headers.join(','));

    // Data rows (only visible ones)
    table.querySelectorAll('tbody tr[data-report-row]').forEach(tr => {
        if (tr.style.display !== 'none') {
            const rowData = [];
            tr.querySelectorAll('td').forEach((td, idx) => {
                // Exclude action columns
                const headerTh = table.querySelectorAll('thead th')[idx];
                if (headerTh && !headerTh.innerText.toLowerCase().includes('action')) {
                    rowData.push(`"${td.innerText.replace(/"/g, '""').trim()}"`);
                }
            });
            rows.push(rowData.join(','));
        }
    });

    if (rows.length <= 1) {
        alert('No data matches the current filters to export.');
        return;
    }

    const csvContent = 'data:text/csv;charset=utf-8,\uFEFF' + encodeURIComponent(rows.join('\n'));
    const link = document.createElement('a');
    link.setAttribute('href', csvContent);
    link.setAttribute('download', filename);
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
}

function exportTableToExcel(table, filename) {
    let excelContent = '<html xmlns:o="urn:schemas-microsoft-com:office:office" xmlns:x="urn:schemas-microsoft-com:office:excel" xmlns="http://www.w3.org/TR/REC-html40">';
    excelContent += '<head><meta charset="utf-8"><!--[if gte mso 9]><xml><x:ExcelWorkbook><x:ExcelWorksheets><x:ExcelWorksheet><x:Name>Report</x:Name><x:WorksheetOptions><x:DisplayGridlines/></x:WorksheetOptions></x:ExcelWorksheet></x:ExcelWorksheets></x:ExcelWorkbook></xml><![endif]--></head><body>';
    excelContent += '<table border="1">';

    // Headers
    excelContent += '<thead><tr style="background-color: #1e1b4b; color: white; font-weight: bold;">';
    table.querySelectorAll('thead th').forEach(th => {
        if (!th.innerText.toLowerCase().includes('action')) {
            excelContent += `<th>${th.innerText.trim()}</th>`;
        }
    });
    excelContent += '</tr></thead><tbody>';

    // Data rows
    let rowCount = 0;
    table.querySelectorAll('tbody tr[data-report-row]').forEach(tr => {
        if (tr.style.display !== 'none') {
            rowCount++;
            excelContent += '<tr>';
            tr.querySelectorAll('td').forEach((td, idx) => {
                const headerTh = table.querySelectorAll('thead th')[idx];
                if (headerTh && !headerTh.innerText.toLowerCase().includes('action')) {
                    excelContent += `<td>${td.innerText.trim()}</td>`;
                }
            });
            excelContent += '</tr>';
        }
    });

    excelContent += '</tbody></table></body></html>';

    if (rowCount === 0) {
        alert('No data matches the current filters to export.');
        return;
    }

    const blob = new Blob([excelContent], { type: 'application/vnd.ms-excel;charset=utf-8;' });
    const link = document.createElement('a');
    link.href = URL.createObjectURL(blob);
    link.download = filename;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
}

function exportReportToPDF() {
    window.print();
}
