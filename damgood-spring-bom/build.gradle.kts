plugins {
    `java-platform`
    id("com.vanniktech.maven.publish")
}

javaPlatform {
    allowDependencies()
}

dependencies {
    api(platform("org.springframework.boot:spring-boot-dependencies:${libs.versions.spring.boot.get()}"))
    api(platform("com.google.cloud:libraries-bom:${libs.versions.google.cloud.libraries.get()}"))

    constraints {
        api(project(":damgood-subscriber"))
        api(project(":damgood-subscriber-spring-boot-starter"))
        api(project(":damgood-email"))
        api(project(":damgood-email-spring-boot-starter"))
        api(project(":damgood-google-apis-spring-boot-starter"))
        api("com.google.apis:google-api-services-sheets:${libs.versions.google.sheets.api.get()}")
        api("com.google.apis:google-api-services-gmail:${libs.versions.google.gmail.api.get()}")
    }
}

mavenPublishing {
    pom {
        name.set("DamGood Spring BOM")
        description.set(
            "Dependency management platform for DamGood Spring modules and their supported Spring Boot and Google client dependencies.",
        )
    }
}
