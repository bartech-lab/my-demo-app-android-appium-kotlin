# My Demo App (Android): UI tests with Appium and Kotlin

[![Android tests](https://github.com/bartech-lab/my-demo-app-android-appium-kotlin/actions/workflows/android-tests.yml/badge.svg)](https://github.com/bartech-lab/my-demo-app-android-appium-kotlin/actions/workflows/android-tests.yml)

Automated UI tests for [My Demo App](https://github.com/saucelabs/my-demo-app-android), the sample Android
shopping app published by Sauce Labs. All data is local to the app; there is no backend to set up.

I chose the **purchase path** as the functionality to test: log in, find a product, put it in the cart, pay.
A shop earns money only when this flow works. The suite has 11 automated tests, plus 2 that are written but
disabled because the app fails them (see [Defects found](#defects-found)).

| | |
|---|---|
| Stack | Kotlin 2.5, Gradle 9.9, JUnit 6, Appium 4.1 with the UiAutomator2 driver 10.7, Appium java-client 11.1 |
| App under test | My Demo App 2.3.0 |
| Verified locally | Android 17 and Android 15 emulators (Pixel 7 profile), macOS, JDK 25; cart and sort tests also on JDK 17 |
| Verified in CI | GitHub Actions: Ubuntu, Android 15 emulator, on every push to `main` and on pull requests |

## Run it

You need JDK 17+, Node.js 22.22.2+ / 24.15+ / 26+, the Android SDK (`platform-tools`, `build-tools`) with
`ANDROID_HOME` set, and one running emulator or connected device.

```bash
npm ci                      # installs the pinned Appium server and UiAutomator2 driver into node_modules
./scripts/download-app.sh   # downloads the APK from the Sauce Labs release page and checks its SHA-256
./scripts/run-tests.sh      # starts Appium, runs the suite, stops Appium
```

Nothing is installed globally. A run takes about a minute and a half on a local emulator and ends with `BUILD SUCCESSFUL`.

<details>
<summary>No emulator yet, or no bash (Windows)?</summary>

Create and start the emulator I used (on an Intel machine take the `x86_64` image):

```bash
sdkmanager "platform-tools" "emulator" "build-tools;37.0.0" "system-images;android-37.0;google_apis;arm64-v8a"
avdmanager create avd -n mda_pixel -k "system-images;android-37.0;google_apis;arm64-v8a" -d pixel_7
"$ANDROID_HOME/emulator/emulator" -avd mda_pixel
```

The two scripts are a convenience. The same steps by hand (on Windows in Git Bash or WSL):

```bash
npm ci
mkdir -p apps
curl -L -o apps/my-demo-app.apk https://github.com/saucelabs/my-demo-app-android/releases/download/2.3.0/mda-2.3.0-27.apk
npx appium          # terminal 1: leave it running
./gradlew test      # terminal 2
```

</details>

Useful variations:

```bash
./scripts/run-tests.sh --tests '*LoginTest'   # one class
./scripts/run-tests.sh -Ppriority=P1          # only the P1 scenarios of the test plan
./gradlew ktlintCheck                         # code style, official Kotlin conventions
```

Results: HTML report in `build/reports/tests/test/index.html`. For each failed test,
`build/reports/failures/` holds a screenshot, the page source and the device log (with the stack trace
when the app crashed). The Appium server log is `build/appium.log`.

Settings live in [`Config.kt`](src/test/kotlin/config/Config.kt); each one is an environment variable:

| Variable | Default | Meaning |
|---|---|---|
| `APPIUM_URL` | `http://127.0.0.1:4723` | Appium server. When set, `run-tests.sh` uses that server instead of starting its own. |
| `APP_PATH` | `apps/my-demo-app.apk` | APK under test. |
| `DEVICE_UDID` | the only connected device | Device serial from `adb devices`. |
| `AVD_NAME` | not set | Emulator that Appium starts itself when it is not running. |
| `WAIT_TIMEOUT_SECONDS` | `10` | Maximum time for each explicit wait. |
| `FAILURE_DIR` | `build/reports/failures` | Where the failure evidence goes. |

## Test plan

**Priority:** P1 the purchase is blocked or the customer pays a wrong amount, P2 an important rule around it.
Every automated scenario is a UI test through Appium. Test names start with the ID, so the report maps to
this table.

| ID | Scenario | Priority | Automated | Why (or why not) |
|---|---|---|---|---|
| L1 | Standard user logs in; the menu offers "Log Out" | P1 | Yes | Checkout is impossible without it. |
| L2 | Locked-out user is refused with a message | P1 | Yes | The only access rule the app enforces. |
| L3 | Missing username shows "Username is required" | P2 | Yes | Cheap check of input validation. |
| L4 | Missing password shows "Enter Password" | P2 | Yes | Same rule, second field. |
| L5 | Wrong password is refused | P1 | Disabled | Fails because of defect D1. |
| L6 | Log out returns the menu to "Log In" | P2 | No | Lower risk than login; needs the confirmation dialog. |
| C1 | Catalog opens sorted by name, A to Z | P2 | Yes | The order every user sees first. |
| C2 | Sort by name, Z to A | P2 | Yes | Same dialog as C3; costs 5 seconds. |
| C3 | Sort by price, low to high | P2 | Yes | The sort a shopper uses most. |
| C4 | Sort by price, high to low | P2 | Yes | Completes the four options. |
| C5 | Any product tile opens its details | P1 | No | Blocked by defect D2; the suite opens the first tile only. |
| K1 | Added product: badge shows 1, cart lists it with the right total | P1 | Yes | First step of every purchase. |
| K2 | Quantity 2: badge shows 2, cart total is twice the price | P1 | Yes | Quantity drives the amount the customer pays. |
| K3 | Removing the last item shows the empty cart within 2 seconds (my proposed limit) | P2 | Disabled | Fails because of defect D3. |
| K4 | Changing the quantity inside the cart updates the total | P2 | No | Same calculation as K2 from another screen. |
| O1 | Guest is sent to login, then completes the order; the review shows product, recipient and total = products + delivery; afterwards the cart badge is gone | P1 | Yes | The purchase itself. A wrong total is a money bug. |
| O2 | Mandatory address and payment fields are enforced | P2 | No | Best next candidate; see defect D5. |
| O3 | Invalid card data is refused | P1 | No | Would fail because of defect D4; needs the expected message specified. |

**Stays manual:** look and feel, behaviour on real devices, and exploratory sessions like the one that
found the defects below.
**Out of scope:** fingerprint login, WebView, QR scanner, geo location, drawing: device-feature demos, not
the purchase path.

## Defects found

Each one was reproduced on the emulator with the 2.3.0 APK. The app is a demo: its source marks D2 and D6 as
"intentionally introduced bug for demos", and D3 is a deliberate block of the UI thread. I list them as a
tester would report them; severities assume a production shop.

| ID | Severity | Defect | Steps | Actual result |
|---|---|---|---|---|
| D1 | Critical | Login accepts any credentials except the locked-out account | Log in as `bod@example.com` with a wrong password, or as `nobody` / `x` | The user is logged in |
| D2 | Critical | Most catalog tiles crash the app | Tap the image of the 2nd product, or scroll and tap the 7th | App closes: `NullPointerException` (2nd), `ArrayIndexOutOfBoundsException` (7th) at `ProductCatalogFragment.java:156` |
| D3 | Major | Removing a cart item freezes the app | Add a product, open the cart, tap "Remove Item" | No reaction for about 5 seconds, then the empty cart |
| D4 | Critical | Payment data is not validated | In the checkout enter card number `1`, expiry `1`, code `1` | The order can be placed |
| D5 | Minor | Validation message is cut off | Tap "To Payment" with an empty address | "Please provide your" under Country ([screenshot](docs/defects/d5-cut-off-message.png); the grey text in the fields is placeholder text) |
| D6 | Critical | One tap adds ten items | Sort by price ascending, open "Sauce Labs Bolt T-Shirt", tap "Add to cart" | Cart holds 10 items, $ 159.90 ([screenshot](docs/defects/d6-one-tap-adds-ten.png)); seen on this product only |

L5 and K3 are written and disabled with a reference to D1 and D3. When a defect is fixed, removing one
annotation turns its test on.

## Design decisions

- **Screen objects, assertions in tests.** A class per screen in [`screens/`](src/test/kotlin/screens) holds
  locators and user actions; an action returns the next screen. Screens never assert, tests never touch the driver.
- **A screen waits for itself.** Each constructor waits for an element only that screen has, so a test cannot
  read the previous screen while the app is still navigating.
- **Explicit waits only.** No implicit wait, no `Thread.sleep`. After sorting, the catalog waits until its
  tiles changed, because a closed dialog does not prove the list was redrawn.
- **Locators: accessibility id first, resource id second, no XPath.** The accessibility id is what a screen
  reader announces. This app sets it on buttons and catalog tiles (every tile carries the same three), but not on
  input fields and text labels; those are found by resource id.
- **One Appium session per test.** Login, cart and sort order live in the app's memory and there are no deep
  links, so a restarted app with cleared data is the only honest clean state. It costs 3 to 4 seconds per
  test; in exchange tests run alone, in any order.
- **Expected values are not read from the screen.** The sort tests compare the screen with an order computed
  from the product data of the 2.3.0 build, which I checked by hand; the app has no written specification.
- **Pinned tooling.** Appium and its driver via `package-lock.json`, Gradle via the wrapper, libraries via the
  version catalog, the APK by checksum. The APK is downloaded, not committed: its repository has no licence.
- **No retries.** A test that needs a retry to pass is hiding a problem.

The source folders under `src/test/kotlin` leave out the common package prefix `io.github.bartechlab.mda`,
as the Kotlin coding conventions recommend.

## Known limits

- The sort tests check the tiles on the first screen, not all 24 products. Six products share the highest
  price, so the price-descending test proves only that the most expensive ones come first.
- Only the first catalog tile is opened (defect D2), so every cart and checkout test buys the same product.
- One device profile (Pixel 7), one device at a time.

## What I would add next

1. **Tests below the UI.** In a real project with a backend, rules like validation, totals and sorting
   belong in unit and API tests; the UI suite stays a thin layer over the P1 paths, run against a mocked backend.
2. **Sauce Labs devices.** Upload the APK, point `APPIUM_URL` at the Sauce endpoint, add `sauce:options`
   in `DriverFactory`; then a small matrix of Android versions and screen sizes.
3. **iOS.** The same tests against [my-demo-app-ios](https://github.com/saucelabs/my-demo-app-ios): each
   screen gets an iOS implementation behind a shared interface, the driver factory picks XCUITest.
4. **Parallel runs and richer reports** (one device and port per worker; video of failures).

## A note on tools

I built this with an AI coding assistant. The scope, the test design and the decisions above are mine.
