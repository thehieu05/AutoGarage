/*
 * Widget chatbot "Tro ly AutoGarage" - goi servlet /chatbot (Gemini AI + du lieu gara).
 * Lich su hoi thoai luu trong sessionStorage de giu khi chuyen trang.
 */
(function () {
    'use strict';
    var root = document.getElementById('agChat');
    if (!root) return;

    var endpoint = root.dataset.endpoint;
    var storeKey = 'agChatHistory:' + (root.dataset.user || 'guest');
    var panel = root.querySelector('.ag-chat-panel');
    var toggle = root.querySelector('.ag-chat-toggle');
    var closeBtn = root.querySelector('.ag-chat-close');
    var resetBtn = root.querySelector('.ag-chat-reset');
    var body = root.querySelector('.ag-chat-body');
    var form = root.querySelector('.ag-chat-form');
    var input = form.querySelector('textarea');
    var sendBtn = form.querySelector('button[type="submit"]');
    var chips = root.querySelector('.ag-chat-chips');
    var badge = root.querySelector('.ag-chat-mode');
    var busy = false;
    var ctx = endpoint.replace(/\/chatbot$/, '');

    var history = [];
    try { history = JSON.parse(sessionStorage.getItem(storeKey)) || []; } catch (e) { history = []; }

    function save() {
        try { sessionStorage.setItem(storeKey, JSON.stringify(history.slice(-30))); } catch (e) { /* ignore */ }
    }

    function escapeHtml(s) {
        return s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;')
                .replace(/"/g, '&quot;').replace(/'/g, '&#39;');
    }

    /* Markdown toi gian: **dam**, *nghieng*, dong bat dau bang "-" hoac "*" thanh danh sach. */
    function render(text) {
        var lines = escapeHtml(text).split(/\r?\n/);
        var html = '', inList = false;
        lines.forEach(function (raw) {
            var line = raw.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
                          .replace(/(^|[^*])\*(?!\s)([^*]+?)\*(?!\*)/g, '$1<em>$2</em>');
            var m = line.match(/^\s*(?:[-•]|\*(?!\*)|\d+\.)\s+(.*)$/);
            if (m) {
                if (!inList) { html += '<ul>'; inList = true; }
                html += '<li>' + m[1] + '</li>';
            } else {
                if (inList) { html += '</ul>'; inList = false; }
                if (line.trim()) html += '<p>' + line + '</p>';
            }
        });
        if (inList) html += '</ul>';
        return html;
    }

    /* Nut "Dat lich goi nay ngay": mo trang dat lich, chon san dich vu va dien san trieu chung. */
    function addActions(row, actions, note) {
        if (!actions || !actions.length) return;
        var box = document.createElement('div');
        box.className = 'ag-actions';
        actions.forEach(function (a) {
            var link = document.createElement('a');
            link.className = 'ag-action';
            link.href = ctx + '/customer/booking?serviceId=' + encodeURIComponent(a.id)
                + (note ? '&notes=' + encodeURIComponent(note) : '');
            link.innerHTML = '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" '
                + 'stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="4" width="18" height="18" rx="2"/>'
                + '<path d="M16 2v4M8 2v4M3 10h18"/></svg><span>Đặt lịch: ' + escapeHtml(a.name) + '</span>';
            box.appendChild(link);
        });
        row.querySelector('.ag-bubble').appendChild(box);
        body.scrollTop = body.scrollHeight;
    }

    function addBubble(role, text, animate) {
        var row = document.createElement('div');
        row.className = 'ag-msg ag-msg-' + (role === 'user' ? 'user' : 'bot') + (animate ? ' ag-msg-in' : '');
        var bubble = document.createElement('div');
        bubble.className = 'ag-bubble';
        bubble.innerHTML = role === 'user' ? '<p>' + escapeHtml(text) + '</p>' : render(text);
        row.appendChild(bubble);
        body.appendChild(row);
        body.scrollTop = body.scrollHeight;
        return row;
    }

    function showTyping() {
        var row = document.createElement('div');
        row.className = 'ag-msg ag-msg-bot ag-typing-row';
        row.innerHTML = '<div class="ag-bubble ag-typing"><span></span><span></span><span></span></div>';
        body.appendChild(row);
        body.scrollTop = body.scrollHeight;
        return row;
    }

    function renderAll() {
        body.querySelectorAll('.ag-msg:not(.ag-welcome)').forEach(function (n) { n.remove(); });
        history.forEach(function (h) {
            var row = addBubble(h.role, h.text, false);
            if (h.actions) addActions(row, h.actions, h.note);
        });
        chips.hidden = history.length > 0;
    }

    function open() {
        root.classList.add('is-open');
        panel.setAttribute('aria-hidden', 'false');
        toggle.setAttribute('aria-expanded', 'true');
        setTimeout(function () { input.focus(); }, 150);
        body.scrollTop = body.scrollHeight;
        try { sessionStorage.setItem('agChatOpen', '1'); } catch (e) { /* ignore */ }
    }

    function close() {
        root.classList.remove('is-open');
        panel.setAttribute('aria-hidden', 'true');
        toggle.setAttribute('aria-expanded', 'false');
        try { sessionStorage.removeItem('agChatOpen'); } catch (e) { /* ignore */ }
    }

    function send(text) {
        text = (text || '').trim();
        if (!text || busy) return;
        busy = true;
        sendBtn.disabled = true;
        chips.hidden = true;

        var params = new URLSearchParams();
        history.slice(-10).forEach(function (h) {
            params.append('role', h.role);
            params.append('text', h.text);
        });
        params.append('message', text);

        history.push({ role: 'user', text: text });
        save();
        addBubble('user', text, true);
        input.value = '';
        autoSize();
        var typing = showTyping();

        fetch(endpoint, {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
            body: params.toString(),
            credentials: 'same-origin'
        }).then(function (r) {
            if (!r.ok) throw new Error('HTTP ' + r.status);
            return r.json();
        }).then(function (data) {
            typing.remove();
            var reply = data.reply || 'Xin lỗi, em chưa trả lời được câu này.';
            var actions = data.actions || [];
            history.push({ role: 'model', text: reply, actions: actions, note: text });
            save();
            addActions(addBubble('model', reply, true), actions, text);
        }).catch(function () {
            typing.remove();
            addBubble('model', 'Mất kết nối tới máy chủ 😥 Anh/chị thử lại sau ít giây hoặc gọi **0901 000 001** nhé.', true);
        }).finally(function () {
            busy = false;
            sendBtn.disabled = false;
            input.focus();
        });
    }

    function autoSize() {
        input.style.height = 'auto';
        input.style.height = Math.min(input.scrollHeight, 110) + 'px';
    }

    toggle.addEventListener('click', function () {
        root.classList.contains('is-open') ? close() : open();
    });
    closeBtn.addEventListener('click', close);
    resetBtn.addEventListener('click', function () {
        history = [];
        save();
        renderAll();
        input.focus();
    });
    document.addEventListener('keydown', function (e) {
        if (e.key === 'Escape' && root.classList.contains('is-open')) close();
    });
    form.addEventListener('submit', function (e) {
        e.preventDefault();
        send(input.value);
    });
    input.addEventListener('keydown', function (e) {
        if (e.key === 'Enter' && !e.shiftKey && !e.isComposing) {
            e.preventDefault();
            send(input.value);
        }
    });
    input.addEventListener('input', autoSize);
    chips.addEventListener('click', function (e) {
        var b = e.target.closest('button[data-q]');
        if (b) send(b.dataset.q);
    });

    fetch(endpoint, { credentials: 'same-origin' })
        .then(function (r) { return r.json(); })
        .then(function (d) {
            badge.textContent = d.ai ? 'Gemini AI • Trực tuyến' : 'Trực tuyến';
        })
        .catch(function () { /* giu nhan mac dinh */ });

    renderAll();
    try { if (sessionStorage.getItem('agChatOpen')) open(); } catch (e) { /* ignore */ }
})();
