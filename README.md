# CropsNH Analyzer

A small client-side add-on for GT New Horizons that adds growth stats to the Waila tooltip of a CropsNH crop stick.

Look at a planted crop and Waila shows, under CropsNH's own lines:

![Waila tooltip of a crop stick](docs/tooltip.png)

- **Total**: growth + gain + resistance (93 at most), against the best scanned crop on the 4 sides (the crops CropsNH
  breeds from): green "upgrade" when the total is higher, red when it's lower. A crop that spreads weeds is never called
  an upgrade, whatever its total. Turn on *Same Species Only* (off by default) to compare only with neighbors of the
  same crop; when every scanned neighbor is another crop (breeding spruce and getting oak), it then says "incorrect
  species" instead.
- **Mature in**: the time left until the crop is fully grown, or a warning when it has too few nutrients to grow and
  will get sick.
- **Weed warning**: a crop whose growth stat is above 24 (8 for Necrobloom) and whose resistance is below its growth
  spreads weeds once it's grown: every growth tick it has a chance (56 % at growth 25) to infect the crop next to it,
  plant a weed on an empty crop stick or grow grass. The tooltip says so, with the chance once the crop is grown, and
  turns the growth stat in CropsNH's Stats line red.

The numbers in CropsNH's own Stats line get colored too: gold, or green when a stat is at its maximum of 31.

So do the numbers in its Soil line, on empty crop sticks as well: green at their best, yellow when they work but could
be better, red when they hurt.

- **Fertilizer**: red below 50, when new crops bred or spread from this one can lose stats. Yellow from 50, green from
  101, when they can only keep or gain stats. Fertilizer by hand stops at 100, so green takes a Crop Manager. The
  limits are CropsNH's breeding thresholds from its config.
- **Water**: red at 0, yellow up to 90, green from 91, which gives the full nutrient bonus (one point per 10 water).
- **Weed-EX**: green when there's any, or when the stick doesn't need it. At 0 it's red when weeds can grow on the
  stick (an empty stick, single or cross) or the crop on it can get sick: a crop gets sick from a neighbor that spreads
  weeds, a weed plant or a sick crop, unless its resistance is 31.

Hold Shift (Waila's *Expand Tooltip* key) for:

![The same tooltip with Shift held](docs/tooltip-shift.png)

- **vs best neighbor**: growth, gain and resistance each against that best neighbor.
- **Nutrients**: the crop stick's nutrient score against what the crop's tier needs, and how much faster or slower
  that makes it grow (each spare point is +5 %, each missing point -20 %).
- **Speed**: the growth points it gains per growth tick (one growth tick every 12.8 s).
- **Sources**: where the nutrients come from: base, water, fertilizer, sky access and the biome (liked biome tags or
  humidity), the ones that give nothing in red.
- **Likes**: the biome tags the crop likes, the ones this biome has in green.
- **Full growth**: the time a full growth takes from planting.

Every line can be moved between the two views or hidden in the options. The total, speed, times and the weed warning
only show for scanned seeds, and only scanned neighbors are compared, the same way CropsNH hides the stats of unscanned
ones. The times assume water and fertilizer stay where they are (as they do under a Crop Manager); each growth tick
uses up one of each.

## Breeding prediction

Look at an empty cross crop stick and Waila shows what can grow on it, worked out from the crops on its 4 sides the way
CropsNH picks a new crop:

![Waila tooltip of an empty cross crop stick](docs/breeding.png)

- **Breeding**: the average time until something grows on the stick, and the chance that it's weeds while the stick
  has no Weed-EX.
- **Possible crops**: each crop that can grow here with its chance, highest first. Past *Max Crops Shown* (3) the rest
  are summed up, like `+20 more (18%)`; crops that would be new for you still get a line (see below). A crop that can
  grow has everything it needs in place already; turn off *Hide What's In Place* to see it anyway, in green, like
  `95% Coppon (T: Stone, B: Copper)`.

Hold Shift for:

![The same tooltip with Shift held](docs/breeding-shift.png)

- **Blocked crops**: crops the parents could give that can't grow on this stick, grouped by what's missing, likeliest
  first. `T:` is the topsoil and `B:` the block under the soil (sub-soil), in short form (`B: Iron` for a block of
  iron). Crops on the wrong topsoil are grouped by the topsoil alone; once it's in place they split up by sub-soil,
  light (more or less) and Crop Breeder only.
- **Not ready**: parents that aren't grown far enough to breed yet, with their growth against what they need.
- **New crop stats**: the growth, gain and resistance the listed crops can get, from the parents' stats and
  fertilizer; one line when they all get the same.

Turn it on or off in the options, or with the *Toggle Breeding Prediction* key (unbound by default; set it under
Controls, CropsNH Analyzer).

## With Crop Journal

With [Crop Journal](https://github.com/Willshaper/Crop-Journal-NH) installed, the tooltip marks crops that aren't in
your journal yet. A planted crop gets a *New: not in your Crop Journal yet* line, with the key that adds it. On a cross
crop stick, the possible crops that would be new are marked *new*, and the time line says how many of them are new for
you. They get a line even past *Max Crops Shown*, up to *Max New Crops Shown* (5) more. Turn the marks off with *Not in
Collection* (Tooltip Lines) and *Mark New Crops* (Breeding Prediction).

## Options

The mod list's *Config* button (or `config/cropsnhanalyzer.cfg`) has three pages:

- **Tooltip Lines**: each line shows ALWAYS, only while Shift is held (SHIFT) or never (HIDDEN). Speed and time to
  mature share a line when they show in the same view; the warning for a crop that can't grow shows with whichever of
  the two shows more.
- **Tooltip Style**: the number color (gold by default, or any Minecraft text color, or NONE), coloring CropsNH's
  Stats line (growth, gain and resistance in the number color, green at the maximum of 31), coloring its Soil line
  (fertilizer, water and Weed-EX in green, yellow or red), the red growth stat, each
  source against the most it can give (like `14/28 biome`), red for sources that give nothing, growth tick counts
  next to the times, and Same Species Only.
- **Breeding Prediction**: the prediction on or off, each of its lines ALWAYS, SHIFT or HIDDEN, how many lines each
  list shows (*Max Crops Shown*, 3), how many crops new for you get a line past that (*Max New Crops Shown*, 5), *Hide
  What's In Place* (on by default; leaves out the blocks that are already there, so only what's missing shows) and the
  `T` and `B` labels (any text, or empty for none).

## How it works

Everything is worked out from what CropsNH already sends to Waila, using CropsNH's own growth formula and weed rules, so
servers don't need the mod. The growth formula is the one the
[CropsNH Crop Growth Speed Simulator](https://www.desmos.com/calculator/1nuecrg7hb) graphs. The weed warning uses the
client's CropsNH weed settings, which match the server's unless the server changed them. Neighbors are read from the
client's copies of the crop sticks, which CropsNH sends again when a crop is planted, grows a stage or is scanned with a
Plant Lens; a neighbor scanned with a GT scanner counts once it next updates.
The breeding prediction uses CropsNH's mutations, which the client has too, and the client's breeding and weed
settings.

## Requirements

GT New Horizons 2.9.2 (CropsNH 2.0.142, Waila 1.19.36, GTNHLib 0.11.58 or newer).

## Building

`./gradlew build` (the GTNH buildscript needs JDK 25 to run Gradle; the mod targets Java 8). The jar is in
`build/libs`.
