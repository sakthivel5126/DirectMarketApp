# Direct Market App

Direct Market is a Java Swing desktop prototype for listing farm produce and placing orders without an intermediary. It uses MySQL for farmer profiles, customer profiles, product listings, and orders.

- **Farmer portal:** Register a demo profile, manage listings, and view orders.
- **Customer portal:** Browse available listings, compare farmer prices, and place demo orders.
- **Admin portal:** View and manage records from the desktop UI.

This is a **local classroom demo, not a production marketplace**. The app uses phone numbers as identifiers, the admin screen is not authenticated, and the legacy forms ask for an Aadhaar-shaped value. Use synthetic demo values only. Do not use real phone numbers, Aadhaar numbers, or addresses, or expose the app or demo database publicly.

## Set up MySQL

Install a JDK (17 or newer), MySQL Server, and [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/). Extract the Connector/J JAR separately; it is not in this repository.

Open the MySQL client as a local MySQL administrator from the project folder, then run the following at the MySQL prompt. Choose a new local password and replace the placeholder. The app account only needs data access, not administrator privileges.

```sql
SOURCE schema.sql;
CREATE USER 'direct_market_app'@'127.0.0.1' IDENTIFIED BY 'REPLACE_WITH_A_STRONG_LOCAL_PASSWORD';
GRANT SELECT, INSERT, UPDATE, DELETE ON direct_market_app.* TO 'direct_market_app'@'127.0.0.1';
```

## Build and run on Windows (PowerShell)

From the project folder:

```powershell
$mysqlJar = Read-Host 'Full path to the extracted Connector/J JAR'
if (-not (Test-Path -LiteralPath $mysqlJar -PathType Leaf)) { throw 'Connector/J JAR not found' }
$secure = Read-Host 'Database password' -AsSecureString
$env:DIRECT_MARKET_DB_PASSWORD = [System.Net.NetworkCredential]::new('', $secure).Password
New-Item -ItemType Directory -Path out -Force | Out-Null
$sources = @(Get-ChildItem -Filter '*.java' -File | ForEach-Object FullName)
javac --release 17 -encoding UTF-8 -d out $sources
if ($LASTEXITCODE -ne 0) { throw 'Compilation failed' }
try {
    java -cp "out;$mysqlJar" Main
} finally {
    Remove-Item Env:DIRECT_MARKET_DB_PASSWORD -ErrorAction SilentlyContinue
}
```

The app defaults to the JDBC URL `jdbc:mysql://127.0.0.1:3306/direct_market_app` and MySQL account `direct_market_app`. To override these defaults, set `DIRECT_MARKET_DB_URL` or `DIRECT_MARKET_DB_USER` in the shell before running. The home screen can open without connecting; profile, listing, order, and admin operations require the configured database.

The product picker uses a built-in placeholder if an image is missing. If desired, add your own local images under `assets/` named `rice.jpg`, `wheat.jpg`, `mustard.jpeg`, and `turmeric.jpg`. This repository does not include images, database records, binaries, or passwords.
