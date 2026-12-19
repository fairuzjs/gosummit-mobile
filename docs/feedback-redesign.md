# Floating notifications and confirmation modals

## Analysis

- The app had 14 screen-level `SnackbarHost` instances, 16 toast call sites, 19 Material `AlertDialog` call sites, and 12 custom Compose dialog windows.
- `ProfileViewModel.saveRoster()` closes the roster editor and emits a success message. `ProfileScreen` previously displayed that message in its own scaffold's bottom snackbar slot.
- `GoSummitNavHost` draws the floating bottom bar after the page content, outside that scaffold. `navigationBarsPadding()` only accounts for the Android navigation inset; it does not reserve the app's floating bottom bar. This explains the obscured roster feedback.
- Dialogs and bottom sheets use separate Android windows. Merely placing a notification above the navigation graph would still leave it under those windows and their scrims.

## Implementation

- `GoSummitNotifications.kt` provides one theme-scoped, idempotent notification queue (`GoSummitFeedbackProvider`). Every former toast and screen snackbar routes through it; the queue survives disposal of the originating page while preserving `showSnackbar(...)` suspension semantics.
- One non-focusable `Popup` displays a floating card pinned to the top of the screen, clearing `WindowInsets.safeDrawing` (status bar, cutouts, and horizontal margins) plus vertical headroom so top/bottom shadows and the spring entrance never clip. Maximum width is `520.dp` with `16.dp` horizontal margin, `20.dp` corners, `PlusJakartaSansFontFamily`, theme-aware elevated surface (`surfaceElevated` in dark mode), semantic bordered icon badge, dismiss button (`Tutup notifikasi`) or action control with `pressScale` feedback, swipe-up-to-dismiss (`28.dp` threshold with spring snap-back), and polite `LiveRegionMode.Polite` accessibility announcements.
- Each message stays visible for 3 seconds (`NOTIFICATION_DURATION_MS = 3_000L`) after its entry animation before exiting cleanly in 240 ms (`FEEDBACK_MOTION_MS = 240`). The next queued message enters only after the current exit completes.
- `AuthTheme` and `BookingFlowTheme` mount `GoSummitFeedbackProvider` idempotently so standalone auth and booking/payment flows also host notifications cleanly without resetting or duplicating queues when nested under `GoSummitTheme`.
- `GoSummitDialogs.kt` provides a full-viewport synchronized overlay for `GoSummitDialog` (`MATCH_PARENT` window with `decorFitsSystemWindows = false`, zero platform dim, synchronized `0.52f` animated backdrop scrim, outside-tap handling via `dismissOnClickOutside`, inside-card pointer shield so whitespace taps do not fall through to the scrim, and optional `edgeToEdge = true` for fullscreen media croppers/viewers). Hosting dialogs at full viewport ensures `GoSummitNotificationLayer()` receives true `WindowInsets.safeDrawing` top insets and pins active notifications cleanly above the scrim and modal card without overlap.
- `GoSummitConfirmationDialog` provides a shared `28.dp` modal shell (`surface`, `1.dp` border, depth-appropriate shadow, optional `confirmButton`, independent scrollable body, full-width `>= 48.dp` primary and outlined `surfaceInset` dismiss buttons with `pressScale` micro-interactions, `dangerBg`/`dangerBorder` destructive styling, and `GoSummitDialogIconBadge` semantic headers).
- `GoSummitModalVisibility` (`CubicBezierEasing(0.16f, 1f, 0.3f, 1f)` enter / `FastOutSlowInEasing` exit over 240 ms) and `GoSummitModalItem` animate modal scale (`0.94f -> 1f`), opacity, and translation (`18f -> 0`) inside `graphicsLayer` while disabling actions and retaining nullable selections during exit.
- Call sites across tickets, booking, admin, profile, home, weather, and mountain detail screens apply consistent `GoSummitDialogIconBadge` headers, `!isLoading`/`!isDeleting`/`!isCancelling`/`!isSaving` dismiss guards, and single overlay scrims (`HikerIdQrDialog` duplicate backdrop and nested scroll/animation redundancies removed).
- Existing custom dialog content, bottom-sheet gestures, action callbacks, and navigation callbacks are preserved. ViewModels, repositories, navigation routes, database rules, and build dependencies are unchanged.

## Usage

Mount screens under `GoSummitTheme`, `AuthTheme`, or `BookingFlowTheme` (each mounts an idempotent `GoSummitFeedbackProvider`). Any other standalone host can wrap content in `GoSummitFeedbackProvider`.

```kotlin
val notifications = LocalGoSummitNotifications.current
notifications.show("Berhasil memperbarui profil", NotificationStatus.Success)

GoSummitModalVisibility(showConfirmation) {
    GoSummitConfirmationDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        icon = {
            GoSummitDialogIconBadge(
                imageVector = Icons.Default.CheckCircle,
                tint = colors.primary,
                containerColor = colors.infoBg,
                borderColor = colors.infoBorder
            )
        },
        title = { Text("Simpan perubahan?") },
        confirmButton = {
            GoSummitConfirmButton(onClick = onSave, enabled = !isSaving) {
                Text("Simpan")
            }
        },
        dismissButton = {
            GoSummitDismissButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Batal")
            }
        }
    )
}
```

Use `GoSummitModalItem(selection)` when a dialog depends on a nullable selection, and pass `edgeToEdge = true` to `GoSummitDialog` for fullscreen viewers/croppers that draw behind system bars. Install `GoSummitNotificationLayer()` inside any future `ModalBottomSheet` window; `GoSummitDialog` already installs it.

## Validation

- **Unit tests** (`.\gradlew testDebugUnitTest --console=plain`): **172 / 172 passed** across 24 test suites, including `FeedbackNotificationsTest` (5/5: 3-second duration, sequential queueing across page disposal, manual dismiss, priority classification, and concise roster text).
- **Android instrumentation compilation** (`.\gradlew compileDebugAndroidTestKotlin --console=plain`): **PASSED**.
- **Connected Android tests** (`.\gradlew connectedDebugAndroidTest --console=plain` on `Pixel_8(AVD) - 14`): **18 / 18 active tests passed** (1 skipped: `WeatherLiveSmokeTest` when `-Pandroid.testInstrumentationRunnerArguments.weatherLive` is unset), including:
  - `FeedbackComponentsTest` (5/5): top-of-screen placement above navigation & surviving page navigation, dialog layer notification strictly clear of dialog card in screen coordinates (`notifScreenBottom < dialogTitleScreenTop`) with inside-body tap shield and clickable actions intact, exit-retained nullable selection and disabled destructive controls, accessible scrolling at `1.8f` font scale, and standalone `BookingFlowTheme` notification provider.
  - `ProfileRosterFeedbackTest` (1/1), `BookingFlowScreenTest` (6/6), `AuthScreenTest` (4/4), `ProfileScreenZeroStatsTest` (1/1), `ExampleInstrumentedTest` (1/1).
- **Visual inspection**: Verified rendered screenshots on `Pixel_8(AVD) - 14` across dark & light themes, `1.8f` font scale, confirmation + active notification overlay, standalone notification, and profile roster save flow (unclipped shadows, crisp hierarchy, zero notification/modal overlap).
