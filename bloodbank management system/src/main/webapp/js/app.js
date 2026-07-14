/**
 * app.js — Shared utilities for Blood Bank Management System
 */

const API_BASE = '/bloodbank/api';

/* ---- Blood Groups ----------------------------------------- */
const BLOOD_GROUPS = [
  { id: 1, name: 'A+' }, { id: 2, name: 'A-' },
  { id: 3, name: 'B+' }, { id: 4, name: 'B-' },
  { id: 5, name: 'O+' }, { id: 6, name: 'O-' },
  { id: 7, name: 'AB+' }, { id: 8, name: 'AB-' }
];

function populateBloodGroupSelect(selectId, selectedId = null) {
  const sel = document.getElementById(selectId);
  if (!sel) return;
  sel.innerHTML = '<option value="">Select Blood Group</option>';
  BLOOD_GROUPS.forEach(bg => {
    const opt = document.createElement('option');
    opt.value = bg.id;
    opt.textContent = bg.name;
    if (selectedId && bg.id === parseInt(selectedId)) opt.selected = true;
    sel.appendChild(opt);
  });
}

/* ---- API helper ------------------------------------------- */
async function api(path, method = 'GET', body = null) {
  const opts = {
    method,
    headers: { 'Content-Type': 'application/json' }
  };
  if (body) opts.body = JSON.stringify(body);
  const res = await fetch(API_BASE + path, opts);
  const text = await res.text();
  let json;
  try { json = JSON.parse(text); } catch { json = { raw: text }; }
  if (!res.ok) throw new Error(json.error || 'Request failed');
  return json;
}

/* ---- Toast ------------------------------------------------- */
function showToast(message, type = 'info') {
  const container = document.getElementById('toast-container');
  if (!container) return;
  const icons = { success: '✅', error: '❌', info: 'ℹ️' };
  const toast = document.createElement('div');
  toast.className = `toast ${type}`;
  toast.innerHTML = `<span class="toast-icon">${icons[type]}</span><span>${message}</span>`;
  container.appendChild(toast);
  setTimeout(() => {
    toast.style.animation = 'fadeOut .3s ease forwards';
    setTimeout(() => toast.remove(), 300);
  }, 3500);
}

/* ---- Modal ------------------------------------------------- */
function openModal(id)  {
  const el = document.getElementById(id);
  if (el) el.classList.add('open');
}

function closeModal(id) {
  const el = document.getElementById(id);
  if (el) el.classList.remove('open');
}

/* ---- Format date ------------------------------------------ */
function formatDate(dateStr) {
  if (!dateStr) return '—';
  return new Date(dateStr).toLocaleDateString('en-GB', {
    day: '2-digit', month: 'short', year: 'numeric'
  });
}

/* ---- Active nav item -------------------------------------- */
function setActiveNav() {
  const page = window.location.pathname.split('/').pop();
  document.querySelectorAll('.nav-item').forEach(el => {
    el.classList.toggle('active', el.dataset.page === page || el.getAttribute('href') === page);
  });
}

/* ---- Close modal on overlay click ------------------------- */
document.addEventListener('click', e => {
  if (e.target.classList.contains('modal-overlay')) {
    e.target.classList.remove('open');
  }
});

document.addEventListener('DOMContentLoaded', setActiveNav);
