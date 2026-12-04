/* ═══════════════════════════════════════════════════════════════════════════
   TraceIQ — history.js
   Session history page: live search and type/status filtering
   ═══════════════════════════════════════════════════════════════════════════ */

(function () {
    'use strict';

    const searchInput  = document.getElementById('searchInput');
    const typeFilter   = document.getElementById('typeFilter');
    const statusFilter = document.getElementById('statusFilter');
    const rows         = document.querySelectorAll('.session-row');

    function applyFilters() {
        const query  = searchInput  ? searchInput.value.toLowerCase().trim()  : '';
        const type   = typeFilter   ? typeFilter.value.toUpperCase()           : '';
        const status = statusFilter ? statusFilter.value.toUpperCase()         : '';

        let visible = 0;

        rows.forEach(row => {
            const title  = (row.dataset.title  || '').toLowerCase();
            const rType  = (row.dataset.type   || '').toUpperCase();
            const rStat  = (row.dataset.status || '').toUpperCase();

            const matchSearch = !query  || title.includes(query);
            const matchType   = !type   || rType === type;
            const matchStatus = !status || rStat === status;

            const show = matchSearch && matchType && matchStatus;
            row.style.display = show ? '' : 'none';
            if (show) visible++;
        });

        // Update the count in the footer
        const countEl = document.querySelector('.table-count');
        if (countEl) {
            countEl.textContent = `Showing: ${visible} session(s)`;
        }
    }

    if (searchInput)  searchInput.addEventListener('input',  applyFilters);
    if (typeFilter)   typeFilter.addEventListener('change',  applyFilters);
    if (statusFilter) statusFilter.addEventListener('change', applyFilters);
})();
