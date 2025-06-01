plugins {
    application
    java
    jacoco
    checkstyle
}

group = "org.modellierung-gamification"
version = "1.0-SNAPSHOT"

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


tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport) //Ruft funktion auf, wenn "./gradlew test" im Terminal eingegeben wird.
}

tasks.jacocoTestReport { //Der Bericht wird immer nach dem Testlauf generiert. Findet man in "/build/reports/tests/test/index.html", coverage unter "/build/reports/jacoco/test/html/index.html"
    dependsOn(tasks.test) // Die Tests müssen vor dem Bericht ausgeführt werden
    reports {
        xml.required.set(false)
        csv.required.set(false)
        html.required.set(true)
    }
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