// 상단에 임포트를 추가하면 코드가 더 깔끔해집니다.
import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import org.jetbrains.intellij.platform.gradle.tasks.PrepareSandboxTask

plugins {
    id("java")
    id("com.github.johnrengelman.shadow") version "8.1.1"
    id("org.jetbrains.intellij.platform") version "2.2.1"
    id("jacoco")
}

group = "com.wzd"
version = "1.0.0"

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
    maven("https://packages.jetbrains.team/maven/p/ij/intellij-dependencies")
}

dependencies {
    intellijPlatform {
        intellijIdeaCommunity("2024.3")
        bundledPlugin("com.intellij.java")
        bundledPlugin("org.jetbrains.plugins.terminal")
        pluginVerifier()
        zipSigner()
    }
    implementation("com.google.code.gson:gson:2.10.1")
    implementation("com.vladsch.flexmark:flexmark:0.64.8")
    implementation("com.vladsch.flexmark:flexmark-ext-tables:0.64.8")

    // Test dependencies
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.1")
    testImplementation("org.mockito:mockito-core:5.8.0")
    testImplementation("org.mockito:mockito-junit-jupiter:5.8.0")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.test {
    useJUnitPlatform()
}

jacoco {
    toolVersion = "0.8.11"
}

tasks.jacocoTestReport {
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
}

intellijPlatform {
    pluginConfiguration {
        name = "Wizard Translation"
        version = "1.0.0"
        description = "Gemini API-powered translation plugin for IntelliJ IDEA"

        ideaVersion {
            sinceBuild = "243"
        }
    }

//    signing {
//        certificateChainFile = file("certificate/chain.crt")
//        privateKeyFile = file("certificate/private.pem")
//    }

    publishing {
        token = providers.environmentVariable("PUBLISH_TOKEN")
    }
}

tasks {
    // 1. shadowJar 설정
    shadowJar {
        archiveClassifier.set("")
        configurations = listOf(project.configurations.getByName("runtimeClasspath"))
        mergeServiceFiles()
    }

    // 2. 에러 해결의 핵심: prepareSandbox 설정
    named<PrepareSandboxTask>("prepareSandbox") {
        // 정확한 패키지 경로를 사용하여 shadowJar 태스크 참조
        val shadowJarTask = named<ShadowJar>("shadowJar")

        // shadowJar가 먼저 실행되도록 명시적 의존성 추가
        dependsOn(shadowJarTask)

        // 샌드박스에 포함될 JAR를 shadowJar 결과물로 교체
        pluginJar.set(shadowJarTask.get().archiveFile)

        // Gradle 8.11+에서 발생하는 'composedJar'와의 암시적 의존성 문제 해결
        mustRunAfter(named("composedJar"))
    }

    // 3. Java 21 경고 해결을 위해 상단 java 블록도 확인 필요 (이전 답변 참고)
    buildSearchableOptions {
        enabled = false
    }
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}
