# Simply Rugby local demo

The demo uses a separate MySQL 8.0 database named `simply_rugby_demo`. It contains 122 synthetic rows across 12 tables. The repository includes 28 original SVG files in `frontend/assets/demo/`. The demo runs locally. It does not require an export of the original members or their credentials.

## Install once

Use a new MySQL Workbench connection with no pending changes. The installer uses database and table creation privileges and a short-lived stored procedure, which requires CREATE ROUTINE, EXECUTE and ALTER ROUTINE. Use an empty demo database. Do not run simultaneous imports.

Open each file through **File → Open SQL Script** and execute the entire file in order.

1. `schema.sql` creates the demo database and any missing tables. Existing tables are preserved. This is a fresh install script and does not migrate an older schema.
2. `demo-data.sql` calls a transaction-based installer. Save the **local_demo_password** from the **CREATED** result privately. All six demo logins use it. The other 15 roster accounts have separate random credentials. If any application table contains rows, the installer reports **SKIPPED** and leaves records unchanged. Running it again cannot recover the password.
3. `verify.sql` runs 22 read-only checks. Expect **PASS**, **22**, **0** and a null mismatch list before editing data. On a mismatch, compare the actual and expected counts shown in the last column. The checks describe the initial fixtures.

The seed uses the existing application's legacy password format for compatibility. Use only on a local development instance. Keep the generated password, JWT secret, credentials and any database exports out of the repository. If an import fails, review the first Workbench error. A failed call can leave the installer routine in the demo database. Inspect it before retrying.

## Connect the backend

Stop the old backend first. In the same PowerShell session with DB_USERNAME, DB_PASSWORD and JWT_SECRET configured, run the following from the repository root. The MySQL account must have access to the demo database.

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/simply_rugby_demo?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai"
Set-Location .\backend
.\mvnw.cmd spring-boot:run
```

Serve `frontend/` through the existing local development server. Open `index.html` in a fresh private window and sign in with a demo username. A successful sign-in as **demoplayer** with Robin Shaw on screen confirms that you are seeing demo records. Verify this before making changes. Each image path is relative to the frontend entry page. The demo images are bundled locally. The site's existing third-party JavaScript and CSS dependencies still need to load.

## Explore the six roles

| Username | Role | First check |
| --- | --- | --- |
| demomember | Non-player Member | Open Jamie Vale's profile. |
| demoschedule | Schedule Assistant | Open Matches and check the 21-14 result. The first half ended 14-0. |
| democoach | Coach | Find Birmingham Lions and open Robin Shaw's skill assessment. |
| demoplayer | Player Member | Check the Centre position, coach Theo Brooks and three skill charts. |
| demochair | Chairman | Open Matches and locate the 12-12 draw. |
| demoadmin | Membership Assistant | Explore Members, Teams, Banners and Announcements. |

The menu fixtures include the six linked menu entries and all thirteen role-to-menu links. The two unused menu entries are omitted. The menu setup describes navigation only.

Four teams each start with three players and one coach. Riley Moss is available for an add-player test. Twelve assessments include eleven ratings each. The six fixtures cover wins, losses, a draw and scoreless halves. Three banners and five announcements populate the home page. All names and contact details are fictional. Optional health and guardian fields are empty.
