plugins {
    application
    java
    jacoco
    checkstyle
}

group = "org.modellierung-gamification"
version = "3.0-RELEASE"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(23)
    }
}

application {
    mainClass = "org.main.Main"
}

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    implementation("com.google.code.gson:gson:2.11.0")
    implementation("com.opencsv:opencsv:5.12.0")
}

sourceSets {
    main {
        java {
            setSrcDirs(listOf("src/main/java"))
        }
    }
    test {
        java {
            setSrcDirs(listOf("src/test/java"))
        }
    }
}

// Test report under "/build/reports/tests/test/index.html"
tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport, tasks.checkstyleMain, tasks.checkstyleTest)
}

// Coverage report under "/build/reports/jacoco/test/html/index.html"
tasks.jacocoTestReport {
    dependsOn(tasks.test)
    reports {
        xml.required.set(false)
        csv.required.set(false)
        html.required.set(true)
    }
}

tasks.build {
    dependsOn(tasks.javadoc)
}

checkstyle {
    toolVersion = "10.24.0"
    isShowViolations = true
}

tasks.checkstyleMain {
    configFile = file("style/checkstyle_main.xml")
    source = sourceSets["main"].allJava
    classpath = sourceSets["main"].compileClasspath
}

tasks.checkstyleTest {
    configFile = file("style/checkstyle_test.xml")
    source = sourceSets["test"].allJava
    classpath = sourceSets["test"].compileClasspath
}

tasks.withType<Checkstyle> {
    reports {
        xml.required.set(false)
        html.required.set(true)
    }
}

tasks.register<JavaExec>("simulate") {
    description = "Simulates the bot players and collects statistics on their behaviour."
    group = "application"

    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("org.simulation.ComputerPlayerSimulation")

    standardInput = System.`in`
}

tasks.register<JavaExec>("runcli") {
    description = "Starts a bare-bones CLI game with you vs. 3 bots."
    group = "application"

    classpath = sourceSets["main"].runtimeClasspath
    mainClass.set("org.cli.ConsoleUI")

    standardInput = System.`in`
}