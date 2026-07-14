/**
 * donations.js — Donation records page
 */

document.addEventListener('DOMContentLoaded', async () => {
  populateBloodGroupSelect('donBloodGroup');
  document.getElementById('donDate').value = new Date().toISOString().substring(0, 10);
  await loadDonors();
  await loadDonations();

  // Auto-fill blood group when donor is selected
  document.getElementById('donDonor').addEventListener('change', function () {
    const sel = this.options[this.selectedIndex];
    const bgId = sel.dataset.bgId;
    if (bgId) {
      const bgSelect = document.getElementById('donBloodGroup');
      bgSelect.value = bgId;
    }
  });
});

let donorMap = {};

async function loadDonors() {
  try {
    const donors = await api('/donors');
    const sel = document.getElementById('donDonor');
    sel.innerHTML = '<option value="">Select Donor</option>';
    donors.forEach(d => {
      donorMap[d.id] = d;
      const opt = document.createElement('option');
      opt.value = d.id;
      opt.textContent = `${d.name} (${d.bloodGroupName})`;
      opt.dataset.bgId = d.bloodGroupId;
      sel.appendChild(opt);
    });
  } catch (err) {
    showToast('Could not load donors: ' + err.message, 'error');
  }
}

async function loadDonations() {
  const body = document.getElementById('donationBody');
  body.innerHTML = '<tr><td colspan="6"><div class="spinner"></div></td></tr>';
  try {
    const donations = await api('/donations');
    document.getElementById('donCount').textContent =
      `${donations.length} donation${donations.length !== 1 ? 's' : ''} recorded`;

    if (!donations.length) {
      body.innerHTML = `
        <tr><td colspan="6">
          <div class="empty-state">
            <div class="empty-icon">💉</div>
            <h3>No donations yet</h3>
            <p>Click "Log Donation" to record the first donation.</p>
          </div>
        </td></tr>`;
      return;
    }

    body.innerHTML = donations.map((d, i) => `
      <tr>
        <td class="text-muted">${i + 1}</td>
        <td><strong>${escHtml(d.donorName)}</strong></td>
        <td><span class="blood-chip">${d.bloodGroupName}</span></td>
        <td><span style="font-weight:700; color:var(--accent-red);">${d.unitsDonated}</span></td>
        <td>${formatDate(d.donationDate)}</td>
        <td class="text-muted">${formatDate(d.createdAt)}</td>
      </tr>`).join('');
  } catch (err) {
    showToast('Failed to load donations: ' + err.message, 'error');
  }
}

async function saveDonation(e) {
  e.preventDefault();
  const body = {
    donorId:       parseInt(document.getElementById('donDonor').value),
    bloodGroupId:  parseInt(document.getElementById('donBloodGroup').value),
    unitsDonated:  parseInt(document.getElementById('donUnits').value),
    donationDate:  document.getElementById('donDate').value
  };
  try {
    await api('/donations', 'POST', body);
    showToast('Donation recorded! Stock updated.', 'success');
    closeModal('donationModal');
    document.getElementById('donationForm').reset();
    document.getElementById('donDate').value = new Date().toISOString().substring(0, 10);
    loadDonations();
  } catch (err) {
    showToast('Error: ' + err.message, 'error');
  }
}

function escHtml(str) {
  if (!str) return '';
  return str.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
}
