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
            // (tools.jackson). Force 3.1.6 so the remaining 3.1.4 advisories
            // close: Duration XMLGregorianCalendar parse DoS (GHSA-q4xh-88c3-wmh7),
            // Path FileSystemProvider scheme allowlist (GHSA-wjgm-6hv5-3cvf),
            // incomplete PTV denylist for Comparable (GHSA-gx83-3vf8-gh7j),
            // @JsonView bypass on unwrapped containers (GHSA-5gvw-p9qm-jgwh),
            // and incomplete InetAddress SSRF fix (GHSA-vvgp-rfg2-7rr6).
            "tools.jackson.core:jackson-databind:3.1.6",
            "tools.jackson.core:jackson-core:3.1.6",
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
