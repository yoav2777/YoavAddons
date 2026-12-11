# Yoav Addons + Bazaar Analyzer

Tools for Hypixel SkyBlock by yoav3577.

**Use the website online:** https://yoav2777.github.io/YoavAddons/ (nothing to install).

**Download:** [latest release](https://github.com/yoav2777/YoavAddons/releases/latest) has two files:

| File | What |
|---|---|
| `yoav-addons-<version>.jar` | **Yoav Addons**, the Minecraft mod (the website is built in) |
| `Bazaar-Analyzer.zip` | **Bazaar Analyzer**, the website to run on your PC without the mod (optional) |

The folders in this repo are the source code. You don't need them to use the tools.

**Yoav Addons Extension** (optional add-on): [latest release](https://github.com/yoav2777/YoavAddonsExtension/releases/latest)
(v1.4.0, Minecraft 26.2) has `yoav-addons-extension-1.4.0.jar` and the latest Yoav Addons jar (0.11.0) together. It adds ESP (players,
mobs, blocks, and Mineshaft corpses: Lapis, Tungsten, Umber), a same-lobby warning and lowball ads. Put both jars in your
`mods` folder; its pages show up in `/ya`.

## Setup: mod

Needs Minecraft **26.2** with **Fabric Loader 0.20.1+**, **Fabric API** and **Java 25**.

1. Close the game.
2. Download the `.jar` from the release and put it in your game profile's `mods` folder.
3. Start the game. Press **I** to open the price graph, `/ya` for the settings, `/ya site` to open the website.

The mod has the website built in: `/ya site`, the trade window button and AH links open it in your browser.
The online website's **Activity** tab also shows your trades while the game is running (the browser may ask to allow
access to your local network: allow it).

### Mining tracker

On mining islands (Dwarven Mines, Crystal Hollows, Mineshafts, Golemforge (the old Gold Mine), Copper Mine, Deep Caverns) a draggable box shows what you
mined and its bazaar worth (insta-sell): total, per hour of mining, or both, plus the top items. It counts Hypixel's
"[Sacks] +N items" chat lines (keep **Sack Notifications** on in Hypixel's `/settings`; the mod can hide the lines) and
bazaar items that land in your inventory. Settings: `/ya` > **Mining** (price items as Normal, Enchanted or Super
compacted, move the box). Reset: `/ya mining reset` or the "Reset mining tracker" key.

**Corpses** (Glacite Mineshaft): the items from every corpse you open are added to the tracker, read from Hypixel's
"CORPSE LOOT!" chat lines. In `/ya` > **Mining** there is a toggle per corpse type: **Lapis** (no key) only adds the
items; **Tungsten**, **Umber** and **Vanguard** also count a key (Tungsten Key, Umber Key, Skeleton Key, bazaar insta-buy
price) per corpse, and a **Money Spent On Keys** line shows right under the profit per hour. Items that also show up in a
sack line or your inventory are not counted twice. **Price Tungsten / Umber as refined** prices raw Tungsten and Umber from
Refined Tungsten / Umber (as if you put them in the forge) instead of the form chosen in "Price items as".

### Lowball tracker on more than one PC

The lowball tracker's data is saved on the PC you play on. To share it between your PCs (desktop + laptop):

1. On github.com: **Settings > Developer settings > Personal access tokens > Tokens (classic) > Generate new token (classic)**,
   tick only **gist**, set **No expiration**, generate, and copy the token.
2. In game: `/ya` > **Cloud sync** > paste the token in **GitHub token**. Do the same on every PC (same token).

The mod keeps the data in a secret gist on your GitHub and syncs it on start, every few minutes and when the game
closes (`/ya sync` syncs now). Nothing is ever deleted by the sync, so PCs can't overwrite each other.

## Setup: website on your PC (optional)

1. Download `Bazaar-Analyzer.zip` from the release and extract it (right-click > Extract All).
2. Open the `Bazaar-Analyzer` folder and double-click **Start Bazaar Analyzer.bat**.
3. The site opens in your browser. Keep the black window open while you use it; close it to stop.

Needs Windows 10/11 and internet. Nothing to install.
If Windows says "Windows protected your PC": **More info** > **Run anyway**.
More details: `README.txt` in that folder. When this copy is running, the mod uses it instead of its built-in one.
