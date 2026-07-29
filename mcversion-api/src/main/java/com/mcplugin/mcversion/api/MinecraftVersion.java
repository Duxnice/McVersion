package com.mcplugin.mcversion.api;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class MinecraftVersion implements Comparable<MinecraftVersion> {
    private static final Pattern VERSION_PATTERN =
            Pattern.compile("^(\\d+)(?:\\.(\\d+))?(?:\\.(\\d+))?(?:[-+_\\s].*)?$");

    private final int major;
    private final int minor;
    private final int patch;
    private final String raw;

    private MinecraftVersion(int major, int minor, int patch, String raw) {
        this.major = major;
        this.minor = minor;
        this.patch = patch;
        this.raw = raw;
    }

    public static MinecraftVersion parse(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Minecraft version is blank.");
        }

        String normalized = raw.trim();
        Matcher matcher = VERSION_PATTERN.matcher(normalized);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Cannot parse Minecraft version: " + raw);
        }

        try {
            int major = parsePart(matcher.group(1));
            int minor = parsePart(matcher.group(2));
            int patch = parsePart(matcher.group(3));
            return new MinecraftVersion(major, minor, patch, normalized);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Minecraft version contains an out-of-range number: " + raw, ex);
        }
    }

    private static int parsePart(String value) {
        return value == null || value.isBlank() ? 0 : Integer.parseInt(value);
    }

    public int major() {
        return major;
    }

    public int minor() {
        return minor;
    }

    public int patch() {
        return patch;
    }

    public String raw() {
        return raw;
    }

    public boolean isAtLeast(int major, int minor, int patch) {
        return compareTo(new MinecraftVersion(major, minor, patch, major + "." + minor + "." + patch)) >= 0;
    }

    public boolean isLegacyOneDot() {
        return major == 1;
    }

    public boolean isYearBasedVersion() {
        return major >= 26;
    }

    @Override
    public int compareTo(MinecraftVersion other) {
        Objects.requireNonNull(other, "other");
        int majorCompare = Integer.compare(major, other.major);
        if (majorCompare != 0) {
            return majorCompare;
        }
        int minorCompare = Integer.compare(minor, other.minor);
        if (minorCompare != 0) {
            return minorCompare;
        }
        return Integer.compare(patch, other.patch);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof MinecraftVersion that)) {
            return false;
        }
        return major == that.major && minor == that.minor && patch == that.patch;
    }

    @Override
    public int hashCode() {
        return Objects.hash(major, minor, patch);
    }

    @Override
    public String toString() {
        return raw;
    }
}
