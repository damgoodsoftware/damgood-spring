plugins {
    `java-library`
    id("com.vanniktech.maven.publish")
}

dependencies {
    implementation(platform("org.springframework.boot:spring-boot-dependencies:${libs.versions.spring.boot.get()}"))
    implementation(platform("com.google.cloud:libraries-bom:${libs.versions.google.cloud.libraries.get()}"))
    annotationProcessor(platform("org.springframework.boot:spring-boot-dependencies:${libs.versions.spring.boot.get()}"))

    compileOnly("com.google.apis:google-api-services-gmail:${libs.versions.google.gmail.api.get()}")
    compileOnly("com.google.apis:google-api-services-sheets:${libs.versions.google.sheets.api.get()}")
    implementation("org.springframework.boot:spring-boot-autoconfigure")
    implementation("com.google.auth:google-auth-library-oauth2-http")
    implementation("com.google.api-client:google-api-client")
    implementation("com.google.http-client:google-http-client-gson")
    annotationProcessor("org.springframework.boot:spring-boot-configuration-processor")

    testImplementation("com.google.apis:google-api-services-gmail:${libs.versions.google.gmail.api.get()}")
    testImplementation("com.google.apis:google-api-services-sheets:${libs.versions.google.sheets.api.get()}")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

mavenPublishing {
    pom {
        name.set("DamGood Google APIs Spring Boot Starter")
        description.set("Spring Boot auto-configuration for selected Google API clients using Application Default Credentials.")
    }
}
