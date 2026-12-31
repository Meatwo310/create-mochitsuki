# Create: Mochitsuki

Happy New Year! A small add-on for [Create](https://modrinth.com/mod/create) and [Farmer's Delight](https://modrinth.com/mod/farmers-delight) about mochitsuki, the Japanese tradition of pounding mochi: a Mechanical Press pounds while a Mechanical Arm kneads in between.

## How to make mochi

1. Mix Rice and 250 mB of water in a heated Basin to get 1 Mochi Dough.
2. Place a Mechanical Press above another Basin, as for compacting.
3. Set up a Mechanical Arm that takes from that Basin and deposits to a Depot, Funnel, belt, or any other valid target.
4. Put the Mochi Dough into the Basin. The arm and the press take turns until the arm lifts out the finished mochi.

Ponder about Mochi Dough in game to see the setup in motion.

Grill mochi in a furnace, smoker, or campfire, or craft Kagami Mochi from 4 mochi, orange dye, and planks. Place the Kagami Mochi and right-click it to take a serving of mochi, up to 4 times.

### Notes

- Arms placed before installing this mod must be placed again to knead.
- Do not let the Basin output onto a belt or depot diagonally below it, or half-pounded mochi will spill out.

## Requirements

- Minecraft 1.21.1
- NeoForge
- Create 6.0.10 or later (6.0.x)
- Farmer's Delight 1.3.4 or later

## Building

```bash
./gradlew :1.21.1-neo:build
```

Output: `1.21.1/neo/build/libs/`. Based on [Meatwo310/custom-mdk](https://github.com/Meatwo310/custom-mdk).

## License

MIT
