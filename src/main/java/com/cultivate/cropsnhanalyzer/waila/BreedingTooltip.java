package com.cultivate.cropsnhanalyzer.waila;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.util.EnumChatFormatting;

import com.cultivate.cropsnhanalyzer.BreedingMath;
import com.cultivate.cropsnhanalyzer.api.CropCollection;
import com.cultivate.cropsnhanalyzer.config.BreedingConfig;
import com.cultivate.cropsnhanalyzer.config.LineMode;

/**
 * The lines for an empty cross crop stick: time to a new crop (with the weed chance), the crops that can grow (highest
 * chance first, with what each needs: green when it's there, red when it's missing), blocked crops grouped by what's
 * missing, parents not ready and new crop stats.
 */
final class BreedingTooltip {

    private static final String INDENT = "  ";
    private static final String LIST_SEPARATOR = ", ";
    /** Crop names on one blocked line before the rest become "+N more", to keep the tooltip narrow. */
    private static final int NAMES_PER_GROUP = 2;

    /** Blocked crops that miss the same blocks. */
    private static final class Group {

        final List<String> missing;
        final List<BreedingReading.Entry> entries = new ArrayList<>();
        double chance;

        Group(List<String> missing) {
            this.missing = missing;
        }
    }

    private BreedingTooltip() {}

    static List<String> lines(BreedingReading reading, LineMode view) {
        List<String> lines = new ArrayList<>();

        if (BreedingConfig.breedingTime == view) {
            lines.add(timeLine(reading));
        }
        if (BreedingConfig.breedingOutcomes == view) {
            addOutcomes(reading, lines);
        }
        if (BreedingConfig.breedingBlocked == view) {
            addBlocked(reading, lines);
        }
        if (BreedingConfig.breedingNotReady == view) {
            for (BreedingReading.NotReady parent : reading.notReady) {
                String line = CropTooltip.translate(
                    "breeding.notReady",
                    parent.name,
                    CropTooltip.number(parent.growthPercent + "%"),
                    CropTooltip.number(parent.neededPercent + "%"));
                // Two neighbors of the same crop at the same growth need one line.
                if (!lines.contains(line)) lines.add(line);
            }
        }
        if (BreedingConfig.breedingStats == view) {
            addStats(reading, lines);
        }
        return lines;
    }

    /** "Breeding: new crop in about 51s (3% weeds)", or what grows when no crop can. */
    private static String timeLine(BreedingReading reading) {
        double weeds = reading.weedShare();

        if (reading.cropPerAttempt <= 0.0) {
            return CropTooltip.translate(weeds > 0.0 ? "breeding.onlyWeeds" : "breeding.none");
        }
        String time = CropTooltip.duration((int) Math.round(reading.averageGrowthTicks()));
        String line = weeds > 0.0 ? CropTooltip.translate("breeding.timeWeeds", time, BreedingMath.formatPercent(weeds))
            : CropTooltip.translate("breeding.time", time);
        return markNew() ? line + newShare(reading) : line;
    }

    /** Whether crops missing from a crop collection get marked. */
    private static boolean markNew() {
        return BreedingConfig.markNewCrops && CropCollection.isActive();
    }

    /** " new" after a crop that isn't in the crop collection yet. */
    private static String newMark(BreedingReading.Entry entry) {
        return markNew() && CropCollection.isMissing(entry.card)
            ? " " + CropTooltip.colored(EnumChatFormatting.AQUA, CropTooltip.translate("collection.new"))
            : "";
    }

    /** " (40% new for you)": the share of new crops that aren't in the crop collection. */
    private static String newShare(BreedingReading reading) {
        double share = 0.0;
        for (BreedingReading.Entry entry : reading.possible) {
            if (CropCollection.isMissing(entry.card)) share += reading.share(entry);
        }
        return share <= 0.0 ? CropTooltip.translate("collection.noneNew")
            : CropTooltip.translate(
                "collection.newShare",
                CropTooltip.colored(EnumChatFormatting.AQUA, BreedingMath.formatPercent(share)));
    }

    /**
     * The possible crops that get a line, highest chance first: the likeliest ones, then the less likely ones that
     * would be new for the player, so a new crop never hides in the sum.
     */
    private static List<BreedingReading.Entry> shown(BreedingReading reading) {
        List<BreedingReading.Entry> shown = new ArrayList<>();
        int newShown = 0;

        for (BreedingReading.Entry entry : reading.possible) {
            if (shown.size() < BreedingConfig.maxEntries) {
                shown.add(entry);
            } else if (newShown < BreedingConfig.maxNewEntries && markNew() && CropCollection.isMissing(entry.card)) {
                shown.add(entry);
                newShown++;
            }
        }
        return shown;
    }

    /** Possible crops, highest chance first, the rest summed up past the limit. */
    private static void addOutcomes(BreedingReading reading, List<String> lines) {
        List<BreedingReading.Entry> shown = shown(reading);
        double rest = 0.0;

        for (BreedingReading.Entry entry : shown) {
            lines.add(
                INDENT + CropTooltip.number(BreedingMath.formatPercent(reading.share(entry)))
                    + " "
                    + entry.name()
                    + newMark(entry)
                    + requirements(entry.requirements));
        }
        for (BreedingReading.Entry entry : reading.possible) {
            if (!shown.contains(entry)) rest += reading.share(entry);
        }
        if (reading.possible.size() > shown.size()) {
            lines.add(
                INDENT + CropTooltip.translate(
                    "breeding.more",
                    CropTooltip.number(reading.possible.size() - shown.size()),
                    CropTooltip.number(BreedingMath.formatPercent(rest))));
        }
    }

    /** Blocked crops, one line per group of crops that miss the same blocks, likeliest group first. */
    private static void addBlocked(BreedingReading reading, List<String> lines) {
        List<Group> groups = groups(reading.blocked);
        int hiddenCrops = 0;

        for (int i = 0; i < groups.size(); i++) {
            Group group = groups.get(i);
            if (i >= BreedingConfig.maxEntries) {
                hiddenCrops += group.entries.size();
                continue;
            }
            lines.add(INDENT + groupLine(group));
        }
        if (hiddenCrops > 0) {
            lines.add(INDENT + CropTooltip.translate("breeding.moreBlocked", CropTooltip.number(hiddenCrops)));
        }
    }

    /**
     * Groups blocked crops by what they miss. A crop on the wrong topsoil only counts the topsoil, so crops that all
     * need stone share a line until stone is there, then split by their sub-soil.
     */
    private static List<Group> groups(List<BreedingReading.Entry> blocked) {
        Map<List<String>, Group> groups = new LinkedHashMap<>();

        for (BreedingReading.Entry entry : blocked) {
            List<String> missing = new ArrayList<>();
            if (entry.topsoil != null && !entry.requirements.getOrDefault(entry.topsoil, true)) {
                missing.add(entry.topsoil);
            } else {
                entry.requirements.forEach((name, met) -> { if (!met) missing.add(name); });
            }
            Group group = groups.computeIfAbsent(missing, Group::new);
            group.entries.add(entry);
            group.chance += entry.chance;
        }
        List<Group> sorted = new ArrayList<>(groups.values());
        // Stable sort: groups with the same chance keep the order of their likeliest crop.
        sorted.sort((a, b) -> Double.compare(b.chance, a.chance));
        return sorted;
    }

    /** "Sand Lily, Stone Lily, +9 more (T: Stone)": crop names and what they miss, in red. */
    private static String groupLine(Group group) {
        List<String> parts = new ArrayList<>();
        StringBuilder line = new StringBuilder();

        for (BreedingReading.Entry entry : group.entries.subList(0, Math.min(group.entries.size(), NAMES_PER_GROUP))) {
            parts.add(CropTooltip.colored(EnumChatFormatting.RED, entry.name()));
        }
        if (group.entries.size() > NAMES_PER_GROUP) {
            parts.add(
                CropTooltip
                    .translate("breeding.moreNames", CropTooltip.number(group.entries.size() - NAMES_PER_GROUP)));
        }
        line.append(String.join(LIST_SEPARATOR, parts));
        if (!group.missing.isEmpty()) {
            List<String> missing = new ArrayList<>();
            for (String name : group.missing) {
                missing.add(CropTooltip.colored(EnumChatFormatting.RED, name));
            }
            line.append(" (")
                .append(String.join(LIST_SEPARATOR, missing))
                .append(")");
        }
        return line.toString();
    }

    /** Stat ranges of the listed crops: one line when they all get the same, else one line each. */
    private static void addStats(BreedingReading reading, List<String> lines) {
        List<BreedingReading.Entry> shown = shown(reading);

        if (shown.size() > 1 && sameStats(shown)) {
            int[][] stats = shown.get(0).stats;
            lines.add(CropTooltip.translate("breeding.statsAll", range(stats[0]), range(stats[1]), range(stats[2])));
            return;
        }
        for (BreedingReading.Entry entry : shown) {
            lines.add(
                entry.stats == null ? CropTooltip.translate("breeding.statsUnknown", entry.name())
                    : CropTooltip.translate(
                        "breeding.stats",
                        entry.name(),
                        range(entry.stats[0]),
                        range(entry.stats[1]),
                        range(entry.stats[2])));
        }
    }

    private static boolean sameStats(List<BreedingReading.Entry> entries) {
        int[][] first = entries.get(0).stats;

        for (BreedingReading.Entry entry : entries) {
            if (entry.stats == null || !Arrays.deepEquals(entry.stats, first)) return false;
        }
        return true;
    }

    /**
     * " (T: Farmland, B: Iron)": each green when it's in place, red when it's missing, the ones in place left out
     * with Hide What's In Place; empty when there's nothing to show.
     */
    private static String requirements(Map<String, Boolean> requirements) {
        List<String> parts = new ArrayList<>();

        for (Map.Entry<String, Boolean> requirement : requirements.entrySet()) {
            boolean met = requirement.getValue();
            if (met && BreedingConfig.hidePresent) continue;
            parts.add(
                CropTooltip.colored(met ? EnumChatFormatting.GREEN : EnumChatFormatting.RED, requirement.getKey()));
        }
        return parts.isEmpty() ? "" : " (" + String.join(LIST_SEPARATOR, parts) + ")";
    }

    private static String range(int[] range) {
        return CropTooltip.number(range[0] == range[1] ? String.valueOf(range[0]) : range[0] + "-" + range[1]);
    }
}
