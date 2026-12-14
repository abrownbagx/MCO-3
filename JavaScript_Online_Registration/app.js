const STORAGE_KEY = "onlineRegistrationRecords";
const form = document.getElementById("registrationForm");
const message = document.getElementById("message");
const recordsBody = document.getElementById("recordsBody");
const recordCount = document.getElementById("recordCount");

function getRecords() {
  try { return JSON.parse(localStorage.getItem(STORAGE_KEY)) || []; }
  catch { return []; }
}

function showMessage(text, type) {
  message.textContent = text;
  message.className = `message ${type}`;
}

function makeRegistrationId() {
  const date = new Date();
  const datePart = date.getFullYear().toString() +
    String(date.getMonth() + 1).padStart(2, "0") +
    String(date.getDate()).padStart(2, "0");
  const randomPart = Math.random().toString(36).slice(2, 7).toUpperCase();
  return `REG-${datePart}-${randomPart}`;
}

async function hashPassword(password) {
  if (!window.crypto || !crypto.subtle) {
    throw new Error("Secure password hashing is unavailable. Open this project using localhost (for example, VS Code Live Server).");
  }
  const encoder = new TextEncoder();
  const salt = crypto.getRandomValues(new Uint8Array(16));
  const key = await crypto.subtle.importKey("raw", encoder.encode(password), "PBKDF2", false, ["deriveBits"]);
  const bits = await crypto.subtle.deriveBits(
    { name: "PBKDF2", salt, iterations: 120000, hash: "SHA-256" }, key, 256
  );
  const toBase64 = bytes => btoa(String.fromCharCode(...bytes));
  return { salt: toBase64(salt), passwordHash: toBase64(new Uint8Array(bits)) };
}

function renderRecords() {
  const records = getRecords();
  recordCount.textContent = `${records.length} ${records.length === 1 ? "record" : "records"}`;
  recordsBody.replaceChildren();
  if (!records.length) {
    const row = document.createElement("tr");
    const cell = document.createElement("td");
    cell.colSpan = 6;
    cell.className = "empty";
    cell.textContent = "No registrations yet.";
    row.appendChild(cell);
    recordsBody.appendChild(row);
    return;
  }
  records.slice().reverse().forEach(record => {
    const row = document.createElement("tr");
    [record.registrationId, record.fullName, record.email, record.contact, record.username, record.dateRegistered]
      .forEach(value => {
        const cell = document.createElement("td");
        cell.textContent = value;
        row.appendChild(cell);
      });
    recordsBody.appendChild(row);
  });
}

form.addEventListener("submit", async event => {
  event.preventDefault();
  const fullName = document.getElementById("fullName").value.trim();
  const email = document.getElementById("email").value.trim().toLowerCase();
  const contact = document.getElementById("contact").value.trim();
  const username = document.getElementById("username").value.trim();
  const password = document.getElementById("password").value;

  if (fullName.length < 2) return showMessage("Please enter a valid full name.", "error");
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) return showMessage("Please enter a valid email address.", "error");
  if (!/^\+?[0-9]{10,15}$/.test(contact)) return showMessage("Contact number must contain 10 to 15 digits (an optional + is allowed).", "error");
  if (username.length < 4) return showMessage("Username must be at least 4 characters.", "error");
  if (password.length < 8) return showMessage("Password must be at least 8 characters.", "error");

  const records = getRecords();
  if (records.some(r => r.email.toLowerCase() === email)) return showMessage("That email address is already registered.", "error");
  if (records.some(r => r.username.toLowerCase() === username.toLowerCase())) return showMessage("That username is already taken.", "error");

  try {
    const credentials = await hashPassword(password);
    const record = {
      registrationId: makeRegistrationId(), fullName, email, contact, username,
      salt: credentials.salt, passwordHash: credentials.passwordHash,
      dateRegistered: new Date().toLocaleString()
    };
    records.push(record);
    localStorage.setItem(STORAGE_KEY, JSON.stringify(records));
    form.reset();
    showMessage(`Registration successful! Your ID is ${record.registrationId}.`, "success");
    renderRecords();
  } catch (error) {
    showMessage(error.message || "Unable to save registration.", "error");
  }
});

renderRecords();
