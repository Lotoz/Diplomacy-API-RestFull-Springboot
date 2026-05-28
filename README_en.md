# Diplomacy for Dukes 👑

[Leer en Español](README.md)

## 📜 What is this game?

**Diplomacy for Dukes** is a digital adaptation (Backend API) based on the classic strategy and negotiation board game, _Diplomacy_.

Unlike other conquest games, there are **no dice or luck elements** here. Victory depends purely on tactical strategy, the ability to negotiate with other players, alliances, and, of course, betrayals. Each player takes control of a great empire and must expand their territory by conquering "Supply Centers" through orders that all players execute **simultaneously and secretly**.

---

## ⚔️ Game Instructions

### 🎯 Main Objective

The goal of the game is to dominate the map by controlling the majority of the Supply Centers. By default, a player automatically wins when their empire reaches **18 Supply Centers** at the end of a game year.

### 🛡️ Troop Types

There are only two types of military units in the game. Both have exactly the same strength (a base strength of 1):

- 💂 **Soldier (Army):** Can only move through land zones (LAND) or coastal zones (COAST).
- ⚓ **Fleet (Ship):** Can only move through sea zones (SEA) or coastal zones (COAST). _Note: On certain coasts, fleets may be restricted to specific coastlines (North or South) depending on the geography of the zone._

### 🗓️ Game Phases (The Annual Cycle)

The game is divided into years (traditionally starting in 1901). Each year is composed of specific phases or turns. All players submit their orders simultaneously, and they are resolved at the same time.

1.  **Spring Movement:** Players order their troops to move, attack, support, or hold.
2.  **Spring Retreat:** _Only occurs if any troop was dislodged._ Defeated troops must retreat to an adjacent vacant zone or be disbanded.
3.  **Autumn Movement:** Same as Spring, but with a crucial factor: **at the end of Autumn, conquests are calculated.** If a troop ends the Autumn phase occupying an enemy or neutral Supply Center, that center now belongs to their empire.
4.  **Autumn Retreat:** Same as the Spring Retreat phase.
5.  **Winter Adjustment:** The management phase.
    - If you have **more** Supply Centers than troops, you can **Create (Build)** new troops in your original home territories.
    - If you have **fewer** Supply Centers than troops, you must **Delete (Disband)** troops until your troop count matches your supply count.

### 📝 Types of Orders

During the movement phases, each troop can receive **one** of the following orders:

- 🛑 **Stay (Hold):** The troop remains in its current zone, defending it.
- ➡️ **Move (Move / Attack):** The troop attempts to move into an adjacent zone. If the zone is occupied by a rival or if two troops attempt to enter the same zone, a conflict occurs.
- 🤝 **Support:** The most critical mechanic in the game. A troop can support another unit (its own or an ally's) to either hold its position or attack a new zone. Each successful support adds +1 strength to the supported troop. _Golden rule: If the troop giving support is attacked, its support is "cut" and canceled (unless it is being attacked by the very troop it is trying to help dislodge)._
- 🚢 **Convoy (Transport):** Exclusive to Fleets (Ships) in sea zones (SEA). It allows a Fleet to transport a Soldier (Army) from one coast to another across the sea, chaining multiple fleets together if necessary.

### 💥 Conflict Resolution (Battles)

Since there are no dice, battles are resolved using simple math and brute force:

1.  **Base Strength:** Every troop has a base strength of 1.
2.  **Sum of Support:** Each successful `Support` order adds +1 to the total strength of either the attacker or the defender.
3.  **The Highest Number Wins:**
    - Si the Attacker has strictly **greater** strength than the Defender, the Defender is **Dislodged** and must retreat, and the Attacker successfully occupies the zone.
    - If there is a **tie** (including a 1 vs 1 conflict with no support), a _Stand-off_ (lockout) occurs. No one moves, and all units remain exactly where they were.

---

### 🚢 How does the Convoy work?

The **Convoy** is probably the hardest mechanic to grasp at first, but it is vital for crossing oceans. It allows a Soldier (Army) to travel from one coastal zone to another by crossing one or more sea zones (SEA), using Fleets (Ships) as a bridge of boats.

For a Convoy to execute successfully, **both units must receive perfectly coordinated orders**:

1. **The Soldier's order (The traveler):**
   The soldier is given a standard **Move (MOVE)** order. As the target zone, you must set the final coast they want to reach (as if the sea didn't exist).
   - _Example:_ Soldier in _London_ -> `MOVE` to _Belgium_.

2. **The Fleet's order (The bridge):**
   The fleet (which must be located in a sea zone) is given the **Transport (CONVOY)** order. This order must explicitly specify which soldier it is assisting and what the final destination of that soldier is.
   - _Example:_ Fleet in the _English Channel_ -> `CONVOY` _Soldier from London_ to _Belgium_.

**Key Convoy Rules:**

- **Chains of ships:** You can use multiple fleets across adjacent sea zones to create a longer marine bridge. All fleets involved must have a `CONVOY` order pointing to the exact same soldier and destination.
- **The bridge can break:** If any fleet forming part of the convoy chain is attacked and **dislodged** by an enemy during that turn, the bridge breaks. The soldier doesn't drown; their movement simply fails, and they safely remain in their origin zone.
- **Attacks without dislodgement:** If a convoying fleet is attacked but manages to defend itself (a tie/Stand-off occurs and it is not dislodged), the bridge holds firm, and the convoy succeeds.

### Annex

A detailed PDF manual containing the full rules of the game is available in this repository for further information.

## Technologies Used

- Spring Boot
- Swagger / OpenAPI 3
- SQLite Database

Developed with ❤️ by Lotoz