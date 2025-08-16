# masterplan.md

## 📱 App Name (TBD)

A productivity and focus-enhancing Android app that blocks distracting apps and websites, inspired by AppBlock, with a unique twist — **customizable, community-powered block screens** to make staying focused more engaging and effective.

---

## 🎯 App Overview and Objectives

- Help users reduce screen time, stay focused, and build healthy digital habits
- Allow users to schedule and control when and how distractions are blocked
- Provide a unique experience with engaging, customizable block screens
- Build a supportive community around focus and productivity

---

## 🎯 Target Audience

- Students looking to reduce social media distraction while studying
- Professionals needing focus during work hours
- Parents who want to manage screen time for their kids
- Anyone wanting to build digital discipline with more engaging tools

---

## ✂️ Feature Roadmap (Cut-wise)

### 🔹 Cut 1 – MVP (Core Features)

- App & website blocking by schedule or quick toggle
- Accessibility service usage to enforce blocks
- Simple schedule builder (by day, time, category)
- Quick Block mode (timer-based blocking)
- Basic notification blocking
- Customizable block screen (upload image, gif, short video)
- Language support (top 5–10 global languages)
- Light/dark theme, modern intuitive UI
- Local storage of block preferences

### 🔸 Cut 2 – Core Expansion

- Community block screen gallery (with opt-in sharing)
- Browse/download public block screen designs
- Add launch count blocking (limit app opens)
- PIN protection for settings/schedule changes
- Basic usage stats per app (time, launches)
- In-app backup/restore (local or Google Drive)

### 🔶 Cut 3 – Advanced Features

- Strict Mode (schedule locks, cooldown timers)
- Location/Wi-Fi-based block triggers
- Custom block screen types (templates, timers)
- Approval/moderation for shared content
- Premium features and monetization
- Block uninstall and anti-bypass systems

---

## 🏗️ High-Level Technical Stack Recommendations

### Android Platform

- **Language**: Kotlin (modern, Android-optimized)
- **UI Framework**: Jetpack Compose (declarative, scalable)
- **Storage**: Room DB or DataStore for local preferences
- **Media Handling**: ExoPlayer for video/gif playback
- **Permissions**: Accessibility Service, Usage Stats Access, Notification Listener
- **Multilingual Support**: Android string resource system with translations
- **Backend (Cut 2+)**: Firebase (for block screen uploads/downloads)

---

## 🗃️ Conceptual Data Model

- **UserSettings**: schedules, blocked apps, preferences
- **BlockScreen**: id, type (image/gif/video), content URL, creator, isPublic
- **FocusSession**: startTime, endTime, triggerType, appsBlocked
- **Stats**: appId, totalTimeUsed, launchCount

---

## 🎨 UI & UX Design Principles

- Clear onboarding flow with focus examples
- Visual block schedule editor (calendar-style)
- Smooth transitions between blocked/unblocked states
- Encouraging tone in block screens and notifications
- Customizable theme (light/dark/maybe focus themes)
- Language toggle and auto-detection

---

## 🔐 Security & Permissions Considerations

- Accessibility Service with fallback onboarding
- Permission rationale dialogs with education
- PIN-based protection for settings
- Prevent easy uninstall (Cut 3)
- Block screen content filtering in later stages

---

## 🧩 Potential Technical Challenges

- Avoiding loopholes in blocking (e.g. multi-window, recent apps)
- Ensuring smooth media playback in custom block screens
- Handling battery optimizations and background restrictions
- Multi-language content syncing for UI and community content

---

## 🌱 Future Expansion Possibilities

- AI-curated block screen suggestions
- Community challenges for digital detox
- Syncing across devices
- Widgets and notification controls
- Chrome/desktop extensions

---

Let me know what you'd like to adjust, expand, or dive deeper into!
