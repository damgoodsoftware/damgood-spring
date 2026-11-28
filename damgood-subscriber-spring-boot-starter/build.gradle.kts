plugins {
    `java-library`
    id("com.vanniktech.maven.publish")
}

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:${libs.versions.spring.boot.get()}"))
    annotationProcessor(platform("org.springframework.boot:spring-boot-dependencies:${libs.versions.spring.boot.get()}"))
    api(project(":damgood-subscriber"))
    api("org.springframework.boot:spring-boot-autoconfigure")
    api("org.springframework.boot:spring-boot-starter-validation")
    compileOnly("com.google.apis:google-api-services-sheets:${libs.versions.google.sheets.api.get()}")
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("com.google.apis:google-api-services-sheets:${libs.versions.google.sheets.api.get()}")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

mavenPublishing {
    pom {
        name.set("DamGood Subscriber Spring Boot Starter")
        description.set(
            "Spring Boot auto-configuration for DamGood subscriber services, validation, and subscriber stores, including Google Sheets persistence when configured.",
        )
    }
}
