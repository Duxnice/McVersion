package com.mcplugin.mcversion.core.diagnostics;

import com.mcplugin.mcversion.api.Diagnostics;
import com.mcplugin.mcversion.api.FeatureFlags;
import com.mcplugin.mcversion.api.RuntimeServer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class DefaultDiagnostics implements Diagnostics {
    private final RuntimeServer runtime;
    private final Map<String, Boolean> featureStates;
    private final Map<String, String> disabledReasons;

    public DefaultDiagnostics(RuntimeServer runtime, FeatureFlags features) {
        this.runtime = runtime;
        this.featureStates = createFeatureStates(runtime, features);
        this.disabledReasons = createDisabledReasons();
    }

    @Override
    public String startupReport() {
        StringBuilder report = new StringBuilder();
        report.append("[McVersion] Detected Minecraft: ").append(runtime.minecraftVersion().raw()).append('\n');
        report.append("[McVersion] Detected Bukkit version: ").append(runtime.bukkitVersion()).append('\n');
        report.append("[McVersion] Detected server software: ").append(runtime.software()).append('\n');
        report.append("[McVersion] Java runtime: ").append(System.getProperty("java.version")).append('\n');
        report.append("[McVersion] Selected family: ").append(runtime.family()).append('\n');
        report.append("[McVersion] Selected compat layer: ").append(runtime.compatLayerName()).append('\n');
        report.append("[McVersion] Folia: ").append(runtime.isFolia()).append('\n');
        report.append("[McVersion] Features:");
        featureStates.forEach((name, enabled) -> report
                .append('\n')
                .append("  - ")
                .append(name)
                .append(": ")
                .append(enabled ? "enabled" : "disabled")
                .append(enabled ? "" : disabledReasons.getOrDefault(name, "")));
        return report.toString();
    }

    @Override
    public List<String> enabledFeatures() {
        return featureStates.entrySet().stream()
                .filter(Map.Entry::getValue)
                .map(Map.Entry::getKey)
                .toList();
    }

    @Override
    public List<String> disabledFeatures() {
        return featureStates.entrySet().stream()
                .filter(entry -> !entry.getValue())
                .map(Map.Entry::getKey)
                .toList();
    }

    @Override
    public Optional<String> explainDisabledFeature(String featureName) {
        if (featureName == null || featureName.isBlank()) {
            return Optional.empty();
        }
        if (featureStates.getOrDefault(featureName, true)) {
            return Optional.empty();
        }
        return Optional.ofNullable(disabledReasons.get(featureName));
    }

    private static Map<String, Boolean> createFeatureStates(RuntimeServer runtime, FeatureFlags features) {
        Map<String, Boolean> states = new LinkedHashMap<>();
        states.put("scheduler.global", true);
        states.put("scheduler.entity", !runtime.isFolia() || features.supportsEntityScheduler());
        states.put("scheduler.region", !runtime.isFolia() || features.supportsFoliaScheduler());
        states.put("item.components", features.supportsItemComponents());
        states.put("persistent-data-container", features.supportsPersistentDataContainer());
        states.put("adventure.components", features.supportsAdventureComponents());
        states.put("modern.registry-api", features.supportsModernRegistryApi());
        states.put("custom-entity-goals", features.supportsCustomEntityGoals());
        states.put("nbt.bridge", features.supportsNbtBridge());
        states.put("packet.bridge", features.supportsPacketBridge());
        return states;
    }

    private static Map<String, String> createDisabledReasons() {
        Map<String, String> reasons = new LinkedHashMap<>();
        reasons.put("scheduler.entity", " (Folia entity scheduler API not detected)");
        reasons.put("scheduler.region", " (Folia region scheduler API not detected)");
        reasons.put("item.components", " (item component API not detected or server is below 1.20.5)");
        reasons.put("persistent-data-container", " (PersistentDataContainer API not detected)");
        reasons.put("adventure.components", " (Adventure Component API not detected)");
        reasons.put("modern.registry-api", " (modern registry API not detected)");
        reasons.put("custom-entity-goals", " (NMS goal manipulation is not implemented in this layer)");
        reasons.put("nbt.bridge", " (PersistentDataContainer fallback is not available)");
        reasons.put("packet.bridge", " (packet-level operations are not implemented)");
        return reasons;
    }
}
