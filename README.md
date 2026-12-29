# Currency Widget

<p align="center"><img src="docs/icon.png" width="160" alt="Currency Widget icon"></p>

Android home screen widget for exchange rates for every country, in a monochrome Nothing widgets style. Black, white and grey, clean large rate number, no clutter.

Version 1.7. Minimum Android 8. Internet permission only, used to fetch exchange rates.

## Features

- Real Android home screen widget, resizable, 4 by 2 target size
- Choose which countries to show when you add the widget. No fixed default pair
- Each widget can show a different country pair. Add as many widgets as you like
- 175 currencies with country names, searchable by country, currency name or code
- Widget shows the chosen pair, the rate for 1 unit, the value for 100 units and the updated time in Bahrain
- Updates every hour automatically. Tap the widget to refresh at once
- Application screen with converter both ways, swap button, favourite pairs and popular rates
- Popular rates list for 1 BHD to INR, USD, EUR, GBP, AED, SAR, QAR, KWD, OMR, PKR, BDT and PHP
- Last saved rate is shown offline, with its updated time
- Nothing style monochrome design, black and white icon

## Install

Download the APK from the GitHub Releases page, tap it on your Android phone, allow install from this source if Android asks, then tap Install.

## Add the widget to your home screen

1. Open Currency Widget once.
2. Press and hold an empty place on your home screen.
3. Tap Widgets and find Currency Widget.
4. Press, hold and place it on the home screen.
5. A Choose widget countries screen opens. Pick the From country and the To country, search by country, currency name or code.
6. Tap Add widget. That widget now shows your chosen pair and updates every hour.

To change a placed widget, open the application, scroll to Choose widget countries and tap Edit beside that widget, or remove it and add a fresh one. If an old widget ever shows Can't load widget after an update, remove it completely and add Currency Widget again fresh.

## Exchange rates

Rates come from the free open.er-api.com latest rates service for the selected base currency. The free service covers most listed currencies. A few rare currencies are in the picker for completeness and may show rate not available. Rates are mid market style reference rates. Bank and exchange house rates will differ a little.

Android hourly widget updates are approximate and can be delayed by battery saving. Tap the widget for an immediate refresh.

## Build from source

You need a JDK and Android SDK build tools 34. Set the paths and your own signing key through environment variables, then run the build script.

```bash
export JAVA_HOME=/path/to/jdk
export ANDROID_SDK=/path/to/android-sdk
export KEYSTORE=/path/to/your.keystore
export KEY_ALIAS=your-alias
export KEYSTORE_PASSWORD=your-password
./build.sh
```

The signed APK is written to `build/CurrencyWidget.apk`. No signing key or password is included in this repository.

Run the logic tests with:

```bash
node tests/logic.test.js
```

## Privacy

No account, no tracking, no ads. The application only contacts the exchange rate service to fetch rates. Your chosen pairs, favourites and last saved rates stay on your phone.

## Licence

MIT. See [LICENSE](LICENSE).
