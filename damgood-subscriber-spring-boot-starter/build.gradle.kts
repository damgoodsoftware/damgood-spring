plugins {
    `java-library`
    id("com.vanniktech.maven.publish")
}

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:4.2.0"))
    annotationProcessor(platform("org.springframework.boot:spring-boot-dependencies:4.2.0"))
    api(project(":damgood-subscriber"))
    api("org.springframework.boot:spring-boot-autoconfigure")
    api("org.springframework.boot:spring-boot-starter-validation")
    compileOnly("com.google.apis:google-api-services-sheets:v4-rev20261109-2.9.2")
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("com.google.apis:google-api-services-sheets:v4-rev20261109-2.9.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

mavenPublishing {
    pom {
        name.set("DamGood Subscriber Spring Boot Starter")
        description.set("Spring Boot auto-configuration for DamGood subscriber services, validation, and subscriber stores, including Google Sheets persistence when configured.")
    }
}