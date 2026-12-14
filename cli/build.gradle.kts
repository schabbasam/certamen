
plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

kotlin { jvmToolchain(17) }

application { mainClass.set("com.example.certamen.cli.MainKt") }

dependencies {
    implementation(project(":hackatime"))
    implementation(libs.ktor.client.cio)
    runtimeOnly("org.slf4j:slf4j-nop:2.0.16")
}
