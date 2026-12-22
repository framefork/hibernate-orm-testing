plugins {
    id("org.framefork.build.library-internal")
}

dependencies {
    testImplementation(project(":hibernate-orm-testing-72"))
    testImplementation(libs.hibernate.orm.v74.test)
    testImplementation(libs.assertj.core)
    testRuntimeOnly(libs.logback.classic)
}

// The test bases publish the oldest JUnit they support, and a build that uses them can stay on it. The framefork plugin adds a newer junit-bom to the
// tests of every module, so the other modules never run on that oldest version; this one does. The forced BOM sets the version of every JUnit artifact.
// An enforcedPlatform() cannot do this: it conflicts with the plugin's own platform() and the resolution fails.
configurations.all {
    resolutionStrategy.force(libs.junit.bom.oldest)
}
