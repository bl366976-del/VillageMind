# C82 VCE — Illager role and experience refinement

## Exact baseline and scope
Base C81.3 SHA-256 `6a4ae24f07be302a8c620e533405c56652f170608c7fccc75341e81d655c9829`. Existing C79 IllagerTactics code is the narrow production entry point; existing native `Mob.serverAiStep` mixin and its registry are retained byte-for-byte, not overlaid. No client/model/assets/attacks or hitboxes change in this lane.

## Implemented actual behavior
* At the existing staggered 20-tick cadence, an illager with a native current target may directly observe that target through the VCE shared memory only if the target is still alive, attack-valid, same dimension, loaded and currently visible within twelve blocks. Neither native target nor motion is changed. This active observation budget is distinct from the old idle scan budget (24 each per dimension per tick).
* An idle illager considers at most the existing 12 nearest possible allied observers, requires mutual alliance, raid identity, actual observer and receiver line of sight, viable loaded/entity-ticking target, and native attack rules. It never creates a candidate from memory alone.
* Score = base 20 + current role distance utility (maximum 12; ideal 0 blocks for melee/default, 8 for Pillager and 6 for Evoker) + 32 for recent direct evidence (400 ticks) - observer-distance term - bounded context-specific assignment-failure penalty. Deterministic tie-break by victim UUID then observer UUID. Existing SocialDecision still controls willingness/help/emotion; low-health safety and current target preservation remain.
* Direct observation is revalidated immediately before native target assignment; assignment result is recorded as success/failure, strictly for the `illager_relay_target` action and exact target position. "Success" here means target acceptance, not successful combat or damage. Only the shared bounded core ledger handles decay and persistence. No world mutations, forced chunks, teleport, or simulated resources.
* Native target already selected by vanilla is never cleared or replaced by C82. No guarantee of natural raid or autonomous combat success.

## Evidence
Native Java 26.4.1 / Fabric. The test fixture isolates movement/target selectors only by removing fixture mobs' native goals, as earlier C79 tests did. Production mixin still executes actual serverAiStep. Tests initialize actual targets and never write memory manually; they inspect true direct observation and native target identity. Damage remains zero in the controlled fixture, not a universal damage claim.

RED = exact C81.3 base + shared core + old C79 tactic class, SHA `e12d3b16fbb83fbc62f24877d40aa267a2b1331846c1eb02bc3f6f3e68270d4c`. EXIT4, all seven existing behavioral tests + vanilla control passed; all four new tests fail by missing observed memory or ranged role selection.

GREEN = same baseline + C82 IllagerTactics, SHA `7691d3d4c8deeca142a8abe114fae95474039b308746375f4519d0866c80b26f`. EXIT0, 12 of 12 (11 mod + vanilla control). Native fixture results:
- Vindicator without prior observation chooses nearer visible victim.
- Pillager without prior observation chooses farther visible candidate in role-preferred range.
- Vindicator that really observed farther target during active-target tick prefers that remembered current visible candidate over a closer novel one. Same candidates and no synthetic damage.
- Formerly observed target becomes actually invisible while history remains: it is denied, visible novel target chosen instead.

Existing C79 relay, invisibility refusal, observer wall, injured receiver, native existing target, removed target, NoAI refusal all pass. C79's test name no_ai_and_baby_denied tests only NoAI, not isolated baby behavior. Evoker ideal distance is implemented but not isolated in this lane. Actual native save/reload of the common ledger is verified in the separate VCE core lane; no illager-specific world restart claim.

Proof: `qa/run-red/report.xml`, `qa/run-green/report.xml`, `hash.txt`, `exit`, native `run.log`; QA harness `qa/c82-illager-native-qa.jar` (source under qa/src). Final integrated root candidate must rerun exact harness.
