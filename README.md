# OdinTools

Collection of utilities for the AYN Odin 2.

- [English](README.md)
- [简体中文](README_zh.md)

Fork By: **[OdinTools-1.3.1](https://github.com/langerhans/OdinTools/releases/latest)**

Latest release: **[1.3.3](https://github.com/LMDM387/OdinTools/releases/latest)**

This version has a different signature from the original one. You need to uninstall the original version before installing this one.

### Features

#### App overrides
- Per-app overrides for both controller style and L2/R2 style settings. These will be applied and reverted automatically based on the current foreground app.
- Per-app overrides for performance and fan modes. They function just like controller style overrides.
- Override controller style and L2/R2 style when an external display is connected.

#### Quick settings
- Quick settings tile for switching the controller style with user selectable option for which styles to cycle through.
- Quick settings tile for switching the L2/R2 style with user selectable option for which styles to cycle through.

#### Button utilities
- Single press home button setting to allow going to the home screen by a single press of the home button.
- M1 and M2 buttons can be remapped to other face buttons.
- **Switch app**: from the M1/M2 remap dialog, select "Switch app" to map the button to `KEYCODE_APP_SWITCH` (187). The system opens the recents screen natively; no accessibility service is involved.

#### Others
- Display saturation setting. This is set immediately and will be applied after a reboot as well. Note that it takes a few seconds after you first unlock the device to apply.
- Vibration strength setting which allows more fine-grained control over the vibration strength and even lower values than the lowest stock setting.
- Automatically enable and disable charging separation at customizable battery levels.

### The updated features compared to the original ones

- **M1/M2 → Switch app (no accessibility)**
  - Choose "Switch app" in the M1/M2 remap dialog; OdinTools writes `KEYCODE_APP_SWITCH` (187) to the vendor remap setting.
  - The system handles the key natively and opens the recents screen; no accessibility service is used.

- **M1 → Native screenshot (experimental, no accessibility)**
  - Open OdinTools → Buttons → Experimental → Native screenshot.
  - **Install** writes an input-device override under `/data/system/devices` (an idc file plus a custom key layout for both the Odin and Xbox controller modes) and remaps M1 to `VOLUME_UP`. It takes effect after a reboot.
  - **Uninstall** removes the override and restores the default M1 key code; reboot to fully revert.
  - `/system` is not modified and neither feature uses the accessibility service.
  - If the controller behaves unexpectedly after installing, uninstall and reboot.

- Added Chinese language.

### Contact

If you have any questions, please submit them via the "issues" section.

### Compatibility

This app has been tested with the Odin 2 firmware version **1.0.0.355**. AYN may not update the system again in the future.
If the program interface changes, the app will warn you accordingly.

### Screenshots

#### Main menu
![image](docs/main.png)

#### Screenshot function
![image](docs/Screenshot.png)

#### Battery charging separation
![image](docs/power.png)
