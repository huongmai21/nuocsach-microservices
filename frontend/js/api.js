// ======== api.js – Tiện ích dùng chung cho toàn Frontend ========
const API = {
  base: '/api',
  token: () => localStorage.getItem('token'),
  user:  () => JSON.parse(localStorage.getItem('user') || 'null'),

  headers() {
    const h = { 'Content-Type': 'application/json' };
    if (this.token()) h['Authorization'] = `Bearer ${this.token()}`;
    return h;
  },

  async request(method, url, body) {
    const opts = { method, headers: this.headers() };
    if (body) opts.body = JSON.stringify(body);
    try {
      const res  = await fetch(this.base + url, opts);
      if (res.status === 401) { localStorage.clear(); location.href = '/index.html'; return null; }
      const data = await res.json().catch(() => ({}));
      return { ok: res.ok, status: res.status, data };
    } catch (e) {
      toast('Lỗi kết nối server', 'danger');
      return null;
    }
  },

  get:    (url)       => API.request('GET',    url),
  post:   (url, body) => API.request('POST',   url, body),
  put:    (url, body) => API.request('PUT',    url, body),
  patch:  (url, body) => API.request('PATCH',  url, body),
  del:    (url)       => API.request('DELETE', url),

  fmt: {
    money: n => new Intl.NumberFormat('vi-VN',{style:'currency',currency:'VND'}).format(n||0),
    num:   n => new Intl.NumberFormat('vi-VN').format(n||0),
    date:  s => s ? new Date(s).toLocaleDateString('vi-VN') : '--',
  }
};

// ── Auth guard ──
function requireAuth() {
  if (!API.token()) { location.href = '/index.html'; return false; }
  return true;
}

// ── Toast notification ──
function toast(msg, type='success') {
  const bg = {success:'#155724',danger:'#721C24',warning:'#664d03',info:'#0a5f78'};
  const ico = {success:'✅',danger:'❌',warning:'⚠️',info:'ℹ️'};
  const el = Object.assign(document.createElement('div'), {
    innerHTML: `<span>${ico[type]||'ℹ️'}</span><span>${msg}</span>`
  });
  Object.assign(el.style, {
    position:'fixed',bottom:'22px',right:'22px',zIndex:'9999',
    background:bg[type]||bg.info,color:'#fff',padding:'13px 18px',
    borderRadius:'10px',fontSize:'13.5px',fontWeight:'600',
    boxShadow:'0 4px 20px rgba(0,0,0,.2)',display:'flex',alignItems:'center',
    gap:'8px',maxWidth:'340px',animation:'slideIn .25s ease'
  });
  if (!document.getElementById('_toast-style')) {
    const s = document.createElement('style');
    s.id = '_toast-style';
    s.textContent = '@keyframes slideIn{from{transform:translateX(110%);opacity:0}to{transform:translateX(0);opacity:1}}';
    document.head.appendChild(s);
  }
  document.body.appendChild(el);
  setTimeout(() => el.remove(), 3200);
}

// ── Modal helpers ──
const showModal = id => document.getElementById(id).classList.add('show');
const hideModal = id => document.getElementById(id).classList.remove('show');

// ── Render sidebar user info ──
function renderSidebarUser() {
  const u = API.user();
  if (!u) return;
  const el1 = document.getElementById('sb-name');
  const el2 = document.getElementById('sb-role');
  const el3 = document.getElementById('sb-avatar');
  const roles = { ADMIN:'Quản trị viên', QUAN_LY:'Quản lý', NHAN_VIEN:'Nhân viên' };
  if (el1) el1.textContent = u.fullName || u.username;
  if (el2) el2.textContent = roles[u.role] || u.role;
  if (el3) el3.textContent = (u.fullName || u.username).charAt(0).toUpperCase();
}

// ── Role-based visibility ──
function applyRoleVisibility() {
  const u = API.user();
  if (!u) return;
  document.querySelectorAll('[data-role]').forEach(el => {
    const allowed = el.dataset.role.split(',');
    if (!allowed.includes(u.role)) el.style.display = 'none';
  });
}

// ── Logout ──
function logout() { localStorage.clear(); location.href = '/index.html'; }

// ── Load sidebar partial ──
async function loadSidebar(activePage) {
  const r = await fetch('/pages/sidebar.html');
  document.getElementById('sidebar-container').innerHTML = await r.text();
  document.querySelector(`[data-page="${activePage}"]`)?.classList.add('active');
  renderSidebarUser();
  applyRoleVisibility();
}
