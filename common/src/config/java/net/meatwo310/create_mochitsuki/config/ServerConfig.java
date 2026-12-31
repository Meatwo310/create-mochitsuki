package net.meatwo310.create_mochitsuki.config;

import net.meatwo310.create_mochitsuki.mdk.config.ConfigEntries;
import net.meatwo310.create_mochitsuki.mdk.config.ConfigEntryBuilder;

public class ServerConfig {
    private static final ConfigEntryBuilder BUILDER = new ConfigEntryBuilder();

    public static final ConfigEntries ENTRIES = BUILDER.build();
}
