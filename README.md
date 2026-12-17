# Butter Mod (`buttermod`)

A **Minecraft 1.21.1 (Fabric)** mod that introduces the **Butter Dimension** — a 10-biome realm spanning golden lakes, towering Carboniferous butter forests, subterranean Butter Caves, whipped-cream cliffs, rare temple-crowned Butter Mountains ruled by **Mr. Butterman**, and a pitch-dark abyssal ocean ruled by the 1,000 HP **Crusty King**.

---

## Getting Started (Survival Guide)

### 1. Churning Butter in a Cauldron
1. Right-click an empty **Cauldron** with a **Milk Bucket** to fill a **Milk Cauldron**.
2. Leave it **indoors, in shade, at night, or in rain** for **60 seconds** → it churns into a **Butter Cauldron**.
   * *Warning:* Leaving a Milk Cauldron in **direct daytime sunlight** for 60 seconds turns it into a **Spoiled Milk Cauldron** (drifts warning smoke). Scooping it yields a drinkable **Bucket of Spoiled Milk** that inflicts Nausea & Poison.
3. Scoop the Butter Cauldron with an empty **Bucket** to get a **Bucket of Butter**, then craft it into **4 Sticks of Butter** (returns your empty bucket).
4. Craft **9 Sticks of Butter** into a **Block of Butter**.

### 2. Entering the Butter Dimension
1. Build a Nether-style portal frame out of **Blocks of Butter** (minimum 4×5 outer / 2×3 interior, up to 21×21 interior).
2. Right-click the inside of the frame with a **Bucket of Milk** — it lights the **Butter Portal** and returns an empty **Bucket**.
3. Step through to arrive in the **Butter Dimension**.

---

## Biomes (10 Total)

| Biome | ID | Terrain & Highlights | Wildlife / Bosses |
| :--- | :--- | :--- | :--- |
| **Butter Bay** | `buttermod:butter_bay` | Golden plains of Hardened, Soft, and Cracked Butter dotted with **Melted Butter** lakes and Buttercrunch shores. | 12-variant **Butterfish** |
| **Butter Block** | `buttermod:butter_block` | Sweeping golden flats pierced by massive tilted **Blocks of Butter** jutting from the earth. | **Cream Cows** |
| **Margarine Meadows** | `buttermod:margarine_meadows` | Carboniferous-style rolling hills of Margarine Turf, 3–5 block tall **Buttergrass**, **Buttercups**, and drifting pollen. | **Butterbees**, **Cream Cows** |
| **Forested Fields** | `buttermod:forested_fields` | Wide prehistoric fields punctuated by spaced-out **22–36 block tall Carboniferous Butter Trees** (`Butter Log` & `Butter Leaves`), Buttergrass, and Buttercups. | **Butterbees**, **Cream Cows** |
| **Creamy Cliffs** | `buttermod:creamy_cliffs` | Sharp mountainous ridges and grounded fluted **Cream Spires** capped with **Whipped Cream**. | — |
| **Butter Mountain** *(Rare)* | `buttermod:butter_mountain` | Lofty golden alpine peaks crowned by the **Butter Temple** sanctuary at the summit. | **Mr. Butterman** *(Boss)* |
| **Butter Caves** | `buttermod:butter_caves` | Mostly dry underground caverns beneath all biomes lined with butter floors/ceilings, hanging stalactites, floor stalagmites, and occasional melted-butter pools. | **Butter Bugs** |
| **Butter Sea** | `buttermod:butter_sea` | Shallow golden Melted Butter ocean (`Y ≈ 48`) over Soft Butter and Buttercrunch seabeds. | 5-variant **Butter Ocean Fish**, **Butterfish** |
| **Deep Butter Sea** | `buttermod:deep_butter_sea` | Deep golden ocean (`Y ≈ 20`) over Butterstone. | **Butteragon**, **Butter Ocean Fish** |
| **Dark Butter Sea** | `buttermod:dark_butter_sea` | Pitch-dark brown abyss plunging down to **`Y = -30`** over Carbonized and Ultra Condensed Butter; skylight fades to blackness. | **Crusty King** *(1 per sea)*, **Butteragon**, **Butter Ocean Fish** |

---

## Mobs & Bosses

| Mob | Health | Behavior | Habitat | Drops |
| :--- | :---: | :--- | :--- | :--- |
| **Butterbee** | 12 HP | Neutral pollinator drawn to Buttercups | Margarine Meadows, Forested Fields | — |
| **Cream Cow** | 14 HP | Passive; breedable with Wheat, Buttergrass, or Buttercups | Margarine Meadows, Forested Fields, Butter Block | Leather, Beef/Steak + **Butterballs** |
| **Butterfish** *(12 variants)* | 4 HP | Schooling lake fish (Golden, Salted, Honey, Garlic Herb, Cinnamon Swirl, Whipped Fantail, Browned Loach, Margarine Neon, Ghee Goldfish, Buttermilk Koi, Maple Glaze, Sweet Cream) | Butter Bay, Butter Sea | Raw Butterfish, chance of Butterball |
| **Butter Ocean Fish** *(5 variants)* | 8 HP | Larger schooling pelagic fish (Churn Tuna, Ghee Mackerel, Brine Snapper, Cream Rayfish, Abyssal Lardfish) | Butter Sea, Deep & Dark Butter Sea | 1–2 Raw Butterfish, chance of Butterball |
| **Butter Bug** | 10 HP | Neutral until provoked; tempted by Butterballs & Sticks; bites apply 5s of **Buttered** | Butter Caves | 1–2 Butterballs |
| **Butteragon** | 100 HP | **Hostile** megalodon / goblin-shark / whale-shark predator with protruding jaw strike (10 dmg + Slowness/Nausea); capped to 1 per 72-block radius | Deep & Dark Butter Sea | Blocks of Butter, Butterballs, Raw Butterfish |
| **Mr. Butterman** *(Boss)* | **450 HP** | **Hostile** hovering top-hatted butter boss crowning the **Butter Temple**. Orbits overhead firing zero-gravity **Butter Stick Missiles** (8 dmg) and 5-missile fan volleys that leave temporary slowing **Butter Splash** puddles | Butter Mountain (Butter Temple) | 5–9 **Butter Gems**, 6–12 Blocks of Butter, 8–16 Sticks of Butter |
| **Crusty King** *(Boss)* | **1,000 HP** | **Hostile** colossal moray / whale-shark / wobbegong leviathan with a golden butter head spine (strictly 1 per sea basin). Deals **14 melee damage** and fires a **10-damage abyssal Sonar Blast** (34-block range + Darkness & Buttered) | Dark Butter Sea | 6–12 **Butter Gems**, 8–16 Blocks of Butter, 10–16 Butterballs |

---

## Blocks, Fall Cushioning & Underground Strata

### Fall-Damage Mitigation & Sounds
| Block Category | Fall Damage Reduced | Damage Taken | Special Effect |
| :--- | :---: | :---: | :--- |
| **Soft Butter** | **90%** | 10% | Plays a juicy **squish sound** scaled to fall height on landing |
| **Block of Butter** | **40%** | 60% | — |
| **All Hard Butters & Butterstones** *(Hardened Butter, Cracked Butter, Butterstone, Condensed Butter, Ultra Condensed Butter, Carbonized Butter, Buttercrunch, Creamy Stone)* | **25%** | 75% | — |

### Underground Strata, Ore & Wood
* **Butterstone** — Primary underground stone layer.
* **Condensed Butter** (`Y = -24` to `52`, requires Stone Pickaxe) — Compressed amber-gold strata.
* **Ultra Condensed Butter** (`Y = -54` to `14`, requires Iron Pickaxe) — Deep orange crystalline strata.
* **Carbonized Butter** (`Y = -62` to `-12`, requires Iron Pickaxe) — Charred basalt-like butter layer and Dark Butter Sea floor.
* **Butter Ore** (`Y = -58` to `40`, requires Iron Pickaxe) — Drops **Butter Gems** (supports **Fortune** & **Silk Touch**; Silk-Touched ore can also be smelted or blasted).
* **Butterwood** (`Butter Log`, `Butter Planks`, `Butter Leaves`) — Harvested from towering Carboniferous Butter Trees in Forested Fields; functions as standard vanilla logs and planks.

---

## Items, Tools, Armor & Mechanics

### Key Mechanics
* **Melted Butter Fluid:** Matches vanilla water swimming, drowning, and fish survival. Standard wooden boats float on it at reduced speed (`0.6×`), while a **Butter Boat** glides across Melted Butter at **`1.5×` vanilla water boat speed**.
* **Butterknife:** Crafted with 1 Cobblestone or Stone directly above 1 Stick. Deals 4 attack damage (slightly less than a Stone Sword). **Right-click a Block of Butter or Soft Butter** to shave off a **Butterball** at the cost of 1 durability.
* **Buttered Status Effect (Slippery):** **Right-click any player or mob with a Stick of Butter** (or **Sneak + Right-click air** to butter yourself) to consume 1 stick and apply **30 seconds of Buttered**, making every surface as slippery as Blue Ice with dripping butter particles.
* **Butter Tools & Armor:** Crafted from **Butter Gems** in standard tool/armor patterns. Offers **Diamond-tier stats** (mining speed, attack damage, 20 armor, 2.0 toughness) paired with **Iron-tier durability** (250 tool uses; Iron armor durability multiplier).

### Crafting Recipes Quick Reference
| Output | Recipe |
| :--- | :--- |
| **Stick of Butter (×4)** | 1 Bucket of Butter (shapeless; returns Bucket) |
| **Stick of Butter (×1)** | 4 Butterballs (shapeless) |
| **Block of Butter** | 9 Sticks of Butter (3×3) |
| **Butter Planks (×4)** | 1 Butter Log |
| **Butterknife** | 1 Cobblestone or Stone over 1 Stick |
| **Butter Boat** | Standard Boat planks (`P P` / `PPP`) + **3 Sticks of Butter** along the bottom row (`BBB`) |
| **Butter Tools & Armor** | Standard vanilla tool/armor shapes using **Butter Gems** |

---

## Useful Testing Commands
```mcfunction
# Enter the Butter Dimension directly
/execute in buttermod:butter_dimension run tp @s 0 110 0

# Locate any of the 10 biomes
/locate biome buttermod:butter_bay
/locate biome buttermod:butter_block
/locate biome buttermod:margarine_meadows
/locate biome buttermod:forested_fields
/locate biome buttermod:creamy_cliffs
/locate biome buttermod:butter_mountain
/locate biome buttermod:butter_caves
/locate biome buttermod:butter_sea
/locate biome buttermod:deep_butter_sea
/locate biome buttermod:dark_butter_sea

# Summon bosses & mobs
/summon buttermod:mr_butterman
/summon buttermod:crusty_king
/summon buttermod:butteragon
/summon buttermod:butter_bug

Development & Building the .jar
Requirements: Minecraft 1.21.1, Fabric Loader >=0.16.0, Fabric API (0.116.19+1.21.1), Java 21+ (or JDK 25 if running Gradle 9 / Loom 1.20).

Run dev client: ./gradlew runClient (Windows: .\gradlew.bat runClient)

Build playable .jar: ./gradlew build → grab build/libs/buttermod-1.0.0.jar (ignore -sources.jar) and drop it into .minecraft/mods/ alongside Fabric API for 1.21.1.
