plugins {
    id("org.framefork.build.library-published")
}

dependencies {
    api(libs.testcontainers.jdbc)
    implementation(libs.testcontainers.postgresql)
    implementation(libs.testcontainers.mysql)
    implementation(libs.testcontainers.mariadb)
    implementation(libs.postgresql)
    implementation(libs.mysql)
    implementation(libs.mariadb)

    testImplementation(libs.assertj.core)
    testRuntimeOnly(libs.logback.classic)
}

project.description = "Testcontainers-backed PostgreSQL, MySQL and MariaDB databases for integration tests, independent of the Hibernate ORM version"
