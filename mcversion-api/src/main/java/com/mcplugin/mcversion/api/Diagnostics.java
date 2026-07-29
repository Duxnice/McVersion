package com.mcplugin.mcversion.api;

import java.util.List;
import java.util.Optional;

public interface Diagnostics {
    String startupReport();

    List<String> enabledFeatures();

    List<String> disabledFeatures();

    Optional<String> explainDisabledFeature(String featureName);
}
