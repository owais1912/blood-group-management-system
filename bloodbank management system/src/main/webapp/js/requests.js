/**
 * requests.js — Blood Requests page
 */

let currentFilter = '';

document.addEventListener('DOMContentLoaded', () => {
  populateBloodGroupSelect('reqBloodGroup');
  // Set default date to today
  const d = new Date();
  document.getElementById('reqDate').value = d.toISOString().substring(0, 10);
  loadRequests('');
});

async function loadRequests(status = '') {
  const body = document.getElementById('requestBody');
  body.innerHTML = '<tr><td colspan="9"><div class="spinner"></div></td></tr>';
  currentFilter = status;

  // Update active filter button
  ['All','Pending','Approved','Rejected'].forEach(f => {
    const btn = document.getElementById(`filter${f}`);
    if (btn) btn.classList.toggle('active', f === (status || 'All'));
  });

  try {
    const path = status ? `/requests?status=${status}` : '/requests';
    const reqs = await api(path);
    document.getElementById('reqCount').textContent =
      `${reqs.length} request${reqs.length !== 1 ? 's' : ''}`;

    if (!reqs.length) {
      body.innerHTML = `
        <tr><td colspan="9">
          <div class="empty-state">
            <div class="empty-icon">📋</div>
            <h3>No requests found</h3>
            <p>${status ? `No ${status.toLowerCase()} requests.` : 'No blood requests submitted yet.'}</p>
          </div>
        </td></tr>`;
      return;
    }

    body.innerHTML = reqs.map((r, i) => {
      const badgeCls = r.status === 'Approved' ? 'badge-approved'
                     : r.status === 'Rejected' ? 'badge-rejected' : 'badge-pending';
      const isPending = r.status === 'Pending';
      return `
        <tr>
          <td class="text-muted">${i + 1}</td>
          <td><strong>${escHtml(r.patientName)}</strong></td>
          <td><span class="blood-chip">${r.bloodGroupName}</span></td>
          <td>${r.unitsRequired}</td>
          <td>${escHtml(r.hospitalName)}</td>
          <td class="text-muted">${escHtml(r.contactNumber)}</td>
          <td class="text-muted">${formatDate(r.requestDate)}</td>
          <td><span class="badge ${badgeCls}">${r.status}</span></td>
          <td>
            <div class="td-actions">
              ${isPending ? `
                <button class="btn btn-success btn-sm" onclick="updateStatus(${r.id},'Approved')">✅ Approve</button>
                <button class="btn btn-danger  btn-sm" onclick="updateStatus(${r.id},'Rejected')">❌ Reject</button>
              ` : `<span class="text-muted" style="font-size:12px;">${r.status}</span>`}
            </div>
          </td>
        </tr>`;
    }).join('');
  } catch (err) {
    showToast('Failed to load requests: ' + err.message, 'error');
  }
}

function filterRequests(status) {
  loadRequests(status);
}

async function saveRequest(e) {
  e.preventDefault();
  const body = {
    patientName:   document.getElementById('reqPatient').value,
    bloodGroupId:  parseInt(document.getElementById('reqBloodGroup').value),
    unitsRequired: parseInt(document.getElementById('reqUnits').value),
    hospitalName:  document.getElementById('reqHospital').value,
    contactNumber: document.getElementById('reqContact').value,
    requestDate:   document.getElementById('reqDate').value
  };
  try {
    await api('/requests', 'POST', body);
    showToast('Blood request submitted!', 'success');
    closeModal('requestModal');
    document.getElementById('requestForm').reset();
    document.getElementById('reqDate').value = new Date().toISOString().substring(0, 10);
    loadRequests(currentFilter);
  } catch (err) {
    showToast('Error: ' + err.message, 'error');
  }
}

async function updateStatus(id, status) {
  try {
    await api(`/requests?id=${id}`, 'PUT', { status });
    showToast(`Request ${status.toLowerCase()}!`, status === 'Approved' ? 'success' : 'info');
    loadRequests(currentFilter);
  } catch (err) {
    showToast('Error: ' + err.message, 'error');
  }
}

function escHtml(str) {
  if (!str) return '';
  return str.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
}
