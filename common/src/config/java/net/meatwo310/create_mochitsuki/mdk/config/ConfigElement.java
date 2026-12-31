package net.meatwo310.create_mochitsuki.mdk.config;

interface ConfigElement {
    void bindTo(ConfigVisitor visitor);
}
