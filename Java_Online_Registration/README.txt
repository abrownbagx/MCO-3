JAVA ONLINE REGISTRATION SYSTEM

REQUIREMENTS
- JDK 8 or newer
- No external libraries are required

HOW TO RUN (Windows)
1. Extract the project folder.
2. Open Command Prompt in this folder.
3. Compile:
      javac OnlineRegistrationSystem.java
4. Run:
      java OnlineRegistrationSystem

HOW TO RUN (macOS/Linux)
Open a terminal in this folder and run the same javac and java commands.

FEATURES
- Java Swing graphical user interface
- Full Name, Email Address, Contact Number, Username, Password
- Input validation and duplicate email/username checks
- Generated registration ID
- Registered users displayed in a table
- Records persist in registrations.txt in the current working directory
- Passwords are stored as PBKDF2WithHmacSHA256 hashes with random salts

NOTE
This is a local educational/demo application. It saves data on the computer running it;
it is not connected to an online server or shared database.
