# VillageMind Cognitive Engine — evidence core (C82)

This is a bounded, server-side foundation, not a simulated human brain. The production package is `br.villagemind.vce`. It stores native entity evidence lazily, only on participating actors. No external services, world modification, target setting, command execution or chunk forcing occurs in this layer.

- `VceMemory.observe(observer,subject,world,range)` requires native registered living entities in the same server level, ticking and loaded, inside the border, actual direct LOS, finite radius 0..32, a non-NoAI observer, visible nonspectator subject. No ledger allocation on failure.
- `recent` means direct evidence only. It never implies current visibility; actual actions must repeat their own native target/permission gates.
- `relay` requires direct visibility of mutually allied actual reporter, recent direct evidence from that reporter, same world. Relay cannot propagate further or overwrite a current direct observation. Position/time come from the source observation, never a current unseen entity position.
- Evidence stores UUID, source UUID, exact observed block position, dimension, game tick, DIRECT/RELAY and HOSTILE_TYPE/UNKNOWN classification. Confidence decays from 100 (direct) or 45 (relayed), with finite 1200/200 tick lifetime. HOSTILE_TYPE is taxonomy, not omniscient intent or a claim of an actual attack.
- `noteOutcome` should only be called on a concluded real attempt (not budget, cancellation or unloaded context). Exact bounded action ID and dimension+position distinguish contexts. Consecutive failures saturate at four, penalty 25..100 decays over 6000 ticks; confirmed success clears penalty. Duplicate failure callbacks within the same tick do not stack.
- 32 entries maximum total. Newest actual timestamps win eviction, relay loses ties; mixed insertion order preserved in persistence for deterministic timestamp ties. Snapshot copies live entries into immutable lists; no allocations of missing ledger, no prune/mutation.
- NBT mixin uses a separate native nested key `VillageMindVce` with schema 1. Unknown/old/malformed/future/stale records are ignored; strict UUID, owner/source consistency, known enum, bounded action/dimension/position validation and at most 32 read entries. Existing save with no key behavior preserved.
- Future timestamp invalid after a world-time rollback. No offline extrapolation.
- Native shape/art, inventory, terrain, and existing brain/target behaviors unaffected except explicit downstream integration. The ledger itself doesn't pretend to be a complete GOAP, LLM or broad learning system.

## Verification
`qa/VceLedgerTest.java` pure deterministic policy tests.
`qa/c82-core-native-qa.jar` Fabric GameTest harness for real observation, NBT roundtrip into a re-created registered Mob, occluded/unregistered denial, context isolation, bounded mixed-order serialization and schema rejection. Source in qa/src, fixture in qa/res. GameTest is a controlled fixture, not autonomous settlement proof.
