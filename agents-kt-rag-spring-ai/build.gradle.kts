plugins {
    kotlin("jvm")
}

group = "ai.deep-code"
version = rootProject.version

repositories {
    mavenCentral()
}

dependencyLocking {
    lockAllConfigurations()
}

configurations.all {
    resolutionStrategy {
        force(
            "org.bouncycastle:bcprov-jdk18on:1.85",
            "org.bouncycastle:bcpg-jdk18on:1.85",
            "org.bouncycastle:bcpkix-jdk18on:1.85",
            "org.bouncycastle:bcutil-jdk18on:1.85",
            // Security bump — spring-ai-vector-store pulls Jackson 3.x
            // (tools.jackson). Force 3.1.7: unknown raw type-id retention
            // (GHSA-wv8q-qhhj-9h54), quadratic forward-reference completion
            // (GHSA-cxp5-3px4-pw24), NumberInput ReDoS (GHSA-p6pp-m3f8-5c89),
            // and unbounded invalid-token StringBuilder (GHSA-7hhh-6rmp-j9qf).
            "tools.jackson.core:jackson-databind:3.1.7",
            "tools.jackson.core:jackson-core:3.1.7",
        )
    }
}

dependencies {
    api(project(":agents-kt-rag"))
    // #3863 — last stable 1.x (2.0 is RC); Spring AI evolves its store API
    // independently, bump deliberately.
    api("org.springframework.ai:spring-ai-vector-store:2.0.0")

    testImplementation(kotlin("test"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}
