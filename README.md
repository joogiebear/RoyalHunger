# RoyalHunger

Keeps players' hunger bars full so food never drains and nobody has to eat, with per-world control.

There is no vanilla gamerule for this. `saturatedRegeneration` and friends change how healing works,
not whether the bar empties, so the only way to switch hunger off is to pin the food level — which is
all this plugin does.

Part of the Royal plugin suite. Requires Paper 26.2 or newer.

---

## Behaviour

By default hunger is disabled in **every world**. The `worlds` list carves out exceptions, in whichever
direction you need:

| `mode` | Meaning |
|---|---|
| `blacklist` | Hunger is off everywhere **except** the listed worlds, which keep normal vanilla hunger |
| `whitelist` | Hunger is off **only** in the listed worlds; everywhere else is vanilla |

So a server that wants no hunger anywhere except a hardcore world uses `blacklist` with that world
listed. A server that wants vanilla hunger everywhere except its hub uses `whitelist` with the hub
listed.

Players in an affected world keep a full food bar, so they can always sprint and never need to eat. By
default saturation is kept topped up as well, which means permanent fast (saturated) health
regeneration; set `full-saturation: false` to keep the bar full but let health regenerate at vanilla's
slower rate. That is the better choice for a world with combat.

### Eating

The client won't start eating most foods on a full bar, which would block buff foods (EcoItems custom
foods, suspicious stew, pufferfish and anything else whose effects trigger on eating). With
`allow-eating: true` (the default), the bar stays at 20 until a player right-clicks with such a food.
The client refuses that first click but still reports it, so the bar drops to 19; with right-click held,
the client retries a few ticks later and eating starts (a delay of about a fifth of a second). The bar
returns to 20 about half a second after the last bite or try. Always-edible foods (golden apples, chorus
fruit, honey, milk) work either way.

A food that is only carried, in the main hand or the off-hand, leaves the bar at 20, so fast saturated
regeneration is kept. It pauses (health regenerates at vanilla's slow rate) only during the moments a
player is actually eating. Set `allow-eating: false` to keep the bar pinned at 20 at all times.

Players are topped off when they join, respawn, change world, and when the config is reloaded.

---

## Commands

```text
/royalhunger reload     Re-read config.yml and messages.yml, rebuild the world list and top off online players
/royalhunger status     Show the mode, the list, and whether hunger is off in your current world
```

Aliases: `/nohunger`, `/nh`, `/rh`.

## Permissions

```text
royalhunger.admin   default: op   /royalhunger reload, /royalhunger status
```

---

## Configuration

```yaml
# blacklist - hunger off in ALL worlds except those listed
# whitelist - hunger off ONLY in the worlds listed
mode: blacklist

# true  - also keep saturation full (permanent fast health regeneration)
# false - keep only the food bar full (vanilla-speed regeneration)
full-saturation: true

# true  - drop the bar to 19 while a player eats, so buff foods can be eaten
# false - always pin at 20 (only always-edible foods can be eaten)
allow-eating: true

# World names, case-insensitive. Empty list + blacklist = hunger off everywhere.
# * is a wildcard: garden_* matches garden_1, garden_spawn, ...
worlds: []
```

World names are matched case-insensitively, `*` matches any run of characters, and the list is re-read by `/royalhunger reload` without a
restart.

The command output is in `messages.yml`. A line missing from your copy uses the plugin's built-in default.

---

## Upgrading from NoHunger

This plugin was previously called **NoHunger**. If you are upgrading:

1. Rename `plugins/NoHunger/` to `plugins/RoyalHunger/` to keep your settings. A plugin's data folder
   follows its name, so without this it starts on defaults (hunger off everywhere).
2. Delete the old `NoHunger.jar`, or both will load and fight over the same events.
3. The permission is now `royalhunger.admin`; `nohunger.admin` no longer exists.

`/nohunger` still works as a command alias, so existing macros and scripts don't need changing.

## Metrics

Reports anonymous usage to [bStats](https://bstats.org/plugin/bukkit/RoyalHunger/32732). Turn it off
for the whole server in `plugins/bStats/config.yml`.
