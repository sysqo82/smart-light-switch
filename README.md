# Smart Light Switch

An Android app for controlling smart light switches – the kind that work with the Smart Life / Tuya apps – with some extra automation those apps don't offer.

## What you can do

- **Log in** with your smart-home account and see all your switches.
- **Add new switches** by pairing them from inside the app.
- **Turn switches on and off** with a tap.
- **Set up "if this, then that" timers** – for example:
  > *When the hallway light turns ON, turn it OFF again after 10 minutes.*

  Great for lights that tend to get left on. Rules can be switched on or off whenever you like, and they keep working in the background even when the app is closed.

## How it's built

- **Language:** Kotlin, native Android (Android 6.0 / API 23 and up).
- **Controlling the switches:** the official **Tuya Smart Home SDK** (also called ThingClips), which handles logging in, pairing devices and sending on/off commands.
- **Automation rules:** saved on the phone. A background service watches for switches changing, and Android's **AlarmManager** fires the timed actions.

## Running it yourself

1. Sign up for a free developer account at [iot.tuya.com](https://iot.tuya.com) and create a Smart Home app to get an app key and secret.
2. Copy `local.properties.example` to `local.properties` and paste those in.
3. Download Tuya's security file from the same site and put it in `app/libs/`.
4. Open the project in Android Studio and run it on your phone.
