// ================= AUTH CHECK =================
async function checkAuth() {
  const loggedIn = localStorage.getItem("loggedIn");
  const navLogin = document.getElementById("nav-login");
  const navLogout = document.getElementById("nav-logout");

  if (!loggedIn) {
    // User is NOT logged in
    if (navLogin) navLogin.style.display = "inline-block";
    if (navLogout) navLogout.style.display = "none";
    
    // Redirect to auth page if on a protected page
    if (window.location.pathname !== "/auth.html" && window.location.pathname !== "/index.html" && window.location.pathname !== "/") {
      window.location.href = "auth.html";
    }
  } else {
    // User is logged in - verify token is still valid
    try {
      const token = localStorage.getItem("authToken");
      if (token) {
        const API_BASE = localStorage.getItem('backendBase') || 'http://localhost:1134';
        const res = await fetch(`${API_BASE}/api/auth/validate`, {
          headers: { "Authorization": "Basic " + token }
        });
        
        if (!res.ok) {
          // Token is invalid, clear storage and redirect
          localStorage.removeItem("loggedIn");
          localStorage.removeItem("user");
          localStorage.removeItem("authToken");
          window.location.href = "auth.html";
          return;
        }
      }
    } catch (err) {
      console.error("Auth validation failed:", err);
    }

    const user = JSON.parse(localStorage.getItem("user"));
    if (user && document.getElementById("welcomeUser")) {
      document.getElementById("welcomeUser").textContent = `Welcome, ${user.name || user.username}`;

      // ✅ Only show Add Train form if admin
      if (user.role === "admin" && document.getElementById("train-form-container")) {
        document.getElementById("train-form-container").style.display = "block";
      }

      // Show admin panel link for admins
      const adminLink = document.getElementById("admin-link");
      if (adminLink) {
        adminLink.style.display = user.role === "admin" ? "inline-block" : "none";
      }
    }

    if (navLogin) navLogin.style.display = "none";
    if (navLogout) navLogout.style.display = "inline-block";
  }
}

document.addEventListener("DOMContentLoaded", checkAuth);

// ================= API Helper =================
const API_BASE = localStorage.getItem('backendBase') || 'http://localhost:1134';
function apiHeaders(extra = {}) {
  const h = { "Content-Type": "application/json", ...extra };
  const token = localStorage.getItem("authToken");
  if (token) h["Authorization"] = "Basic " + token;
  return h;
}
async function apiFetch(url, opts = {}) {
  try {
    const headers = apiHeaders(opts.headers || {});
    const config = { ...opts, headers };
    const res = await fetch(`${API_BASE}${url}`, config);
    
    // Log request details for debugging
    console.log(`ℹ️ API Request: ${config.method || 'GET'} ${API_BASE}${url}`);
    
    // Check if response indicates authentication failure
    if (res.status === 401 || res.status === 403) {
      console.warn('❌ Authentication failed, redirecting to login');
      // Clear auth and redirect to login
      localStorage.removeItem("loggedIn");
      localStorage.removeItem("user");
      localStorage.removeItem("authToken");
      window.location.href = "auth.html";
      throw new Error("Authentication required");
    }
    
    if (!res.ok) {
      const errorText = await res.text();
      console.error(`❌ API Error ${res.status}: ${errorText}`);
      throw new Error(`HTTP ${res.status}: ${errorText}`);
    }
    
    console.log(`✅ API Success: ${res.status}`);
    return res;
  } catch (error) {
    console.error("❌ API request failed:", error);
    throw error;
  }
}

// ================= API ENDPOINTS =================
// Use relative URLs so it works regardless of server port
const TRAIN_API = "/api/trains";
const PASSENGER_API = "/api/passengers";
const BOOKING_API = "/api/bookings";
const WAITLIST_API = "/api/waitinglist";

// ================= TRAINS =================
async function fetchTrains() {
  try {
    const res = await apiFetch(TRAIN_API);
    const trains = await res.json();

    // Train table (if exists)
    const tbody = document.querySelector("#train-list tbody");
    if (tbody) {
      tbody.innerHTML = "";
      trains.forEach(train => {
        const row = document.createElement("tr");
        row.innerHTML = `
          <td>${train.id}</td>
          <td>${train.name}</td>
          <td>${train.source}</td>
          <td>${train.destination}</td>
          <td>${train.seatsAvailable}</td>
          <td>
            <button onclick="bookTrain(${train.id})">🎟️ Book</button>
          </td>
        `;
        tbody.appendChild(row);
      });
    }

    // Train dropdown (if exists)
    const trainSelect = document.getElementById("trainSelect");
    if (trainSelect) {
      trainSelect.innerHTML = "<option value=''>Select Train</option>";
      trains.forEach(train => {
        trainSelect.innerHTML += `<option value="${train.id}">${train.name} (${train.source} → ${train.destination})</option>`;
      });
    }
  } catch (err) {
    console.error("Error fetching trains:", err);
  }
}

// Add train (only admin)
const trainForm = document.getElementById("train-form");
if (trainForm) {
  trainForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    
    const name = document.getElementById("name")?.value?.trim();
    const source = document.getElementById("source")?.value?.trim();
    const destination = document.getElementById("destination")?.value?.trim();
    const seats = document.getElementById("seats")?.value;
    
    console.log('ℹ️ Train form data:', { name, source, destination, seats });
    
    if (!name || !source || !destination || !seats) {
      alert('Please fill in all fields');
      return;
    }
    
    const train = {
      name: name,
      source: source,
      destination: destination,
      seatsAvailable: parseInt(seats)
    };

    try {
      console.log('ℹ️ Submitting train:', train);
      // Use admin endpoint for train addition
      const res = await apiFetch('/api/admin/trains', {
        method: "POST",
        body: JSON.stringify(train)
      });
      
      if (!res.ok) {
        const errorText = await res.text();
        throw new Error(errorText);
      }
      
      const result = await res.json();
      console.log('✅ Train added successfully:', result);
      alert(`Train "${result.name}" added successfully!`);
      
      fetchTrains();
      e.target.reset();
    } catch (err) {
      console.error('❌ Error adding train:', err);
      alert('Failed to add train: ' + err.message);
    }
  });
}

// ================= PASSENGERS =================
async function fetchPassengers() {
  try {
    const res = await apiFetch(PASSENGER_API);
    const passengers = await res.json();

    // Passenger dropdown (if exists)
    const passengerSelect = document.getElementById("passengerSelect");
    if (passengerSelect) {
      passengerSelect.innerHTML = "<option value=''>Select Passenger</option>";
      passengers.forEach(p => {
        passengerSelect.innerHTML += `<option value="${p.id}">${p.name} (${p.age}, ${p.gender})</option>`;
      });
    }

    // Passenger table (if exists)
    const tbody = document.querySelector("#passenger-list tbody");
    if (tbody) {
      tbody.innerHTML = "";
      passengers.forEach(p => {
        const row = document.createElement("tr");
        row.innerHTML = `
          <td>${p.id}</td>
          <td>${p.name}</td>
          <td>${p.age}</td>
          <td>${p.gender}</td>
        `;
        tbody.appendChild(row);
      });
    }
  } catch (err) {
    console.error("Error fetching passengers:", err);
  }
}

// Add passenger
const passengerForm = document.getElementById("passenger-form");
if (passengerForm) {
  passengerForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    
    const name = document.getElementById("pname")?.value?.trim();
    const age = document.getElementById("page")?.value;
    const gender = document.getElementById("pgender")?.value;
    
    if (!name || !age || !gender) {
      alert('Please fill in all passenger details');
      return;
    }
    
    const passenger = {
      name: name,
      age: parseInt(age),
      gender: gender
    };

    try {
      console.log('ℹ️ Adding passenger:', passenger);
      const res = await apiFetch(PASSENGER_API, {
        method: "POST",
        body: JSON.stringify(passenger)
      });
      
      if (!res.ok) {
        const errorText = await res.text();
        throw new Error(errorText);
      }
      
      const result = await res.json();
      console.log('✅ Passenger added:', result);
      alert(`Passenger "${result.name}" added successfully!`);
      
      fetchPassengers();
      e.target.reset();
    } catch (err) {
      console.error('❌ Error adding passenger:', err);
      alert('Failed to add passenger: ' + err.message);
    }
  });
}

// ================= BOOKINGS =================
async function fetchBookings() {
  try {
    const res = await apiFetch(BOOKING_API);
    if (!res.ok) {
      if (res.status === 500) {
        throw new Error('Server error - please try again later');
      }
      throw new Error(`HTTP ${res.status}: ${res.statusText}`);
    }
    const bookings = await res.json();
    const tbody = document.querySelector("#booking-list tbody");
    if (!tbody) return;

    tbody.innerHTML = "";
    
    if (bookings.length === 0) {
      tbody.innerHTML = '<tr><td colspan="5">No bookings found</td></tr>';
      return;
    }
    
    bookings.forEach(b => {
      const row = document.createElement('tr');
      row.innerHTML = `
        <td>${b.id}</td>
        <td>${b.passenger?.name || 'N/A'}</td>
        <td>${b.train?.name || 'N/A'} (${b.train?.source || ''} → ${b.train?.destination || ''})</td>
        <td><span class="status-${b.status?.toLowerCase()}">${b.status}</span></td>
        <td>
          ${b.status !== 'CANCELLED' ? `<button onclick="cancelBooking(${b.id})">❌ Cancel</button>` : 'Cancelled'}
        </td>`;
      tbody.appendChild(row);
    });
  } catch (err) {
    console.error("Error fetching bookings:", err);
    const tbody = document.querySelector("#booking-list tbody");
    if (tbody) {
      tbody.innerHTML = '<tr><td colspan="5">Failed to load bookings: ' + err.message + '</td></tr>';
    }
  }
}

// Book ticket via form
const bookingForm = document.getElementById("booking-form");
if (bookingForm) {
  bookingForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    
    const passengerId = document.getElementById("passengerSelect").value;
    const trainId = document.getElementById("trainSelect").value;
    
    if (!passengerId || !trainId) {
      alert('Please select both passenger and train');
      return;
    }
    
    const booking = {
      passengerId: parseInt(passengerId),
      trainId: parseInt(trainId)
    };

    try {
      const res = await apiFetch(BOOKING_API, {
        method: "POST",
        body: JSON.stringify(booking)
      });
      
      if (!res.ok) {
        const errorText = await res.text();
        throw new Error(errorText || `HTTP ${res.status}`);
      }
      
      const result = await res.json();
      alert(`Booking successful! Status: ${result.status}`);
      
      // Refresh all relevant data
      await Promise.all([
        fetchBookings(),
        fetchTrains(),
        fetchWaitingList()
      ]);
      
      e.target.reset();
    } catch (err) {
      console.error("Error booking ticket:", err);
      alert('Booking failed: ' + err.message);
    }
  });
}

// Book ticket directly from train table
async function bookTrain(trainId) {
  const passengerSelect = document.getElementById("passengerSelect");
  if (!passengerSelect) {
    alert("Please go to the booking page to book a ticket!");
    return;
  }
  
  const passengerId = passengerSelect.value;
  if (!passengerId) {
    alert("Please select a passenger first!");
    return;
  }
  
  try {
    const res = await apiFetch(BOOKING_API, {
      method: "POST",
      body: JSON.stringify({ 
        trainId: parseInt(trainId), 
        passengerId: parseInt(passengerId) 
      })
    });
    
    if (!res.ok) {
      const errorText = await res.text();
      throw new Error(errorText || `HTTP ${res.status}`);
    }
    
    const result = await res.json();
    alert(`Booking successful! Status: ${result.status}`);
    
    // Refresh data
    await Promise.all([
      fetchBookings(),
      fetchTrains(),
      fetchWaitingList()
    ]);
  } catch (err) {
    console.error("Error booking train:", err);
    alert('Booking failed: ' + err.message);
  }
}

// Cancel booking
async function cancelBooking(id) {
  if (!confirm('Are you sure you want to cancel this booking?')) {
    return;
  }
  
  try {
    const res = await apiFetch(`${BOOKING_API}/${id}`, { method: "DELETE" });
    
    if (!res.ok) {
      const errorText = await res.text();
      throw new Error(errorText || `HTTP ${res.status}`);
    }
    
    alert('Booking cancelled successfully!');
    
    // Refresh data
    await Promise.all([
      fetchBookings(),
      fetchTrains(),
      fetchWaitingList()
    ]);
  } catch (err) {
    console.error("Error canceling booking:", err);
    alert('Cancellation failed: ' + err.message);
  }
}

// ================= WAITING LIST =================
async function fetchWaitingList() {
  try {
    const res = await apiFetch(WAITLIST_API);
    const list = await res.json();

    const tbody = document.getElementById("waiting-list-body");
    if (!tbody) return;

    tbody.innerHTML = "";

    if (list.length === 0) {
      tbody.innerHTML = `<tr><td colspan="3">✅ No one is in the waiting list</td></tr>`;
    } else {
      list.forEach(w => {
        const row = document.createElement("tr");
        row.innerHTML = `
          <td>${w.id}</td>
          <td>${w.passenger.name}</td>
          <td>${w.train.name}</td>
          <td>${w.status}</td>
        `;
        tbody.appendChild(row);
      });
    }
  } catch (err) {
    console.error("Error fetching waiting list:", err);
  }
}

// ================= LOGOUT =================
async function logout() {
  try {
    const API_BASE = localStorage.getItem('backendBase') || 'http://localhost:1134';
    const token = localStorage.getItem("authToken");
    
    if (token && API_BASE) {
      // Call logout endpoint to invalidate session
      try {
        await fetch(`${API_BASE}/api/users/logout`, {
          method: "POST",
          headers: { "Authorization": "Basic " + token }
        });
      } catch (err) {
        console.warn("Logout request failed:", err);
        // Continue with local cleanup even if server request fails
      }
    }
  } catch (err) {
    console.error("Logout request failed:", err);
  } finally {
    // Clear local storage regardless of server response
    localStorage.removeItem("loggedIn");
    localStorage.removeItem("user");
    localStorage.removeItem("authToken");
    localStorage.removeItem("backendBase");
    
    // Redirect to auth page
    window.location.href = "auth.html";
  }
}

// ================= INIT =================
if (document.querySelector("#train-list tbody") || document.getElementById("trainSelect")) {
  fetchTrains();
}
if (document.querySelector("#passenger-list tbody") || document.getElementById("passengerSelect")) {
  fetchPassengers();
}
if (document.querySelector("#booking-list tbody")) {
  fetchBookings();
}
if (document.getElementById("waiting-list-body")) {
  fetchWaitingList();
}
