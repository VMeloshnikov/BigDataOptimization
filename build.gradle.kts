plugins {
    java
    id("org.springframework.boot") version "3.2.5"
    id("io.spring.dependency-management") version "1.1.5"
    id("org.flywaydb.flyway") version "10.14.0"
}

group = "com.bigdataoptimization"
version = "1.0.0-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

repositories {
    mavenCentral()
}

val flywayVersion = "10.14.0"
val postgresqlVersion = "42.7.3"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-jdbc")
    compileOnly("org.projectlombok:lombok:1.18.46")
    annotationProcessor("org.projectlombok:lombok:1.18.46")

    runtimeOnly("org.postgresql:postgresql")

    implementation("org.flywaydb:flyway-core:$flywayVersion")
    implementation("org.flywaydb:flyway-database-postgresql:$flywayVersion")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
}

flyway {
    locations = arrayOf("classpath:db/migration")
    url = "jdbc:postgresql://localhost:5432/bigdata_db"
    user = "postgres"
    password = "postgres"
    driver = "org.postgresql.Driver"
    baselineOnMigrate = true
    mixed = true
}

tasks.withType<Test> {
    useJUnitPlatform()
}

tasks.withType<JavaCompile> {
    options.compilerArgs.add("-parameters")
}