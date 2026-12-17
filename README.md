# Butter Mod (`buttermod`)

A **Minecraft 1.21.1 (Fabric)** mod introducing the **Butter Dimension** — a 13-biome dairy realm featuring golden lakes, high-elevation flowing Whole Milk rivers, steaming Hot Creams springs, Avatar/Aether-like floating butter islands, towering dripping Carboniferous Butter Trees, Salty Spines, subterranean Butter Caves, rare temple-crowned Butter Mountains ruled by **Mr. Butterman**, and a pitch-dark abyssal ocean ruled by the 1,000 HP **Crusty King**.

---

## Getting Started (Survival Guide)

### 1. Churning Butter in a Cauldron
1. Right-click an empty **Cauldron** with a **Milk Bucket** or **Bucket of Whole Milk** to fill a **Milk Cauldron**.
2. Leave it **indoors, in shade, at night, or in rain** for **60 seconds** -> it churns into a **Butter Cauldron**. Scoop with an empty Bucket for a **Bucket of Butter** (`Fine Wine` advancement), then craft into **4 Sticks of Butter**.
3. Leave it in **direct daytime sunlight** for **60 seconds** -> it turns into a **Spoiled Milk Cauldron**. Scooping grants `Not Fine Wine` and yields a drinkable **Bucket of Spoiled Milk** (Nausea & Poison).
4. Craft **9 Sticks of Butter** into a **Block of Butter**.

### 2. Entering the Butter Dimension
1. Build a Nether-style portal frame out of **Blocks of Butter** (minimum 4x5 outer / 2x3 interior, up to 21x21 interior).
2. Right-click the inside of the frame with a **Milk Bucket** or **Bucket of Whole Milk** — it lights the **Butter Portal** and returns an empty **Bucket**.
3. Step through to unlock **`Big Dairy`** and enter the **Butter Dimension**.
4. *Sleeping Warning:* Trying to sleep in a bed inside the Butter Dimension lets you lie down for 3 seconds before waking you up with **Nausea**.

---

## Biomes (13 Total)

| Biome | ID | Terrain & Highlights | Wildlife / Bosses |
| :--- | :--- | :--- | :--- |
| **Butter Bay** | `buttermod:butter_bay` | Golden plains of Hardened, Soft, and Cracked Butter with low-elevation **Melted Butter** lakes & rivers. | 12-variant **Butterfish**, **Butter Slugs**, **Fatty Falcons** |
| **Butter Block** | `buttermod:butter_block` | Sweeping golden flats pierced by massive tilted **Blocks of Butter** jutting from the earth. | **Cream Cows** |
| **Margarine Meadows** | `buttermod:margarine_meadows` | Carboniferous rolling hills of Margarine Turf, 3-5 block tall **Buttergrass**, **Buttercups**, and high-elevation **Whole Milk Ponds**. | **Butterbees**, **Cream Cows**, **Butter Slugs**, **Fatty Falcons** |
| **Forested Fields** | `buttermod:forested_fields` | Wide prehistoric fields with spaced-out **22-36 block tall dripping Carboniferous Butter Trees** (`Butter Log`, `Butter Leaves`, `Butter Sapling`). | **Slimers** *(Small tree-climbers & Large)*, **Butterbees**, **Cream Cows**, **Butter Slugs**, **Fatty Falcons** |
| **Salty Spines** | `buttermod:salty_spines` | Pale crystalline flats & ridges bristling with **Salted Butter**, **Hardened Salted Butter**, and **Aged Salted Butter** spines + high-elevation **Whole Milk Streams**. | **Butter Slugs**, **Fatty Falcons** |
| **Hot Creams** | `buttermod:hot_creams` | Steaming terraced hot-springs pools filled with **Hot Cream** fluid that **deep-fries** thrown raw meats and grants `Deep Fried` when you jump in. | **Cream Cows**, **Butter Slugs** |
| **Floaters** | `buttermod:floaters` | Avatar/Aether-inspired floating butter islands suspended high in the air with cascading **Melted Butter waterfalls**. | **Fatty Falcons**, **Butterbees** |
| **Creamy Cliffs** | `buttermod:creamy_cliffs` | Sharp mountainous ridges, grounded fluted **Cream Spires** capped with **Whipped Cream**, and high-elevation **Whole Milk Rivers**. | **Fatty Falcons** |
| **Butter Mountain** *(Rare)* | `buttermod:butter_mountain` | Lofty golden alpine peaks crowned by the locatable **Butter Temple** structure (`/locate structure buttermod:butter_temple`). | **Mr. Butterman** *(Boss)*, **Cream Crows**, **Fatty Falcons** |
| **Butter Caves** | `buttermod:butter_caves` | Mostly dry underground caverns beneath all biomes lined with butter floors/ceilings, stalactites, stalagmites, and occasional melted-butter pools. | **Butter Bugs**, **Mega Slimers** *(deep caves Y <= 18)* |
| **Butter Sea** | `buttermod:butter_sea` | Shallow golden Melted Butter ocean (`Y ~ 48`) over Soft Butter and Buttercrunch. | 5-variant **Butter Ocean Fish**, **Butterfish** |
| **Deep Butter Sea** | `buttermod:deep_butter_sea` | Deep golden ocean (`Y ~ 20`) over Butterstone. | **Butteragon**, **Butter Ocean Fish** |
| **Dark Butter Sea** | `buttermod:dark_butter_sea` | Pitch-dark brown abyss plunging down to **`Y = -30`** over Carbonized and Ultra Condensed Butter; skylight drops to blackness. | **Crusty King** *(1 per sea)*, **Butteragon**, **Butter Ocean Fish** |

---

## Mobs & Bosses

| Mob | Health | Behavior | Habitat | Drops |
| :--- | :---: | :--- | :--- | :--- |
| **Butterbee** | 12 HP | Neutral pollinator drawn to Buttercups | Margarine Meadows, Forested Fields, Floaters | -- |
| **Cream Cow** | 14 HP | Passive; milkable (`Extra Thick`); breedable with Wheat, Buttergrass, or Buttercups | Margarine Meadows, Forested Fields, Butter Block, Hot Creams | Leather, Beef/Steak + **Butterballs** |
| **Butter Slug** | 8 HP | Passive plump butter slug leaving faint butter drips | Butter Bay *(common)*, Meadows, Fields, Salty Spines, Hot Creams | 1-2 Butterballs |
| **Cream Crow** | 8 HP | Passive white mountain crow with a golden beak | Butter Mountain | 1-2 Feathers, chance of Butterball |
| **Fatty Falcon** | 22 HP | High-soaring gray-and-yellow golden-eagle raptor that glides overhead and occasionally dives to hunt **Butter Slugs** | Skies over Floaters, Mountain, Cliffs, Bay, Meadows, Fields, Spines | 2-4 Feathers, 1-2 Butterballs |
| **Slimer** *(Small & Large)* | 14 HP | Passive 1.8-block banana-slug / above-ground eel; **Small Slimers** actively climb Butter Trees | Forested Fields | 1-2 Butterballs, chance of Slimeball |
| **Mega Slimer** | 140 HP | **Hostile** 7-block-long deep-cave banana-slug monster; moves very slowly but hits for **18 damage** | Deep Butter Caves (`Y <= 18`) | 4-8 Butterballs, 2-5 Slimeballs, 1-2 Butter Gems |
| **Butterfish** *(12 variants)* | 4 HP | Schooling lake fish | Butter Bay, Butter Sea | Raw Butterfish, chance of Butterball |
| **Butter Ocean Fish** *(5 variants)* | 8 HP | Larger schooling pelagic fish | Butter Sea, Deep & Dark Butter Sea | 1-2 Raw Butterfish, chance of Butterball |
| **Butter Bug** | 10 HP | Neutral cave beetle; bites apply 5s of **Buttered** | Butter Caves | 1-2 Butterballs |
| **Butteragon** | 100 HP | **Hostile** megalodon / goblin-shark / whale-shark predator (10 dmg; max 1 per 72 blocks) | Deep & Dark Butter Sea | Blocks of Butter, Butterballs, Raw Butterfish |
| **Mr. Butterman** *(Boss)* | **450 HP** | **Hostile** towering top-hatted, mustachioed butter humanoid dripping with butter and physically holding **Sticks of Butter**. Fires butter missiles & splashes; at **<= 50% HP**, slowly deploys his **Butter Beacon** (10s charge -> 4s wide beam @ **10 dmg/sec**) | Butter Mountain (**Butter Temple**) | **Butter Beacon** *(weapon)*, 5-9 Butter Gems, 6-12 Blocks of Butter |
| **Crusty King** *(Boss)* | **1,000 HP** | **Hostile** colossal moray / whale-shark / wobbegong leviathan with a golden butter head spine (1 per sea basin). Deals **14 melee damage** + **10-damage abyssal Sonar Blast** | Dark Butter Sea | 6-12 Butter Gems, 8-16 Blocks of Butter, 10-16 Butterballs |

---

## Advancements (12 Total)

| Advancement | How to Unlock |
| :--- | :--- |
| **Big Dairy** | Enter the Butter Dimension |
| **All Buttered Up!** | Equip a full set of Butter Armor |
| **Butter Me Pls** | Have butter applied to you with a Stick of Butter |
| **squish** | Fall from 50+ blocks and land on Soft Butter |
| **Deep Fried** | Jump into a steaming Hot Creams spring |
| **Crustiest** | Kill the Crusty King |
| **If Only He Had His Laptop** | Kill Mr. Butterman |
| **Fine Wine** | Take butter out of a Butter Cauldron |
| **Not Fine Wine** | Take spoiled milk out of a Spoiled Milk Cauldron |
| **Extra Thick** | Milk a Cream Cow |
| **I Could Eat This All Day** | Eat Buttered Toast |
| **Saturated Fatty** | Drown in Melted Butter |

---

## Items, Fluids, Armor & Mechanics

* **Full Butter Armor Set Bonus:** Crafted from **Butter Gems** (Diamond defense/toughness, Iron durability). Wearing all 4 pieces **reduces all butter attacks by 50%** and makes you **immune to sticky & slimy butter splatter effects**.
* **Butter Beacon Weapon:** Dropped by **Mr. Butterman**. Hold right-click to spray a wide golden butter beam (up to 4s, **10 damage/second**), followed by a **10-second cooldown**.
* **Throwable Butterballs:** Right-click to hurl a **Butterball** — deals **0.5 hearts** on hit, applies **Buttered**, and creates a **Butter Splash** on impact (also crafts 4 -> 1 Stick of Butter).
* **Bottle of Butter:** Right-click **Melted Butter** with an empty **Glass Bottle** to scoop a drinkable **Bottle of Butter**.
* **Whole Milk & Hot Cream Fluids:** Scoop high-elevation **Whole Milk** streams with a Bucket (`Bucket of Whole Milk` — also lights Butter Portals and fills Cauldrons). Scoop **Hot Cream** from Hot Creams springs, or toss any raw meat/fish into a hot spring to fry it into **Deep Fried Steak, Porkchop, Chicken, Mutton, Rabbit, Fish, or Butterfish**.
* **Sliced Bread, Toast & Buttered Toast:** Craft `Bread` + `Butterknife` -> **4 Sliced Bread** (uses 1 durability) -> cook in Furnace/Smoker/Campfire for **Toast** -> combine with a **Butterball** for **Buttered Toast**.
* **Butterknife:** 1 Cobblestone/Stone over 1 Stick; shaves **Butterballs** from Block of Butter or Soft Butter (1 durability) and slices Bread.
* **Buttered Status Effect:** Right-click any player or mob with a **Stick of Butter** (or Sneak + right-click air) for 30s of Blue-Ice slipperiness.
* **Butter Boat:** Standard Boat planks over **3 Sticks of Butter** along the bottom row — glides across Melted Butter at **1.5x vanilla water boat speed**.
* **Fall-Damage Mitigation:** **Soft Butter** reduces fall damage by **90%** (with fall-scaled squish sound), **Block of Butter** & **Salted Butter** by **40%**, and all **Hard Butters / Butterstones** by **25%**.
* **Underground Strata & Ore:** `Butterstone`, `Condensed Butter`, `Ultra Condensed Butter`, `Carbonized Butter`, and `Butter Ore` (Fortune/Silk Touch -> **Butter Gems**).

---

## Useful Testing Commands
```mcfunction
# Teleport straight into the Butter Dimension
/execute in buttermod:butter_dimension run tp @s 0 110 0

# Locate the Butter Temple (Mr. Butterman's arena)
/locate structure buttermod:butter_temple

# Locate biomes
/locate biome buttermod:hot_creams
/locate biome buttermod:floaters
/locate biome buttermod:butter_mountain
/locate biome buttermod:salty_spines
/locate biome buttermod:forested_fields
/locate biome buttermod:dark_butter_sea

# Summon new birds & bosses
/summon buttermod:cream_crow
/summon buttermod:fatty_falcon
/summon buttermod:mr_butterman
```

## Building the `.jar`
Run `.\gradlew.bat build` and copy **`build/libs/buttermod-1.0.0.jar`** into `.minecraft/mods/` alongside Fabric Loader and Fabric API for Minecraft `1.21.1`.
