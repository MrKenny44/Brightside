plugins {
    id("java")
    id("jacoco")
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
}

/* 
//Nicht kompilierende Klassen entfernen
sourceSets {
    main {
        java {
            exclude("org/model/Coordinate.java")
            exclude("org/model/Board.java")
            exclude("org/model/Match.java")
            exclude("org/model/Setup.java")
            exclude("org/model/Repo.java")
            exclude("org/model/FileServe.java")
            exclude("org/model/GUI/**") // Exclude all files in the GUI folder
            exclude("org/model/Entity.java")
            exclude("org/model/Mine.java")
            exclude("org/model/Player.java")
            exclude("org/model/Rock.java")
            exclude("org/model/Ship.java")
            exclude("org/model/test.java") 
            exclude("org/util/T2.java")
        }
    }
}
//Funktioniert nicht, weil alle Klassen zusammenhängen
*/

tasks.test {
    useJUnitPlatform()
    finalizedBy(tasks.jacocoTestReport) // Siehe unten
}

tasks.jacocoTestReport { //Der Bericht wird immer nach dem Testlauf generiert. Findet man in "build/jacocoHtml"
    dependsOn(tasks.test) // Die Tests müssen vor dem Bericht ausgeführt werden
    reports {
        xml.required.set(false)
        csv.required.set(false)
        html.outputLocation.set(layout.buildDirectory.dir("jacocoHtml"))
    }
}