/* ═══════════════════════════════════════════════════════════════════════════
   TraceIQ — trace-form.js
   New analysis form: loading overlay, submit state, pre-fill from query param
   ═══════════════════════════════════════════════════════════════════════════ */

(function () {
    'use strict';

    const form = document.getElementById('analyzeForm');
    const submitBtn = document.getElementById('submitBtn');
    const overlay = document.getElementById('loadingOverlay');
    const btnText = submitBtn ? submitBtn.querySelector('.btn-text') : null;
    const btnLoading = submitBtn ? submitBtn.querySelector('.btn-loading') : null;
    const textarea = document.getElementById('traceData');
    const sessionTypeSelect = document.getElementById('sessionType');

    // ── Pre-fill sessionType from URL query param ────────────────────────────
    const params = new URLSearchParams(window.location.search);
    const preType = params.get('sessionType');
    if (preType && sessionTypeSelect) {
        sessionTypeSelect.value = preType;
    }

    // ── Character count hint ─────────────────────────────────────────────────
    if (textarea) {
        const hint = textarea.nextElementSibling;
        textarea.addEventListener('input', () => {
            const len = textarea.value.length;
            if (hint && hint.classList.contains('form-hint')) {
                hint.textContent = len > 0
                    ? `${len.toLocaleString()} characters · Supports any format`
                    : 'Supports any format: Java/Python/JS stack traces, server logs, JVM dumps, SQL queries, etc.';
            }
        });
    }

    // ── Auto-title from first line of trace ──────────────────────────────────
    const titleInput = document.getElementById('title');
    if (textarea && titleInput) {
        textarea.addEventListener('blur', () => {
            if (titleInput.value.trim() === '' && textarea.value.trim() !== '') {
                const firstLine = textarea.value.trim().split('\n')[0].substring(0, 80);
                titleInput.value = firstLine || '';
            }
        });
    }

    // ── Form submit: show overlay ────────────────────────────────────────────
    if (form) {
        form.addEventListener('submit', (e) => {
            if (!textarea || textarea.value.trim() === '') {
                e.preventDefault();
                textarea.focus();
                textarea.style.borderColor = 'var(--color-error)';
                return;
            }

            if (submitBtn) {
                submitBtn.disabled = true;
                if (btnText) btnText.style.display = 'none';
                if (btnLoading) btnLoading.style.display = 'inline';
            }
            if (overlay) overlay.style.display = 'flex';
        });

        // Reset border on input
        if (textarea) {
            textarea.addEventListener('input', () => {
                textarea.style.borderColor = '';
            });
        }
    }
})();
