import { API_URL } from "./apiConfig";

export async function createParent(parentData) {
  const response = await fetch(`${API_URL}/parent`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    credentials: "include",
    body: JSON.stringify(parentData),
  });

  if (!response.ok) {
    const error = new Error("⚠️ Failed to create account");
    error.status = response.status; // 409 = that email already has an account
    throw error;
  }

  const data = await response.json();
  return data;
}

export async function updateParentAccount(updates) {
  const response = await fetch(`${API_URL}/parent/updateParent`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
    },
    credentials: "include",
    body: JSON.stringify(updates),
  });

  if (!response.ok) {
    const error = new Error("⚠️ Error updating account.");
    error.status = response.status; // 409 = that email already has an account
    throw error;
  }

  const updatedParent = await response.json();
  return updatedParent;
}

export async function updateParentPassword(update) {
  const response = await fetch(`${API_URL}/parent/updatePassword`, {
    method: "PUT",
      headers: {
      "Content-Type": "application/json",
    },
    credentials: "include",
    body: JSON.stringify(update),
  });

    if (!response.ok) {
    throw new Error("⚠️ Error updating account.");
  }

  }

export async function deleteParentAccount() {
  const response = await fetch(`${API_URL}/parent/deleteParent`, {
    method: "DELETE",
    headers: {
      "Content-Type": "application/json",
    },
    credentials: "include",
  });

  if (!response.ok) {
    throw new Error("⚠️ Error deleting account.");
  }

  return true;
}

export async function loginParent(credentials) {
  const response = await fetch(`${API_URL}/parent/login`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
    },
    credentials: "include", //sends the session cookie
    body: JSON.stringify(credentials),
  });

  if (!response.ok) {
    throw new Error("⚠️ Email and/or Password is incorrect.");
  }

  const data = await response.json();
  return data;
}

export async function logoutParent() {
  const response = await fetch(`${API_URL}/parent/logout`, {
    method: "POST",
    credentials: "include",
  });

     if (!response.ok) {
    throw new Error("⚠️ Error logging out.");
  }
}

export async function getParent() {
  const response = await fetch(`${API_URL}/parent/me`, {
    method: "GET",
    credentials: "include",
  });

   if (!response.ok) {
    throw new Error("⚠️ Please login.");
  }

  const data = await response.json();
  return data;

}

// ---------- Parental PIN ----------

// Shared helper: sends the request, and if the server says no, throws an error that
// carries the HTTP status code (403 = wrong, 429 = locked out, 401 = not logged in)
// so the screen can show the right message.
async function pinRequest(path, method, body) {
  const response = await fetch(`${API_URL}/parent/${path}`, {
    method,
    headers: {
      "Content-Type": "application/json",
    },
    credentials: "include", //sends the session cookie
    body: body ? JSON.stringify(body) : undefined,
  });

  if (!response.ok) {
    const error = new Error(`PIN request failed with status ${response.status}`);
    error.status = response.status;
    throw error;
  }

  return response;
}

//asks the server: does this parent have a PIN, and is the dashboard unlocked right now?
export async function getPinStatus() {
  const response = await pinRequest("pin/status", "GET");
  return response.json(); // { hasPin: true/false, unlocked: true/false }
}

export async function setParentPin(pin) {
  await pinRequest("pin", "POST", { pin });
}

export async function verifyParentPin(pin) {
  await pinRequest("pin/verify", "POST", { pin });
}

export async function resetParentPin(password, newPin) {
  await pinRequest("pin/reset", "POST", { password, newPin });
}

export async function lockParentPin() {
  await pinRequest("pin/lock", "POST");
}
