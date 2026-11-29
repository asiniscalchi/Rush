# Rush AS

Rush AS is an Android-only lyrics reader forked from [Rush by Shubham Gorai](https://github.com/shub39/Rush) and licensed under GPL-3.0. It searches LrcLib and Genius, saves lyrics to a list, and supports Fit to screen, appearance customisation, romanization, and backup. The fork uses a single Android flavor and removes Google Play integration, billing, analytics, share cards, desktop and iOS support, Rush Mode, and synced lyrics display.

## Build

```sh
./gradlew :androidApp:assembleInternal
```

Internal builds use signing settings from `~/.config/rush-signing/keystore.properties` when that file exists. See [androidApp/build.gradle.kts](androidApp/build.gradle.kts).

## License

See [LICENSE](LICENSE) for the GPL-3.0 terms.
