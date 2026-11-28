# Visual Ready Check

Timed, clickable ready checks for raid parties in RuneLite.

[![Total Installs](https://img.shields.io/endpoint?url=https://api.runelite.net/pluginhub/shields/installs/plugin/visual-ready-check)](https://runelite.net/plugin-hub/show/visual-ready-check)
[![Plugin Rank](https://img.shields.io/endpoint?url=https://api.runelite.net/pluginhub/shields/rank/plugin/visual-ready-check)](https://runelite.net/plugin-hub/show/visual-ready-check)
[![Discord Support](https://img.shields.io/badge/Discord-Plugin%20Support-5865F2?logo=discord&logoColor=white)](https://discord.gg/XGwSWp2WtB)

## Installation

Open RuneLite's **Plugin Hub**, search for **Visual Ready Check**, and install the plugin.
You can also view its [Plugin Hub listing](https://runelite.net/plugin-hub/show/visual-ready-check).

## Features

- Lobby-only ready checks for **Chambers of Xeric**, **Theatre of Blood**, **Tombs of Amascut**, and **The Fractured Archive**.
- The in-game raid leader starts checks with a configurable **5-300 second** countdown.
- Click **I'm ready** on the overlay to confirm. Everyone included must click, including the leader.
- Live ready and waiting statuses in the overlay and sidebar.
- Only raid members with the plugin enabled and connected to the same RuneLite party participate. Other members are skipped.
- Customizable colors, background opacity, position, and size.
- **Alt + drag** to move; **Alt + drag a corner** to resize.
- Preview the overlay without starting a check.
- Checks cancel if a selected participant leaves or the party changes. Leaving the lobby hides the prompt.

## Screenshots

### Ready check

The countdown and player statuses stay visible until the check finishes. Each participant confirms with the on-screen button.

![Active ready check with a 30-second countdown and two waiting players](https://img.t-cs.co/view/91CG.png)

### Check outcome

The result explains why a check ended and shows who had readied up. This example shows a check cancelled after the party changed.

![Cancelled ready check showing one ready player and one player who was not ready](https://img.t-cs.co/view/9hAX.png)

### Party sidebar

The leader controls the timer and starts checks from the sidebar. The party list shows which plugin users are included.

[![Visual Ready Check sidebar in The Fractured Archive lobby with two included players](https://img.t-cs.co/view/ze6F.png)](https://img.t-cs.co/view/ze6F.png)

## How to use

1. Form your **in-game raid party** and gather in its lobby. For CoX, use the pre-start assembly room inside the instance.
2. Have plugin users join the same **RuneLite party**. No in-game party tab needs to be opened.
3. Open **Visual Ready Check** from the green checkmark in RuneLite's sidebar. Allow a few seconds for discovery and check who is included.
4. The in-game leader chooses the duration and clicks **Start ready check**.
5. Each included player clicks **I'm ready** on the overlay before time runs out.

The in-game party determines membership and leadership; the RuneLite party carries the plugin messages. Creating the RuneLite party does not make you the raid leader. Extra RuneLite party members are excluded.

Members without the plugin are skipped, not counted as ready. The participant list is fixed when the check starts, so users enabling the plugin during a check join the next one. A selected participant disconnecting or disabling the plugin cancels the check.

Ready checks do not enter the raid or perform any game actions. There is no chat command, hotkey, or automatic ready confirmation.

## Configuration

Open RuneLite's plugin list, find **Visual Ready Check**, and click its settings wrench.

- **Overlay size (%)**: scale the box, text, and ready button from **75% to 200%**. The default is 100%.
- **Overlay colors**: customize the background, opacity, border, main and secondary text, ready and waiting statuses, ready button, and countdown.
- **Preview overlay**: enable this in the sidebar to see changes immediately without sending a ready check.

Hold **Alt** and drag the overlay to reposition it, or drag a corner to resize it. RuneLite saves your changes. A dragged size overrides the percentage setting until you reset the overlay using RuneLite's Alt-right-click reset.

Appearance settings affect only your own overlay. Button text automatically switches between black and white for contrast.

## Development

Builds against **RuneLite 1.13.8** with Java 11 bytecode. Use JDK 11-22 with the included Gradle 8.10 wrapper.

Run from the plugin root:

```powershell
.\gradlew.bat test jar
.\gradlew.bat run
```

The current build produces `build/libs/visual-ready-check-0.1.2.jar`. The `run` task launches a development client with the plugin loaded.

See [development and validation notes](docs/development.md) for version compatibility, discovery diagnostics, and the testing checklist.

## Attribution

Inspired by [Party Ready Check](https://github.com/scainburger/partyreadycheck). Visual Ready Check is a separate implementation using RuneLite party messages instead of chat-based readiness.

## Support

Need help, found a bug, or have a feature request? Join the [plugin support Discord](https://discord.gg/XGwSWp2WtB).
Use **bug-reports**, **feature-requests**, or **support-tickets**, and select your plugin from the dropdown when submitting. Include any relevant details or screenshots.
