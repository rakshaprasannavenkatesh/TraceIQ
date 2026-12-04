/* ═══════════════════════════════════════════════════════════════════════════
   TraceIQ — trace-view.js
   Result page: copy button, follow-up chat, trace modal, export
   ═══════════════════════════════════════════════════════════════════════════ */

(function () {
    'use strict';

    // sessionId and originalTrace are injected inline by Thymeleaf
    // const sessionId = ...
    // const originalTrace = ...

    // ── Copy result to clipboard ─────────────────────────────────────────────
    const copyBtn = document.getElementById('copyResult');
    const resultEl = document.getElementById('analysisResult');

    if (copyBtn && resultEl) {
        copyBtn.addEventListener('click', async () => {
            try {
                await navigator.clipboard.writeText(resultEl.innerText);
                copyBtn.textContent = '✅ Copied!';
                setTimeout(() => { copyBtn.textContent = '📋 Copy'; }, 2000);
            } catch {
                copyBtn.textContent = '❌ Failed';
                setTimeout(() => { copyBtn.textContent = '📋 Copy'; }, 2000);
            }
        });
    }

    // ── Follow-up chat ───────────────────────────────────────────────────────
    const chatInput = document.getElementById('chatInput');
    const chatSend = document.getElementById('chatSend');
    const chatMessages = document.getElementById('chatMessages');

    function appendMessage(role, content) {
        const div = document.createElement('div');
        div.className = 'chat-message ' + role;

        const roleLbl = document.createElement('div');
        roleLbl.className = 'msg-role';
        roleLbl.textContent = role === 'user' ? 'You' : '🤖 TraceIQ';

        const text = document.createElement('div');
        text.style.whiteSpace = 'pre-line';
        text.textContent = content;

        div.appendChild(roleLbl);
        div.appendChild(text);
        chatMessages.appendChild(div);
        chatMessages.scrollTop = chatMessages.scrollHeight;
    }

    function setLoading(loading) {
        if (chatSend) {
            chatSend.disabled = loading;
            chatSend.textContent = loading ? '…' : 'Send';
        }
        if (chatInput) chatInput.disabled = loading;
    }

    async function sendChat() {
        if (!chatInput || chatInput.value.trim() === '') return;

        const question = chatInput.value.trim();
        chatInput.value = '';
        appendMessage('user', question);
        setLoading(true);

        try {
            const context = (typeof originalTrace !== 'undefined' ? originalTrace : '').substring(0, 2000);
            const resp = await fetch('/api/chat', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ message: question, context })
            });
            const data = await resp.json();
            appendMessage('assistant', data.response || data.error || 'No response.');
        } catch (err) {
            appendMessage('assistant', 'Error: ' + err.message);
        } finally {
            setLoading(false);
        }
    }

    if (chatSend) {
        chatSend.addEventListener('click', sendChat);
    }
    if (chatInput) {
        chatInput.addEventListener('keydown', (e) => {
            if (e.key === 'Enter' && !e.shiftKey) {
                e.preventDefault();
                sendChat();
            }
        });
    }

    // ── Toggle full trace modal ──────────────────────────────────────────────
    const toggleTrace = document.getElementById('toggleTrace');
    const traceModal = document.getElementById('traceModal');
    const closeModal = document.getElementById('closeModal');

    if (toggleTrace && traceModal) {
        toggleTrace.addEventListener('click', () => {
            traceModal.style.display = 'flex';
        });
    }
    if (closeModal && traceModal) {
        closeModal.addEventListener('click', () => {
            traceModal.style.display = 'none';
        });
    }
    if (traceModal) {
        traceModal.addEventListener('click', (e) => {
            if (e.target === traceModal) traceModal.style.display = 'none';
        });
    }

    // ── Export result ────────────────────────────────────────────────────────
    const exportBtn = document.getElementById('exportBtn');
    if (exportBtn && resultEl) {
        exportBtn.addEventListener('click', () => {
            const content = resultEl.innerText;
            const blob = new Blob([content], { type: 'text/plain' });
            const url = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = 'traceiq-analysis-' + (typeof sessionId !== 'undefined' ? sessionId.substring(0, 8) : 'result') + '.txt';
            a.click();
            URL.revokeObjectURL(url);
        });
    }
})();
