# War Room Companion App for Android (unofficial helper for War Room, 2nd Edition)

**A free, fan-made Android app (APK) that speeds up the board game *War Room* (2nd Edition):** plan movement orders digitally, run the production phase with an automatic build-cost calculator for Oil, Iron and OSR, keep a phase timer, and review past rounds. It replaces the paper planning pads and enforces the special rules of each nation and scenario.

<table>
  <tr>
    <td><img src="docs/01-new-game.jpg" width="190" alt="War Room companion app: new game setup with scenario, timer and nations"></td>
    <td><img src="docs/02-round-start.jpg" width="190" alt="War Room helper app: start of a round with the list of nations"></td>
    <td><img src="docs/03-movement-orders.jpg" width="190" alt="Digital movement orders for War Room with automatic formatting such as J-5"></td>
    <td><img src="docs/04-production.jpg" width="190" alt="War Room production calculator with available Oil, Iron and OSR"></td>
    <td><img src="docs/05-production-rules.jpg" width="190" alt="Production for China: only buildable units are offered, cost and remaining resources are shown"></td>
  </tr>
  <tr>
    <td align="center"><sub><b>New game:</b> scenario, timer, nations</sub></td>
    <td align="center"><sub><b>Round start:</b> nations of the scenario</sub></td>
    <td align="center"><sub><b>Orders:</b> digital movement planning</sub></td>
    <td align="center"><sub><b>Production:</b> costs in Oil, Iron, OSR</sub></td>
    <td align="center"><sub><b>Rules:</b> China builds no oil units</sub></td>
  </tr>
</table>

[![Watch the 3-minute demo video of the War Room companion app](https://img.youtube.com/vi/uJH_s1w5L-E/hqdefault.jpg)](https://youtu.be/uJH_s1w5L-E)

**▶ [Watch the 3-minute demo video](https://youtu.be/uJH_s1w5L-E)**

## Key features

| Feature | Description |
| --- | --- |
| Digital Orders | Plan movement orders digitally. The app automatically formats inputs, such as converting b5 to B-5 (United Kingdom). |
| Scenario Support | Select scenarios like Global War, War in Europe, War in the Pacific, North Africa or Eastern Front. The app filters available nations and unit limits accordingly. |
| Rule Enforcement | The app handles special nation limits, such as the 6-order limit for China and Italy, and the -3 orders penalty for disrupted supply lines. |
| Production Calculator | Instantly calculates build costs in Oil, Iron, and OSR. It prevents illegal builds, such as China building units that require oil. |
| Game Management | Includes a phase timer (0-60 min) and a Game History feature to review past rounds. |
| Standalone Calculator | A dedicated tool for quick resource calculations. |

## How a game works with the app

1. **New game:** enter a name, choose the scenario, set the timer per phase and add the participating nations.
2. **Start a round:** tick the nations whose supply lines are disrupted (they lose 3 orders), then press *Start Round*.
3. **Movement planning:** pick a nation and type the orders for each action slot. The app formats them for you and respects the order limit of the nation.
4. **Production:** enter your Oil, Iron and OSR, optionally trade, and add units with + and -. The app shows the cost and what remains, and only offers legal builds.
5. **Next round:** the history keeps all past rounds for review.

## Installation

Download `WarRoomHelper.apk` from the [latest release](../../releases/latest) and open it on your Android device (Android 7.0 or newer). You may need to allow installing apps from unknown sources in your device settings.

If you installed version 1.0: this version uses a new package name and installs as a separate app. Uninstall the old one first.

## Frequently asked questions

**Is there a companion app for War Room (2nd Edition)?**
Yes, this one. It is free, fan-made and works offline on Android.

**Is it official?**
No. It is a fan project and not affiliated with Nightingale Games. See the disclaimer below.

**Which scenarios does it support?**
Global War, War in Europe, War in the Pacific, North Africa and Eastern Front, each with its own nations and order limits.

**Does it need an account, internet access or special permissions?**
No. The app declares no Android permissions and contains no ads or analytics code.

**Is it on the Google Play Store?**
Not yet. Install the APK from the releases page.

**Does it work on iPhone?**
No, only Android.

## Building from source

The repository contains the complete Android Studio project. Open the folder in Android Studio, or build from the command line:

```
gradlew assembleRelease
```

## Disclaimer

This is a fan-made project and is not affiliated with Nightingale Games. It was created to help gaming groups play faster and is shared with the community for free. Feedback and bug reports are welcome.

## License

The app's source code is released under the [MIT License](LICENSE). War Room is a trademark of Nightingale Games; no game rules text or artwork is included.

<sub>Keywords: War Room companion app, War Room 2nd Edition helper, War Room board game app, Nightingale Games fan app, Larry Harris War Room, board game production calculator, movement orders planner, Android APK, tabletop game helper.</sub>
