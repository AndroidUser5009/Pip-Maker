# Pip-Maker
Fun painting, talking and interactive making app for kids ages 4 to 8, supports Android 4 and up

© 2026 iloke Games (made-up game developer, not real)

## What kids can do
- **Make a Pip:** paint a 3D character with colors and gradients, turn a photo into one, or tap for a surprise look.
- **Talk:** chat with a Pip, clap along, or hear it copy you in a squeaky voice.
- **Pip House:** decorate a home with fridges, TVs and clocks from different decades, a toy phone and a mailbox.
- **Games:** Falling Chip, Block Sorting and Copy the Pip.
- **Dance:** Fun clssic children's songs with words and dance moves, updated every version release.
- **Play around:** multitouch painting, and a hard shake makes the Pips tumble.

## For parents
- No internet permission and no ads.
- Ages 4 and 5 use ready-made chat. Ages 6 to 8 may also type, with a word filter. No filter catches everything.
- A PIN or sum protects the parents guide, time limits, calls and messages.
- Calls and texts go only to up to five contacts you add, using your carrier plan. Charges may apply.
- This is not an emergency phone.

## Permissions
| Permission | Used for |
|---|---|
| Microphone | Talking and clapping with a Pip |
| Call phone | Calling approved contacts |
| Send and receive SMS | The Pip House mailbox |

## Requirements
Android 4.0 or newer with OpenGL ES 2.0. Understanding spoken words needs Android 12 or newer with offline speech recognition; otherwise the Pip reacts to how your child sounds.

## Build it yourself
On Ubuntu:

```bash
sudo apt install default-jdk aapt dalvik-exchange apksigner zipalign android-sdk-platform-23
git clone https://github.com/AndroidUser5009/Pip-Maker.git
cd Pip-Maker
bash build.sh
```

The app is written to `build/PipMaker.apk`. The script creates a signing key the first time, so your build cannot install over one signed with a different key.

## Fonts
The official build uses Ed Gothic, VAG Rounded Bold and Flexure. These belong to their owners and are **not** included here. Without them the app uses the device's font. See `FONTS.txt`.

## License and credits
The code is released under the [Apache License 2.0](LICENSE). Icons are Google's Material Icons, also under Apache 2.0. Fonts are not covered by this license.
