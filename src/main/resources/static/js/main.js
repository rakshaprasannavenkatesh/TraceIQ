/* ═══════════════════════════════════════════════════════════════════════════
   TraceIQ — main.js
   Global behaviour: navbar toggle, flash auto-dismiss
   ═══════════════════════════════════════════════════════════════════════════ */

(function () {
    'use strict';

    // ── Navbar mobile toggle ─────────────────────────────────────────────────
    const toggle = document.getElementById('navToggle');
    const nav = document.querySelector('.navbar-nav');

    if (toggle && nav) {
        toggle.addEventListener('click', () => {
            nav.classList.toggle('nav-open');
            const expanded = nav.classList.contains('nav-open');
            toggle.setAttribute('aria-expanded', expanded);
        });

        // Close on outside click
        document.addEventListener('click', (e) => {
            if (!toggle.contains(e.target) && !nav.contains(e.target)) {
                nav.classList.remove('nav-open');
            }
        });
    }

    // ── Active nav link ──────────────────────────────────────────────────────
    const currentPath = window.location.pathname;
    document.querySelectorAll('.nav-link').forEach(link => {
        const href = link.getAttribute('href');
        if (href && (currentPath === href || (href !== '/' && currentPath.startsWith(href)))) {
            link.classList.add('active');
            link.style.color = 'var(--color-primary)';
            link.style.background = 'var(--color-primary-glow)';
        }
    });

    // ── Flash message auto-dismiss ───────────────────────────────────────────
    ['flashMessage', 'flashError'].forEach(id => {
        const el = document.getElementById(id);
        if (el) {
            setTimeout(() => {
                el.style.transition = 'opacity 0.5s ease';
                el.style.opacity = '0';
                setTimeout(() => el.remove(), 500);
            }, 5000);
        }
    });
})();
