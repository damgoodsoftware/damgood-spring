plugins {
    `java-library`
    id("com.vanniktech.maven.publish")
}

dependencies {
    testImplementation(platform("org.springframework.boot:spring-boot-dependencies:${libs.versions.spring.boot.get()}"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.assertj:assertj-core")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

mavenPublishing {
    pom {
        name.set("DamGood Email")
        description.set("Transport-neutral email message and sender contract for DamGood Spring applications.")
    }
}
