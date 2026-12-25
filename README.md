# Bolvi | Android auto-reply assistant

**[Download Bolvi 2.0.2 for Android](https://github.com/Adarsh130/Bolvi/releases/download/v2.0.2/Bolvi-2.0.2.apk)** · [Screenshots](#screenshots) · [Installation guide](#installation-guide) · [Troubleshooting](#troubleshooting) · [Developer guide](#developer-guide) · [License](LICENSE)

Bolvi drafts replies to one-to-one messages on **WhatsApp, Instagram and Facebook Messenger**. It uses your Gemini API key and Android’s notification reply button. Review drafts before sending, or let Bolvi respond automatically during the hours you choose.

## Screenshots

Captured on a **Realme 7** with an offline demo build of Bolvi 2.0.2. Profile details, conversations, connection status and activity are examples. Select any image to view it at full resolution.

| Home | Activity | Preview |
| :---: | :---: | :---: |
| [![Home with pause and resume controls](docs/screenshots/home.png)](docs/screenshots/home.png) | [![Activity with a ring chart and app filters](docs/screenshots/activity.png)](docs/screenshots/activity.png) | [![Preview with tone and language choices](docs/screenshots/preview.png)](docs/screenshots/preview.png) |
| **Settings** | **Profile** | **Schedule** |
| [![Dark mode reply settings](docs/screenshots/settings.png)](docs/screenshots/settings.png) | [![Profile editor with sample details](docs/screenshots/profile.png)](docs/screenshots/profile.png) | [![Daily schedule and weekday selection](docs/screenshots/schedule.png)](docs/screenshots/schedule.png) |

## Installation guide

You’ll need **Android 9 or newer**, an internet connection, your own Gemini API key and a supported messaging app with notifications and inline replies enabled. This release is intended for adults handling authorized business conversations with adults who know AI is involved.

### Install or update the app

1. On your phone, sign in to GitHub with an account that has access to this private repository. If a download link shows **404**, check which account is signed in.
2. [Download Bolvi-2.0.2.apk](https://github.com/Adarsh130/Bolvi/releases/download/v2.0.2/Bolvi-2.0.2.apk) or open the [release page](https://github.com/Adarsh130/Bolvi/releases/tag/v2.0.2) and select **Bolvi-2.0.2.apk** under **Assets**. The source archives are for developers.
3. Open the APK from **Downloads**. If Android prompts you, allow installation from the browser or file manager you used. You can turn that permission off again after installation.
4. Tap **Install** for a new installation or **Update** if you already have Bolvi. Open the app and check Home. Updates retain your settings, including whether auto-reply is active. If an update fails, keep your existing installation and check the [troubleshooting guide](#troubleshooting).

<details>
<summary>Verify the APK download (optional)</summary>

SHA-256 for the signed Bolvi 2.0.2 APK

```text
8a002b718c177e3bb2eabadeb7fadc639dfbe9839a358b81883545a501545494
```

</details>

### Set up your first reply

1. Fill out your profile or skip it. You can change your name, tone and language later under **Settings → My profile**.
2. Go to **Settings → Gemini connection**. Enter your key and tap **Verify & save**. Key verification and previews use Gemini and can incur charges. Use a paid project for personal information.
3. Try **Preview** with a fictional message. Tap **Generate reply** to see how it sounds without sending anything to a contact.
4. Open **Settings → Reply mode**. Choose **Approve before send** to review drafts on Home. Allow draft notifications if you also want **Send** and **Skip** actions in your notification tray.
5. Open **Settings → Notification access**, review the disclosure, then grant Bolvi notification access in Android settings. This permission lets Bolvi read notifications and is separate from permission to display drafts.
6. Return to **Home**, enable only the messaging apps you want and confirm **Resume replies**. Check **Activity** after the next eligible message. **Replied** means Bolvi handed the reply to the messaging app. Check the chat for delivery.

> **Before you start**  
> Fresh installs start paused with all messaging apps off. **Full auto** is the default mode and sends without review once started. Both modes send eligible text to Gemini before you can review a draft. Keep sensitive or confidential conversations out of automation. Use **Pause replies** on Home to stop.

## License

Copyright © 2026 Adarsh Paswan. All rights reserved.

The [Bolvi Proprietary License](LICENSE) allows you to install and run official builds for your own use, including internal business use. For source code reuse, modifications or redistribution, [request written permission](mailto:adarshpaswan314@gmail.com).

## Developer guide

**v2.0.2 · versionCode 8** · [Code map](#code-map) · [Reply pipeline](#reply-pipeline) · [Build](#build) · [Tests](#tests) · [Roadmap](#roadmap)

| Project fact | Value |
| --- | --- |
| Developer | Adarsh Paswan · [Support](mailto:adarshpaswan314@gmail.com) |
| Exact UI credit | Build with ❤️ by Adarsh Paswan |
| Release identity | `com.adarshpaswan.bolvi` · launcher `.Main` · service `.Listener` |
| Platform | Android 9+ (min 28), compile and target API 36 |
| Stack | Native Java, Android Views, XML resources, PowerShell, Android SDK tools |
| Release files | [GitHub Releases](https://github.com/Adarsh130/Bolvi/releases) · [Public signing certificate](release/bolvi-public.pem) |
| Distribution state | Version 2.0.2 was signed and installed on the Realme 7. Store submission and approval are unconfirmed. |
| Store assets | [Icon](store/icon-512.png) · [Feature graphic](store/feature-1024x500.png) · [Privacy page](store/privacy.html) |

## Premium changes and safety boundaries

The current signed APK (`release/Bolvi-2.0.2.apk`) was installed over 2.0.1 on the Realme 7. The unversioned APK and AAB are still v1.0.4. Listener.STYLE now guides Gemini to respond to feelings without inventing emotions for the owner. Preview and live replies share this instruction. The QA APK used a disposable in-memory identity on the BolviQA emulator. Never install it over the owner's release.

- **Appearance** in Settings follows System by default or forces Light or Dark. Main.palette, card, menu, button, chipsRow, press, tabBar and glyph implement the shared UI. Motion follows Android animator settings. Profile remains inside Settings.
- **Reply mode** defaults to Full auto even on upgrade. The new boolean `approve` is separate from the existing integer `mode`, which still gates live automation. Approve mode sends eligible text to Gemini before human review. [Drafts.java](app/Drafts.java) keeps drafts in process memory with elapsed-time tickets. Home displays them even if alerts are blocked. Optional alerts use the approvals channel, secret lock-screen visibility and explicit immutable intents to the private [DraftReceiver](app/DraftReceiver.java). Android 13+ requests notification permission when selecting approval. Denial keeps the in-app flow.
- **Approval checks.** Generation still requires fresh input. Send may occur after 90 seconds, within 10 minutes of draft creation. The one-shot ticket and map removal happen before invoking the callback. Listener checks the live session, channel, generation, exclusions, schedule, memory epoch, revision, package, identity, sender, original text, timestamps and reply action again. Approval bypasses only the generation age check. Failure is recorded in Activity. Skip never sends. Process loss, disconnect, removal, superseding posts and relevant controls invalidate drafts. Rule changes conservatively clear all pending drafts.
- **Contacts.** Use Activity's Exclude action or Settings → Excluded contacts (page 9). The app lists recent contacts only after eligible live notifications. [Controls.java](app/Controls.java) stores encrypted labels for up to 100 recent unblocked identities plus blocked contacts. Hashed identifiers, exclusion flags and timestamps are metadata. Activity rows accept an optional fourth field for a contact hash. Pre-upgrade entries cannot reliably identify contacts. Normally the listener requires a stable Android account person key or URI plus a peer identifier or conversation shortcut. Version 2.0.2 also recognizes WhatsApp direct shortcuts with an opaque notification tag when the owner ID is absent. The contact hash then covers the Android profile, package and direct shortcut across WhatsApp accounts. Only the current notification supplies context in this case. No persistent chat history is read or saved. An unresolved prior WhatsApp exclusion blocks fallback processing. Group, sender, freshness, sensitivity and reply-action checks remain in place. Missing identifiers cause a safe skip, even on apps supported by earlier versions. App identity changes can require re-exclusion. Never guess from a display name.
- **Manual takeover.** Off by default. Select 15, 30 or 60 minutes. Only outgoing turns visible in MessagingStyle can be detected. Dismissed, muted or in-app conversations, missing sender identity, restarts or suppressed notifications can prevent detection. Recent assistant echoes are compared locally. This is best effort.
- **Schedule** (page 8) defaults to Always. [Rules.java](app/Rules.java) evaluates current local time, including timezone changes. Monday is bit 0 and Sunday bit 6. The start is inclusive, end exclusive, and an overnight window belongs to its starting day. Equal times and no selected days are rejected. Generation and handoff are gated separately. There is no backlog replay when a window opens.
- **Preview** inputs and selectors apply only to previews. Custom accepts up to 600 characters and applies local sensitive-text filtering. Use fictional samples. Generating uses the saved key and displays elapsed time. The screen has no send action. Preview tone and language edits do not update the profile.
- **Local keys.** New preferences include appearance, approve, days, from, to, cool, rulesVersion and prefixes who., recent., block. and manual. Controls.edit bumps the version. Update both the in-app disclosure and hosted policy source for future data-flow changes.

## Start here if you are taking over

1. Work from the folder containing this README and [build.ps1](build.ps1). Read [the manifest](app/AndroidManifest.xml) first. It is the source of truth for version and identity. The parent workspace includes unrelated projects.
2. **Bolvi is the release app.** The sibling `../insta-reply/android/` is a separate development app, Hinglish Reply v8.6, package `local.hinglish.replies`, target 35. Its Java files, defaults, signing key and data are separate. Earlier UI work was mirrored manually. Confirm scope before mirroring a change. Never replace Bolvi with the development APK.
3. The sibling `../insta-reply/README.md` covers a separate Node/browser prototype and optional webhook. Bolvi runs on the phone without that server. There is no Gradle wrapper, React Native, Flutter, Compose, social account password or Meta webhook in this build.
4. Keep the current owner preferences below. Communicate with the owner in casual Hinglish. Prefer small, scoped edits. Keep secrets, device IDs, chat contents and signing material out of logs, commits and handoffs.
5. Use offline tests first. A running installation may be actively replying. Never switch on another listener for the same apps during testing. Confirm the target device and avoid interrupting an open form. No screenshots, live message tests, store uploads or external feedback submissions unless requested.

## Product and screen map

The owner prefers iOS-style grouped lists, rounded white cards, a light gray background, blue controls, large titles and a floating bottom bar. This is an Android app. UI text is mostly English. Replies follow the conversation or configured language.

| Screen | Page ID and entry point in [Main.java](app/Main.java) | Preserve |
| --- | --- | --- |
| Home | 0 · `dashboard()`, `channel()`, `refresh()` | Date, icon, original blue gradient card with chat illustration and compact white Pause/Resume button, app switches and three recent updates. The owner specifically restored this card. |
| Activity | 2 · `historyPage()`, `metrics()`, `recent()` | App selector, circular overview, tappable result counts, Reset, date groups, local time and pagination in batches of 20. Tap the ring for all results within the chosen app. |
| Preview | 7 · `previewPage()`, `selectSample()`, `test()` | Dedicated tab. Context, Casual, Thanks, Intro and Custom. The context sample includes a synthetic earlier owner reply. Generating uses Gemini and profile preferences. No inline send action. |
| Settings | 1 · `settingsHome()` | My profile, Gemini connection, chat memory, notification access, history, feedback and privacy. Keep Profile out of the navbar. |
| Gemini connection | 3 · `connectionPage()`, `keyDialog()`, `verifyKey()` | Key status, test time, latency, replace and remove. A failed replacement keeps the previous key. |
| Chat memory | 4 · `memoryPage()` | Pause/resume learning, inspect learned details and clear memory. |
| My profile | 5 · `profilePage()`, `saveProfile()` | Two-step onboarding and editor, live initials, example bubbles, tone/language selectors, writing preferences and optional sharing. |
| Privacy & support | 6 · `privacyPage()`, `report()` | Policy text, feedback, withdraw consent and erase local data. |

`open(dest)` rebuilds the view hierarchy. Tab order is **0, 2, 7, 1**. Pages 8 and 9 contain schedule and exclusion controls. Page 7 is a special case because IDs 3 and above generally identify subpages. Update `open`, `tabBar`, `refresh`, back navigation, window flags and saved state together when changing pages. Profile drafts use encrypted saved state. The UI uses a request counter named `check` to ignore stale async results. Keep network calls off the UI thread.

## First run and operating modes

- A fresh installation starts paused with channels, consent and memory off. A previous user preference was Instagram only. Preserve existing selections on update and let each new user opt in.
- Complete the profile or skip. Saving requires a name with a letter. Age is optional and validated from 18 through 120. Field limits for name, age, work, interests and style are 48, 3, 100, 140 and 200 characters respectively.
- Choose Match chat, Friendly or Professional tone. Language choices are Match chat, Hinglish, Hindi or English. The profile example is local. The **Preview tab** makes a real API call only when generation is requested.
- Enter a Gemini key in Settings. A connection test uses a sample prompt. The app rejects empty and OpenAI-style keys. The user supplies the key and API usage can incur charges.
- Review the in-app disclosure, confirm eligibility, grant Android notification access, select the intended apps and confirm Start on Home. The release disclosure limits use to authorized adult business chats. The policy instructs users to use a paid project for personal information and avoid confidential or sensitive content. The app cannot verify every recipient's age, authorization or project billing status.
- Pause from Home to stop automatic replies. Memory pause and memory deletion are separate operations. Withdrawing consent pauses automation and opens Android settings. Revoke system access there as needed. Removing the Gemini key pauses automation. Local erasure cannot revoke a Google key or remove messages already handed to another service.

## Code map

| Source | Responsibility |
| --- | --- |
| [Main.java](app/Main.java) | Single activity, navigation, custom glyphs and switches, consent, profile, sample preview, settings, status and reporting |
| [Channels.java](app/Channels.java) | Package allowlist, stable channel indexes and eligibility gate |
| [Listener.java](app/Listener.java) | Notification lifecycle, classification, concurrency, prompt, HTTP, parsing, cancellation and inline reply |
| [GeminiRetry.java](app/GeminiRetry.java) | Retry policy, time budget, Retry-After parsing and freshness guard |
| [ReplyText.java](app/ReplyText.java) | Output cleanup and detection of assistant echoes |
| [OwnerProfile.java](app/OwnerProfile.java) | Validation, age bands, relevant hints and payload composition |
| [Memory.java](app/Memory.java) | Thread identity, filtering, role inference, history, heuristics, encrypted persistence and pruning |
| [Vault.java](app/Vault.java) | Android Keystore key creation, AES-GCM encryption and decryption |
| [ActivityLog.java](app/ActivityLog.java) | Status classification, deduplication, migration and capped history |
| [Policy.java](app/Policy.java) | In-app policy text. Keep synchronized with [privacy.html](store/privacy.html). |
| [Resources](app/res) · [artwork.cjs](artwork.cjs) | Theme, adaptive icon and vectors. Artwork script derives store graphics from [mark.xml](app/res/drawable/mark.xml). |

## Reply pipeline

```text
Android notification → Listener.onNotificationPosted → channel and freshness checks
    → direct reply action + one-to-one text checks → debounce and rate limit
    → optional thread context + relevant profile hints → Gemini request
    → parse and filter → recheck active notification → RemoteInput → messaging app
    → local status and optional encrypted assistant turn
```

| Index | App | Accepted package |
| --- | --- | --- |
| 0 | Instagram | `com.instagram.android` |
| 1 | WhatsApp | `com.whatsapp` |
| 2 | Messenger / Facebook | `com.facebook.orca` or `com.facebook.katana`, message category only |

A matching package alone is insufficient. The posting app must expose a supported Android notification and a usable direct reply action. WhatsApp Business and Lite variants are outside this list. When adding a channel, audit fixed-size arrays, loops, filters, package queries, preference indexes and memory isolation. Preserve old numeric IDs.

1. Android binds the notification listener after access is granted. On connection it marks interrupted work, prunes memory and optionally learns from active notifications. It does not auto-send a backlog. Disconnection invalidates pending work.
2. `Channels.live` checks consent, channel switch, global `personal` flag, stored key and `mode == 2`. Skip summaries, missing titles and unsupported categories. Optional learning has its own checks and may run before direct-reply eligibility.
3. Require a free-form RemoteInput whose action creator matches the posting package. Check channel enable time, connection time, session start and the 90-second freshness window. Require explicit non-group metadata, MessagingStyle, a single peer and a current incoming text message. Ignore outgoing, ambiguous and media messages.
4. `Memory.clean` rejects empty text, cleaned text over 600 characters and patterns including credentials, payments, long digit sequences, links, @ signs and some prompt-injection phrases. Listener also checks raw length over 1,500 and other patterns. These are heuristics. They can miss sensitive content or reject ordinary messages.
5. A newer generation supersedes pending work for the same notification key. Debounce is 2.2 seconds. Duplicate suppression uses a token, 128 slots and a two-minute window. The global limiter admits five jobs per 60-second window before networking. Failed jobs still consume slots and retries can cause additional HTTP calls.
6. A single worker handles memory maintenance. A two-thread network pool requests replies. Session start, channel enable time, pending generation, memory epoch, profile revision and live notification identity guard against stale work.
7. In Approve mode, wait for explicit approval. Before handoff, re-read the active notification and compare package, title, message, post time and action. Send via the app's PendingIntent with RemoteInput. If the notification changed, skip. **Replied means passed to the app.** There is no delivery or read receipt.

Activity stores up to 100 status records across apps. Working entries can be replaced, repeated skips merged and echoes suppressed. Several early exits are silent. Treat the chart as a summary of retained updates, never as a complete inbox or lifetime delivery count.

## Gemini contract

- [Listener.java](app/Listener.java) uses HTTPS POST to `https://generativelanguage.googleapis.com/v1beta/models/gemini-3.1-flash-lite:generateContent` with the `x-goog-api-key` header. Redirects are disabled. Check both the request URL and UI strings when changing models.
- `STYLE` plus platform is the system instruction. The content is raw text when no hints or history exist, otherwise a JSON string. Treat every conversation field as untrusted. The assistant should match language, script, warmth, brevity and formality. Avoid invented commitments, personal facts, forced slang, markdown and signatures. No automatic AI prefix. If asked, disclose that this is the owner's AI assistant.
- Only the first candidate with finish reason `STOP` is used. Thought parts are ignored. A response starting with `SKIP` suppresses the reply. Empty or over-500-character output raises an error. `ReplyText.format` trims redundant AI prefixes. Model instructions are not a guarantee of correct behavior.
- Live requests use a deadline of notification post time plus 86 seconds. Preview uses a 60-second budget. Connect timeout is capped at 8 seconds and retry-managed read timeout at 24 seconds per attempt. Key verification calls `request` directly with a 20-second timeout.
- Up to three attempts for HTTP 408, 500, 502, 503, 504 and selected transient network failures. Backoff starts at 1.8 and 3.6 seconds plus jitter, respecting Retry-After and remaining budget. HTTP 429 and credential errors are not automatically retried. Never retry a send after handing it to the messaging app.

Illustrative synthetic request content with optional context and a saved profile. Fields vary by settings and conversation.

```json
{
  "incoming": "poster ka colour kya final tha?",
  "recent": [{"role": "owner", "text": "navy blue final hai"}],
  "ownerHints": {},
  "relationshipTone": "friendly",
  "ownerProfile": {"tone": "Friendly", "language": "Hinglish", "shareOnTopic": false}
}
```

## Storage and privacy boundaries

| Location | Contents |
| --- | --- |
| SharedPreferences `gemini` | Encrypted `sealed` key and `ownerProfileV1` profile. Settings, timestamps, connection results, duplicate tokens and `reply_history_v1` status metadata are separate preferences. |
| SharedPreferences `encrypted_threads` | Encrypted thread records keyed by hashed identity. Last-used timestamps are stored separately for pruning. |
| Android Keystore | Alias `reply.gemini.v1`. AES-256-GCM with per-encryption IV and 128-bit authentication tag. Vault stores Base64 IV and ciphertext separated by a dot. |
| Windows signing directory | Release signing credentials only. Completely separate from the user's Gemini key and Android Keystore. |

The manifest disables Android backup, debugging and cleartext traffic. Notification access is broad at the OS level. Code filters to enabled packages. Eligibility for memory and eligibility for sending differ. Never log a notification bundle, prompt, raw API error body, key, profile or chat. Use synthetic fixtures for debugging.

**Memory is local context selection.** It reads current and historic messages exposed in eligible notifications. It cannot retrieve an entire inbox, recover deleted chats or train the Gemini model. Roles are contact, owner and assistant. Inferred friendly, respectful, professional or family-like language is a heuristic. A display name alone is insufficient for persistent peer identity. The thread hash combines package, Android user, account, shortcut and peer identifiers. The premium listener blocks unstable identities before learning or generation.

- Keep up to 20 messages per persistent thread and 100 threads. Age filtering and pruning use a 30-day window during processing and maintenance. There is no exact-time background deletion guarantee. Derived facts in active threads may outlive the original turn.
- Up to 10 recent messages from the same chat may be sent with relevant hints. Profile style, tone, language and age band may be included. The profile's exact age field is omitted. With sharing enabled, keyword matches can add nickname, occupation or interests.
- With a saved profile, `OwnerProfile.compose` removes learned name, work, interest and age fields from `ownerHints`. Without a saved profile, learned hints may still appear. **The sharing toggle does not redact free text** in incoming messages, preferences or recent history. Keep sensitive data out of all three.
- `memoryEpoch` invalidates cleared history. `memoryRevision` invalidates in-flight work after preference or profile changes. Preserve these guards when editing storage or concurrency. Pausing recall does not erase existing threads.
- Feedback is voluntary. `Main.REPORT_URL` is currently empty. The fallback opens an email draft for review. The optional HTTPS path posts JSON like `{"report":"Example feedback"}` and expects `OK` on the first response line. No hosted reporting service is included.

## Build

Run PowerShell 7 on Windows from the Bolvi directory. Java compilation targets Java 8 bytecode using JDK 21. The build uses explicit paths in [build.ps1](build.ps1). Changing JAVA_HOME alone will not relocate every tool.

| Dependency | Expected location |
| --- | --- |
| JDK 21 | `C:\Program Files\Java\jdk-21` |
| Android SDK | `%LOCALAPPDATA%\Android\Sdk` with `platforms\android-36\android.jar`, Build Tools 36.0.0 and platform-tools for ADB |
| bundletool 1.18.3 | `%LOCALAPPDATA%\HinglishReply\tools\bundletool-all-1.18.3.jar`. Full build downloads it if absent and checks the pinned SHA-256. |
| Optional store artwork | Node.js and `@resvg/resvg-js` installed under `%LOCALAPPDATA%\HinglishReply\tools\node_modules`. Run `node artwork.cjs` from here only when regenerating the SVG and PNG assets. |

### Signing comes first

Both build modes sign release artifacts. The private PKCS12 file `bolvi-release.p12` and Windows-protected `password.dpapi` live under `%LOCALAPPDATA%\Bolvi\signing`. The alias is `bolvi`. Do not upload either file, print the password, commit credentials or delete the public certificate to bypass a mismatch. The DPAPI file depends on the original Windows credentials and environment. Arrange a private, recoverable backup with the owner before moving machines.

Existing signing certificate SHA-256

```text
0e505405a888ceae630b1ec808ef077eaab0e47dac52f9ee11f380d08e3cbfd4
```

The script can create signing material for a fresh project. For this existing release it checks the exported certificate against `release/bolvi-public.pem`. **On a machine without the original signing setup, run the offline tests below first.** Use a separate development identity for experimental signed builds. Never overwrite the production certificate or uninstall the owner's app to fix a signing mismatch.

### Release commands

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\jdk-21'
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
# Choose one command
.\build.ps1 -APKOnly
# Or build both signed artifacts
.\build.ps1
```

The script compiles resources with AAPT2, generates R.java, compiles top-level `app/*.java`, runs D8, packages and aligns the APK, signs and verifies it. A full build also links protobuf resources, constructs a base module, builds the AAB, signs with jarsigner and validates using bundletool. Tests under `app/tests` are excluded. Adding nested production source directories, changing the package or introducing multidex requires build script changes.

**APKOnly leaves the previous AAB untouched.** Before distributing, increment versionCode and update versionName in the manifest, run a full build, verify both artifacts and update this README. The build writes a GUID directory under TEMP. It does not automatically clean that directory.

## Tests

### Offline retry suite

Run from this directory. No Android device, Gemini key, signing credentials or network required. Keep assertions enabled with `-ea`.

```powershell
$jdk = 'C:\Program Files\Java\jdk-21\bin'
$out = (New-Item -ItemType Directory -Path (Join-Path $env:TEMP ([guid]::NewGuid()))).FullName
& "$jdk\javac.exe" --release 8 -encoding UTF-8 -d $out app/GeminiRetry.java app/Rules.java app/tests/RetryTest.java app/tests/RulesTest.java
if ($LASTEXITCODE) { throw 'Test compilation failed' }
& "$jdk\java.exe" -ea -cp $out com.adarshpaswan.bolvi.RetryTest
if ($LASTEXITCODE) { throw 'Retry tests failed' }
& "$jdk\java.exe" -ea -cp $out com.adarshpaswan.bolvi.RulesTest
if ($LASTEXITCODE) { throw 'Rules tests failed' }
```

RulesTest covers weekday boundaries, overnight windows, zone changes, exclusions, cooldown, draft expiry and competing claims after 90 seconds. The pure Java suite does not simulate Android delivery. Expected RetryTest output is `10 retry scenarios passed`. Coverage includes 503 recovery and exhaustion, cancellation, Retry-After, quota and authentication failures, timeout, 502 and success. This is a focused retry suite. It does not cover Android UI, memory isolation or delivery.

### Verify existing release files

Set JAVA_HOME as above. These checks read existing files. Use the pinned bundletool jar verified by the build script.

```powershell
$jdk = 'C:\Program Files\Java\jdk-21\bin'
$sdk = "$env:LOCALAPPDATA\Android\Sdk"
$bt = "$sdk\build-tools\36.0.0"
$bundletool = "$env:LOCALAPPDATA\HinglishReply\tools\bundletool-all-1.18.3.jar"
& "$bt\aapt.exe" dump badging release/Bolvi.apk | Select-String '^package:|^sdkVersion|^targetSdkVersion'
& "$bt\apksigner.bat" verify --print-certs release/Bolvi.apk
& "$bt\zipalign.exe" -c 4 release/Bolvi.apk
& "$jdk\jarsigner.exe" -verify release/Bolvi.aab
& "$jdk\java.exe" -cp $bundletool com.android.tools.build.bundletool.BundleToolMain validate --bundle=release/Bolvi.aab
Get-FileHash release/Bolvi.apk, release/Bolvi.aab -Algorithm SHA256
```

Check each command's exit status. Until a production rebuild, expect versionCode 5 and versionName 1.0.4 for the signed APK. Compare the signer with the fingerprint above. The current AAB verifies with self-signed certificate and missing timestamp warnings. Local validation does not establish store approval.

### Premium QA record

The v2 source compiled with AAPT2, javac and D8. The isolated BolviQA emulator ran a disposable test APK. UI hierarchy checks covered default light appearance, switching to Dark, 1.55 font scale and rotation on Custom Preview, notification permission denial with in-app fallback, schedule and empty contacts. A final rebuild launched with API target 36 and version code 6. Onboarding, Home, Activity, Replied filtering and the Reset confirmation were exercised again. Both offline test classes passed. No visual pixel audit, real user upgrade, live Gemini generation, platform DM, notification approval handoff or store upload was performed. Verify those flows separately with authorized test accounts before release.

### Device checks

Install only when the owner requested a device update. Select the intended serial explicitly. The APK is installable, the AAB is for distribution tooling.

```powershell
adb devices -l
$serial = Read-Host 'Target device serial'
adb -s $serial install -r --no-incremental release/Bolvi.apk
adb -s $serial shell am start -W -n com.adarshpaswan.bolvi/.Main
adb -s $serial shell dumpsys package com.adarshpaswan.bolvi | Select-String 'versionName=|versionCode='
```

| Scenario | Expected result |
| --- | --- |
| Fresh install in an isolated test environment | Optional onboarding, no channel enabled and no automatic sends before consent and Start |
| Existing install | Saved profile, key and app choices preserved. Home shows the correct state. |
| Profile | Validate nickname and age, edit tone, go back a step, rotate, save and reopen. Check draft and sharing controls. |
| Activity | Filter by app, tap Replied, reset, verify empty results, date grouping and pagination. Counts reflect retained statuses. |
| Preview | Selecting Context shows the synthetic earlier message. Switching samples never sends. Generate only with permission for a real Gemini request. |
| Synthetic notification fixtures | Reject group, unknown, multiple senders, self, old, media, sensitive text and missing or foreign direct reply actions. |
| In-flight changes | Newer notification, pause, channel disable, profile edit, clear memory or disconnect should prevent stale sends. |
| Memory | Separate contacts and accounts, validate rejection of unstable identities, deduplication, pruning and deletion. |

For v1.0.4, the retry suite, APK identity, signature, alignment, AAB signature and bundle structure were checked. Earlier Realme 7 checks covered Home, the Replied filter and Reset. The table is a regression plan, not a claim that every case has passed.

## Troubleshooting

| Symptom | First checks |
| --- | --- |
| No Activity entry | Check stable notification identity, exclusions, local time window and takeover cooldown. Confirm correct package, access, listener connection, consent, key, global switch and channel. Test with a fresh eligible notification. Suppressed notifications or missing inline actions can exit silently. |
| Repeated skips | Check group metadata, sender identity, freshness, sensitive patterns, rate limit and whether the notification was replaced or dismissed. Keep ambiguous chats excluded. |
| Replied but recipient saw nothing | Check the chat in the messaging app. Handoff does not confirm delivery. Avoid blind resends. |
| Duplicate replies | Check for both Bolvi and Hinglish Reply running, multiple automation tools or multiple notification keys. Inspect generation and duplicate guards using synthetic data. |
| Gemini 400 or 401 | Check request format and key validity through Settings. Do not ask for a raw key in chat. |
| Gemini 403 or 404 | Verify project permissions and configured model availability before changing code. |
| Gemini 429 | Check quota, credits and rate limits. Local notification limits and provider limits are independent. |
| Gemini 503 or timeout | Review retry status, connectivity and service availability. Respect the deadline and Retry-After. |
| Profile or memory seems absent | Verify app identity, memory toggle, stable thread identity, profile sharing and keyword matching. Old inbox history is unavailable. |
| Existing app will not update | Compare package, versionCode and signing certificate. Preserve app data while investigating. |

## Release work still open

- [ ] Host the privacy page publicly, verify its contact details and keep the app and hosted versions in sync. Confirm the stated feedback retention process, currently up to 90 days with documented exceptions.
- [ ] Decide how to operate in-app reporting. Configure and test a real HTTPS endpoint, review workflow and deletion process before relying on it. The email fallback requires another app.
- [ ] Check current store and Gemini requirements before submission. Review notification access, automatic messaging, adult use, AI reporting, personal data processing, reviewer access, content rating and data safety disclosures. Do not claim all processing is local.
- [ ] Confirm store identity, package availability, upload and distribution key strategy, release notes, listings and required graphics. Review the [Realme 7 screenshots](#screenshots) against the target store’s requirements.
- [ ] Test the signed candidate on representative Android versions using authorized test accounts. Obtain owner approval before publishing.

## Roadmap

These are ideas discussed with the owner. They are **not approved implementation tasks**.

| Area | Existing baseline | Possible extension |
| --- | --- | --- |
| Personalization | Explicit profile and same-thread tone hints | Better style adaptation, mood cues and editable contact-specific instructions |
| Control | Per-app switches, global pause and stale notification checks | Per-contact exclusions, VIP rules, schedules and a manual takeover cooldown |
| Preview | Four fixed samples and custom input | Side-by-side style comparison |
| Activity | Up to 100 status entries | Weekly analytics with explicit retention and privacy decisions |
| Interface | Light, dark and system appearance | Custom accent themes, optional haptics, biometric lock and widget |
| Integrations | Gemini text generation | Additional providers, optional encrypted export and restore, reminders or summaries after privacy review |
| Audio | Media skipped | Assess authorized audio access and consent before considering transcription |

## Instructions for the next agent

Read the relevant source files before editing. Preserve the package, signing identity, channel IDs and existing preference keys. Keep group skipping, consent and last-moment send validation intact. For UI changes, preserve the restored Home card, Settings-only profile and dedicated Preview tab. For changes affecting data flow, update disclosures and tests alongside code. Report what changed, which checks actually ran, what remains unverified and whether a real device, live API or external service was used.
