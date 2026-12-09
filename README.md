<div align="center">

![Typewriter for Android — Light OFF & Light ON](assets/banner.jpg)

# ⌨️ Typewriter for Android

**A tactile, distraction-free vintage typewriter writing app for Android built with Kotlin & Jetpack Compose.**

[![Latest Release](https://img.shields.io/github/v/release/1227akash/Typewriter-for-Android?style=for-the-badge&color=D49234)](https://github.com/1227akash/Typewriter-for-Android/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.0-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=for-the-badge&logo=android&logoColor=white)](https://developer.android.com/jetpack/compose)

</div>

---

## ✨ Overview

**Typewriter for Android** brings the nostalgic, focused feel of a mechanical typewriter to your Android phone. Designed for journaling, letters, poetry, and distraction-free thinking, it pairs a curved-top paper canvas with a live-tracking mechanical rail, vintage ink-ribbon styling, and a cozy night-writing lamp—with **unlimited text** (`∞`) and full **English & Hindi** support.

---

## 🎯 Key Features

| Feature | Description |
| :--- | :--- |
| **🕹️ Moving Capsule & T-Bar Strike** | A glossy 3D pill capsule glides smoothly along a dark metallic rail to track your cursor, complete with a T-bar hammer that strikes on every keystroke. |
| **🔦 Night-Writing Lamp** | Toggle the warm cone-shaped spotlight beam that shines directly from the capsule's glowing slit onto your active words, softly fading with distance. |
| **🖋️ Vintage Ink & Paper Textures** | Choose between *Fresh*, *Seasoned*, *Worn*, and *Clean* ink ribbon wear, and *Cream Flat*, *Cream Curved*, *Parchment*, *Crisp White*, or *Night Paper*. |
| **🌐 Hindi & English Support** | Authentic monospace typewriter styling with per-character ink variation for both **English (Latin)** and **Hindi (Devanagari)** scripts. |
| **🔊 Mechanical Sound & Volume** | Zero-latency synthesized keystroke, spacebar, backspace, and carriage-return bell sounds with a **Sound Volume** slider (`5%–100%`) and haptic feedback. |
| **🗂️ Paper Archive & Backup** | Room-backed local storage with full-text search, **Named Box Dividers**, **Flower Tabs**, **Monthly Groupings**, and **JSON Backup Export**. |
| **♾️ Unlimited Writing** | Write as much as you want with no character limits. |

---

## 📥 Download

Download the latest optimized Release APK directly from the [**GitHub Releases**](https://github.com/1227akash/Typewriter-for-Android/releases) page.

> **Note:** If Google Play Protect shows *"App scan recommended"* when sideloading, tap **More details → Install anyway**.

---

## 🛠️ Tech Stack

- **Language:** Kotlin 2.1.0
- **UI:** Jetpack Compose (Material 3, Custom `Canvas` + `BlurMaskFilter` + Spring Physics)
- **Persistence:** Room Database & DataStore Preferences
- **Audio:** Low-latency PCM `AudioTrack` Synthesizer
- **CI/CD:** GitHub Actions (Automated Release APK builds)
