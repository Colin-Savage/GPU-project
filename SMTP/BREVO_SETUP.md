# Configure Brevo SMTP for Password Reset

This guide configures the backend to send password-reset emails through Brevo. You do not need to run Docker or host your own mail server. Brevo provides the SMTP relay.

## 1. Create and prepare a Brevo account

1. Create or sign in to your account at [Brevo](https://www.brevo.com/).
2. Verify a sender email address in the Brevo account. Follow Brevo's sender verification steps. For production, authenticate your sending domain as Brevo recommends; this improves deliverability and allows you to use an address on your domain.
3. Keep the verified sender address available; you will use it as `MAIL_FROM` below.

Brevo may require additional account or sender verification before it permits sending. Use an address you control, and follow any verification prompts in your Brevo dashboard.

## 2. Create SMTP credentials

1. In the Brevo dashboard, open the SMTP/API or SMTP settings area (the exact menu label can vary as the dashboard changes).
2. Find the SMTP server details and create/generate an **SMTP key** if one is not already available.
3. Record the SMTP login and SMTP key securely.

For SMTP authentication, use the SMTP login and SMTP key—not your Brevo account password and not a Brevo API key. Treat the key as a secret. Do not paste it into source code, commit it, or share it in chat.

Brevo's SMTP relay is commonly `smtp-relay.brevo.com` on port `587` with STARTTLS. Confirm the current relay values and SMTP login shown in your Brevo dashboard before configuring the app. You can also consult [Brevo's SMTP documentation](https://developers.brevo.com/docs/send-an-smtp-email).

## 3. Add SMTP settings to the project

In the repository root, create or edit the `.env` file. Add the following values, replacing the example values with your Brevo SMTP login, SMTP key, and verified sender address:

```properties
MAIL_HOST=smtp-relay.brevo.com
MAIL_PORT=587
MAIL_USERNAME=your-brevo-smtp-login
MAIL_PASSWORD=your-brevo-smtp-key
MAIL_SMTP_AUTH=true
MAIL_SMTP_STARTTLS=true
MAIL_FROM=Golden Goose Support <verified-sender@your-domain.com>
```

If the sender display-name syntax causes an error, use only the verified sender address for `MAIL_FROM`, for example `MAIL_FROM=verified-sender@your-domain.com`.

The Spring Boot configuration in `config/application.properties` reads these values from environment variables, and imports the repository-root `.env` file when present. The project's `.gitignore` already excludes `.env`; keep it local and never commit SMTP credentials.

Do not use the Mailpit settings (`MAIL_HOST=localhost`, port `1025`, SMTP auth disabled) at the same time. These Brevo settings replace them.

## 4. Start and test

1. Save `.env` and restart the Spring Boot backend so it reloads the SMTP settings.
2. In the app, enter the email address of an account that exists in the database and select **Forgot password**.
3. Check that inbox and its spam/junk folder for the six-digit reset code.
4. Enter the code and a new password of at least eight characters on the reset page.
5. Log in using the new password.

The app intentionally responds generically for unknown email addresses to avoid revealing which addresses have accounts. No email will arrive for an address that is not in the database.

## Troubleshooting

- **Password reset is unavailable:** Check the backend terminal output for the SMTP exception. Confirm the host, port, SMTP login, and SMTP key, then restart the backend.
- **Authentication fails:** Make sure `MAIL_USERNAME` is the SMTP login from Brevo and `MAIL_PASSWORD` is the SMTP key, not the account password or API key.
- **Sender rejected:** Verify the sender in Brevo and make `MAIL_FROM` match that verified address. Complete any sender/domain verification Brevo requires.
- **No message appears:** Confirm the recipient email exists in the app database, then check spam/junk and Brevo's email activity/logs.
- **Connection timeout/refused:** Check internet access, firewall, VPN, and whether outbound SMTP on port `587` is allowed by your network.
- **SMTP key was exposed:** Revoke it in Brevo and generate a replacement.