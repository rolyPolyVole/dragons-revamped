# Dragons Revamped

This is my attempt at reworking the Ender Dragon Fight. The vanilla fight is very easy and uninteresting, so this mod aims to fix that.

![The beginning of a grueling fight...](https://cdn.modrinth.com/data/cached_images/674283bd098364fcd26948e5f6f071b934aa160e_0.webp)
*The beginning of a grueling fight...*

---

# Feature Summary

**–** Procedurally generated custom end spikes <br />
**–** Bigger Arena <br />
**–** Increased health that scales with the number of fighting players <br />
**–** Faster overall movement <br />
**–** 5 different attacks <br />
**–** Respawning end crystals <br />
**–** Event upon reaching 50% health <br />
**–** A custom miniboss <br />
**–** Highly configurable <br />

![A good strategy to counter the charges](https://cdn.modrinth.com/data/cached_images/27ced5c6fcdab65be0df6ef3662ebd65d945c3f6_0.webp)
*A good strategy to counter the charges*

---

<details>
<summary>Attacks</summary>

---

### Charge

The dragon chooses a random player and quickly charges at them, dealing very high damage and knockback.

![A dragon charging at an unprepared player](https://cdn.modrinth.com/data/cached_images/1154db5e393ddf6cad6fb47d50a74db068813378_0.webp)
*A dragon charging at an unprepared player*

---

### Fireballs

Flies towards a random outpost, and then assaults a random player with a barrage of fireballs.

![The dragon preparing its fireball attack](https://cdn.modrinth.com/data/cached_images/1461a916c74e3b7936e2d6e13534ded930400488_0.webp)
*The dragon preparing its fireball attack*

---

### Lightning

Flies to a high location, then after a few seconds of warning, strikes all exposed players with devastating true damage.

![The player getting struck by lightning (easy difficulty!)](https://cdn.modrinth.com/data/cached_images/813878c8da28aeb907663f69b2d304b577bb114c_0.webp)
*The player getting struck by lightning (easy difficulty!)*

---

### Enraged Charge

Charges at nearby players multiple times in quick succession, at an even faster speed than normal charges.

![Slowly falling into the void after getting charged at by a dragon...](https://cdn.modrinth.com/data/cached_images/62caaa18e69120ed97b8c042c8c7e96931facb00_0.webp)
*Slowly falling into the void after getting charged at by a dragon...*

---

### Breath Attack

Dives towards a lower Y-level near a player, and breathes a trail of dragon's breath. 

![The dragon performing its breath attack](https://cdn.modrinth.com/data/cached_images/8ac848f6cb189467633159d0d433eead7e1b4ba8.png)
*The dragon performing its breath attack*

---

</details>
<details>
<summary>Crystal Protector Miniboss</summary>

![A very menacing creature](https://cdn.modrinth.com/data/cached_images/ddc3a1d50a4dc8d950f572a2284857948bb8424c.jpeg)
*A very menacing creature*

---

Health: `40.0` <br />
Armor: `2/4 Netherite, Protection IV`<br />
Follow Range: `196.0m`

Mount Health: `70.0`<br />
Mount Armor: `Netherite Horse Armor`<br />
Mount Speed: `Very Fast`<br />
Mount Step Height: `3.0m`

---

This miniboss spawns once every few minutes, depending on the amount of fighting players, and targets the player with the highest Y-level.

The skeleton switches between a bow, a spear and a sword depending on its distance to its target. Its horse is pretty fast and can run up walls up to 3 blocks tall, meaning it can scale an end spike in a matter of seconds.

An indestructible end crystal orbits it until it gets killed, after which the crystal explodes after 2 seconds. The dragon can heal from this crystal.

End crystals within a 12-block radius of it become immune to damage.

A variant of this without a horse spawns on the end crystals after the dragon reaches half health. They shoot at players climbing up their end spike, and jump off their crystal when damaged.

---

![A crystal protector guarding an end crystal](https://cdn.modrinth.com/data/cached_images/73c69962a845d3261e54594c246169e04713a14c_0.webp)
*A crystal protector guarding an end crystal*

</details>
<details>
<summary>Other Features</summary>

---

**–** Hyper heal activates after dragon isn't damaged for a long time <br />
**–** Dragon's breath buffs endermen with strength II and speed II <br />
**–** Dragon's breath destroys items <br />
**–** Headshots do 2x damage <br />
**–** Immune to one-cycling, and a single hit deals at most 200 damage <br />
**–** Effectiveness of the protection enchantment is reduced <br />
**–** Dragon no longer has damage invincibility, so spamming becomes effective <br />
**–** Dragon fight fog removed <br />
**–** Dragon has a lower chance of perching <br />
**–** Bedrock burns soul fire instead of fire <br />
**–** Custom dragon death messages <br />
**–** Higher chance of endermites appearing from ender pearls <br />

---

</details>
<details>
<summary>Configuration</summary>

---

The config is generated at `config/dragons-revamped.json` and reloaded whenever a world or server starts. These are the defaults. The comments are only here for explanation, since JSON files can't contain comments. All text uses [MiniMessage](https://docs.advntr.dev/minimessage/format.html) formatting.

```jsonc
{
    // How many players the fight is balanced for. Scales basically everything
    "playerCount": 1,
    // The dragon's custom name
    "dragonName": "<light_purple>Ender Dragon</light_purple>",

    "dragon": {
        // Overrides the scaled health
        "healthOverride": null,
        // Grace period
        "gracePeriodSeconds": 15,
        // Dragon movement speed multiplier
        "speedMultiplier": 0.8,
        // Dragon movement speed multiplier (during a charge attack)
        "diveSpeedMultiplier": 1.0,
        // Maximum damage the dragon can take at once
        "limitMaxDamagePerHit": true,
        "maxDamagePerHit": 200.0
    },

    "healing": {
        // Crystal healing rate multiplier
        "crystalHealRate": 1.0,
        // Hyper heal makes the dragon heal super fast if it's not damaged for a long time
        "hyperHeal": true,
        // Hyper healing rate multiplier
        "hyperHealRate": 1.0
    },

    "crystals": {
        // Crystal respawn rate multiplier
        "respawnRate": 1.0,
        // Max amount of crystals remaining until they begin to respawn
        "respawnThreshold": 7,
        // Damage the first crystals do to the dragon (when destroyed while dragon is healing from it)
        "initialDamage": 50.0,
        // Damage respawned crystals do to the dragon
        "respawnedDamage": 30.0
    },

    "crystalProtectors": {
        // Maximum amount of crystal protectors alive at once
        "maxAlive": null,
        // Crystal protector spawn rate multiplier
        "spawnRate": 1.0,
        // Amount of crystal protectors that spawn on top of the respawned end crystals during the half-health event
        "amountOnCrystals": 2
    },

    "damage": {
        "headContact": { "easy": 9.0, "normal": 16.0, "hard": 24.0 },
        "wingContact": { "easy": 6.5, "normal": 11.0, "hard": 16.5 },
        // True damage
        "lightning": { "easy": 6.75, "normal": 11.5, "hard": 17.25 },
        // Max damage of a dragon fireball
        "fireball": { "easy": 15.0, "normal": 28.0, "hard": 42.0 },
        // 1.0 is vanilla behaviour, 0.0 fully ignores protection enchantment
        "protectionEffectiveness": 0.5,
        // Dragon knockback multiplier
        "knockbackMultiplier": 0.8
    },

    "misc": {
        // Removes the end fog (only during the fight)
        "disableFog": true,
        // Whether dragon's breath destroys items
        "dragonBreathErodesItems": true,
        // Endermite chance from pearls (vanilla is 0.05)
        "endermiteChance": 0.5
    },

    "messages": {
        // Placeholders:
        // <player> (player name)
        // <dragon> (dragon name)
        // <count> (remaining crystals)
        // <health> (remaining health of dragon/protector)

        "lightningKill": "<player> was struck down by <dragon>",
        "bodyKill": "<player> got run through by <dragon>",
        // Sent when the dragon reaches half health.
        "rageAnnouncement": "<dark_purple>[<dragon>]</dark_purple> <white>My strongest soldiers have arrived to end this battle!</white>",
        "crystalRespawned": "<light_purple>An End Crystal has respawned!</light_purple>",
        "protectorJoined": "<dark_purple>A Crystal Protector joins the battle!</dark_purple>",
        // Action bar when hitting a crystal guarded by protector
        "crystalIsProtected": "<light_purple>This crystal is guarded by a nearby Crystal Protector!</light_purple>",
        // Action bar showing how many crystals are left
        "crystalsRemaining": "<dark_purple>✦ Crystals Remaining: <count></dark_purple>",
        // Action bar after hitting a dragon
        "dragonHealth": "<red>❤ Dragon Health: <health></red>",
        // Action bar after hitting a crystal protector
        "protectorHealth": "<dark_aqua>❤ Protector Health: <health></dark_aqua>"
    }
}
```

---

</details>
<details>
<summary>Tips & Tricks</summary>

---

**Recommended gear:** <br />
**–** Maxed out netherite/diamond armor <br />
**–** A strong sword with looting III (for pearls) <br />
**–** Bow with power V and several stacks of arrows (or infinity) <br />
**–** A spear with lunge III <br />
**–** A mace with density (for good damage during perch) <br />
**–** A fast pickaxe <br />
**–** Many totems of undying <br />
**–** Several stacks of ender pearls <br />
**–** Several stacks of blocks <br />
**–** Several stacks of wind charges <br />
**–** 2+ stacks of nutritious food <br />
**–** Golden apples for emergency healing <br />
**–** Elytra (with rockets) if you have one <br />
**–** Some potions of slow falling <br />

---

Hide under blocks to avoid the lightning attack. On hard mode this does `8.5` hearts of true damage, so it's definitely worth dodging.

The dragon is extremely fast, so shooting it from an elevated point is easier than from the ground. Just be ready to ender pearl if you get hit off.

Be ready to run/pearl away from a Crystal Protector after you kill it, since you only have 2 seconds before the crystal explodes.

Slow falling is useful in general, but if you get hit off the island absurdly far, you can use slow falling + lunge spear to get you back within pearling range.

There's no shame in switching the difficulty to easy or normal, or adjusting the config. The fight was designed to be extremely difficult.

---

</details>

---

## Installation Notes

Requires Fabric API and Fabric Language Kotlin.

The custom end spikes are only generated in an end that no player has entered yet.<br />

If you wish to reset your end to add this mod, delete the `dimensions/minecraft/the_end` folder of your world while it's closed.

For servers, set `playerCount` in the config to the number of players that will be fighting the dragon.

## Future Plans

**–** Support more versions <br />

## For Developers

This is a very early version of the project.

Contributions are welcome.

## Notes

Credit in the form of a link would be appreciated. Not required though.
