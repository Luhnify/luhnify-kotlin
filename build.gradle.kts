plugins {
    // 1. Plugins para compilar Kotlin
    id("org.jetbrains.kotlin.jvm") version "1.9.23" 
    
    // 2. Plugin para Kotlinx Serialization (Necesario para las anotaciones @Serializable)
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.23" 
}

group = "com.bello.sdk"
version = "1.0.0"

repositories {
    mavenCentral()
}

// Configuración general de Kotlin
kotlin {
    // Definimos el toolchain Java, importante para la compatibilidad
    jvmToolchain(17) 
}

dependencies {
    // ---- Dependencias de Producción (SDK Core) ----
    
    // Dependencias de Kotlin
    implementation("org.jetbrains.kotlin:kotlin-stdlib-jdk8:1.9.23")
    
    // Implementación de Kotlinx Serialization para JSON
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3") 
    
    // 1. Retrofit (Librería principal para API REST)
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    
    // 2. OkHttp (Cliente HTTP subyacente)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // 3. Conversor de Kotlinx Serialization para Retrofit
    implementation("com.jakewharton.retrofit:retrofit2-kotlinx-serialization-converter:1.0.0")

    // ---- Dependencias de Testing ----
    
    // JUnit 5 (JUnit Jupiter para tests)
    testImplementation("org.junit.jupiter:junit-jupiter-api:5.10.2")
    testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine:5.10.2")

    // MockWebServer (para simular la API HTTP)
    testImplementation("com.squareup.okhttp3:mockwebserver:4.12.0")
    
    // Kotlin Coroutines Test (NECESARIO para probar funciones 'suspend' como 'validateDocument')
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.0")
    
    // Mockito (aunque usamos MockWebServer, es útil tener Mockito)
    testImplementation("org.mockito:mockito-core:5.10.0") 
}

// Configuración de tests para usar JUnit 5
tasks.withType<Test> {
    useJUnitPlatform()
}