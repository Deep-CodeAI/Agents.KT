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
            // Security bump — langchain4j-core pulls jackson-databind 2.21.x.
            // Force it (and jackson-core) to 2.21.6, which clears the remaining
            // 2.21.x advisories: Duration XMLGregorianCalendar parse DoS
            // (GHSA-q4xh-88c3-wmh7), Path FileSystemProvider scheme allowlist
            // (GHSA-wjgm-6hv5-3cvf), and incomplete PTV denylist for Comparable
            // (GHSA-gx83-3vf8-gh7j). 2.21.5 already covered the earlier seven.
            "com.fasterxml.jackson.core:jackson-databind:2.21.6",
            "com.fasterxml.jackson.core:jackson-core:2.21.6",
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
