import net.meatwo310.mdk.build.platformArtifacts

plugins {
    id("neoforge-mod-conventions")
    id("neoforge-config-conventions")
}

val minecraftVersion = project.property("minecraftVersion").toString()
val createVersion = project.property("createVersion").toString()
val ponderVersion = project.property("ponderVersion").toString()
val flywheelVersion = project.property("flywheelVersion").toString()
val registrateVersion = project.property("registrateVersion").toString()
val farmersDelightVersion = project.property("farmersDelightVersion").toString()
val jeiVersion = project.property("jeiVersion").toString()
val jadeVersion = project.property("jadeVersion").toString()

// Mod Dependencies
dependencies {
    implementation("com.simibubi.create:create-$minecraftVersion:$createVersion:slim") { isTransitive = false }
    implementation("net.createmod.ponder:ponder-neoforge:$ponderVersion+mc$minecraftVersion")
    compileOnly("dev.engine-room.flywheel:flywheel-neoforge-api-$minecraftVersion:$flywheelVersion")
    runtimeOnly("dev.engine-room.flywheel:flywheel-neoforge-$minecraftVersion:$flywheelVersion")
    implementation("com.tterrag.registrate:Registrate:$registrateVersion")
    implementation("maven.modrinth:farmers-delight:$minecraftVersion-$farmersDelightVersion")

    // Optional integration, only loaded by JEI itself
    compileOnly("maven.modrinth:jei:$jeiVersion")

    // Development helpers
    "localRuntime"("maven.modrinth:jei:$jeiVersion")
    "localRuntime"("maven.modrinth:jade:$jadeVersion")

    // The full jar bundles Ponder, Flywheel, and Registrate.
    ciRuntimeMods("com.simibubi.create:create-$minecraftVersion:$createVersion")
    ciRuntimeMods("maven.modrinth:farmers-delight:$minecraftVersion-$farmersDelightVersion")
}

platformArtifacts {
    publishingDependencies {
        required("create")
        required("farmers-delight")
    }
}
