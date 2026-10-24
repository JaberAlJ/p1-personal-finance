# Milestone 3

## Build and run

```bash
mvn clean test
```

```bash
docker compose up -d postgres
docker compose ps
```

Start the application using your existing environment-loading method, then verify:

```bash
curl -i http://localhost:8080/actuator/health
```
Expected result: HTTP 200 OK.

## Exercise the API end to end

The following examples use a POSIX shell, `curl`, and `jq`. They assume the application is running on `localhost:8080` and `.env` has configured the database credentials.

### A. Fetch a CSRF token

```bash
CSRF=$(curl -s -c cookies.txt -b cookies.txt http://localhost:8080/api/v1/auth/csrf | jq -r '.token')

echo "$CSRF"
```

OR

```shell
$session = New-Object Microsoft.PowerShell.Commands.WebRequestSession

$response = Invoke-WebRequest `
    -Uri "http://localhost:8080/api/v1/auth/csrf" `
    -WebSession $session

$CSRF = ($response.Content | ConvertFrom-Json).token

Write-Output $CSRF
```

Keep the cookie jar and token together for this initial session.

### B. Register a user

```bash
curl -i \
    -c cookies.txt -b cookies.txt \
    -X POST http://localhost:8080/api/v1/auth/register \
    -H "Content-Type: application/json" \
    -H "X-CSRF-TOKEN: $CSRF" \
    -d '{
        "email": "test.user@example.com",
        "password": "A-strong-password-123",
        "currencyCode": "OMR"
}'
```

OR

```shell
$body = @{
    email        = "test.user@example.com"
    password     = "A-strong-password-123"
    currencyCode = "OMR"
} | ConvertTo-Json

Invoke-WebRequest `
    -Uri "http://localhost:8080/api/v1/auth/register" `
    -Method POST `
    -WebSession $session `
    -ContentType "application/json" `
    -Headers @{ "X-CSRF-TOKEN" = $CSRF } `
    -Body $body
```

Expected: `201 Created`, with a public profile containing an ID, email, currency code, and status. The response must not contain a password or password hash.

Repeat the request with the same email: expected `409 Conflict`.

### C. Log in

Fetch a token again if necessary, then send:

```bash
curl -i \
    -c cookies.txt -b cookies.txt \
    -X POST http://localhost:8080/api/v1/auth/login \
    -H "Content-Type: application/json" \
    -H "X-CSRF-TOKEN: $CSRF" \
    -d '{
        "email": "test.user@example.com",
        "password": "A-strong-password-123"
    }'
```

OR

```shell
$body = @{
    email    = "test.user@example.com"
    password = "A-strong-password-123"
} | ConvertTo-Json

Invoke-WebRequest `
    -Uri "http://localhost:8080/api/v1/auth/login" `
    -Method POST `
    -WebSession $session `
    -ContentType "application/json" `
    -Headers @{ "X-CSRF-TOKEN" = $CSRF } `
    -Body $body
```

Expected: `200 OK`, a public user profile, and a session cookie. Invalid credentials should return `401 Unauthorized`.

After login, fetch a new CSRF token because the previous token was invalidated:

```bash
CSRF=$(curl -s \
    -c cookies.txt -b cookies.txt \
    http://localhost:8080/api/v1/auth/csrf \
    | jq -r '.token')
```

OR

```shell
$response = Invoke-WebRequest `
    -Uri "http://localhost:8080/api/v1/auth/csrf" `
    -WebSession $session

$CSRF = ($response.Content | ConvertFrom-Json).token

Write-Output $CSRF
```

### D. Retrieve the current user's profile

```bash
curl -i \
    -b cookies.txt \
    http://localhost:8080/api/v1/users/me
```

OR

```shell
Invoke-WebRequest `
    -Uri "http://localhost:8080/api/v1/users/me" `
    -WebSession $session
```

Expected: `200 OK` and the authenticated user's profile.

Now test without a session:

```bash
curl -i http://localhost:8080/api/v1/users/me
```

OR

```shell
Invoke-WebRequest `
    -Uri "http://localhost:8080/api/v1/users/me"
```

Expected: `401 Unauthorized`.

### E. Update the profile

```bash
curl -i \
    -b cookies.txt \
    -X PATCH http://localhost:8080/api/v1/users/me \
    -H "Content-Type: application/json" \
    -H "X-CSRF-TOKEN: $CSRF" \
    -d '{"currencyCode":"USD"}'
```

OR

```shell
$body = @{
    currencyCode = "USD"
} | ConvertTo-Json -Compress

Invoke-WebRequest `
    -Uri "http://localhost:8080/api/v1/users/me" `
    -Method PATCH `
    -WebSession $session `
    -ContentType "application/json" `
    -Headers @{ "X-CSRF-TOKEN" = $CSRF } `
    -Body $body
```

Expected: `200 OK` and the updated profile. A currency change is permitted in this milestone because financial activity has not yet been introduced.

### F. Log out

```bash
curl -i \
    -c cookies.txt -b cookies.txt \
    -X POST http://localhost:8080/api/v1/auth/logout \
    -H "X-CSRF-TOKEN: $CSRF"
```

OR

```shell
Invoke-WebRequest `
    -Uri "http://localhost:8080/api/v1/auth/logout" `
    -Method POST `
    -WebSession $session `
    -Headers @{ "X-CSRF-TOKEN" = $CSRF }
```

Expected: `204 No Content`. Subsequent access to `/api/v1/users/me` with the invalidated session should return `401 Unauthorized`.

When finished, remove the local cookie jar:

```bash
rm -f cookies.txt
```

OR

```shell
Remove-Item .\cookies.txt -Force -ErrorAction SilentlyContinue
```