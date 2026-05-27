# Loho TRPG Console Product Vision

## Purpose

Loho TRPG Console is a back-office and play-group management tool for a
persistent Log Horizon TRPG play group.
It helps administrators, GMs, and players handle recurring administrative work:
character management, session scheduling, applications, rewards, item records,
named item auctions, announcements, and notifications.

The project is also a Java developer portfolio project. It should demonstrate
practical backend engineering through domain modeling, authorization, workflow
state changes, auditability, testing, and deployment.

## Product Goals

- Provide a usable deployment for the actual play group.
- Build the system as vertical slices rather than one large waterfall release.
- Keep backend domain logic explicit and testable.
- Support a React-based admin/player web client.
- Preserve meaningful administrative history through audit logs.
- Prefer simple, maintainable workflows over over-generalized abstractions.

## Primary Users

### Administrator

- Manages users, roles, system settings, master data, and permissions.
- Reviews sensitive applications and resolves disputes.
- Maintains item master data and play-group documents.

### Game Master

- Creates and manages sessions.
- Reviews participant applications.
- Records session results, rewards, and item drops.
- Can create or propose named item auction entries depending on policy.

### Player

- Registers and manages characters.
- Applies for sessions.
- Checks schedules, notices, results, rewards, and auction status.
- Submits requests or complaints through civil application workflows.

## Non-Goals For The First Releases

- Implementing every character sheet rule perfectly on day one.
- Building a general-purpose TRPG engine.
- Supporting multiple unrelated TRPG systems.
- Creating a complex marketplace economy before core character and session
  workflows are stable.

## Architecture Direction

- Backend: Java 21, Spring Boot 3, Spring Security, Spring Data JPA.
- Frontend: React, TypeScript, router-based web app.
- Database: PostgreSQL for local development, integration tests, and production.
- API: REST first, OpenAPI documented.
- Deployment: Docker Compose first, cloud deployment later if needed.
