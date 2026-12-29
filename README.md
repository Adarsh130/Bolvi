<div align="center">
  <img src="store/icon-512.png" width="92" alt="Bolvi app icon">
  <h1>Bolvi</h1>
  <p><strong>AI replies for WhatsApp, Instagram and Facebook Messenger on Android</strong></p>
  <p>Version 2.1.9 &nbsp;·&nbsp; Android 9+ &nbsp;·&nbsp; Hindi, Hinglish and English</p>
  <p><a href="https://github.com/Adarsh130/Bolvi/releases/download/v2.1.9/Bolvi-2.1.9.apk"><strong>Download the Android APK</strong></a> &nbsp;·&nbsp; <a href="#screenshots">Screenshots</a> &nbsp;·&nbsp; <a href="#installation">Installation</a> &nbsp;·&nbsp; <a href="#setup">Setup</a></p>
</div>

Bolvi uses Google Gemini to draft replies to **one-to-one text messages**. You choose which apps it handles, how replies should sound and when it can respond. Review each draft yourself or let Bolvi send replies automatically during your working hours.

## How Bolvi works

When a supported app shows a new message with a **Reply** button, Bolvi checks your schedule, contact exclusions and chat type. It sends eligible text and permitted context to Gemini using your own API key. Before replying, it checks that the original notification still matches the conversation.

| Reply mode | What happens |
| --- | --- |
| **Approve before send** | Read the message and draft on Home or in a Bolvi notification. Choose **Send** or **Skip**. Drafts expire after 10 minutes. |
| **Full auto** | Bolvi hands the reply to the messaging app without waiting for you. Tap **Pause** on Home to stop. |

> [!IMPORTANT]
> **Both modes send eligible text to Gemini.** Approval controls what reaches the contact. Keep sensitive or confidential conversations out of automation. Use Bolvi for authorized business conversations with adults who know AI is involved.

### Make replies sound like you

- **AI label** — In **Settings → Auto-reply behavior → AI label**, turn on the optional prefix to show **AI · Haan bhai 😊** instead of **Haan bhai 😊**. It starts off and applies to new replies across all connected apps, approval drafts and Preview. Existing drafts and saved replies keep their original text.
- **Tone and language** — Match the sender’s style or choose Friendly or Professional. Set Hindi, Hinglish or English, and add preferences such as “Keep replies short, use aap and avoid emojis.”
- **Preview** — Try a sample conversation or type a fictional message of up to 600 characters. Compare tones and languages without changing your saved profile or sending a message to a contact.
- **Optional chat memory** — Bolvi can use up to 10 earlier messages from the same chat to understand references. Choose a 24-hour, 7-day or 30-day context window. It learns from notification history available on your phone and cannot import your entire inbox.

### Decide when to step in

| Control | What you can do |
| --- | --- |
| Schedule | Choose days and local hours, including overnight shifts. Messages missed outside the window are not queued for later. |
| Excluded contacts | Exclude a recognized chat from Activity or manage recent contacts in Settings. |
| Reply spacing | Set a delay of 1, 5, 15 or 60 minutes per contact. Choose Instant for no added delay. Optional batching waits eight seconds for rapid messages. |
| Takeover cooldown | Pause one chat for 15, 30 or 60 minutes after you reply yourself. Detection depends on Android showing your outgoing message. |
| Activity | Filter the last 100 updates by app and result. **Replied** means the messaging app accepted the handoff. Tap **View reply** on new replies to read the outgoing text. Check the conversation for delivery. |

Bolvi can start **15 reply attempts per minute** across all connected apps. Attempts count even when generation fails. Your Gemini quota and per-contact cooldown still apply.

### Review replies and chat memory

- **Home or Activity → View reply** opens a saved outgoing message with the app, time and contact when available. Older entries without saved text show a status. Excluding a contact requires a separate confirmation.
- **Settings → Chat memory → View learned details** opens a full page showing chat and message counts for the selected time window, profile hints and estimated tone by chat. The back arrow returns to Chat memory.
- **Settings → Privacy → Save sent replies** controls future reply storage. **Clear saved replies** removes saved reply text while preserving activity statuses. Chat memory and messages in the original messaging apps are separate.

## Screenshots

Captured on a **Realme 7** using an offline demo build. The profile, messages, connection state and activity are sample data. Select any screenshot to view it at full resolution.

| Home | Activity | Preview |
| :---: | :---: | :---: |
| [![Home with app switches and the resume button](docs/screenshots/home.png)](docs/screenshots/home.png) | [![Activity ring and recent replies](docs/screenshots/activity.png)](docs/screenshots/activity.png) | [![Hinglish preview with tone and language controls](docs/screenshots/preview.png)](docs/screenshots/preview.png) |
| **Saved reply** | **Chat memory** | **Learned details** |
| [![Centered reply with separate contact action](docs/screenshots/reply.png)](docs/screenshots/reply.png) | [![Chat memory and context options](docs/screenshots/memory.png)](docs/screenshots/memory.png) | [![Profile hints and chat tones](docs/screenshots/learned.png)](docs/screenshots/learned.png) |
| **Settings** | **Profile** | **Schedule** |
| [![Reply settings in dark mode](docs/screenshots/settings.png)](docs/screenshots/settings.png) | [![Saved profile with Edit profile button](docs/screenshots/profile.png)](docs/screenshots/profile.png) | [![Schedule with start time, end time and weekdays](docs/screenshots/schedule.png)](docs/screenshots/schedule.png) |
| **Cooldown** | **About** | **Feedback** |
| [![Per-contact wait times and batching](docs/screenshots/cooldown.png)](docs/screenshots/cooldown.png) | [![Version, release notes and policies](docs/screenshots/about.png)](docs/screenshots/about.png) | [![Feedback topics and optional version information](docs/screenshots/feedback.png)](docs/screenshots/feedback.png) |

## Installation

You’ll need **Android 9 or newer**, internet access, a Gemini API key and at least one supported messaging app with notifications and inline replies enabled. Bolvi is intended for professional users aged 18 or older.

1. Open the [official Bolvi releases](https://github.com/Adarsh130/Bolvi/releases) on your Android phone.
2. [Download Bolvi-2.1.9.apk](https://github.com/Adarsh130/Bolvi/releases/download/v2.1.9/Bolvi-2.1.9.apk) or choose **Bolvi-2.1.9.apk** under **Assets** on the [release page](https://github.com/Adarsh130/Bolvi/releases/tag/v2.1.9).
3. Open the APK from **Downloads**. If Android asks, allow installation from the browser or file manager you used. You can switch that permission off after installation.
4. Tap **Install** or **Update**. Updating an existing installation preserves your settings, so check Home to see whether replies are already active.

## Setup

**New installations start paused.** All messaging apps and chat memory start off. Full auto is the default reply mode, so choose approval before starting if you want to review drafts.

1. **Personalize your replies.** Complete the optional profile or skip it. You can edit it later under **Settings → your profile → Edit profile**.
2. **Connect Gemini.** Open **Settings → Gemini connection**, enter your own API key and tap **Verify & save**. Gemini requests can incur charges. Use a paid project for personal information.
3. **Try a preview.** Open **Preview**, choose a sample and tap **Generate reply**. This calls Gemini without contacting anyone.
4. **Choose your controls.** Under **Settings → Reply mode**, select **Approve before send** for a first run. Set your schedule and cooldown. If you decline draft alerts, you can still review drafts on Home.
5. **Grant notification access.** Read the disclosure under **Settings → Notification access**. Android grants broad notification visibility. Bolvi filters for the supported apps you enable. This permission is separate from draft alerts.
6. **Start with one app.** On **Home**, enable the app you want, tap **Resume** and confirm. Check **Activity** after the next eligible message.

### When a message is skipped

Bolvi skips groups, media, unclear chat identities and messages that trigger sensitive-text filters. A dismissed notification or a missing **Reply** action can also prevent a response. If you see a skip, check the reason in **Activity**, then review the app switch, schedule, exclusions and cooldown.

On WhatsApp, Bolvi can recognize some direct chats even when the notification omits the account ID. In that case, it uses only the current notification for context. Exclusions for that chat shortcut apply across WhatsApp accounts in the same Android profile.

### Appearance and support

Choose Light, Dark or System in **Settings → Appearance**. Open **Settings → About Bolvi** for release notes, privacy information and font licenses. **Send feedback** opens an email draft for review. App and Android versions are optional. Leave out private messages and API keys.

### Your data

Bolvi encrypts your API key, profile and saved chat contents on your phone. Gemini receives eligible message text, reply preferences and any permitted profile or memory context. Pausing memory stops learning and recall. To delete saved threads, choose **Settings → Chat memory → Clear cached chat memory**. Sent replies are encrypted locally by default within the last 100 activity updates. You can stop saving replies, clear their text, withdraw consent or erase local data under **Settings → Privacy**.

---

<div align="center">Build with ❤️ by Adarsh Paswan</div>
