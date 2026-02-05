package com.lockreason.core.ports.out;

import com.lockreason.core.domain.SystemConfiguration;

import java.util.Optional;

public interface ConfigurationPort {
    Optional<SystemConfiguration> findConfigurationByName(String name);
}
