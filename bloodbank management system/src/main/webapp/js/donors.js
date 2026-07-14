/**
 * donors.js — Donor management page
 */

let donorToDelete = null;

document.addEventListener('DOMContentLoaded', () => {
  populateBloodGroupSelect('donorBloodGroup');
  loadDonors();
});

async function loadDonors(search = '') {
  const body = document.getElementById('donorBody');
  body.innerHTML = '<tr><td colspan="9"><div class="spinner"></div></td></tr>';

  try {
    const path = search ? `/donors?search=${encodeURIComponent(search)}` : '/donors';
    const donors = await api(path);

    document.getElementById('donorCount').textContent =
      `${donors.length} donor${donors.length !== 1 ? 's' : ''} registered`;

    if (!donors.length) {
      body.innerHTML = `
        <tr><td colspan="9">
          <div class="empty-state">
            <div class="empty-icon">👥</div>
            <h3>No donors found</h3>
            <p>${search ? 'Try a different search term.' : 'Click "Add Donor" to register the first donor.'}</p>
          </div>
        </td></tr>`;
      return;
    }

    body.innerHTML = donors.map((d, i) => `
      <tr>
        <td class="text-muted">${i + 1}</td>
        <td><strong>${escHtml(d.name)}</strong></td>
        <td>${d.age}</td>
        <td>${d.gender}</td>
        <td><span class="blood-chip">${d.bloodGroupName}</span></td>
        <td>${escHtml(d.phone)}</td>
        <td class="text-muted">${escHtml(d.email || '—')}</td>
        <td class="text-muted">${formatDate(d.lastDonationDate)}</td>
        <td>
          <div class="td-actions">
            <button class="btn btn-secondary btn-sm" onclick='openEditDonorModal(${JSON.stringify(d)})'>✏️ Edit</button>
            <button class="btn btn-danger btn-sm" onclick="promptDelete(${d.id})">🗑️</button>
          </div>
        </td>
      </tr>`).join('');
  } catch (err) {
    showToast('Failed to load donors: ' + err.message, 'error');
  }
}

let searchTimer;
function handleSearch(val) {
  clearTimeout(searchTimer);
  searchTimer = setTimeout(() => loadDonors(val.trim()), 350);
}

function openAddDonorModal() {
  document.getElementById('modalTitle').textContent = 'Add New Donor';
  document.getElementById('donorForm').reset();
  document.getElementById('donorId').value = '';
  document.getElementById('saveBtn').textContent = 'Save Donor';
  populateBloodGroupSelect('donorBloodGroup');
  openModal('donorModal');
}

function openEditDonorModal(d) {
  document.getElementById('modalTitle').textContent = 'Edit Donor';
  document.getElementById('donorId').value    = d.id;
  document.getElementById('donorName').value  = d.name;
  document.getElementById('donorAge').value   = d.age;
  document.getElementById('donorGender').value= d.gender;
  document.getElementById('donorPhone').value = d.phone;
  document.getElementById('donorEmail').value = d.email || '';
  document.getElementById('donorAddress').value = d.address || '';
  document.getElementById('donorLastDonation').value =
    d.lastDonationDate ? d.lastDonationDate.substring(0, 10) : '';
  document.getElementById('saveBtn').textContent = 'Update Donor';
  populateBloodGroupSelect('donorBloodGroup', d.bloodGroupId);
  openModal('donorModal');
}

async function saveDonor(e) {
  e.preventDefault();
  const id = document.getElementById('donorId').value;
  const lastDate = document.getElementById('donorLastDonation').value;
  const body = {
    name:           document.getElementById('donorName').value,
    age:            parseInt(document.getElementById('donorAge').value),
    gender:         document.getElementById('donorGender').value,
    bloodGroupId:   parseInt(document.getElementById('donorBloodGroup').value),
    phone:          document.getElementById('donorPhone').value,
    email:          document.getElementById('donorEmail').value,
    address:        document.getElementById('donorAddress').value,
    lastDonationDate: lastDate || null
  };

  try {
    if (id) {
      await api(`/donors?id=${id}`, 'PUT', body);
      showToast('Donor updated successfully!', 'success');
    } else {
      await api('/donors', 'POST', body);
      showToast('Donor added successfully!', 'success');
    }
    closeModal('donorModal');
    loadDonors(document.getElementById('searchInput').value);
  } catch (err) {
    showToast('Error: ' + err.message, 'error');
  }
}

function promptDelete(id) {
  donorToDelete = id;
  openModal('deleteModal');
}

document.getElementById('confirmDeleteBtn').addEventListener('click', async () => {
  if (!donorToDelete) return;
  try {
    await api(`/donors?id=${donorToDelete}`, 'DELETE');
    showToast('Donor deleted.', 'success');
    closeModal('deleteModal');
    loadDonors();
    donorToDelete = null;
  } catch (err) {
    showToast('Delete failed: ' + err.message, 'error');
  }
});

function escHtml(str) {
  if (!str) return '';
  return str.replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;');
}
