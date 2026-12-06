plugins {
    `java-library`
    id("com.vanniktech.maven.publish")
}

dependencies {
    api(project(":damgood-email"))
    implementation(platform("org.springframework.boot:spring-boot-dependencies:${libs.versions.spring.boot.get()}"))
    annotationProcessor(platform("org.springframework.boot:spring-boot-dependencies:${libs.versions.spring.boot.get()}"))
    implementation("org.springframework.boot:spring-boot-autoconfigure")
    implementation("org.springframework.boot:spring-boot-starter-mail")
    compileOnly("org.thymeleaf:thymeleaf-spring6")
    compileOnly("com.google.apis:google-api-services-gmail:${libs.versions.google.gmail.api.get()}")
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")

    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.thymeleaf:thymeleaf-spring6")
    testImplementation("com.google.apis:google-api-services-gmail:${libs.versions.google.gmail.api.get()}")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

mavenPublishing {
    pom {
        name.set("DamGood Email Spring Boot Starter")
        description.set("Spring Boot email sending adapters for Spring Mail and the Google Gmail API.")
    }
}
