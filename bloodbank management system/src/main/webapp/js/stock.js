/**
 * stock.js — Blood Stock page
 */

document.addEventListener('DOMContentLoaded', loadStock);

async function loadStock() {
  const grid = document.getElementById('stockGrid');
  grid.innerHTML = '<div class="spinner"></div>';

  try {
    const stock = await api('/stock');
    if (!stock.length) {
      grid.innerHTML = '<div class="empty-state"><div class="empty-icon">🏦</div><h3>No stock data</h3></div>';
      return;
    }

    grid.innerHTML = stock.map(s => {
      const cls   = s.unitsAvailable >= 15 ? 'high' : s.unitsAvailable >= 6 ? 'medium' : 'low';
      const label = s.unitsAvailable >= 15 ? '✅ Sufficient'
                  : s.unitsAvailable >= 6  ? '⚠️ Moderate'  : '🚨 Critical';
      const color = s.unitsAvailable >= 15 ? 'var(--accent-green)'
                  : s.unitsAvailable >= 6  ? 'var(--accent-gold)' : 'var(--accent-red)';
      const pct   = Math.min(Math.round((s.unitsAvailable / 50) * 100), 100);

      return `
        <div class="card" style="text-align:center; position:relative;">
          <div style="font-size:42px; font-weight:800; color:${color}; margin-bottom:4px;">
            ${s.bloodGroupName}
          </div>
          <div style="font-size:48px; font-weight:900; color:var(--text-primary); line-height:1;">
            ${s.unitsAvailable}
          </div>
          <div style="font-size:13px; color:var(--text-muted); margin:4px 0 16px;">units available</div>
          <div style="margin-bottom:16px;">
            <span style="font-size:12px; font-weight:600; color:${color}; background:${color}20; padding:3px 12px; border-radius:20px; border:1px solid ${color}40;">
              ${label}
            </span>
          </div>
          <div class="progress-bar" style="margin-bottom:18px;">
            <div class="progress-fill ${cls}" style="width:${Math.max(pct,2)}%"></div>
          </div>
          <button class="btn btn-secondary" style="width:100%;" onclick="openUpdateModal(${s.id},'${s.bloodGroupName}',${s.unitsAvailable})">
            ✏️ Update Units
          </button>
        </div>`;
    }).join('');
  } catch (err) {
    showToast('Failed to load stock: ' + err.message, 'error');
  }
}

function openUpdateModal(id, groupName, currentUnits) {
  document.getElementById('stockId').value          = id;
  document.getElementById('stockModalGroup').textContent = groupName;
  document.getElementById('stockUnits').value       = currentUnits;
  openModal('stockModal');
}

async function saveStock() {
  const id    = document.getElementById('stockId').value;
  const units = parseInt(document.getElementById('stockUnits').value);
  if (isNaN(units) || units < 0) {
    showToast('Please enter a valid unit count.', 'error');
    return;
  }
  try {
    await api(`/stock?id=${id}`, 'PUT', { unitsAvailable: units });
    showToast('Stock updated successfully!', 'success');
    closeModal('stockModal');
    loadStock();
  } catch (err) {
    showToast('Update failed: ' + err.message, 'error');
  }
}
