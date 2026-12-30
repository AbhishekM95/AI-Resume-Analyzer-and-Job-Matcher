const loginForm = document.getElementById("loginForm");

loginForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const email = document.getElementById("email").value;
    const password = document.getElementById("password").value;

    const loginBtn = document.querySelector(".login-btn");

    loginBtn.disabled = true;
    loginBtn.textContent = "Signing in...";

    try {

        const response = await fetch("/api/auth/login", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                email: email,
                password: password
            })
        });

        const data = await response.json();

        if (response.ok) {

            // Save login information
            localStorage.setItem("token", data.token);
            localStorage.setItem("userId", data.id);
            localStorage.setItem("userName", data.name);
            localStorage.setItem("userEmail", data.email);

            alert("Login successful! Welcome, " + data.name);

            // Redirect to dashboard
            window.location.href = "dashboard.html";

        } else {

            alert(data.message || data.error || "Invalid email or password");

        }

    } catch (error) {

        console.error("Login error:", error);
        alert("Cannot connect to backend. Make sure Spring Boot is running.");

    } finally {

        loginBtn.disabled = false;
        loginBtn.textContent = "Sign In";

    }

});