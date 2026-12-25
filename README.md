<div align="center">
  <img src="store/icon-512.png" width="92" alt="Bolvi app icon">
  <h1>Bolvi</h1>
  <p><strong>AI replies for WhatsApp, Instagram and Facebook Messenger on Android</strong></p>
  <p>Version 2.0.2 &nbsp;·&nbsp; Android 9+ &nbsp;·&nbsp; Hindi, Hinglish and English</p>
  <p><a href="https://github.com/Adarsh130/Bolvi/releases/download/v2.0.2/Bolvi-2.0.2.apk"><strong>Download the Android APK</strong></a> &nbsp;·&nbsp; <a href="#screenshots">Screenshots</a> &nbsp;·&nbsp; <a href="#installation">Installation</a> &nbsp;·&nbsp; <a href="#setup">Setup</a></p>
</div>

Bolvi uses Google Gemini to draft replies to **one-to-one text messages**. You choose which apps it handles, how replies should sound and when it can respond. Review each draft yourself or let Bolvi send replies automatically during your working hours.

## How Bolvi works

When a supported app shows a new message with a **Reply** button, Bolvi checks your schedule, contact exclusions and chat type. It sends eligible text and permitted context to Gemini using your own API key. Before replying, it checks that the original notification still matches the conversation.

| Reply mode | What happens |
| --- | --- |
| **Approve before send** | Read the message and draft on Home or in a Bolvi notification. Choose **Send** or **Skip**. Drafts expire after 10 minutes. |
| **Full auto** | Bolvi hands the reply to the messaging app without waiting for you. Tap **Pause replies** on Home to stop. |

> [!IMPORTANT]
> **Both modes send eligible text to Gemini.** Approval controls what reaches the contact. Keep sensitive or confidential conversations out of automation. Use Bolvi for authorized business conversations with adults who know AI is involved.

### Make replies sound like you

- **Tone and language** — Match the sender’s style or choose Friendly or Professional. Set Hindi, Hinglish or English, and add preferences such as “Keep replies short, use aap and avoid emojis.”
- **Preview** — Try a sample conversation or type a fictional message of up to 600 characters. Compare tones and languages without changing your saved profile or sending a message to a contact.
- **Optional chat memory** — Bolvi can use up to 10 earlier messages from the same chat to understand references. It learns from notification history available on your phone and cannot import your entire inbox.

### Decide when to step in

| Control | What you can do |
| --- | --- |
| Schedule | Choose days and local hours, including overnight shifts. Messages missed outside the window are not queued for later. |
| Excluded contacts | Exclude a recognized chat from Activity or manage recent contacts in Settings. |
| Takeover cooldown | Pause one chat for 15, 30 or 60 minutes after you reply yourself. Detection depends on Android showing your outgoing message. |
| Activity | Filter the last 100 updates by app and result. **Replied** means the messaging app accepted the handoff. Check the conversation for delivery. |

## Screenshots

Captured on a **Realme 7** using an offline demo build. The profile, messages, connection state and activity are sample data. Select any screenshot to view it at full resolution.

| Home | Activity | Preview |
| :---: | :---: | :---: |
| [![Home with app switches and the resume button](docs/screenshots/home.png)](docs/screenshots/home.png) | [![Activity ring and recent replies](docs/screenshots/activity.png)](docs/screenshots/activity.png) | [![Hinglish preview with tone and language controls](docs/screenshots/preview.png)](docs/screenshots/preview.png) |
| **Settings** | **Profile** | **Schedule** |
| [![Reply settings in dark mode](docs/screenshots/settings.png)](docs/screenshots/settings.png) | [![Profile editor with sample details](docs/screenshots/profile.png)](docs/screenshots/profile.png) | [![Schedule with start time, end time and weekdays](docs/screenshots/schedule.png)](docs/screenshots/schedule.png) |

## Installation

You’ll need **Android 9 or newer**, internet access, a Gemini API key and at least one supported messaging app with notifications and inline replies enabled. Bolvi is intended for professional users aged 18 or older.

1. Sign in to GitHub on your phone with an account that has access to this private repository.
2. [Download Bolvi-2.0.2.apk](https://github.com/Adarsh130/Bolvi/releases/download/v2.0.2/Bolvi-2.0.2.apk) or choose **Bolvi-2.0.2.apk** under **Assets** on the [release page](https://github.com/Adarsh130/Bolvi/releases/tag/v2.0.2).
3. Open the APK from **Downloads**. If Android asks, allow installation from the browser or file manager you used. You can switch that permission off after installation.
4. Tap **Install** or **Update**. Updating an existing installation preserves your settings, so check Home to see whether replies are already active.

## Setup

**New installations start paused.** All messaging apps and chat memory start off. Full auto is the default reply mode, so choose approval before starting if you want to review drafts.

1. **Personalize your replies.** Complete the optional profile or skip it. You can edit it later under **Settings → My profile**.
2. **Connect Gemini.** Open **Settings → Gemini connection**, enter your own API key and tap **Verify & save**. Gemini requests can incur charges. Use a paid project for personal information.
3. **Try a preview.** Open **Preview**, choose a sample and tap **Generate reply**. This calls Gemini without contacting anyone.
4. **Choose your controls.** Under **Settings → Reply mode**, select **Approve before send** for a first run. Set your schedule and cooldown. If you decline draft alerts, you can still review drafts on Home.
5. **Grant notification access.** Read the disclosure under **Settings → Notification access**. Android grants broad notification visibility. Bolvi filters for the supported apps you enable. This permission is separate from draft alerts.
6. **Start with one app.** On **Home**, enable the app you want, tap **Resume replies** and confirm. Check **Activity** after the next eligible message.

### When a message is skipped

Bolvi skips groups, media, unclear chat identities and messages that trigger sensitive-text filters. A dismissed notification or a missing **Reply** action can also prevent a response. If you see a skip, check the reason in **Activity**, then review the app switch, schedule, exclusions and cooldown.

On WhatsApp, Bolvi can recognize some direct chats even when the notification omits the account ID. In that case, it uses only the current notification for context. Exclusions for that chat shortcut apply across WhatsApp accounts in the same Android profile.

### Your data

Bolvi encrypts your API key, profile and saved chat contents on your phone. Gemini receives eligible message text, reply preferences and any permitted profile or memory context. Pausing memory stops learning and recall. To delete saved threads, choose **Settings → Chat memory → Clear chat memory**. You can withdraw consent or erase local data under **Settings → Privacy**.

---

<div align="center">Build with ❤️ by Adarsh Paswan</div>
