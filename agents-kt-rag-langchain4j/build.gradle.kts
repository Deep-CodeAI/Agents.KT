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
            // Security bump — langchain4j-core pulls jackson 2.21.x. Force
            // databind + core to 2.21.7: unknown raw type-id retention
            // (GHSA-wv8q-qhhj-9h54), quadratic forward-reference completion
            // (GHSA-cxp5-3px4-pw24), NumberInput ReDoS (GHSA-p6pp-m3f8-5c89),
            // and unbounded invalid-token StringBuilder (GHSA-7hhh-6rmp-j9qf).
            "com.fasterxml.jackson.core:jackson-databind:2.21.7",
            "com.fasterxml.jackson.core:jackson-core:2.21.7",
        )
    }
}

dependencies {
    api(project(":agents-kt-rag"))
    // #3863 — locked to a stable minor; LangChain4j evolves its store API
    // independently, bump deliberately.
    api("dev.langchain4j:langchain4j-core:1.16.3")

    testImplementation(kotlin("test"))
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.11.0")
    // InMemoryEmbeddingStore for hermetic adapter tests.
    testImplementation("dev.langchain4j:langchain4j:1.16.3")
}

kotlin {
    jvmToolchain(21)
}

tasks.test {
    useJUnitPlatform()
}
