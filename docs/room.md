# Room (planned)

Direction for typed multi-agent choreography. Not shipped. `forum { }` today is a **fixed** council. A room is a **budgeted shift** whose principal may convene nested councils. See [ai-factories.md](ai-factories.md) and [composition.md](composition.md).

## Nouns

| Noun | Job |
| --- | --- |
| **Room** | One shift. Typed `IN` / `OUT`, one budget, one roster, one close. |
| **Station** | `Agent<IN, OUT>` already on the roster. One job. Skills and tools as today. |
| **Principal** | Who may close the room: one main station, **or** a forum of mains (Heavy). |

## Heavy

A Heavy principal is a council of peers that share the chair, not an open bag of agents.

```kotlin
val heavy = forum<Brief, Verdict> {
    participant(alpha); participant(beta); participant(gamma)
    transcriptCaptain(consensusCaptain(quorum = 2))
}

room<Brief, Verdict> {
    principal(heavy)                          // or principal(lead)
    roster(researcher, critic, coder, tester)
    budget { maxTurns = 24; maxAgentDepth = 4 }
}
```

## Rights

`grants { tools(...) }` says which tools exist. Room grants say which **structures** a station may convene. Nested work uses a subset of the roster. No new stations at runtime.

| Right | Station may |
| --- | --- |
| `speak` | Take a turn |
| `return` | Close this room (`room_return`) |
| `formForum` | Seat a subset as a nested forum |
| `callVote` | Named tally (`consensus`, `weighted`, `byzantine`) |
| `handoff` | Pass the typed envelope to one specialist |
| `openLoop` | Repeat a station until a typed exit |

The permission manifest lists these rights. Runtime events name `formedForum`, `voteClosed`, `roomReturned`.

## Shift

Work arrives as `Brief`. The principal takes the floor. A station with `speak` works with its own skills. With `formForum` / `callVote` / `handoff` it opens a **child** shift (own transcript, own `maxTurns`, parent budget still counts). Someone with `return` emits `Verdict`. Budget expiry fails loud.

## Bounds

Roster closed at construction. Nested rooms count against `maxAgentDepth` and the parent budget. Every convened structure has `maxTurns` and a holder of `return`. Cycles are construction-time illegal. Single-placement: one instance, one seat.

**A room is a budgeted shift whose principal is one station or a Heavy forum; stations on the roster do the work; convening a forum, a vote, or a handoff is a granted right.**
