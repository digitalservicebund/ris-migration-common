import com.diffplug.spotless.LineEnding
import com.github.jk1.license.filter.LicenseBundleNormalizer
import org.gradle.api.plugins.quality.Checkstyle

plugins {
  `java-library`
  id("io.spring.dependency-management") version "1.1.7"
  id("org.sonarqube") version "7.6.0.18749"
  id("com.diffplug.spotless") version "8.12.0"
  id("com.github.jk1.dependency-license-report") version "3.1.6"
  id("jacoco")
  id("checkstyle")
  id("io.qameta.allure") version "4.3.1"
  `maven-publish`
}

repositories {
  mavenCentral()
}

group = "de.bund.digitalservice.ris"
version = System.getenv("RELEASE_VERSION") ?: "0.11.0"

java {
  toolchain {
    languageVersion = JavaLanguageVersion.of(25)
  }
}

val awsVersion = "2.59.14"
val allureVersion = "3.1.1"

dependencyManagement {
  imports {
    mavenBom("org.springframework.boot:spring-boot-dependencies:4.2.0")
  }
}

dependencies {
  api("org.springframework.boot:spring-boot-autoconfigure")
  api("org.springframework.boot:spring-boot-starter-batch")
  api("org.springframework.boot:spring-boot-starter-batch-jdbc")
  api(platform("software.amazon.awssdk:bom:$awsVersion"))
  api("software.amazon.awssdk:s3")
  api("software.amazon.awssdk:s3-transfer-manager")
  api("com.fasterxml.jackson.core:jackson-databind")
  api("org.apache.commons:commons-lang3")
  compileOnly("org.projectlombok:lombok")
  annotationProcessor("org.projectlombok:lombok")
  testImplementation("org.springframework.boot:spring-boot-starter-test")
  testImplementation("org.springframework.boot:spring-boot-starter-batch-test")
  testCompileOnly("org.projectlombok:lombok")
  testAnnotationProcessor("org.projectlombok:lombok")
  testImplementation(platform("io.qameta.allure:allure-bom:$allureVersion"))
  testImplementation("io.qameta.allure:allure-junit-platform:$allureVersion")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

allure {
  // Allure 2 CLI: Allure 3 downloadNode fails on macOS ARM (org.nodejs tarball resolved as .pom)
  version.set("2.42.1")
  adapter {
    autoconfigure.set(false)
    aspectjWeaver.set(false)
  }
}

tasks.withType<Test> {
  useJUnitPlatform()
}

spotless {
  java {
    googleJavaFormat()
    target("src/*/java/**/*.java")
  }
  if (System.getProperty("os.name", "undefined").contains("Windows")) {
    lineEndings = LineEnding.UNIX
  }
}

licenseReport {
// If there's a new dependency with a yet unknown license causing this task to fail
// the license(s) will be listed in build/reports/dependency-license/dependencies-without-allowed-license.json
  allowedLicensesFile = File("$projectDir/allowed-licenses.json")
  filters =
    arrayOf(
      // With second arg true we get the default transformations:
      // https://github.com/jk1/Gradle-License-Report/blob/7cf695c38126b63ef9e907345adab84dfa92ea0e/src/main/resources/default-license-normalizer-bundle.json
      LicenseBundleNormalizer(null as String?, true),
    )
}

checkstyle {
  toolVersion = "13.0.0"
}

tasks.named<Checkstyle>("checkstyleMain") {
  source = sourceSets["main"].allJava
  configFile = rootProject.file("checkstyle/config-main.xml")
}

// We only care about Javadocs for production code here.
tasks.named<Checkstyle>("checkstyleTest") {
  enabled = false
}

jacoco {
  toolVersion = "0.8.14"
}

tasks.jacocoTestReport {
  executionData.setFrom(
    files(fileTree(project.layout.buildDirectory) { include("jacoco/*.exec") }),
  )
  reports {
    xml.required = true
    html.required = true
  }
  dependsOn("test")
}

tasks.getByName("sonar") {
  dependsOn("jacocoTestReport")
}

sonar {
  properties {
    property("sonar.projectKey", "digitalservicebund_ris-migration-common")
    property("sonar.organization", "digitalservicebund")
    property("sonar.host.url", "https://sonarcloud.io")
    property("sonar.token", System.getenv("SONAR_TOKEN"))

    val standardSources =
      sourceSets.main
        .get()
        .allSource.srcDirs
        .filter { it.exists() }

    val dynamicConfigs =
      fileTree(rootDir) {
        include("*.kts")
        include(".github/workflows/**")
      }.files

    property("sonar.sources", (standardSources + dynamicConfigs).joinToString(","))
  }
}

publishing {
  publications {
    create<MavenPublication>("mavenJava") {
      from(components["java"])
      pom {
        licenses {
          license {
            name = "GNU General Public License, Version 3"
            url = "https://www.gnu.org/licenses/gpl-3.0.html"
          }
        }
      }
    }
  }
  repositories {
    maven {
      name = "GitHubPackages"
      url = uri("https://maven.pkg.github.com/digitalservicebund/ris-migration-common")
      credentials {
        username = System.getenv("GITHUB_ACTOR")
        password = System.getenv("GITHUB_TOKEN")
      }
    }
  }
}
