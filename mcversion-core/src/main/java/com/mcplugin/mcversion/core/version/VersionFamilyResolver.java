package com.mcplugin.mcversion.core.version;

import com.mcplugin.mcversion.api.MinecraftVersion;
import com.mcplugin.mcversion.api.VersionFamily;

public final class VersionFamilyResolver {
    private VersionFamilyResolver() {
    }

    public static VersionFamily resolve(MinecraftVersion version) {
        if (version.major() == 26) {
            return VersionFamily.MC_26_PLUS;
        }

        if (version.major() != 1) {
            return VersionFamily.UNKNOWN;
        }

        return switch (version.minor()) {
            case 18 -> version.patch() >= 2
                    ? VersionFamily.MC_1_18
                    : VersionFamily.UNKNOWN;
            case 19 -> VersionFamily.MC_1_19;
            case 20 -> version.patch() <= 4
                    ? VersionFamily.MC_1_20_LEGACY
                    : VersionFamily.MC_1_20_MODERN;
            case 21 -> VersionFamily.MC_1_21;
            default -> VersionFamily.UNKNOWN;
        };
    }
}
