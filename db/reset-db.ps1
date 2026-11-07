# reset-db.ps1
# Drops the local database and rebuilds it from schema.sql and testdata.sql.
# WARNING: All data in the database is lost.
#
# Connection data (database name, user, password) is read from
# src/main/resources/application-local.properties, so it only has to be
# maintained in one place.
#
# Usage (from the project root folder):
#   powershell -ExecutionPolicy Bypass -File .\db\reset-db.ps1

# ====================================================================
# 1. Helper for the error case
# ====================================================================

# Print a message, remove the password from the environment, stop.
function Stop-WithError($message) {
    Write-Host "ERROR: $message" -ForegroundColor Red
    Remove-Item Env:PGPASSWORD -ErrorAction SilentlyContinue
    exit 1
}

# ====================================================================
# 2. Read connection data from application-local.properties
# ====================================================================

# $PSScriptRoot = folder of this script (db/), its parent = project root
$dbFolder = $PSScriptRoot
$projectRoot = Split-Path -Parent $dbFolder
$propertiesFile = Join-Path $projectRoot "src\main\resources\application-local.properties"

if (-not (Test-Path $propertiesFile)) {
    Stop-WithError "application-local.properties not found: $propertiesFile"
}

# Read all "key=value" lines into a hashtable, ignoring comments and blank lines.
# -split '=', 2 splits at the FIRST "=" only, so a password may contain "=".
$properties = @{}
Get-Content $propertiesFile -Encoding UTF8 |
    Where-Object { $_ -match '^\s*[^#!\s].*=' } |
    ForEach-Object {
        $parts = $_ -split '=', 2
        $properties[$parts[0].Trim()] = $parts[1].Trim()
    }

$url      = $properties['spring.datasource.url']
$user     = $properties['spring.datasource.username']
$password = $properties['spring.datasource.password']

if (-not $url)      { Stop-WithError "spring.datasource.url is missing in application-local.properties" }
if (-not $user)     { Stop-WithError "spring.datasource.username is missing in application-local.properties" }
if (-not $password) { Stop-WithError "spring.datasource.password is missing in application-local.properties" }

# Database name = last part of the URL, e.g.
# jdbc:postgresql://localhost:5432/project_manager_db -> project_manager_db
$db = ($url -split '/')[-1] -replace '\?.*$', ''

# psql, dropdb and createdb read the password from this variable
$env:PGPASSWORD = $password

# Read umlauts in the scripts correctly
$env:PGCLIENTENCODING = "UTF8"

Write-Host "Rebuilding database '$db' as user '$user' ..."

# ====================================================================
# 3. Drop and recreate the database, run the scripts
# ====================================================================

# --if-exists: no error if the database does not exist yet (first setup)
# --force:     closes open connections first (e.g. pgAdmin or the running app),
#              otherwise PostgreSQL refuses to drop a database that is in use
dropdb -U $user --if-exists --force $db
if ($LASTEXITCODE -ne 0) { Stop-WithError "dropdb failed" }

createdb -U $user $db
if ($LASTEXITCODE -ne 0) { Stop-WithError "createdb failed" }

# ON_ERROR_STOP=1: stop at the FIRST SQL error instead of skipping it
psql -U $user -d $db -v ON_ERROR_STOP=1 -q -f (Join-Path $dbFolder "schema.sql")
if ($LASTEXITCODE -ne 0) { Stop-WithError "schema.sql failed" }

psql -U $user -d $db -v ON_ERROR_STOP=1 -q -f (Join-Path $dbFolder "testdata.sql")
if ($LASTEXITCODE -ne 0) { Stop-WithError "testdata.sql failed" }

# Remove the password from the terminal environment again
Remove-Item Env:PGPASSWORD

Write-Host "Database '$db' was rebuilt successfully." -ForegroundColor Green
