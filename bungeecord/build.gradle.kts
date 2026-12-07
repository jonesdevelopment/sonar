plugins {
  alias(libs.plugins.pluginyml.bungee) apply true
}

bungee {
  name = rootProject.name
  main = "xyz.jonesdev.sonar.bungee.SonarBungeePlugin"
  author = "Jones Development, Sonar Contributors"
  softDepends = setOf("Geyser-BungeeCord", "floodgate", "Protocolize", "ViaVersion", "packetevents", "FastLogin")
}

dependencies {
  implementation(project(":api"))
  implementation(project(":common"))

  compileOnly(rootProject.libs.bungeecord.api)
  compileOnly(rootProject.libs.bungeecord.chat)
  compileOnly(rootProject.libs.bungeecord.protocol)
  compileOnly(rootProject.libs.bungeecord.proxy)
  compileOnly(rootProject.libs.bungeecord.serializer)

  implementation(rootProject.libs.bstats.bungee)
  implementation(rootProject.libs.libby.bungee)
}

tasks {
  shadowJar {
    relocate("net.kyori", "xyz.jonesdev.sonar.libs.kyori")

    archiveFileName = "Sonar-Bungee.jar" // Hardcode a shortened version of the name
  }
}
