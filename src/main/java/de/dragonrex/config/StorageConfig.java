package de.dragonrex.config;

import java.io.File;

public record StorageConfig(
    File file,
    int version,
    String password
) { }
