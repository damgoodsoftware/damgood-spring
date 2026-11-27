plugins {
    `java-library`
    `maven-publish`
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
    withSourcesJar()
    withJavadocJar()
}

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.0"))
    implementation(platform("com.google.cloud:libraries-bom:26.93.0"))
    annotationProcessor(platform("org.springframework.boot:spring-boot-dependencies:4.2.0"))
    api("com.google.apis:google-api-services-sheets:v4-rev20261109-2.9.2")
    implementation("org.springframework.boot:spring-boot-autoconfigure")
    implementation("com.google.auth:google-auth-library-oauth2-http")
    implementation("com.google.api-client:google-api-client")
    implementation("com.google.http-client:google-http-client-gson")

    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            versionMapping {
                usage("java-api") {
                    fromResolutionOf("runtimeClasspath")
                }
                usage("java-runtime") {
                    fromResolutionResult()
                }
            }
        }
    }
}