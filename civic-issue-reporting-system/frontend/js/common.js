/* ==========================================================================
   CivicConnect — Shared API Client, App Shell & Reusable UI Components
   ========================================================================== */

const APP_NAME = 'CivicConnect';

const STATUS = {
  PENDING:      { label: 'Pending',      icon: 'hourglass-split' },
  UNDER_REVIEW: { label: 'Under Review', icon: 'search' },
  IN_PROGRESS:  { label: 'In Progress',  icon: 'gear' },
  RESOLVED:     { label: 'Resolved',     icon: 'check-circle-fill' },
  REJECTED:     { label: 'Rejected',     icon: 'x-circle-fill' }
};

const CATEGORY = {
  POTHOLE:        { label: 'Potholes & Damaged Roads',   icon: 'cone-striped' },
  GARBAGE:        { label: 'Garbage Overflow',           icon: 'trash3' },
  WATER_LEAKAGE:  { label: 'Water Leakage',              icon: 'droplet-half' },
  DRAINAGE:       { label: 'Blocked Drainage',           icon: 'water' },
  STREETLIGHT:    { label: 'Damaged Streetlight',        icon: 'lightbulb' },
  SANITATION:     { label: 'Public Sanitation',          icon: 'bucket' },
  INFRASTRUCTURE: { label: 'Broken Public Infrastructure', icon: 'bricks' },
  OTHER:          { label: 'Other Civic Issue',          icon: 'three-dots' }
};

function esc(s) {
  return String(s ?? '').replace(/[&<>"']/g, c => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  }[c]));
}

function qs(name) { return new URLSearchParams(location.search).get(name); }

function parseDate(d) { return new Date(String(d).substring(0, 23) + 'Z'); }

function fmtDate(d) {
  return d ? parseDate(d).toLocaleString('en-IN', {
    day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit'
  }) : '—';
}

function fmtDay(d) {
  return d ? parseDate(d).toLocaleDateString('en-IN', {
    day: '2-digit', month: 'short', year: 'numeric'
  }) : '—';
}

function debounce(fn, ms = 300) {
  let t;
  return (...a) => { clearTimeout(t); t = setTimeout(() => fn(...a), ms); };
}

/** Same-origin fetch wrapper with JSON/multipart support and structured errors */
async function api(path, { method = 'GET', body, form } = {}) {
  const opts = { method, credentials: 'same-origin', headers: {} };
  if (form) opts.body = form;
  else if (body !== undefined) {
    opts.headers['Content-Type'] = 'application/json';
    opts.body = JSON.stringify(body);
  }
  let res;
  try {
    res = await fetch(path, opts);
  } catch {
    throw Object.assign(new Error('Cannot reach the server. Please verify the backend is running.'), { status: 0 });
  }
  let data = null;
  const text = await res.text();
  if (text) { try { data = JSON.parse(text); } catch { data = null; } }
  if (!res.ok) {
    throw Object.assign(
      new Error((data && data.message) || `Request failed (${res.status})`),
      { status: res.status, errors: (data && data.errors) || {} }
    );
  }
  return data;
}

/** Accessible Toast Notifications */
function toast(msg, type = 'success') {
  let wrap = document.querySelector('.toast-wrap');
  if (!wrap) {
    wrap = document.createElement('div');
    wrap.className = 'toast-wrap';
    wrap.setAttribute('aria-live', 'polite');
    document.body.appendChild(wrap);
  }
  const bg = type === 'danger' ? 'text-bg-danger' : type === 'warning' ? 'text-bg-warning' : 'text-bg-success';
  const icon = type === 'danger' ? 'exclamation-triangle-fill' : type === 'warning' ? 'info-circle-fill' : 'check-circle-fill';
  const el = document.createElement('div');
  el.className = `toast align-items-center ${bg} border-0 show shadow`;
  el.setAttribute('role', 'alert');
  el.innerHTML = `
    <div class="d-flex align-items-center">
      <div class="toast-body d-flex align-items-center gap-2">
        <i class="bi bi-${icon}"></i><span>${esc(msg)}</span>
      </div>
      <button type="button" class="btn-close ${type === 'warning' ? '' : 'btn-close-white'} me-2 m-auto" aria-label="Close"></button>
    </div>`;
  el.querySelector('button').onclick = () => el.remove();
  wrap.appendChild(el);
  setTimeout(() => el.remove(), 4500);
}

/** Reusable Confirmation Modal */
function confirmDialog({ title = 'Confirm Action', message, confirmText = 'Confirm', variant = 'brand' }) {
  return new Promise(resolve => {
    const id = 'cc-confirm-modal';
    document.getElementById(id)?.remove();
    const el = document.createElement('div');
    el.id = id;
    el.className = 'modal fade';
    el.tabIndex = -1;
    el.innerHTML = `
      <div class="modal-dialog modal-dialog-centered">
        <div class="modal-content border-0 shadow-lg" style="border-radius:16px">
          <div class="modal-header border-0 pb-0">
            <h5 class="modal-title fw-bold">${esc(title)}</h5>
            <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
          </div>
          <div class="modal-body text-muted-2 pt-2">${esc(message)}</div>
          <div class="modal-footer border-0 pt-0">
            <button type="button" class="btn btn-outline-navy" data-bs-dismiss="modal">Cancel</button>
            <button type="button" class="btn btn-${variant}" id="cc-confirm-ok">${esc(confirmText)}</button>
          </div>
        </div>
      </div>`;
    document.body.appendChild(el);
    const modal = new bootstrap.Modal(el);
    let settled = false;
    el.querySelector('#cc-confirm-ok').onclick = () => {
      settled = true;
      modal.hide();
      resolve(true);
    };
    el.addEventListener('hidden.bs.modal', () => {
      if (!settled) resolve(false);
      el.remove();
    });
    modal.show();
  });
}

function statusBadge(s) {
  const m = STATUS[s] || { label: s, icon: 'dot' };
  return `<span class="sbadge s-${esc(s)}"><i class="bi bi-${m.icon}" aria-hidden="true"></i>${esc(m.label)}</span>`;
}

function categoryLabel(c) { return (CATEGORY[c] || { label: c }).label; }

function categoryIcon(c) { return (CATEGORY[c] || { icon: 'tag' }).icon; }

function loadingRow(cols) {
  return Array.from({ length: 4 }, () =>
    `<tr>${Array.from({ length: cols }, () =>
      `<td><span class="skeleton" style="width:${55 + Math.floor(Math.random() * 35)}%;height:14px"></span></td>`
    ).join('')}</tr>`
  ).join('');
}

function emptyBlock(icon, text, actionHtml = '') {
  return `<div class="empty"><i class="bi bi-${icon}"></i><div class="fw-600 mb-1">${esc(text)}</div>${actionHtml}</div>`;
}

function bindPasswordToggles(root = document) {
  root.querySelectorAll('[data-pw-toggle]').forEach(btn => {
    btn.addEventListener('click', () => {
      const input = document.getElementById(btn.getAttribute('data-pw-toggle'));
      if (!input) return;
      const show = input.type === 'password';
      input.type = show ? 'text' : 'password';
      btn.innerHTML = `<i class="bi bi-eye${show ? '-slash' : ''}"></i>`;
      btn.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
    });
  });
}

/** Smooth count-up animation using requestAnimationFrame */
function animateCounter(el, target, duration = 600) {
  if (!el) return;
  const end = Number(target) || 0;
  if (end === 0 || window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    el.textContent = end;
    return;
  }
  const start = performance.now();
  const step = now => {
    const t = Math.min(1, (now - start) / duration);
    const eased = 1 - Math.pow(1 - t, 3);
    el.textContent = Math.round(eased * end);
    if (t < 1) requestAnimationFrame(step);
  };
  requestAnimationFrame(step);
}

/** One-time scroll reveal observer */
function initScrollReveals() {
  const els = document.querySelectorAll('.reveal-on-scroll');
  if (!els.length) return;
  if (!('IntersectionObserver' in window) || window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
    els.forEach(el => el.classList.add('is-visible'));
    return;
  }
  const io = new IntersectionObserver(entries => {
    entries.forEach(entry => {
      if (entry.isIntersecting) {
        entry.target.classList.add('is-visible');
        io.unobserve(entry.target);
      }
    });
  }, { threshold: 0.08 });
  els.forEach(el => io.observe(el));
}

/**
 * Auth Guard + Responsive App Shell (Sidebar + Topbar)
 * @param {'CITIZEN'|'ADMIN'} role
 * @param {string} active - active href filename
 */
async function initPage(role, active) {
  let user;
  try {
    user = await api('/api/auth/me');
  } catch (e) {
    if (e.status === 401) {
      const loginTarget = role === 'ADMIN' ? 'admin-login.html' : 'login.html';
      location.href = `${loginTarget}?next=${encodeURIComponent(location.pathname.split('/').pop() + location.search)}`;
      return null;
    }
    document.body.innerHTML = `<div class="empty mt-5"><i class="bi bi-wifi-off"></i>${esc(e.message)}</div>`;
    return null;
  }

  if (user.role !== role) {
    location.href = user.role === 'ADMIN' ? 'admin-dashboard.html' : 'citizen-dashboard.html';
    return null;
  }

  const nav = role === 'ADMIN'
    ? [
        ['admin-dashboard.html', 'speedometer2', 'Dashboard'],
        ['manage-complaints.html', 'card-checklist', 'All Complaints'],
        ['manage-complaints.html?status=PENDING', 'hourglass-split', 'Pending Complaints'],
        ['manage-complaints.html?status=IN_PROGRESS', 'gear', 'In Progress'],
        ['manage-complaints.html?status=RESOLVED', 'check-circle', 'Resolved Complaints'],
        ['admin-analytics.html', 'bar-chart-line', 'Analytics'],
        ['admin-users.html', 'people', 'Manage Users'],
        ['admin-settings.html', 'sliders', 'Settings']
      ]
    : [
        ['citizen-dashboard.html', 'speedometer2', 'Dashboard'],
        ['submit-complaint.html', 'plus-circle', 'Report New Issue'],
        ['my-complaints.html', 'journal-text', 'My Complaints'],
        ['track-complaint.html', 'geo-alt', 'Track Complaint'],
        ['profile.html', 'person-circle', 'My Profile']
      ];

  const currentFull = location.pathname.split('/').pop() + location.search;
  const searchAction = role === 'ADMIN' ? 'manage-complaints.html' : 'track-complaint.html';
  const searchPlaceholder = role === 'ADMIN' ? 'Search complaints by ID or title...' : 'Track by reference ID (e.g. CIVIC-2026-00001)';

  const skylineSvg = `
    <div class="sidebar-skyline" aria-hidden="true">
      <svg viewBox="0 0 240 46" fill="none" xmlns="http://www.w3.org/2000/svg" class="w-100">
        <path d="M0 46V28H14V18H28V46H0ZM32 46V12H48V24H58V46H32ZM64 46V20H84V8H102V46H64ZM108 46V26H126V14H144V46H108ZM150 46V16H170V28H186V46H150ZM192 46V22H214V10H230V46H192Z" fill="rgba(255,255,255,0.22)"/>
        <circle cx="22" cy="38" r="7" fill="#35B96A"/><circle cx="62" cy="39" r="6" fill="#35B96A"/><circle cx="147" cy="38" r="7" fill="#35B96A"/><circle cx="189" cy="39" r="6" fill="#35B96A"/><circle cx="233" cy="38" r="7" fill="#35B96A"/>
      </svg>
    </div>`;

  const wrap = document.createElement('div');
  wrap.innerHTML = `
    <aside id="sidebar" class="anim-sidebar" aria-label="Primary Navigation">
      <a class="logo" href="index.html">
        <span class="mark"><i class="bi bi-buildings"></i></span>
        <span class="logo-text">${APP_NAME}<small>Report &middot; Track &middot; Resolve</small></span>
      </a>
      <div class="role-tag">${role === 'ADMIN' ? 'Administration' : 'Citizen Portal'}</div>
      <nav class="flex-grow-1 overflow-y-auto">
        ${nav.map(n => {
          const isActive = n[0] === active || n[0] === currentFull;
          return `<a class="item ${isActive ? 'active' : ''}" href="${n[0]}" title="${n[2]}"><i class="bi bi-${n[1]}"></i><span class="nav-label">${n[2]}</span></a>`;
        }).join('')}
      </nav>
      <div class="pt-2 border-top border-white border-opacity-10">
        <a class="item" id="logoutBtn" role="button" tabindex="0"><i class="bi bi-box-arrow-left"></i><span class="nav-label">Logout</span></a>
        ${skylineSvg}
      </div>
    </aside>
    <div class="backdrop"></div>
    <div class="main">
      <header class="topbar">
        <div class="d-flex align-items-center gap-2 flex-grow-1">
          <button class="icon-btn d-lg-none" id="navToggle" aria-label="Open navigation"><i class="bi bi-list fs-5"></i></button>
          <button class="icon-btn d-none d-lg-grid" id="collapseToggle" aria-label="Toggle sidebar"><i class="bi bi-layout-sidebar"></i></button>
          <form class="topbar-search d-none d-md-block" id="topbarSearchForm">
            <div class="input-icon-wrap">
              <i class="bi bi-search input-icon"></i>
              <input type="search" class="form-control" id="topbarSearchInput" placeholder="${searchPlaceholder}">
            </div>
          </form>
        </div>
        <div class="d-flex align-items-center gap-2">
          <div class="dropdown">
            <button class="icon-btn" data-bs-toggle="dropdown" aria-label="Notifications" id="notifBtn">
              <i class="bi bi-bell"></i><span class="notif-dot d-none" id="notifDot"></span>
            </button>
            <div class="dropdown-menu dropdown-menu-end shadow border-0 p-0" style="width:300px;border-radius:12px" id="notifMenu">
              <div class="px-3 py-2 border-bottom fw-bold small">Recent Activity</div>
              <div class="p-3 text-muted-2 small text-center">Loading…</div>
            </div>
          </div>
          <div class="dropdown">
            <button class="btn btn-light border-0 d-flex align-items-center gap-2 py-1 px-2" data-bs-toggle="dropdown" aria-expanded="false">
              <div class="avatar">${esc(user.name.trim().charAt(0).toUpperCase())}</div>
              <div class="text-start d-none d-sm-block lh-sm">
                <div class="fw-bold small">${esc(user.name)}</div>
                <small class="text-muted-2" style="font-size:.72rem">${role === 'ADMIN' ? 'Administrator' : 'Citizen'}</small>
              </div>
              <i class="bi bi-chevron-down small text-muted-2"></i>
            </button>
            <ul class="dropdown-menu dropdown-menu-end shadow border-0" style="border-radius:12px">
              <li><a class="dropdown-item" href="${role === 'ADMIN' ? 'admin-settings.html' : 'profile.html'}"><i class="bi bi-person me-2"></i>${role === 'ADMIN' ? 'Settings &amp; Profile' : 'My Profile'}</a></li>
              <li><a class="dropdown-item" href="index.html"><i class="bi bi-house me-2"></i>Public Home</a></li>
              <li><hr class="dropdown-divider"></li>
              <li><button class="dropdown-item text-danger" id="topLogoutBtn"><i class="bi bi-box-arrow-left me-2"></i>Logout</button></li>
            </ul>
          </div>
        </div>
      </header>
      <main class="content"></main>
    </div>`;

  const page = document.getElementById('page');
  document.body.prepend(...wrap.childNodes);
  document.querySelector('.content').appendChild(page);
  page.classList.remove('d-none');
  page.classList.add('anim-fade-in');
  initScrollReveals();

  if (localStorage.getItem('cc_sidebar_collapsed') === '1') {
    document.body.classList.add('sidebar-collapsed');
  }
  document.getElementById('navToggle').onclick = () => document.body.classList.toggle('nav-open');
  document.querySelector('.backdrop').onclick = () => document.body.classList.remove('nav-open');
  document.getElementById('collapseToggle').onclick = () => {
    document.body.classList.toggle('sidebar-collapsed');
    localStorage.setItem('cc_sidebar_collapsed', document.body.classList.contains('sidebar-collapsed') ? '1' : '0');
  };

  document.getElementById('topbarSearchForm').onsubmit = e => {
    e.preventDefault();
    const val = document.getElementById('topbarSearchInput').value.trim();
    if (!val) return;
    location.href = role === 'ADMIN'
      ? `${searchAction}?q=${encodeURIComponent(val)}`
      : `${searchAction}?ref=${encodeURIComponent(val)}`;
  };

  const doLogout = async () => {
    try { await api('/api/auth/logout', { method: 'POST' }); } catch {}
    location.href = role === 'ADMIN' ? 'admin-login.html' : 'login.html';
  };
  document.getElementById('logoutBtn').onclick = doLogout;
  document.getElementById('topLogoutBtn').onclick = doLogout;

  // Populate notifications dropdown from real backend events
  (async () => {
    const menu = document.getElementById('notifMenu');
    const dot = document.getElementById('notifDot');
    try {
      if (role === 'ADMIN') {
        const list = await api('/api/admin/complaints?status=PENDING');
        const items = (list || []).slice(0, 5);
        if (items.length) dot.classList.remove('d-none');
        menu.innerHTML = `<div class="px-3 py-2 border-bottom fw-bold small">Pending Complaints</div>` +
          (items.length
            ? items.map(c => `
                <a class="dropdown-item py-2 border-bottom text-wrap" href="admin-complaint.html?id=${c.id}">
                  <div class="d-flex justify-content-between align-items-center">
                    <span class="ref">${esc(c.referenceCode)}</span>
                    ${statusBadge(c.status)}
                  </div>
                  <div class="small text-truncate mt-1">${esc(c.title)}</div>
                </a>`).join('')
            : '<div class="p-3 text-muted-2 small text-center">No pending complaints</div>');
      } else {
        const notifs = await api('/api/complaints/my/notifications');
        const items = (notifs || []).slice(0, 6);
        const readKey = `cc_read_notifs_${user.id}`;
        const getRead = () => new Set(JSON.parse(localStorage.getItem(readKey) || '[]'));

        const renderNotifs = () => {
          const readSet = getRead();
          const unreadCount = items.filter(n => !readSet.has(n.id)).length;
          dot.classList.toggle('d-none', unreadCount === 0);
          if (unreadCount > 0) document.getElementById('notifBtn')?.classList.add('bell-ring');

          const header = `
            <div class="px-3 py-2 border-bottom d-flex justify-content-between align-items-center">
              <span class="fw-bold small">Notifications ${unreadCount ? `<span class="badge bg-primary rounded-pill ms-1">${unreadCount}</span>` : ''}</span>
              ${unreadCount ? '<button type="button" class="btn btn-link btn-sm p-0 text-decoration-none small" id="markReadBtn">Mark all read</button>' : ''}
            </div>`;

          const body = items.length
            ? items.map(n => {
                const isUnread = !readSet.has(n.id);
                const statusLbl = STATUS[n.newStatus]?.label || n.newStatus;
                const msg = n.previousStatus
                  ? `Moved to ${statusLbl}`
                  : 'Complaint submitted successfully';
                return `
                  <a class="dropdown-item py-2 border-bottom text-wrap ${isUnread ? 'bg-light' : ''}" href="complaint-detail.html?id=${n.complaintId}" data-nid="${n.id}">
                    <div class="d-flex justify-content-between align-items-center">
                      <span class="ref">${esc(n.referenceCode)}</span>
                      <small class="text-muted-2" style="font-size:.7rem">${esc(fmtDay(n.updatedAt))}</small>
                    </div>
                    <div class="small fw-600 mt-1">${esc(msg)}</div>
                    ${n.remarks ? `<div class="small text-muted-2 text-truncate">${esc(n.remarks)}</div>` : ''}
                  </a>`;
              }).join('')
            : '<div class="p-3 text-muted-2 small text-center">No notifications yet</div>';

          menu.innerHTML = header + body;

          menu.querySelector('#markReadBtn')?.addEventListener('click', e => {
            e.preventDefault();
            e.stopPropagation();
            localStorage.setItem(readKey, JSON.stringify(items.map(i => i.id)));
            renderNotifs();
          });

          menu.querySelectorAll('[data-nid]').forEach(a => {
            a.addEventListener('click', () => {
              const s = getRead();
              s.add(Number(a.getAttribute('data-nid')));
              localStorage.setItem(readKey, JSON.stringify([...s]));
            });
          });
        };
        renderNotifs();
      }
    } catch {}
  })();

  return user;
}

/** 4-step progress tracker (or 3-step rejected flow) */
function stepper(status) {
  const steps = status === 'REJECTED'
    ? ['PENDING', 'UNDER_REVIEW', 'REJECTED']
    : ['PENDING', 'UNDER_REVIEW', 'IN_PROGRESS', 'RESOLVED'];
  const idx = steps.indexOf(status);
  return '<div class="stepper">' + steps.map((s, i) => {
    let cls = i < idx ? 'done' : i === idx ? (s === 'REJECTED' ? 'rejected' : (s === 'RESOLVED' ? 'done' : 'current')) : '';
    const icon = cls === 'done' ? 'check-lg' : STATUS[s].icon;
    return `<div class="st ${cls}"><div class="dot"><i class="bi bi-${icon}"></i></div>${STATUS[s].label}</div>`;
  }).join('') + '</div>';
}

function timeline(history) {
  if (!history || !history.length) return emptyBlock('clock-history', 'No status updates recorded yet');
  return '<ul class="timeline">' + history.map((h, i) => `
    <li class="${i === history.length - 1 ? 'last' : ''}">
      <div class="d-flex flex-wrap align-items-center gap-2">
        ${statusBadge(h.newStatus)}
        ${h.previousStatus ? `<small class="text-muted-2">from ${esc(STATUS[h.previousStatus]?.label || h.previousStatus)}</small>` : ''}
      </div>
      <div class="when">${esc(fmtDate(h.updatedAt))} &middot; ${h.updatedByRole === 'ADMIN' ? 'Administrator' : 'Citizen'} (${esc(h.updatedBy)})</div>
      ${h.remarks ? `<div class="remark mt-2">${esc(h.remarks)}</div>` : ''}
    </li>`).join('') + '</ul>';
}

function complaintDetailHtml(c, showCitizen = false) {
  const latestRemark = [...(c.history || [])].reverse().find(h => h.updatedByRole === 'ADMIN' && h.remarks);
  return `
  <div class="card-x p-4 mb-3">
    <div class="d-flex flex-wrap justify-content-between gap-2 align-items-start">
      <div>
        <div class="ref mb-1">${esc(c.referenceCode)}</div>
        <h4 class="fw-bold mb-1">${esc(c.title)}</h4>
      </div>
      ${statusBadge(c.status)}
    </div>
    <div class="meta-grid my-3">
      <div><div class="k">Category</div><i class="bi bi-${categoryIcon(c.category)} me-1 text-primary"></i>${esc(c.categoryLabel)}</div>
      <div><div class="k">Location</div><i class="bi bi-geo-alt me-1 text-primary"></i>${esc(c.location)}</div>
      <div><div class="k">Submitted</div>${esc(fmtDate(c.createdAt))}</div>
      <div><div class="k">Last Updated</div>${esc(fmtDate(c.updatedAt))}</div>
      ${showCitizen ? `<div><div class="k">Citizen</div>${esc(c.citizenName)}<br><small class="text-muted-2">${esc(c.citizenEmail)}</small></div>` : ''}
    </div>
    ${stepper(c.status)}
  </div>
  <div class="row g-3">
    <div class="col-lg-7">
      <div class="card-x p-4 mb-3">
        <h6 class="fw-bold mb-2">Issue Description</h6>
        <p class="mb-0 text-muted-2" style="white-space:pre-wrap">${esc(c.description)}</p>
      </div>
      ${c.hasImage ? `
        <div class="card-x p-4 mb-3">
          <h6 class="fw-bold mb-3">Attached Photograph</h6>
          <img class="photo" alt="Complaint photograph" src="/api/complaints/${c.id}/image">
        </div>` : ''}
      ${latestRemark ? `
        <div class="card-x p-4 mb-3">
          <h6 class="fw-bold mb-2"><i class="bi bi-chat-square-text me-2 text-primary"></i>Latest Administrator Remark</h6>
          <div class="remark">${esc(latestRemark.remarks)}</div>
        </div>` : ''}
    </div>
    <div class="col-lg-5">
      <div class="card-x p-4" id="history">
        <h6 class="fw-bold mb-3">Complete Status History</h6>
        ${timeline(c.history)}
      </div>
    </div>
  </div>`;
}
