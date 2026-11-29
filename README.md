## Radar Sound Extension for Hammerhead Karoo

[![Build](https://github.com/itxsvv/kxradar/actions/workflows/android.yml/badge.svg)](https://github.com/itxsvv/kxradar/actions/workflows/android.yml)
![GitHub Downloads (specific asset, all releases)](https://img.shields.io/github/downloads/itxsvv/kxradar/app-release.apk)

![image](logo.png)

Hammerhead Karoo extension that allows configuring radar alerts.

## Requirements

<font color="red">**You must disable the default radar sound in the Karoo settings.</font>\
Go to Profiles -> Your profile -> Audio Alerts -> Disable RADAR**\
\
![DisableAudioAlerts](audioalerts.jpg)

## Installation

Karoo 3

1. [LINK to APK](https://github.com/itxsvv/kxradar/releases/latest/download/app-release.apk)\
   Share this link with the Hammerhead Companion App.

Karoo 2:

1. Download the APK from the [releases page](https://github.com/itxsvv/kxradar/releases)
2. Set up your Karoo for sideloading. DC Rainmaker has a
   great [step-by-step guide](https://www.dcrainmaker.com/2021/02/how-to-sideload-android-apps-on-your-hammerhead-karoo-1-karoo-2.html).
3. Install the app by running `adb install app-release.apk`.

## Usage
**Radar**
Set the frequency and duration of the sound, and tap ‘Save.’\
![Screenshot](kxradar_screen1.png)![Screenshot](kxradar_screen2.png)

## Known issues
If you add a new radar, a device restart is required.

## Links

Official SDK
[karoo-ext source](https://github.com/hammerheadnav/karoo-ext)\
Specail thanks to   
**timklge** [github](https://github.com/timklge?tab=repositories)  
...
