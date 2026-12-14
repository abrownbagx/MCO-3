JAVASCRIPT ONLINE REGISTRATION SYSTEM

FILES
- index.html: registration form and registered-users table
- style.css: page design and responsive layout
- app.js: validation, duplicate checking, registration ID, password hashing, and localStorage

HOW TO RUN
1. Extract the project folder.
2. Open the folder in Visual Studio Code.
3. Run index.html using the Live Server extension.
   Alternatively, run a local server from this folder:
      python -m http.server 5500
   Then visit http://localhost:5500 in your browser.
4. Complete the five fields and click Register Now.

FEATURES
- Full Name, Email Address, Contact Number, Username, Password
- Required-field and format validation
- Prevents duplicate email addresses and usernames
- Generates a registration ID
- Stores records in this browser's localStorage
- Password is stored as a PBKDF2-SHA-256 hash with a random salt, not as plain text

NOTE
This is a learning/demo application. Records are stored locally in the browser and are
not shared with a central server or other devices. Clearing browser storage removes them.
Use localhost (not an insecure remote origin) for Web Crypto password hashing.
