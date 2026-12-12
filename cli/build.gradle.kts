
plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

kotlin { jvmToolchain(17) }

application { mainClass.set("com.example.certamen.cli.MainKt") }

dependencies {
    implementation(project(":hackatime"))
    implementation(libs.ktor.client.cio)
}
