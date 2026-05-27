# Architecture Decisions

This document records decisions that shape implementation.

## ADR-001: Build Full Stack With Spring Boot And React

Status: Proposed

Decision:

- Backend will use Java 21 and Spring Boot 3.
- Frontend will use React and TypeScript as a separate app.
- The two apps will communicate through REST APIs.

Reason:

- This combination is recognizable for Java backend portfolios.
- React keeps the user-facing app flexible.
- Separate apps make deployment and future frontend iteration easier.

## ADR-002: Implement By Vertical Slices

Status: Accepted

Decision:

- Avoid designing the entire system in detail before implementation.
- Each slice must be small enough to run, test, and demo.
- Each completed slice should improve the real product.

Reason:

- The domain is broad: characters, sessions, items, auctions, requests, and
  notifications.
- Vertical slices reduce the risk of building a large unfinished system.
- The project history will show incremental delivery.

## ADR-003: Use Explicit Workflow States

Status: Proposed

Decision:

- Important workflows should use explicit status values and transition methods.
- Examples: character approval, session application, auction, request ticket.

Reason:

- Status transitions are easy to test.
- Authorization and audit logging become clearer.
- The system can reject invalid state changes at the domain/service layer.

## ADR-004: Use JWT-Based Authentication With Refresh Token Rotation

Status: Accepted

Decision:

- The main web application will use JWT-based authentication.
- Access tokens will be short-lived.
- Access tokens will be signed with an asymmetric RSA key pair using RS256.
- Refresh tokens will be stored server-side, rotated on use, and revocable.
- Logout, forced logout, account suspension, and suspicious token reuse should
  invalidate the relevant refresh token family.
- The frontend must not store long-lived credentials in local storage.

Reason:

- JWT is common in modern API-based architectures and is worth demonstrating
  directly in a Java portfolio project.
- The project should show that token invalidation, refresh token rotation, and
  logout semantics are understood rather than avoided.
- A React frontend and Spring Boot REST API fit naturally with bearer-token API
  authentication.

Implementation Notes:

- Prefer short-lived access tokens, for example 10 to 30 minutes.
- Keep the access token private key out of the repository.
- Use the public key for JWT validation.
- Store refresh tokens in an `HttpOnly`, `Secure`, `SameSite` cookie where
  practical.
- Store only a hash of each refresh token in the database.
- Track refresh token status, expiration, rotation, and parent token/family id.
- Keep authorization decisions on the server. JWT claims are hints, not the
  source of truth for sensitive state changes.

## ADR-005: Organize Backend Code By Domain

Status: Accepted

Decision:

- Backend packages will be organized primarily by domain rather than by
  technical layer.
- Each domain package may contain its own controller, application service,
  domain model, repository, DTOs, and tests.
- Shared cross-cutting code will live under narrow common packages.

Example:

```text
com.loho.trpgconsole
  member
  auth
  item
  skill
  character
  gmcurrency
  inventory
  trade
  auction
  session
  notification
  request
  common
```

Reason:

- The system has many business domains with distinct workflows.
- Domain-based package boundaries make it easier to grow one vertical slice at
  a time.
- It avoids large generic folders such as `controller`, `service`, and
  `repository` that hide business context as the project grows.

Guidance:

- Use technical subpackages only inside a domain when they improve readability.
- Keep cross-domain writes explicit through application services.
- Prefer IDs or small references across domain boundaries instead of exposing
  entire internal aggregates.
- Let integration tests cover workflows that span multiple domains, such as
  auction settlement creating inventory ownership.
