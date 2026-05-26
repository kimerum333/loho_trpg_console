# Inter-Session Activity Slice

## Goal

Model activities characters can perform between play sessions.

This slice is intentionally deferred. It should be introduced after character
sheets, inventory, and basic item instances exist.

## Candidate Activities

- Use production-oriented talents or subclass abilities.
- Purchase ordinary items.
- Apply prefix effects to owned items.
- Use auction house workflows.
- Resolve special crafting or creator-based item effects.

## Prefix Effect Backlog

### 명품의

`명품의` uses `[제작자: PC명]` as its applicability marker.

This should not be handled as a normal item tag. It depends on who created the
item and on an activity where a character applies or imitates another prefix
effect.

Defer this until inter-session production activities can answer:

- Which character created the item?
- Which character is applying the prefix?
- Which production talent or activity is being used?
- Which additional prefix effect is being selected?
- How temporary use counts are shared with the copied prefix effect?

Until then, keep the raw applicability text on the prefix effect.

## Deferred

- Activity request and approval flow.
- Activity resource costs.
- Production talent execution.
- Prefix application workflow.
- Auction integration.
- Audit trail for item changes between sessions.

