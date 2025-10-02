// ================== SWITCH FORMS ==================
function showLogin() {
  document.getElementById("registerForm").style.display = "none";
  document.getElementById("loginForm").style.display = "block";
}

function showRegister() {
  document.getElementById("loginForm").style.display = "none";
  document.getElementById("registerForm").style.display = "block";
}

// ================== HANDLE REGISTRATION ==================
const registerForm = document.getElementById("registerForm");
if (registerForm) {
  registerForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const name = document.getElementById("name").value.trim();
    const email = document.getElementById("email").value.trim();
    const password = document.getElementById("password").value;
    const role = document.getElementById("role").value;

    // Determine backend base (helps when serving HTML via Live Server on port 5500)
    let API_BASE = localStorage.getItem('backendBase') || '';
    if (!API_BASE && (location.port === '5500' || location.hostname === '127.0.0.1' && location.port)) {
      // Default to common Spring Boot ports if not configured. You can change this.
      API_BASE = 'http://localhost:1134';
    }

    try {
      const response = await fetch(`${API_BASE}/api/users/register`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ name, email, password, role })
      });

      let data = null;
      try { data = await response.json(); } catch (_) { /* ignore non-JSON */ }

      if (response.ok) {
        alert("✅ Registration successful! Please login.");
        showLogin();
      } else {
        const msg = (data && (data.message || data.error)) || `HTTP ${response.status}`;
        alert("❌ Registration failed: " + msg);
      }
    } catch (err) {
      console.error(err);
      alert("Error during registration.");
    }
  });
}

// ================== HANDLE LOGIN ==================
const loginForm = document.getElementById("loginForm");
if (loginForm) {
  loginForm.addEventListener("submit", async (e) => {
    e.preventDefault();

    const username = loginForm.querySelector("input[name='username']").value.trim();
    const password = loginForm.querySelector("input[name='password']").value;

    // ✅ create BasicAuth token
    const basicAuthToken = btoa(username + ":" + password);

    let API_BASE = localStorage.getItem('backendBase') || '';
    if (!API_BASE && (location.port === '5500' || (location.hostname === '127.0.0.1' && location.port))) {
      API_BASE = 'http://localhost:1134';
    }

    try {
      // Authenticate and get user info
      const res = await fetch(`${API_BASE}/api/auth/me`, {
        headers: {
          "Authorization": "Basic " + basicAuthToken,
          "Content-Type": "application/json"
        }
      });

      if (res.ok) {
        const data = await res.json();
        if (data.success && data.user) {
          // ✅ save BasicAuth token + user info for later use
          localStorage.setItem("authToken", basicAuthToken);
          localStorage.setItem("loggedIn", "true");
          
          // Store complete user info including role
          const userInfo = {
            id: data.user.id,
            username: data.user.email,
            name: data.user.name,
            email: data.user.email,
            role: data.user.role === "ROLE_ADMIN" ? "admin" : "user"
          };
          localStorage.setItem("user", JSON.stringify(userInfo));

          // Store backend base for future requests
          localStorage.setItem('backendBase', API_BASE);

          window.location.href = "index.html"; // go to dashboard
        } else {
          document.getElementById("loginMessage").textContent = "❌ Authentication failed.";
        }
      } else {
        document.getElementById("loginMessage").textContent = "❌ Invalid username or password.";
      }
    } catch (err) {
      console.error("Login error:", err);
      document.getElementById("loginMessage").textContent = "⚠️ Login request failed.";
    }
  });
}
