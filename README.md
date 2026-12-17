# Butter Mod (`buttermod`)

A **Minecraft 1.21.1 (Fabric)** mod introducing the **Butter Dimension** — a 14-biome dairy realm featuring golden lakes, high-elevation Whole Milk rivers, terraced Hot Creams springs, frosty Cold Cream lands with Heavy Cream rivers & giant Butterscotch arches, Avatar/Aether-like floating butter islands, towering dripping Carboniferous Butter Trees, Salty Spines, subterranean Butter Caves, rideable 2-player Butter Hogs, rare Butter Temples ruled by **Mr. Butterman** & patrolled by colossal **Grease Guardians**, and a pitch-dark abyssal ocean ruled by the 1,000 HP **Crusty King**.

---

## Getting Started (Survival Guide)

### 1. Churning Butter in a Cauldron
1. Right-click an empty **Cauldron** with a **Milk Bucket** or **Bucket of Whole Milk** to fill a **Milk Cauldron**.
2. Leave it **indoors, in shade, at night, or in rain** for **60 seconds** -> it churns into a **Butter Cauldron**. Scoop with an empty Bucket for a **Bucket of Butter** (`Fine Wine` advancement), then craft into **4 Sticks of Butter**.
3. Leave it in **direct daytime sunlight** for **60 seconds** -> it turns into a **Spoiled Milk Cauldron**. Scooping grants `Not Fine Wine` and yields a drinkable **Bucket of Spoiled Milk** (Nausea & Poison).
4. Craft **9 Sticks of Butter** into a **Block of Butter** (or **4 Sticks of Butter** <-> **1 Soft Butter**).

### 2. Entering the Butter Dimension, Butter Boy & Butterboy Compass
1. Build a Nether-style portal frame out of **Blocks of Butter** (minimum 4x5 outer / 2x3 interior, up to 21x21 interior).
2. Right-click the inside of the frame with a **Milk Bucket** or **Bucket of Whole Milk** — it lights the **Butter Portal** and returns an empty **Bucket**.
3. Step through to unlock **`Big Dairy`**. On your very first visit, the half-height **Butter Boy** spawns nearby and follows you until you interact with him.
4. On your first interaction, Butter Boy gifts you a **Butterboy Compass** pointing straight to him (*"Here! take this so that you can always find me."*). You can also craft one by replacing Redstone in the Compass recipe with a **Greasy Gem** or **Butter Gem**.
5. **Butter Boy Trades:**
   * **5 Butter Gems** or **5 Greasy Gems** (`Butterball` + `Diamond` or `Emerald`) -> **Buttery Map** pointing straight to **Mr. Butterman's Butter Temple**.
   * **8 Butter Gems** or **8 Greasy Gems** -> **Greasy Saddle** (equips onto a **Butter Hog** so **2 players** can ride together).
6. *Warning:* Killing Butter Boy flashes **`"The Butterworld Remembers..."`** across the screen and summons **7 Giant Greasy Worms** bursting from underground (8 dmg/hit). Butter Boy respawns once all 7 worms are slain or all nearby players fall.
7. *Sleeping:* Lying in a bed inside the Butter Dimension lets you rest for ~3 seconds before waking up nauseous and granting **`Rested And Weary`**.

---

## Health Mechanics: Butter Nausea, Heart Disease I–V & Type 2 Diabetes

### Butter Eating Streak
* Eating Sticks of Butter or Bottles of Butter back-to-back triggers escalating Nausea chances: **2 in a row -> 30%**, **3 -> 50%**, **4 -> 70%**, **5+ -> 85%**.

### Heart Disease I–V (Permanent Until Death)
* **Fried Food Equivalents (2-hour rolling window):**
  * **1 Deep Fried Food** (3 hunger bars, 0 saturation) = **1 eq**
  * **2 Sticks/Bottles of Butter**, **2 Marinated Porkchops** (raw/cooked), or **2 Buttery Venison** (raw/cooked) = **1 eq**
  * **3 Vanilla Porkchops or Beef** (raw/cooked) = **1 eq**
* **Heart Disease I (`Who Needs Nutrition Anyways??`):** **10 eq** in 2 hours -> continuously shaking HUD hearts + **5%/min** chance to take **7 whole hearts** of stroke damage.
* **Heart Disease II:** **+8 eq** in 2 hours -> adds **Slowness I** + separate **5%/min** chance to take **5 whole hearts**.
* **Heart Disease III:** **+6 eq** in 2 hours -> upgrades to **Slowness II** + additional **10%/min** chance to take **9 whole hearts**.
* **Heart Disease IV:** **+4 eq** in 2 hours -> same as Heart Disease III + additional **40%/min** chance to take **0.5–3 hearts**.
* **Heart Disease V (`Obesity`):** **+3 eq** in 2 hours -> **Slowness III**, **50%/min** chance to **die instantly of a stroke**, plus **70%/min** chance to take **0.5–5 hearts**.
* **Stroke Death (`Cholesterol`):** Dying to stroke damage prints **`<player> had a stroke`**, clears Heart Disease, and unlocks **`Cholesterol`**.

### Type 2 Diabetes (`Sweet Tooth`, Permanent Until Death)
* **Sugar Equivalents (2-hour rolling window):** **1 Ice Cream**, **1 Butterscotch**, or **1 Cookie** = **1 eq**; **1 whole Cake** = **5 eq**.
* Eating **20 sugar equivalents** within 2 hours inflicts permanent **Type 2 Diabetes** (`Sweet Tooth`). Every sugar equivalent eaten thereafter rolls: **5% Darkness**, **5% Nausea**, **5% 0.5–3 hearts damage**, and **20% Hunger**.

---

## Biomes (14 Total)

| Biome | ID | Terrain & Highlights | Wildlife / Bosses |
| :--- | :--- | :--- | :--- |
| **Butter Bay** | `buttermod:butter_bay` | Golden plains of Hardened, Soft, and Cracked Butter with low-elevation **Melted Butter** lakes & rivers. | 12-variant **Butterfish**, **Butter Hogs**, **Butter Slugs**, **Fatty Falcons** |
| **Butter Flats** | `buttermod:butter_flats` | Sweeping golden flats pierced by massive tilted **Blocks of Butter** jutting from the earth. | **Butter Hogs**, **Cream Cows** |
| **Margarine Meadows** | `buttermod:margarine_meadows` | Carboniferous rolling hills of Margarine Turf, 3-5 block tall **Buttergrass**, **Buttercups**, and high-elevation **Whole Milk Ponds**. | **Butterbees**, **Cream Cows**, **Butter Hogs**, **Butter Slugs**, **Fatty Falcons** |
| **Forested Fields** | `buttermod:forested_fields` | Wide prehistoric fields with spaced-out **22-36 block tall dripping Carboniferous Butter Trees** (`Butter Log`, `Butter Leaves`, `Butter Sapling`). | **Slimers** *(Small tree-climbers & Large)*, **Butter Hogs**, **Butterbees**, **Cream Cows**, **Butter Slugs**, **Fatty Falcons** |
| **Salty Spines** | `buttermod:salty_spines` | Pale crystalline flats & ridges bristling with **Salted Butter**, **Hardened Salted Butter**, and **Aged Salted Butter** spines + high-elevation **Whole Milk Streams**. | **Butter Slugs**, **Fatty Falcons** |
| **Hot Creams** | `buttermod:hot_creams` | Natural terraced travertine hot springs filled with steaming **Hot Cream** fluid that **deep-fries** thrown raw or cooked meat/fish and grants `Deep Fried` when you jump in. | **Cream Cows**, **Butter Slugs** |
| **Cold Cream** | `buttermod:cold_cream` | Frosty expanse of **Frozen Butter**, fluffy **Whipped Cream** snow layers & blocks, winding **Heavy Cream** rivers, **Ice Cream** ground blobs, and rare giant **Butterscotch Arches**. | **Slimy Stags**, **Oily Otters** *(in rivers)*, **Fatty Falcons** |
| **Floaters** | `buttermod:floaters` | Avatar/Aether-inspired floating butter islands suspended high in the air with cascading **Melted Butter waterfalls**. | **Fatty Falcons**, **Butterbees** |
| **Creamy Cliffs** | `buttermod:creamy_cliffs` | Sharp mountainous ridges, grounded fluted **Cream Spires** capped with **Whipped Cream**, and high-elevation **Whole Milk Rivers**. | **Fatty Falcons** |
| **Butter Mountain** | `buttermod:butter_mountain` | Lofty golden alpine peaks crowned by the rare locatable **Butter Temple** (`/locate structure buttermod:butter_temple`). | **Mr. Butterman** *(1 per mountain)*, **Grease Guardians**, **Cream Crows**, **Fatty Falcons** |
| **Butter Caves** | `buttermod:butter_caves` | Mostly dry underground caverns beneath all biomes lined with butter floors/ceilings, stalactites, stalagmites, and occasional melted-butter pools. | **Butter Bugs**, **Lard Leeches**, **Mega Slimers** *(deep caves Y <= 18)* |
| **Butter Sea** | `buttermod:butter_sea` | Shallow golden Melted Butter ocean (`Y ~ 48`) over Soft Butter and Buttercrunch. | 5-variant **Butter Ocean Fish**, **Butterfish** |
| **Deep Butter Sea** | `buttermod:deep_butter_sea` | Deep golden ocean (`Y ~ 20`) over Butterstone. | **Butteragon**, **Butter Ocean Fish** |
| **Dark Butter Sea** | `buttermod:dark_butter_sea` | Pitch-dark brown abyss plunging down to **`Y = -30`** over Carbonized and Ultra Condensed Butter; skylight drops to blackness. | **Crusty King** *(1 per sea)*, **Butteragon**, **Butter Ocean Fish** |

---

## Mobs & Bosses

| Mob | Health | Behavior | Habitat | Drops |
| :--- | :---: | :--- | :--- | :--- |
| **Butter Boy** | 20 HP | Half-height trader spawning on first dimension entry; gifts **Butterboy Compass** on first talk; trades **Buttery Map** (5 gems) & **Greasy Saddle** (8 gems). Killing him summons **7 Giant Greasy Worms** | Butter Dimension entry | -- |
| **Giant Greasy Worm** | 45 HP | **Hostile** subterranean avenger (8 dmg/hit) that pops out of the ground in packs of 7 if Butter Boy is killed | Summoned on Butter Boy's death | 2-4 Butterballs, chance of Greasy Gem |
| **Butter Hog** | 44 HP | Large weird butter-hump hog; equip a **Greasy Saddle** to ride with **up to 2 players at once** | Butter Bay, Butter Flats, Meadows, Fields | 2-4 **Marinated Porkchops**, 2-4 Butterballs (+ Greasy Saddle) |
| **Slimy Stag** | 24 HP | Tall frosty-golden antlered stag | Cold Cream | 2-3 **Buttery Venison**, 1-2 Leather |
| **Oily Otter** | 16 HP | Glossy amphibious river otter | Cold Cream (**Heavy Cream** rivers) | 1-2 Raw Butterfish, Butterball |
| **Lard Leech** | 10 HP | **Hostile** cave parasite that clings onto players and sucks **1 heart/second** until swatted off or slain | Butter Caves | 1-2 Butterballs, chance of Slimeball |
| **Butterbee** | 12 HP | Neutral pollinator drawn to Buttercups | Meadows, Fields, Floaters | -- |
| **Cream Cow** | 14 HP | Passive; milkable (`Extra Thick`); breedable with Wheat, Buttergrass, or Buttercups | Meadows, Fields, Butter Flats, Hot Creams | Leather, Beef/Steak + **Butterballs** |
| **Butter Slug** | 8 HP | Passive plump butter slug leaving faint butter drips | Butter Bay *(common)*, Meadows, Fields, Spines, Hot Creams | 1-2 Butterballs |
| **Cream Crow** | 8 HP | Passive white mountain crow with a golden beak | Butter Mountain | 1-2 Feathers, chance of Butterball |
| **Fatty Falcon** | 22 HP | High-soaring gray-and-yellow golden-eagle raptor that occasionally dives to hunt **Butter Slugs** | Skies across open biomes | 2-4 Feathers, 1-2 Butterballs |
| **Grease Guardian** | 110 HP | Colossal mountain raptor **3x the size of the Fatty Falcon** that grabs **anything it sees except Mr. Butterman** (even plucking players right off a Butter Hog!), carries it high into the sky, and drops it | Butter Mountain skies | 4-8 Feathers, 1-3 Butter Gems, 3-6 Butterballs |
| **Slimer** *(Small & Large)* | 14 HP | Passive 1.8-block banana-slug / above-ground eel; **Small Slimers** actively climb Butter Trees | Forested Fields | 1-2 Butterballs, chance of Slimeball |
| **Mega Slimer** | 140 HP | **Hostile** 7-block-long deep-cave banana-slug monster; moves very slowly but hits for **18 damage** | Deep Butter Caves (`Y <= 18`) | 4-8 Butterballs, 2-5 Slimeballs, 1-2 Butter Gems |
| **Butterfish** *(12 variants)* | 4 HP | Schooling lake fish | Butter Bay, Butter Sea | Raw Butterfish, chance of Butterball |
| **Butter Ocean Fish** *(5 variants)* | 8 HP | Larger schooling pelagic fish | Butter Sea, Deep & Dark Butter Sea | 1-2 Raw Butterfish, chance of Butterball |
| **Butter Bug** | 10 HP | Neutral cave beetle; bites apply 5s of **Buttered** | Butter Caves | 1-2 Butterballs |
| **Butteragon** | 100 HP | **Hostile** megalodon / goblin-shark / whale-shark predator (10 dmg; max 1 per 72 blocks) | Deep & Dark Butter Sea | Blocks of Butter, Butterballs, Raw Butterfish |
| **Mr. Butterman** *(Boss)* | **450 HP** | **Hostile** towering player-like top-hatted, mustachioed butter boss dripping with butter and physically holding **Sticks of Butter** (1 per mountain). At **<= 50% HP**, deploys his **Butter Beacon** (10s charge -> 4s wide beam @ **10 dmg/sec**) | Butter Mountain (rare **Butter Temple**) | **Butter Beacon** *(weapon)*, 5-9 Butter Gems, 6-12 Blocks of Butter |
| **Crusty King** *(Boss)* | **1,000 HP** | **Hostile** colossal moray / whale-shark / wobbegong leviathan with a golden butter head spine (1 per sea basin). Deals **14 melee damage** + **10-damage abyssal Sonar Blast** | Dark Butter Sea | 6-12 Butter Gems, 8-16 Blocks of Butter, 10-16 Butterballs |

---

## Advancements (18 Total)

| Advancement | How to Unlock |
| :--- | :--- |
| **Big Dairy** | Enter the Butter Dimension |
| **All Buttered Up!** | Equip a full set of Butter Armor |
| **Butter Me Pls** | Have butter applied to you with a Stick of Butter |
| **squish** | Fall from 50+ blocks and land on Soft Butter |
| **Deep Fried** | Jump into a steaming Hot Creams spring |
| **Rested And Weary** | Try to sleep in the Butter Dimension |
| **Who's This Guy??** | Find Mr. Butterman at his Butter Temple |
| **If Only He Had His Laptop** | Kill Mr. Butterman |
| **Crustiest** | Kill the Crusty King |
| **Who Needs Nutrition Anyways??** | Contract Heart Disease I |
| **Obesity** | Reach Heart Disease V |
| **Cholesterol** | Die of a stroke caused by Heart Disease |
| **Sweet Tooth** | Contract Type 2 Diabetes from 20 sugar equivalents |
| **Fine Wine** | Take butter out of a Butter Cauldron |
| **Not Fine Wine** | Take spoiled milk out of a Spoiled Milk Cauldron |
| **Extra Thick** | Milk a Cream Cow |
| **I Could Eat This All Day** | Eat Buttered Toast |
| **Saturated Fatty** | Drown in Melted Butter |

---

## Items, Recipes, Fluids & Mechanics

* **Full Butter Armor Set Bonus:** Diamond defense/toughness, Iron durability; wearing all 4 pieces **reduces all butter attacks by 50%** and grants **immunity to sticky & slimy butter splatter effects**.
* **Butter Beacon Weapon:** Dropped by **Mr. Butterman** — hold right-click for a 4s wide golden beam (**10 dmg/sec**) followed by a **10-second cooldown**.
* **Butterboy Compass, Buttery Map & Greasy Saddle:** Craft a **Butterboy Compass** (`4 Iron Ingots` + `Greasy Gem` or `Butter Gem`), or receive one free from Butter Boy on first talk. Trade Butter Boy **5** Butter/Greasy Gems for a **Buttery Map**, or **8** for a **Greasy Saddle**.
* **Handy Utility Recipes:** **4 Sticks of Butter** <-> **1 Soft Butter**; smelt **Butterstone** in a Furnace -> **Cobblestone**; break **Ice Cream Blocks** for **4 Ice Creams** and **Butterscotch Blocks** for **3 Butterscotches** (1 hunger bar, 0 saturation each).
* **Throwable Butterballs:** Right-click to hurl a **Butterball** (0.5 hearts + **Buttered** + **Butter Splash**).
* **Bottle of Butter & Fluids:** Right-click **Melted Butter** with a Glass Bottle for a **Bottle of Butter**; scoop **Whole Milk**, **Hot Cream**, and **Heavy Cream** with Buckets.
* **Sliced Bread, Toast & Buttered Toast:** `Bread` + `Butterknife` -> **4 Sliced Bread** -> cook -> **Toast** + `Butterball` -> **Buttered Toast**.
* **Butter Boat & Fall Mitigation:** Butter Boats glide across Melted Butter at **1.5x** speed; **Soft Butter** mitigates **90%** fall damage, **Block of Butter / Salted Butter** **40%**, and **Hard/Frozen/Stone Butters** **25%**.

---

## Useful Testing Commands
```mcfunction
# Enter the Butter Dimension (spawns Butter Boy on first entry)
/execute in buttermod:butter_dimension run tp @s 0 110 0

# Locate the rare Butter Temple & biomes
/locate structure buttermod:butter_temple
/locate biome buttermod:cold_cream
/locate biome buttermod:floaters
/locate biome buttermod:butter_mountain
/locate biome buttermod:hot_creams

# Summon new entities
/summon buttermod:lard_leech
/summon buttermod:oily_otter
/summon buttermod:slimy_stag
/summon buttermod:grease_guardian
```

## Building the `.jar`
Run `.\gradlew.bat build` and copy **`build/libs/buttermod-1.0.0.jar`** into `.minecraft/mods/` alongside Fabric Loader and Fabric API for Minecraft `1.21.1`.
