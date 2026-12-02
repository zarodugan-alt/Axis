# Live Testing

Live testing requires a **dedicated Telegram test account** (not your personal
account), a real Android device or emulator, your own API ID/hash from
my.telegram.org, and network access to Telegram.

**Never run destructive automated tests against a personal account.**

## Prerequisites

1. Build TDLib (`tools/tdlib/build-local.sh`).
2. `./gradlew assembleDebug` (debug APK).
3. Install on a device/emulator.
4. Enter your API ID/hash in Settings → Telegram connection → API credentials.

## Test procedure

| # | Test | Expected |
|---|------|----------|
| 1 | Enter API ID/hash; "Save on this device" | Credentials saved encrypted; hash masked |
| 2 | Log in with phone + code | Reaches `Ready`; session restores on restart |
| 3 | Restart app | Reaches `Ready` without re-entering phone/code |
| 4 | Create private storage channel | Channel created; marked owned/writable |
| 5 | Connect public channel (@username) | Resolved; confirmation shown before joining |
| 6 | Connect private channel (invite link) | Joined after confirmation |
| 7 | Upload small original file | Uploads; progress shown; SHA-256 matches after download |
| 8 | Upload large original file | Uploads in stages; progress genuine (TDLib updateFile) |
| 9 | Kill process mid-upload; restart | No uncontrolled duplicate; reconciliation resumes |
| 10 | Index channel history | Paginated; resumable; transactional |
| 11 | Edit/delete message in Telegram | Item caption/file refreshed; deletion marked unavailable |
| 12 | Download + SAF export | File exported to user-selected destination |
| 13 | Local video playback (Media3) | Plays downloaded video |
| 14 | Offline browsing | Cached items browsable without network |
| 15 | FTS search | Returns matching filename/caption/source/tag |
| 16 | Create nested folder; add item | Item appears in folder; Telegram message untouched |
| 17 | Remove item from folder | Item remains; Telegram message not deleted |
| 18 | Disconnect source | Source marked disconnected; channel not left/deleted |
| 19 | Export / restore index | Versioned export imports without duplicates |
| 20 | Log out + erase local data | Session cleared; credentials/DB removed |
| 21 | Protected/inaccessible content | Actionable error; no bypass |

## What must NOT be claimed

- No live Telegram testing without a real account/device.
- No claim that public channels are reliable backup.
- No claim of end-to-end encryption for private channels.

## Commands

```bash
./gradlew assembleDebug
# install on device, then run the table above manually
./gradlew connectedAndroidTest   # instrumentation tests on device
```
