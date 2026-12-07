# Local SMTP testing with Mailpit

Mailpit is a local, capture-only SMTP server: the app can send password-reset emails to it, but it does not deliver messages to real inboxes. Use its web inbox to read the verification code.

## Start Mailpit

From the repository root, run:

```powershell
docker compose -f SMTP/docker-compose.yml up -d
```

Open the Mailpit inbox at <http://localhost:8025>. The SMTP listener is at `localhost:1025` and is bound to the local machine only.

## Configure the app

The Spring app reads the repository-root `.env` file via `config/application.properties`. Add these local-only settings to `.env` (create it if needed):

```properties
MAIL_HOST=localhost
MAIL_PORT=1025
MAIL_USERNAME=
MAIL_PASSWORD=
MAIL_SMTP_AUTH=false
MAIL_SMTP_STARTTLS=false
MAIL_FROM=no-reply@goldengoose.local
```

Restart the Spring Boot backend after changing `.env`. Do not commit `.env` or use real SMTP credentials with this local configuration.

## Test password reset

1. Start Mailpit and the backend.
2. In the app, enter an email address belonging to an account in the database and select **Forgot password**.
3. Open <http://localhost:8025>, open the new message, and copy its six-digit code.
4. Enter the code and a new password of at least eight characters on the reset page.
5. Log in using the new password.

Unknown email addresses intentionally receive the same generic response in the UI for account privacy, but no email is generated for them.

## Stop Mailpit

```powershell
docker compose -f SMTP/docker-compose.yml down
```
