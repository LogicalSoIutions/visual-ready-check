# Development and validation


Requires JDK 11–22 for the included Gradle 8.10 wrapper. Compiles against RuneLite **1.13.8**
with Java 11 bytecode. The version is pinned for reproducibility; override using
`-Prunelite.version=<version>` when targeting another RuneLite release.

```powershell
./gradlew.bat test jar
./gradlew.bat run
```

On this machine, if Java 25 is your default, first set:

```powershell
$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.5.8-hotspot'
```

The JAR is `build/libs/visual-ready-check-0.1.2.jar`. `run` launches the development client
with the plugin loaded. Building a JAR does not install or publish it to Plugin Hub.

All participants should use version 0.1.2 together (discovery protocol 3).
This version ignores the `-` empty-slot markers in lobby rosters, preventing false
party mismatches when one client displays empty slots and another does not.
Replace the previous sideloaded JAR instead of keeping both versions. Discovery now
matches ToB/ToA/TFA by world, leader, and normalized roster membership, without requiring
controller varps or non-leader ordering to match. Discovery mismatches and incompatible
versions are logged with the prefix `Visual Ready Check discovery` in RuneLite's client log.

## Validation and limits

Automated tests exercise raid adapters, leader authorization, transport membership,
stale/foreign messages, duplicate responses, deadlines, cancellation, and click-versus-drag
behavior. A live multi-client raid test is still required before release. In particular,
verify each raid's lobby HUD and CoX pre-start state against the live game revision;
game interfaces and vars can change between releases.

Manual release checklist:

- In each raid, confirm the displayed leader and roster match the game's party.
- With at least two clients, start checks at 5, 30, and 300 seconds. Confirm all users see
  the countdown, leader must click, readiness is shared, and timeout cannot become success.
- Test Alt-drag, movement preview, fixed/resizable mode, UI scaling, and saved position.
- Leave/change either party, transfer/reorder leadership, log out, and disconnect during
  a check. Confirm cancellation and that previous clicks never carry over.
- Never open the CoX party tab. Verify discovery and leader controls still work.
- Include a RuneLite party outsider and a raid member without Visual Ready Check. Confirm
  both are excluded and the check succeeds after only the selected plugin users click.
- Enter the raid while a check is active. Confirm the prompt disappears and cannot be clicked.

Transport sender IDs come from RuneLite; display-name matching uses RuneLite's Party member
data. This is cooperative party coordination, not an account-authentication protocol.
Clocks should be reasonably synchronized: starts older than ten seconds or more than two
seconds into the future are rejected. No custom server, file storage, or chat interception
is used. Ready checks never perform a game action or enter a raid.
