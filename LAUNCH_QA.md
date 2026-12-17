# Donut — pre-release QA checklist

A successful build alone does not prove the app is bug-free.

## Automated checks
- [ ] Embedded HTML JavaScript syntax check passes.
- [ ] Android lint passes without errors.
- [ ] Debug and release variants compile.
- [ ] Debug APK installs and launches.

## Real-device checks
Test on the creator's Infinix Hot 40i (Android 13) and one newer Android device.
- [ ] Fresh install opens without a blank screen or crash.
- [ ] App survives background/foreground and screen lock/unlock.
- [ ] Android Back closes Settings first, then the side drawer, then exits on API 26–36 (including predictive Back on API 33+).
- [ ] Keyboard opens, resizes the composer, and does not cover Send.
- [ ] Empty messages cannot be sent; 1,000-character limit is enforced.
- [ ] All seven guide categories return relevant offline content.
- [ ] Random/unmatched text gets an honest not-found message, not a fake AI answer.
- [ ] Chat history survives force-stop and relaunch.
- [ ] History search, delete, clear history, and clear settings work.
- [ ] Text size and high-contrast settings persist.
- [ ] Airplane mode confirms all current guide features work.
- [ ] No voice button claims to work before recorded voice assets are bundled.
- [ ] Bug reports and feedback open the Android share sheet only after user action.
- [ ] Bug reports contain diagnostics and recent app errors but never chat history.
- [ ] Error log stores only the last 10 short JavaScript errors locally.
- [ ] No unexpected network traffic is observed.
- [ ] App remains usable during low-memory and thermal-warning conditions.
- [ ] App icon, launcher label, splash screen, and app name are correct.
- [ ] Rotation and small-screen layouts do not clip content.

## Release gate
Do not call the app production-ready until all applicable real-device items are tested and the release is signed with the permanent private signing key. The CI debug APK is for testing, not Play Store upload.
