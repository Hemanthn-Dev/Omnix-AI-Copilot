# Omnix AI Copilot

A Java and Spring Boot AI chat application with a JSP interface, MySQL persistence, and Google Gemini API integration.

## Features

- AI-powered chat responses through the Gemini API
- Conversation/session management and chat history
- Spring Boot backend with JSP, HTML, CSS, and JavaScript
- MySQL persistence through Spring Data JPA
- Maven build and automated tests

## Tech stack

- Java 17
- Spring Boot
- JSP, HTML, CSS, JavaScript
- Spring Data JPA and MySQL
- Google Gemini API
- Maven

## Project structure

The Spring Boot application is in \`ai-copilot/\`.

## Prerequisites

- JDK 17
- MySQL
- A newly generated Google Gemini API key
- Maven (or use the included Maven Wrapper)

## Configuration

The app reads credentials from environment variables. Never commit API keys or database passwords.

Create a MySQL database named \`copilot\` before starting the application.

Required environment variables:

| Variable | Purpose | Example |
| --- | --- | --- |
| \`GEMINI_API_KEY\` | Google Gemini API key | Set your own key locally |
| \`DB_URL\` | JDBC connection URL | \`jdbc:mysql://localhost:3306/copilot\` |
| \`DB_USERNAME\` | MySQL username | \`root\` |
| \`DB_PASSWORD\` | MySQL password | Set your own password |
| \`SERVER_PORT\` | Optional HTTP port | \`8080\` |

### Windows PowerShell example

Run these in the terminal where you will start the app. Replace the placeholders with your own values:

~~~powershell
$env:GEMINI_API_KEY = "YOUR_NEW_GEMINI_API_KEY"
$env:DB_URL = "jdbc:mysql://localhost:3306/copilot"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "YOUR_MYSQL_PASSWORD"
~~~

Do not paste real secrets into README files, source code, screenshots, issues, or commits.

## Run the application

From the repository root:

~~~powershell
cd ai-copilot
.\mvnw.cmd spring-boot:run
~~~

If Maven is installed globally, you can instead run \`mvn spring-boot:run\` from \`ai-copilot/\`.

Open [http://localhost:8080/chat](http://localhost:8080/chat).

## Run tests

From \`ai-copilot/\`:

~~~powershell
.\mvnw.cmd test
~~~

The test configuration uses an in-memory H2 database when the test profile is active.

## Screenshots

![Omnix Chat Interface](https://github.com/user-attachments/assets/9bb4812f-18ab-4834-b68d-5426d69adfde)

![Session Management](https://github.com/user-attachments/assets/8e765c39-1ab2-459e-974d-6c2b1bddddf5)

![Chat History](https://github.com/user-attachments/assets/df3061ae-18de-4f12-9972-e2fafdec2384)

![Auto Rename Feature](https://github.com/user-attachments/assets/358a4e08-c647-4f92-9eb9-6d147c9afcb8)

## Authentication and chat privacy

- Users can create an account at `/register` and sign in at `/login`.
- Passwords are stored as BCrypt hashes, never as plain text.
- Spring Security protects the chat page and API endpoints with a server-side session.
- Every chat session is associated with its owner. Listing, reading, sending messages, renaming, and deleting all verify the authenticated username.
- CSRF protection remains enabled. The JSP sends the CSRF token with state-changing API requests.
- Signing out invalidates the server-side session and removes the session cookie.

### Existing database migration

The `owner_username` column is nullable so an existing database can be upgraded without deleting old conversations. Sessions created before this feature have no owner and therefore do not appear in any account. To assign those legacy sessions to a trusted account after registering it, run this SQL once with the exact username you registered:

~~~sql
UPDATE chat_sessions
SET owner_username = 'your_username'
WHERE owner_username IS NULL;
~~~

Do not run that update on a shared database unless you intend to transfer every unowned legacy session to that account.

## Security limitations

This is still a learning project and is not ready for an internet-facing production deployment. Before public deployment, add operational controls such as HTTPS, secure cookie settings, rate limiting, email/account recovery, abuse monitoring, database backups, and a reviewed deployment configuration. Keep dependencies patched and never expose database or Gemini credentials.

The Gemini API key is sent in the `x-goog-api-key` request header. Do not enable HTTP request/response logging that records authorization or API-key headers.

## Security note

If a credential was ever committed to this public repository, rotate or revoke it immediately. Removing it from the latest version does not remove it from Git history.
