package com.lockreason.core.domain;

import java.util.List;

public record SystemConfiguration(
    String configName,
    List<String> configValue
) {}
