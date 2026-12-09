function openModal(id) {
  const el = document.getElementById(id);
  if (el) el.classList.add('open');
}

function closeModal(id) {
  const el = document.getElementById(id);
  if (el) el.classList.remove('open');
}

function showToast(message, type = 'success') {
  let toast = document.getElementById('appToast');
  if (!toast) {
    toast = document.createElement('div');
    toast.id = 'appToast';
    document.body.appendChild(toast);
  }
  toast.className = 'toast show ' + type;
  toast.textContent = message;
  setTimeout(() => {
    toast.className = 'toast';
  }, 3500);
}

async function apiRequest(url, method, bodyObj) {
  const headers = { 'Content-Type': 'application/json' };
  if (method && method.toUpperCase() !== 'GET') {
    const sidebar = document.querySelector('.sidebar');
    const csrfToken = sidebar ? sidebar.dataset.csrfToken : '';
    const csrfHeader = sidebar && sidebar.dataset.csrfHeader ? sidebar.dataset.csrfHeader : 'X-CSRF-TOKEN';
    if (csrfToken) {
      headers[csrfHeader] = csrfToken;
    }
  }
  const opts = {
    method: method,
    credentials: 'same-origin',
    headers: headers
  };
  if (bodyObj !== undefined && bodyObj !== null) {
    opts.body = JSON.stringify(bodyObj);
  }
  const resp = await fetch(url, opts);
  if (!resp.ok) {
    let detail = 'Request failed (HTTP ' + resp.status + ')';
    try {
      const errJson = await resp.json();
      if (errJson.detail) detail = errJson.detail;
      if (errJson.errors) {
        detail += ': ' + Object.values(errJson.errors).join(', ');
      }
    } catch (_) {}
    throw new Error(detail);
  }
  if (resp.status === 204) return null;
  const text = await resp.text();
  return text ? JSON.parse(text) : null;
}

async function confirmAndDelete(url, label) {
  if (!confirm('Delete this ' + label + '?')) return;
  try {
    await apiRequest(url, 'DELETE');
    showToast(label + ' deleted successfully!');
    setTimeout(() => window.location.reload(), 500);
  } catch (err) {
    showToast(err.message, 'error');
  }
}

function refreshCurrentPage() {
  const filterForm = document.querySelector('.filter-form');
  if (filterForm) {
    filterForm.submit();
  } else {
    window.location.reload();
  }
}

function openChangePasswordModal() {
  const modal = document.getElementById('changePasswordModal');
  if (modal && modal.parentElement !== document.body) {
    document.body.appendChild(modal);
  }
  const form = document.getElementById('changePasswordForm');
  if (form) form.reset();
  openModal('changePasswordModal');
}

async function submitChangePassword(e) {
  e.preventDefault();
  const currentPassword = document.getElementById('cpCurrent').value;
  const newPassword = document.getElementById('cpNew').value;
  const confirmPassword = document.getElementById('cpConfirm').value;

  if (newPassword !== confirmPassword) {
    showToast('New passwords do not match.', 'error');
    return;
  }

  try {
    await apiRequest('/api/auth/password', 'PUT', {
      currentPassword: currentPassword,
      newPassword: newPassword
    });
    closeModal('changePasswordModal');
    showToast('Password updated successfully!');
  } catch (err) {
    showToast(err.message, 'error');
  }
}
