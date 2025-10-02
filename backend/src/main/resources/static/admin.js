// Admin Dashboard JS
const API_BASE = localStorage.getItem('backendBase') || 'http://localhost:1134';
const ADMIN_BASE = `${API_BASE}/api/admin`;

async function fetchJSON(url, opts = {}) {
  const token = localStorage.getItem('authToken');
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers['Authorization'] = 'Basic ' + token;
  const fullUrl = url.startsWith('http') ? url : `${API_BASE}${url}`;
  
  console.log(`ℹ️ Admin API Request: ${opts.method || 'GET'} ${fullUrl}`);
  
  const res = await fetch(fullUrl, {
    headers,
    ...opts,
  });
  
  if (!res.ok) {
    const txt = await res.text();
    console.error(`❌ Admin API Error ${res.status}: ${txt}`);
    throw new Error(txt || `Request failed: ${res.status}`);
  }
  
  try {
    const result = await res.json();
    console.log(`✅ Admin API Success:`, result);
    return result;
  } catch (_) {
    console.log(`✅ Admin API Success (no JSON response)`);
    return null;
  }
}

async function loadStats() {
  try {
    const [trains, users, bookings] = await Promise.all([
      fetchJSON(`${ADMIN_BASE}/trains`),
      fetchJSON(`${ADMIN_BASE}/users`),
      fetchJSON(`${ADMIN_BASE}/bookings`),
    ]);
    document.getElementById('stat-trains').textContent = trains.length;
    document.getElementById('stat-users').textContent = users.length;
    document.getElementById('stat-bookings').textContent = bookings.length;
  } catch (e) {
    console.error('Stats load failed', e);
  }
}

async function loadTrains() {
  try {
    const trains = await fetchJSON(`${ADMIN_BASE}/trains`);
    const tbody = document.getElementById('admin-trains-body');
    tbody.innerHTML = '';
    trains.forEach(t => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>${t.id}</td>
        <td><input data-id="${t.id}" class="t-name" value="${t.name || ''}"/></td>
        <td><input data-id="${t.id}" class="t-source" value="${t.source || ''}"/></td>
        <td><input data-id="${t.id}" class="t-destination" value="${t.destination || ''}"/></td>
        <td><input data-id="${t.id}" class="t-seats" type="number" min="0" value="${t.seatsAvailable}"/></td>
        <td>
          <button onclick="updateTrain(${t.id})">💾 Save</button>
          <button onclick="deleteTrain(${t.id})">🗑️ Delete</button>
        </td>`;
      tbody.appendChild(tr);
    });
  } catch (e) {
    console.error('Trains load failed', e);
  }
}

async function addTrain(e) {
  e.preventDefault();
  
  const name = document.getElementById('t-name').value.trim();
  const source = document.getElementById('t-source').value.trim();
  const destination = document.getElementById('t-destination').value.trim();
  const seats = document.getElementById('t-seats').value;
  
  if (!name || !source || !destination || !seats) {
    alert('Please fill in all fields');
    return;
  }
  
  const body = {
    name: name,
    source: source,
    destination: destination,
    seatsAvailable: parseInt(seats, 10)
  };
  
  try {
    const response = await fetchJSON(`${ADMIN_BASE}/trains`, { 
      method: 'POST', 
      body: JSON.stringify(body) 
    });
    e.target.reset();
    await Promise.all([loadTrains(), loadStats()]);
    alert('Train added successfully!');
  } catch (error) {
    console.error('Add train error:', error);
    alert('Add train failed: ' + error.message);
  }
}

async function updateTrain(id) {
  // Query inputs by data-id directly
  const nameEl = document.querySelector(`.t-name[data-id='${id}']`);
  const sourceEl = document.querySelector(`.t-source[data-id='${id}']`);
  const destinationEl = document.querySelector(`.t-destination[data-id='${id}']`);
  const seatsEl = document.querySelector(`.t-seats[data-id='${id}']`);
  
  if (!nameEl || !sourceEl || !destinationEl || !seatsEl) {
    alert('Error: Could not find train input fields');
    return;
  }
  
  const name = nameEl.value.trim();
  const source = sourceEl.value.trim();
  const destination = destinationEl.value.trim();
  const seatsAvailable = parseInt(seatsEl.value || '0', 10);
  
  if (!name || !source || !destination) {
    alert('Please fill in all fields');
    return;
  }
  
  try {
    await fetchJSON(`${ADMIN_BASE}/trains/${id}`, { 
      method: 'PUT', 
      body: JSON.stringify({ name, source, destination, seatsAvailable })
    });
    await Promise.all([loadTrains(), loadStats()]);
    alert('Train updated successfully!');
  } catch (e) {
    alert('Update failed: ' + e.message);
  }
}

async function deleteTrain(id) {
  if (!confirm('Delete train #' + id + '?')) return;
  try {
    await fetchJSON(`${ADMIN_BASE}/trains/${id}`, { method: 'DELETE' });
    await Promise.all([loadTrains(), loadStats()]);
  } catch (e) {
    alert('Delete failed: ' + e.message);
  }
}

async function loadUsers() {
  try {
    const users = await fetchJSON(`${ADMIN_BASE}/users`);
    const tbody = document.getElementById('admin-users-body');
    tbody.innerHTML = '';
    users.forEach(u => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>${u.id}</td>
        <td>${u.name || ''}</td>
        <td>${u.email}</td>
        <td>${u.role || ''}</td>
        <td><button onclick="deleteUser(${u.id})">🗑️ Delete</button></td>`;
      tbody.appendChild(tr);
    });
  } catch (e) {
    console.error('Users load failed', e);
  }
}

async function deleteUser(id) {
  if (!confirm('Delete user #' + id + '?')) return;
  try {
    await fetchJSON(`${ADMIN_BASE}/users/${id}`, { method: 'DELETE' });
    await loadUsers();
    await loadStats();
  } catch (e) {
    alert('Delete user failed: ' + e.message);
  }
}

async function loadBookings() {
  try {
    const bookings = await fetchJSON(`${ADMIN_BASE}/bookings`);
    const tbody = document.getElementById('admin-bookings-body');
    tbody.innerHTML = '';
    
    if (bookings.length === 0) {
      tbody.innerHTML = '<tr><td colspan="4">No bookings found</td></tr>';
      return;
    }
    
    bookings.forEach(b => {
      const tr = document.createElement('tr');
      tr.innerHTML = `
        <td>${b.id}</td>
        <td>${b.passenger?.name || '-'}</td>
        <td>${b.train?.name || '-'} (${b.train?.source || ''} → ${b.train?.destination || ''})</td>
        <td>${b.status}</td>`;
      tbody.appendChild(tr);
    });
  } catch (e) {
    console.error('Bookings load failed', e);
    const tbody = document.getElementById('admin-bookings-body');
    if (tbody) {
      tbody.innerHTML = '<tr><td colspan="4">Failed to load bookings</td></tr>';
    }
  }
}

function init() {
  const form = document.getElementById('admin-train-form');
  if (form) form.addEventListener('submit', addTrain);
  loadStats();
  loadTrains();
  loadUsers();
  loadBookings();
}

document.addEventListener('DOMContentLoaded', init);
