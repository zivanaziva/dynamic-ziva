# Dynamic Ziva

Native Android starter project for POCO F3 / Android 13.

## Build
1. Upload this project to a GitHub repository.
2. Open the repository's Actions tab.
3. Run **Build Dynamic Ziva APK** (or push to `main`).
4. Download the `Dynamic-Ziva-debug` artifact from the completed workflow.

## Current starter scope
- Compose-based settings home
- Six selectable visual theme presets
- Live pill preview
- Width and height controls
- Basic Android overlay service (requires "Display over other apps" permission)

## Planned next modules
- Notification listener and notification cards
- Media session integration
- Battery and charging states
- Call state integration
- Timer/alarm/download activity cards
- Theme editor, import/export, mascot progression and polish

This is an early development build, not a finished Vision-equivalent app. Some Android functions require additional user-granted permissions and device-specific testing.


## Added: auto-hide when there are no notifications
- A setting switch enables/disables automatic hiding.
- A notification listener watches notifications posted/removed.
- When the last active notification is dismissed, the pill is hidden.
- Android requires the user to manually enable **Notification access** for Dynamic Ziva.
- Overlay permission is also required.
- Some MIUI/HyperOS background restrictions may require allowing autostart and unrestricted battery use.

This is an early implementation. Android notification-listener callbacks and background-service behavior must be tested on the target POCO/HyperOS device.


## V3: notification content overlay
- Notification listener forwards app label, title and preview text.
- Overlay expands to show a compact notification preview.
- Tapping the preview hides the pill.
- Settings screen has a shortcut to Android Notification Access settings.
- Android privacy behavior: notification content is read only after the user explicitly grants Notification Access.

Not yet implemented in this build: media transport controls, incoming-call integration, timer/map/order cards, and theme-specific artwork. These remain later modules and need device testing.
