# Simply Rugby

Simply Rugby helps a club organise squads, record match results and track player development. A coach can assess 11 skills, then a player can review the scores on three radar charts.

**Java 17 · Spring Boot · MyBatis-Plus · MySQL 8.0 · JavaScript · Chart.js**

![Simply Rugby home page showing the Match Day banner and the latest club news](screenshots/home.webp)

## One club, two views of the same team

Avery Green, the membership assistant, can see all four teams and assign coaches. Theo Brooks coaches Birmingham Lions. When he opens **Teams**, he sees the Lions and controls for managing the squad.

| Membership assistant · Four teams | Coach · Birmingham Lions |
| --- | --- |
| [![Avery’s team list shows all four clubs, assigned coaches and squad sizes](screenshots/team-management.webp)](screenshots/team-management.webp) | [![Theo’s team list shows Birmingham Lions with three members](screenshots/coach-teams.webp)](screenshots/coach-teams.webp) |

Select either screenshot to see the full-size view.

## How a player assessment works

**1. Record the assessment.** The coach rates each skill from 0 to 5 and can add a comment. In this example, Robin Shaw scores 5 for the standard pass, 4 for the spin pass and 3 for the pop pass. The coach suggests releasing the ball earlier in traffic.

![Coach editing three passing scores and adding feedback in the skill assessment form](screenshots/skill-assessment.webp)

**2. Review the scores.** Robin’s profile groups the 11 ratings into passing, tackling and kicking. On the home page, visitors can switch between these categories on individual player cards. The example below shows passing scores for three other players.

![Passing charts for Ella Young, Zoe Reid and Leo Parks](screenshots/player-skills.webp)

<details>
<summary>See how a coach adds a player to the squad</summary>

Riley Moss starts without a team. In **Teams**, open the add-player dialog for Birmingham Lions, select Riley and choose **Add Selected**.

![Riley Moss available for selection in the Add Players to Team dialog](screenshots/add-players.webp)

</details>

## Match reports and club news

The schedule assistant and chairman can manage matches. Each report includes a venue, kick-off time, final score and notes for each half. For example, Birmingham Lions led Canal Rovers 14–0 at half-time and won 21–14. The match editor and the public report both display the zero.

![Six home and away fixtures with kick-off times and venues](screenshots/matches.webp)

<details>
<summary>Explore the membership assistant’s dashboard</summary>

### Member directory

Search the 21 demo members by name and open a member’s details.

![Member directory with a search box, role labels and links to membership details](screenshots/members.webp)

### Banners

The banner list shows the order of the three slides on the home page.

![The Match Day, Train Together and Our Club banners in display order](screenshots/banners.webp)

### Announcements

The latest announcement reports the Lions’ 21–14 home win. The same news appears below the home page banner.

![Five club notices with publication times and editing controls](screenshots/announcements.webp)

</details>

## Local demo

The demo contains 21 fictional members, including 13 players. All names and contact details in the screenshots are sample data. The six accounts below share a password generated during the first import.

| Username | Role | What to try |
| --- | --- | --- |
| `demoplayer` | Player Member | Open Robin Shaw’s profile and inspect all three skill charts. |
| `democoach` | Coach | Open Birmingham Lions and review Robin’s ratings or add Riley Moss. |
| `demoadmin` | Membership Assistant | Look up a member, assign a coach or manage home page content. |
| `demoschedule` | Schedule Assistant | Inspect the Lions’ 21–14 win over Canal Rovers. The half-time score was 14–0. |
| `demochair` | Chairman | Find the 12–12 draw between Canal Rovers and Hilltop Falcons. |
| `demomember` | Non-player Member | View and edit Jamie Vale’s profile. |

### 1. Prepare MySQL

The steps below use Windows PowerShell, JDK 17, MySQL 8.0 and MySQL Workbench. The backend includes the Maven Wrapper. The frontend uses static HTML and JavaScript and loads third-party dependencies over the internet.

In a fresh Workbench connection, run each complete script in order.

1. [Create the schema](database/schema.sql) in a separate database named `simply_rugby_demo`.
2. [Load the demo data](database/demo-data.sql). Save the **local_demo_password** from the **CREATED** result privately. If any application table has data, the installer skips the import. A second run will not show the password again.
3. [Verify the initial data](database/verify.sql) before making changes. Expect **PASS** with 22 checks and zero failures.

See the [database guide](database/README.md) for the required privileges and import behaviour.

### 2. Start the Spring Boot API

Run the following from the repository root. Use the credentials of a MySQL account with access to the demo database. The application login uses the separate password generated in step 1.

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/simply_rugby_demo?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai"
$env:DB_USERNAME = Read-Host "MySQL username"
$securePassword = Read-Host "MySQL password" -AsSecureString
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", $securePassword).Password

$keyBytes = New-Object byte[] 64
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
try {
    $rng.GetBytes($keyBytes)
    $env:JWT_SECRET = [Convert]::ToBase64String($keyBytes)
} finally {
    $rng.Dispose()
}

Set-Location .\backend
.\mvnw.cmd spring-boot:run
```

Keep this terminal open. The frontend expects the API at `http://localhost:9000`. Generating a new signing key invalidates tokens from earlier sessions. Sign in again after changing the key.

### 3. Open the frontend

Open the `frontend` directory in WebStorm and use **Open in Browser** on `index.html` to serve it over HTTP. Open a private browser window if you have previously run another copy of the site. Sign in as `demoplayer` and check that Robin Shaw appears as a Centre for Birmingham Lions under coach Theo Brooks.

## Implementation and checks

| Area | Implementation |
| --- | --- |
| Backend | Java 17, Spring Boot, MyBatis-Plus and JWT authentication |
| Frontend | HTML, Tailwind CSS, JavaScript, jQuery, SweetAlert2 and Chart.js |
| Database | MySQL 8.0 with 12 tables and 13 role-to-menu mappings |
| Demo assets | 21 monogram avatars, four team badges and three banners in `frontend/assets/demo/` |

Run the four JWT unit tests from the `backend` directory in a separate PowerShell window. They use temporary keys and do not require a database.

```powershell
.\mvnw.cmd "-Dtest=JwtUtilTest" test
```

For a cross-role check, sign in as `democoach`, change Robin’s Standard Pass rating from 5 to 4 and save. Sign in as `demoplayer` and check the Passing Skills chart. Restore the rating to 5 as the coach when finished.

**Local use only.** The application retains a legacy salted MD5 password format. Before a public deployment, migrate password storage, review staff registration and check server-side permissions for each operation. Keep database exports, generated passwords and signing keys out of Git.
