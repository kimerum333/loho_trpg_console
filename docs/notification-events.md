# Notification Event Backlog

This document tracks workflow moments that should probably become notifications
later. Do not implement the notification system until enough real workflows
exist.

## Purpose

- Capture notification-worthy events while building vertical slices.
- Keep workflow code focused before introducing email or in-app notification
  infrastructure.
- Make future notification implementation event-driven rather than scattered
  across controllers.

## Event Candidate Format

Each event candidate should answer:

- Event name
- Trigger
- Recipients
- Channel candidates
- Priority
- Notes

Channel candidates:

- In-app
- Email

Priority:

- `HIGH`: time-sensitive or blocks play/administration.
- `NORMAL`: useful workflow update.
- `LOW`: informational.

## Character Events

### Character Profile Submitted

- Event name: `character.profile.submitted`
- Trigger: Player submits a character profile for review.
- Recipients: Admins and GMs.
- Channel candidates: In-app, Email.
- Priority: `NORMAL`
- Notes: Enables staff to notice pending character approvals without manually
  checking the queue.

### Character Profile Approved

- Event name: `character.profile.approved`
- Trigger: Admin or GM approves a submitted character profile.
- Recipients: Character owner.
- Channel candidates: In-app, Email.
- Priority: `NORMAL`
- Notes: The player can start writing the character sheet after this.

### Character Profile Rejected

- Event name: `character.profile.rejected`
- Trigger: Admin or GM rejects a submitted character profile.
- Recipients: Character owner.
- Channel candidates: In-app, Email.
- Priority: `NORMAL`
- Notes: Rejection reason should be included.

### Character Archived

- Event name: `character.archived`
- Trigger: Character is archived.
- Recipients: Character owner, possibly admins.
- Channel candidates: In-app.
- Priority: `LOW`
- Notes: Useful for audit/history. Email probably unnecessary unless archiving
  is performed by staff rather than the owner.

## Sheet Events

### Character Sheet Submitted

- Event name: `character.sheet.submitted`
- Trigger: Player submits a character sheet for review.
- Recipients: Admins and GMs.
- Channel candidates: In-app, Email.
- Priority: `NORMAL`
- Notes: Deferred until the character sheet slice exists.

### Character Sheet Approved

- Event name: `character.sheet.approved`
- Trigger: Admin or GM approves a submitted character sheet.
- Recipients: Character owner.
- Channel candidates: In-app, Email.
- Priority: `NORMAL`
- Notes: Character likely becomes playable after this.

### Character Sheet Rejected

- Event name: `character.sheet.rejected`
- Trigger: Admin or GM rejects a submitted character sheet.
- Recipients: Character owner.
- Channel candidates: In-app, Email.
- Priority: `NORMAL`
- Notes: Rejection reason should be included.

## Future Event Areas

Add candidates here as slices are designed:

- Session scheduling and application events.
- Session result and reward events.
- Named item auction events.
- Request and complaint events.
- Announcement events.
- Account and security events.

