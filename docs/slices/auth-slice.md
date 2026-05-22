# Auth Slice

## Scope

The authentication slice establishes JWT-based login for the API and refresh
token rotation for longer-lived browser sessions.

Implemented:

- Password credential table linked one-to-one with member.
- BCrypt password hashing.
- RS256 JWT access token issuing and validation.
- Role and member status claims in access tokens.
- Refresh token table storing only token hashes.
- Refresh token family id.
- Refresh token rotation on every refresh.
- Refresh token reuse detection.
- Family revocation when a rotated or revoked token is reused.
- Logout revocation.
- HttpOnly refresh token cookie.
- PostgreSQL-backed integration tests through Testcontainers.

Deferred:

- Admin-created initial account seeding.
- Forced logout for account suspension.
- Refresh token pruning job.
- Frontend login screen integration.
- Production HTTPS cookie hardening defaults.

## API

### Register

```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "player@example.com",
  "displayName": "Player One",
  "password": "password123"
}
```

Response:

- Body contains an access token and member summary.
- `Set-Cookie` contains the refresh token as an HttpOnly cookie.

### Login

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "player@example.com",
  "password": "password123"
}
```

### Refresh

```http
POST /api/auth/refresh
Cookie: loho_refresh_token=...
```

The previous refresh token is marked `ROTATED`. A new refresh token in the same
family is issued.

If an old refresh token is reused, active tokens in the same family are revoked.
This write is committed even though the API returns `401 Unauthorized`.

### Logout

```http
POST /api/auth/logout
Cookie: loho_refresh_token=...
```

The supplied refresh token is revoked and the refresh cookie is cleared.

### Me

```http
GET /api/auth/me
Authorization: Bearer ...
```

Returns the current active member.

## Token Storage

- Access token: returned in JSON response.
- Refresh token: stored in an HttpOnly cookie.
- Database stores only SHA-256 refresh token hashes.

## Access Token Signing

Access tokens use asymmetric RSA signing.

- The server signs access tokens with a private key.
- JWT validation uses the matching public key.
- Local and test environments generate an ephemeral key pair when no key is
  configured.
- Production should provide `JWT_ACCESS_TOKEN_PRIVATE_KEY` and
  `JWT_ACCESS_TOKEN_PUBLIC_KEY`.

The private key should use PKCS#8 PEM format:

```text
-----BEGIN PRIVATE KEY-----
...
-----END PRIVATE KEY-----
```

The public key should use X.509 PEM format:

```text
-----BEGIN PUBLIC KEY-----
...
-----END PUBLIC KEY-----
```
