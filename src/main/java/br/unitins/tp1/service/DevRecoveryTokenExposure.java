package br.unitins.tp1.service;

import io.quarkus.runtime.LaunchMode;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DevRecoveryTokenExposure {

    public boolean isDevelopmentMode() {
        return LaunchMode.current() == LaunchMode.DEVELOPMENT;
    }
}
