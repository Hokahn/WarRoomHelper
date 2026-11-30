# War Room Companion App for Android (unofficial helper for War Room, 2nd Edition)

This Android app replaces the paper planning pads of the board game War Room (2nd Edition). You plan movement orders on the phone, calculate the build costs in Oil, Iron and OSR, run a phase timer and review past rounds. The app applies the special rules of each nation and scenario for you. It's a fan project, free, and works offline.

<table>
  <tr>
    <td><img src="docs/01-new-game.jpg" width="190" alt="War Room companion app: new game setup with scenario, timer and nations"></td>
    <td><img src="docs/02-round-start.jpg" width="190" alt="War Room helper app: start of a round with the list of nations"></td>
    <td><img src="docs/03-movement-orders.jpg" width="190" alt="Digital movement orders for War Room with automatic formatting such as J-5"></td>
    <td><img src="docs/04-production.jpg" width="190" alt="War Room production calculator with available Oil, Iron and OSR"></td>
    <td><img src="docs/05-production-rules.jpg" width="190" alt="Production for China: only buildable units are offered, cost and remaining resources are shown"></td>
  </tr>
  <tr>
    <td align="center"><sub>New game: scenario, timer, nations</sub></td>
    <td align="center"><sub>Round start: nations of the scenario</sub></td>
    <td align="center"><sub>Orders: digital movement planning</sub></td>
    <td align="center"><sub>Production: costs in Oil, Iron, OSR</sub></td>
    <td align="center"><sub>Rules: China builds no oil units</sub></td>
  </tr>
</table>

[![Watch the 3-minute demo video of the War Room companion app](https://img.youtube.com/vi/uJH_s1w5L-E/hqdefault.jpg)](https://youtu.be/uJH_s1w5L-E)

Watch the [3-minute demo video](https://youtu.be/uJH_s1w5L-E).

## What the app does

| Function | Description |
| --- | --- |
| Digital orders | You type an order, and the app formats it. For example, b5 becomes B-5 for the United Kingdom. |
| Scenarios | Global War, War in Europe, War in the Pacific, North Africa and Eastern Front. The app filters nations and unit limits for the scenario. |
| Rules | The app applies the 6-order limit for China and Italy and the penalty of 3 orders for disrupted supply lines. |
| Production calculator | The app calculates build costs in Oil, Iron and OSR. It blocks illegal builds, for example units with oil costs for China. |
| Game management | A phase timer (0 to 60 minutes) and a history of past rounds. |
| Standalone calculator | A separate tool for quick resource calculations. |

## How a game works with the app

1. Create a new game. Enter a name, choose the scenario, set the timer per phase and add the nations.
2. Start a round. Tick the nations with disrupted supply lines. They lose 3 orders. Press Start Round.
3. Plan the movement. Pick a nation and type the orders for each action slot. The app formats them and respects the order limit.
4. Run the production. Enter your Oil, Iron and OSR, trade if needed, and add units with + and -. The app shows the cost and the remaining resources. It offers only legal builds.
5. Start the next round. The history keeps all past rounds.

## Installation

1. Download `WarRoomHelper.apk` from the [latest release](../../releases/latest).
2. Open the file on your Android device (Android 7.0 or newer).
3. If Android asks, allow the installation of apps from unknown sources.

Version 1.0 used another package name. Uninstall version 1.0 first, because the new version installs as a separate app.

## Frequently asked questions

### Is there a companion app for War Room (2nd Edition)?

Yes, this one. It's free, made by a fan, and works offline on Android.

### Is it official?

No. The project has no connection to Nightingale Games. See the disclaimer below.

### Does it need an account, internet access or permissions?

No. The app declares no Android permissions and contains no ads or analytics code.

### Is it on the Google Play Store?

Not yet. Install the APK from the releases page.

### Does it work on iPhone?

No. It runs on Android only.

## Build from source

The repository holds the full Android Studio project. Open the folder in Android Studio, or build on the command line:

```
gradlew assembleRelease
```

## Disclaimer

This fan project has no connection to Nightingale Games. It helps gaming groups play faster, and the author shares it with the community for free. Feedback and bug reports are welcome.

## License

The source code of the app is under the [MIT License](LICENSE). War Room is a trademark of Nightingale Games. The app contains no rules text or artwork of the game.

<sub>Keywords: War Room companion app, War Room 2nd Edition helper, War Room board game app, Nightingale Games fan app, Larry Harris War Room, board game production calculator, movement orders planner, Android APK, tabletop game helper.</sub>
