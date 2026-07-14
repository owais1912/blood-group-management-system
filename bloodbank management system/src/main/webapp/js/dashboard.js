/**
 * dashboard.js — Dashboard page logic
 */

document.addEventListener('DOMContentLoaded', async () => {

  // Set date
  const dateEl = document.getElementById('currentDate');
  if (dateEl) {
    dateEl.textContent = new Date().toLocaleDateString('en-US', {
      weekday: 'long', year: 'numeric', month: 'long', day: 'numeric'
    });
  }

  await loadDashboard();
});

async function loadDashboard() {
  try {
    const data = await api('/dashboard');

    // Stats
    document.getElementById('statDonors').textContent    = data.totalDonors    ?? 0;
    document.getElementById('statDonations').textContent = data.totalDonations ?? 0;
    document.getElementById('statPending').textContent   = data.pendingRequests ?? 0;

    const totalUnits = (data.stock || []).reduce((sum, s) => sum + s.unitsAvailable, 0);
    document.getElementById('statTotalUnits').textContent = totalUnits;

    // Low stock alert
    if (data.lowStockCount > 0) {
      const banner = document.getElementById('lowStockBanner');
      document.getElementById('lowStockMsg').textContent =
        `⚠️ ${data.lowStockCount} blood group(s) have fewer than 5 units!`;
      banner.style.display = 'flex';
    }

    // Render stock list + chart
    renderStockList(data.stock || []);
    renderChart(data.stock || []);

  } catch (err) {
    showToast('Failed to load dashboard: ' + err.message, 'error');
  }
}

function renderStockList(stock) {
  const container = document.getElementById('stockList');
  if (!stock.length) {
    container.innerHTML = '<div class="empty-state"><p>No stock data available.</p></div>';
    return;
  }

  const maxUnits = Math.max(...stock.map(s => s.unitsAvailable), 1);

  container.innerHTML = stock.map(s => {
    const pct = Math.round((s.unitsAvailable / Math.max(maxUnits, 50)) * 100);
    const cls = s.unitsAvailable >= 15 ? 'high'
              : s.unitsAvailable >= 6  ? 'medium' : 'low';
    return `
      <div class="stock-group">
        <div class="stock-group-header">
          <div class="stock-label">
            <span class="chip">${s.bloodGroupName}</span>
          </div>
          <div class="stock-units">
            <strong>${s.unitsAvailable}</strong> units available
          </div>
        </div>
        <div class="progress-bar">
          <div class="progress-fill ${cls}" style="width:${Math.max(pct,2)}%"></div>
        </div>
      </div>`;
  }).join('');
}

function renderChart(stock) {
  const ctx = document.getElementById('stockChart');
  if (!ctx) return;

  const colors = stock.map(s =>
    s.unitsAvailable >= 15 ? 'rgba(46,204,113,.8)'
    : s.unitsAvailable >= 6 ? 'rgba(244,162,97,.8)'
    : 'rgba(230,57,70,.8)'
  );

  new Chart(ctx, {
    type: 'bar',
    data: {
      labels: stock.map(s => s.bloodGroupName),
      datasets: [{
        label: 'Units Available',
        data: stock.map(s => s.unitsAvailable),
        backgroundColor: colors,
        borderColor: colors.map(c => c.replace('.8', '1')),
        borderWidth: 1,
        borderRadius: 6,
      }]
    },
    options: {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: { display: false },
        tooltip: {
          backgroundColor: '#1a2236',
          borderColor: '#1e2d47',
          borderWidth: 1,
          titleColor: '#f0f4ff',
          bodyColor: '#94a3b8',
        }
      },
      scales: {
        x: {
          ticks: { color: '#94a3b8' },
          grid:  { color: 'rgba(30,45,71,.5)' }
        },
        y: {
          ticks: { color: '#94a3b8', precision: 0 },
          grid:  { color: 'rgba(30,45,71,.5)' },
          beginAtZero: true
        }
      }
    }
  });
}
