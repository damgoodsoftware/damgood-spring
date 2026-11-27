plugins {
    `java-platform`
    `maven-publish`
}

javaPlatform {
    allowDependencies()
}

dependencies {
    api(platform("org.springframework.boot:spring-boot-dependencies:4.2.0"))
    api(platform("com.google.cloud:libraries-bom:26.93.0"))

    constraints {
        api(project(":damgood-subscriber"))
        api(project(":damgood-subscriber-spring-boot-starter"))
        api(project(":damgood-google-sheets-spring-boot-starter"))
        api("com.google.apis:google-api-services-sheets:v4-rev20261109-2.9.2")
    }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["javaPlatform"])
        }
    }
}