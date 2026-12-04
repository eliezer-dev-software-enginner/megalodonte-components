plugins {
    id("java")
    id("maven-publish")

    // 🛑 CORREÇÃO: Usando o ID e a versão CORRETOS conforme a documentação oficial.
    id("org.openjfx.javafxplugin") version "0.1.0"
}

val jitpackBuild = System.getenv("JITPACK") == "true"
group = if (jitpackBuild) System.getenv("GROUP") else "megalodonte"
version = if (jitpackBuild) System.getenv("VERSION") else "1.0.0-beta"

repositories {
    mavenCentral()
    mavenLocal()
    if (jitpackBuild) maven { url = uri("https://jitpack.io") }
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}


// 🛑 2. CONFIGURA O PLUGIN DO JAVAFX
javafx {
    // Define a versão do JavaFX para ser usada em todos os módulos
    version = "25.0.1" // Mantida a versão 17.0.10.

    // Lista os módulos JavaFX que sua biblioteca PRECISA para compilar.
    // O plugin adiciona automaticamente a dependência para a sua plataforma de build.
    modules("javafx.controls", "javafx.graphics")
}

dependencies {
    implementation("org.fxmisc.richtext:richtextfx:0.11.7")
    // Dependências de teste (mantidas)
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("megalodonte:megalodonte-theme:1.0.0-beta")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // Mockito
    testImplementation("org.mockito:mockito-core:5.10.0")
    testImplementation("org.mockito:mockito-junit-jupiter:5.10.0")
    
    // TestFX for JavaFX testing
    testImplementation("org.testfx:testfx-core:4.0.16-alpha")
    testImplementation("org.testfx:testfx-junit5:4.0.16-alpha")
    testImplementation("org.junit.jupiter:junit-jupiter-api:5.9.2")

    implementation(if (jitpackBuild) "com.github.eliezer-dev-software-enginner:megalodonte-base:0.0.0"
        else "megalodonte:megalodonte-base-desktop:1.0.0-beta")
}

tasks.test {
    useJUnitPlatform()
}

//tasks.named<Test>("test") {
//    dependsOn(tasks.named("jar"))
//}

task<JavaExec>("runDemo") {
    group = "application"
    description = "Run the MenuDemo"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("megalodonte.components.MenuDemo")
}

tasks.jar {
    archiveBaseName.set("megalodonte-components-desktop")

    manifest {
        attributes(
            "Implementation-Title" to "Megalodonte Components Library",
            "Implementation-Version" to project.version
        )
    }
}

// Configuração de Publicação (mantida)
publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
            artifactId = "megalodonte-components-desktop"
        }
    }
}
