pluginManagement {
    repositories {
        gradlePluginPortal()
        mavenCentral()
    }
}

rootProject.name = "damgood-spring"

include("damgood-subscriber")
include("damgood-email")
include("damgood-email-spring-boot-starter")
include("damgood-subscriber-spring-boot-starter")
include("damgood-google-apis-spring-boot-starter")
include("damgood-spring-bom")
