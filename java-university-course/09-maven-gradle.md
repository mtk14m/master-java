# Chapitre 9 : Maven & Gradle

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Maîtriser Maven et Gradle pour la gestion des dépendances
- Comprendre les cycles de vie et les phases de build
- Créer des projets modulaires et multi-modules
- Optimiser les performances de build
- Configurer des environnements de développement et production

## 📚 Table des matières

1. [Maven : gestionnaire de dépendances](#maven-gestionnaire-de-dépendances)
2. [Gradle : build moderne et flexible](#gradle-build-moderne-et-flexible)
3. [Projets modulaires](#projets-modulaires)
4. [Optimisation des builds](#optimisation-des-builds)
5. [Création d'un projet Spring Boot](#création-dun-projet-spring-boot)
6. [Exercices pratiques](#exercices-pratiques)
7. [Quiz de validation](#quiz-de-validation)
8. [Résumé du chapitre](#résumé-du-chapitre)

---

## Maven : gestionnaire de dépendances

### 🔍 Explication théorique : Pourquoi Maven ?

**Maven** est un outil de **gestion de projet** et de **build automation** :

**Fonctionnalités** : Gestion des dépendances, cycle de vie standardisé, packaging
**Avantages** : Convention over configuration, écosystème riche, intégration IDE
**Standard** : Utilisé par la majorité des projets Java en entreprise

### Structure d'un projet Maven

```xml
<!-- pom.xml - Configuration Maven moderne -->
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    
    <modelVersion>4.0.0</modelVersion>
    
    <!-- Coordonnées du projet -->
    <groupId>com.example</groupId>
    <artifactId>java-modern-course</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>jar</packaging>
    
    <name>Java Modern Course</name>
    <description>Projet d'apprentissage Java moderne</description>
    
    <!-- Propriétés du projet -->
    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <project.reporting.outputEncoding>UTF-8</project.reporting.outputEncoding>
        
        <!-- Versions des dépendances -->
        <spring-boot.version>3.2.0</spring-boot.version>
        <junit.version>5.10.0</junit.version>
        <jackson.version>2.15.2</jackson.version>
        <slf4j.version>2.0.9</slf4j.version>
    </properties>
    
    <!-- Gestion des dépendances -->
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring-boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
    
    <!-- Dépendances du projet -->
    <dependencies>
        <!-- Spring Boot Starter -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter</artifactId>
        </dependency>
        
        <!-- Spring Boot Web -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        
        <!-- Spring Boot Data JPA -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        
        <!-- Base de données H2 (pour les tests) -->
        <dependency>
            <groupId>com.h2database</groupId>
            <artifactId>h2</artifactId>
            <scope>test</scope>
        </dependency>
        
        <!-- PostgreSQL (pour la production) -->
        <dependency>
            <groupId>org.postgresql</groupId>
            <artifactId>postgresql</artifactId>
            <scope>runtime</scope>
        </dependency>
        
        <!-- Jackson pour JSON -->
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
        </dependency>
        
        <!-- Logging -->
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-api</artifactId>
        </dependency>
        
        <!-- Tests -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
        
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <scope>test</scope>
        </dependency>
        
        <!-- Lombok pour réduire le code boilerplate -->
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
    
    <!-- Build configuration -->
    <build>
        <plugins>
            <!-- Maven Compiler Plugin -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.11.0</version>
                <configuration>
                    <source>21</source>
                    <target>21</target>
                    <compilerArgs>
                        <arg>--enable-preview</arg>
                    </compilerArgs>
                </configuration>
            </plugin>
            
            <!-- Spring Boot Maven Plugin -->
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <version>${spring-boot.version}</version>
                <configuration>
                    <excludes>
                        <exclude>
                            <groupId>org.projectlombok</groupId>
                            <artifactId>lombok</artifactId>
                        </exclude>
                    </excludes>
                </configuration>
            </plugin>
            
            <!-- Maven Surefire Plugin pour les tests -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-surefire-plugin</artifactId>
                <version>3.1.2</version>
                <configuration>
                    <includes>
                        <include>**/*Test.java</include>
                        <include>**/*Tests.java</include>
                    </includes>
                </configuration>
            </plugin>
            
            <!-- Maven Failsafe Plugin pour les tests d'intégration -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-failsafe-plugin</artifactId>
                <version>3.1.2</version>
                <executions>
                    <execution>
                        <goals>
                            <goal>integration-test</goal>
                            <goal>verify</goal>
                        </goals>
                    </execution>
                </executions>
            </plugin>
            
            <!-- Maven Shade Plugin pour les JAR exécutables -->
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-shade-plugin</artifactId>
                <version>3.4.1</version>
                <executions>
                    <execution>
                        <phase>package</phase>
                        <goals>
                            <goal>shade</goal>
                        </goals>
                        <configuration>
                            <transformers>
                                <transformer implementation="org.apache.maven.plugins.shade.resource.ManifestResourceTransformer">
                                    <mainClass>com.example.Application</mainClass>
                                </transformer>
                            </transformers>
                        </configuration>
                    </execution>
                </executions>
            </plugin>
        </plugins>
    </build>
    
    <!-- Profils pour différents environnements -->
    <profiles>
        <profile>
            <id>dev</id>
            <activation>
                <activeByDefault>true</activeByDefault>
            </activation>
            <properties>
                <spring.profiles.active>dev</spring.profiles.active>
            </properties>
        </profile>
        
        <profile>
            <id>test</id>
            <properties>
                <spring.profiles.active>test</spring.profiles.active>
            </properties>
        </profile>
        
        <profile>
            <id>prod</id>
            <properties>
                <spring.profiles.active>prod</spring.profiles.active>
            </properties>
        </profile>
    </profiles>
</project>
```

### Cycle de vie Maven et phases

```java
/**
 * Exemples d'utilisation des phases Maven.
 */
public class MavenLifecycleExamples {
    
    /**
     * Commandes Maven essentielles.
     */
    public void demonstrateMavenCommands() {
        // Commandes de base
        System.out.println("=== Commandes Maven de base ===");
        System.out.println("mvn clean                    - Nettoie le projet");
        System.out.println("mvn compile                  - Compile le code source");
        System.out.println("mvn test                     - Exécute les tests unitaires");
        System.out.println("mvn package                  - Crée le JAR/WAR");
        System.out.println("mvn install                  - Installe dans le repository local");
        System.out.println("mvn deploy                   - Déploie dans le repository distant");
        
        // Commandes avancées
        System.out.println("\n=== Commandes Maven avancées ===");
        System.out.println("mvn clean compile            - Nettoie et compile");
        System.out.println("mvn clean test               - Nettoie et teste");
        System.out.println("mvn clean package            - Nettoie et package");
        System.out.println("mvn clean install            - Cycle complet");
        
        // Commandes avec profils
        System.out.println("\n=== Commandes avec profils ===");
        System.out.println("mvn clean package -Pprod     - Build pour la production");
        System.out.println("mvn test -Ptest              - Tests avec profil test");
        System.out.println("mvn spring-boot:run -Pdev    - Lance l'app en dev");
        
        // Commandes de debugging
        System.out.println("\n=== Commandes de debugging ===");
        System.out.println("mvn -X clean compile         - Mode debug");
        System.out.println("mvn -e clean compile         - Affichage des erreurs");
        System.out.println("mvn -q clean compile         - Mode silencieux");
        System.out.println("mvn -DskipTests package      - Skip les tests");
    }
    
    /**
     * Configuration des phases personnalisées.
     */
    public void demonstrateCustomPhases() {
        System.out.println("=== Phases Maven personnalisées ===");
        System.out.println("validate    - Valide la structure du projet");
        System.out.println("initialize  - Initialise les propriétés");
        System.out.println("generate-sources - Génère le code source");
        System.out.println("process-sources - Traite le code source");
        System.out.println("generate-resources - Génère les ressources");
        System.out.println("process-resources - Traite les ressources");
        System.out.println("compile     - Compile le code source");
        System.out.println("process-classes - Traite les classes compilées");
        System.out.println("generate-test-sources - Génère les sources de test");
        System.out.println("process-test-sources - Traite les sources de test");
        System.out.println("generate-test-resources - Génère les ressources de test");
        System.out.println("process-test-resources - Traite les ressources de test");
        System.out.println("test-compile - Compile les sources de test");
        System.out.println("process-test-classes - Traite les classes de test");
        System.out.println("test        - Exécute les tests");
        System.out.println("prepare-package - Prépare le package");
        System.out.println("package     - Crée le package");
        System.out.println("pre-integration-test - Pré-tests d'intégration");
        System.out.println("integration-test - Tests d'intégration");
        System.out.println("post-integration-test - Post-tests d'intégration");
        System.out.println("verify      - Vérifie le package");
        System.out.println("install     - Installe dans le repository local");
        System.out.println("deploy      - Déploie dans le repository distant");
    }
}
```

### Gestion des dépendances Maven

```java
/**
 * Exemples de gestion des dépendances Maven.
 */
public class MavenDependencyManagement {
    
    /**
     * Types de scope Maven.
     */
    public void demonstrateMavenScopes() {
        System.out.println("=== Scopes Maven ===");
        System.out.println("compile (défaut) - Disponible à tous les phases");
        System.out.println("provided        - Fourni par l'environnement d'exécution");
        System.out.println("runtime          - Nécessaire à l'exécution seulement");
        System.out.println("test             - Disponible seulement pour les tests");
        System.out.println("system           - Dépendance système (non recommandé)");
        System.out.println("import            - Importe des dépendances d'un autre POM");
    }
    
    /**
     * Exemples de dépendances communes.
     */
    public void demonstrateCommonDependencies() {
        System.out.println("=== Dépendances communes ===");
        
        // Dépendances Spring Boot
        System.out.println("Spring Boot Web:");
        System.out.println("<dependency>");
        System.out.println("  <groupId>org.springframework.boot</groupId>");
        System.out.println("  <artifactId>spring-boot-starter-web</artifactId>");
        System.out.println("</dependency>");
        
        // Dépendances de base de données
        System.out.println("\nPostgreSQL:");
        System.out.println("<dependency>");
        System.out.println("  <groupId>org.postgresql</groupId>");
        System.out.println("  <artifactId>postgresql</artifactId>");
        System.out.println("  <scope>runtime</scope>");
        System.out.println("</dependency>");
        
        // Dépendances de test
        System.out.println("\nJUnit 5:");
        System.out.println("<dependency>");
        System.out.println("  <groupId>org.junit.jupiter</groupId>");
        System.out.println("  <artifactId>junit-jupiter</artifactId>");
        System.out.println("  <scope>test</scope>");
        System.out.println("</dependency>");
        
        // Dépendances de développement
        System.out.println("\nLombok:");
        System.out.println("<dependency>");
        System.out.println("  <groupId>org.projectlombok</groupId>");
        System.out.println("  <artifactId>lombok</artifactId>");
        System.out.println("  <optional>true</optional>");
        System.out.println("</dependency>");
    }
    
    /**
     * Gestion des versions et exclusions.
     */
    public void demonstrateVersionManagement() {
        System.out.println("=== Gestion des versions ===");
        
        // Utilisation des propriétés
        System.out.println("Dans pom.xml:");
        System.out.println("<properties>");
        System.out.println("  <spring-boot.version>3.2.0</spring-boot.version>");
        System.out.println("</properties>");
        
        // Exclusions de dépendances
        System.out.println("\nExclusion de dépendances:");
        System.out.println("<dependency>");
        System.out.println("  <groupId>org.springframework.boot</groupId>");
        System.out.println("  <artifactId>spring-boot-starter-web</artifactId>");
        System.out.println("  <exclusions>");
        System.out.println("    <exclusion>");
        System.out.println("      <groupId>org.springframework.boot</groupId>");
        System.out.println("      <artifactId>spring-boot-starter-tomcat</artifactId>");
        System.out.println("    </exclusion>");
        System.out.println("  </exclusions>");
        System.out.println("</dependency>");
        
        // Dépendances optionnelles
        System.out.println("\nDépendances optionnelles:");
        System.out.println("<dependency>");
        System.out.println("  <groupId>org.springframework.boot</groupId>");
        System.out.println("  <artifactId>spring-boot-starter-web</artifactId>");
        System.out.println("  <optional>true</optional>");
        System.out.println("</dependency>");
    }
}
```

---

## Gradle : build moderne et flexible

### 🔍 Explication théorique : Pourquoi Gradle ?

**Gradle** est un système de build moderne qui combine les avantages de Maven et Ant :

**Avantages** : Builds plus rapides, DSL flexible (Groovy/Kotlin), cache intelligent
**Performance** : Builds incrémentaux, parallélisation, daemon
**Flexibilité** : Scripts personnalisés, plugins riches

### Configuration Gradle moderne

```kotlin
// build.gradle.kts - Configuration Gradle moderne avec Kotlin DSL
plugins {
    java
    id("org.springframework.boot") version "3.2.0"
    id("io.spring.dependency-management") version "1.1.4"
    id("org.gradle.toolchains.foojay-resolver-convention") version "0.7.0"
}

group = "com.example"
version = "1.0.0-SNAPSHOT"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
    maven { url = uri("https://repo.spring.io/milestone") }
    maven { url = uri("https://repo.spring.io/snapshot") }
}

dependencies {
    // Spring Boot Starters
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    
    // Base de données
    runtimeOnly("org.postgresql:postgresql")
    testRuntimeOnly("com.h2database:h2")
    
    // JSON Processing
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    
    // Logging
    implementation("org.slf4j:slf4j-api")
    
    // Développement
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    
    // Tests
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.testcontainers:junit-jupiter")
    testImplementation("org.testcontainers:postgresql")
}

tasks.withType<JavaCompile> {
    options.compilerArgs.addAll(listOf("--enable-preview"))
}

tasks.withType<Test> {
    useJUnitPlatform()
    jvmArgs("--enable-preview")
}

tasks.withType<org.springframework.boot.gradle.tasks.bundling.BootJar> {
    archiveFileName.set("${project.name}-${project.version}.jar")
}

// Configuration des tests
tasks.test {
    useJUnitPlatform()
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}

// Configuration des tests d'intégration
sourceSets {
    create("integrationTest") {
        java.srcDir("src/integrationTest/java")
        resources.srcDir("src/integrationTest/resources")
        compileClasspath += sourceSets.main.get().output + configurations.testRuntimeClasspath
        runtimeClasspath += output + compileClasspath
    }
}

val integrationTest = task<Test>("integrationTest") {
    description = "Runs integration tests"
    group = "verification"
    testClassesDirs = sourceSets["integrationTest"].output.classesDirs
    classpath = sourceSets["integrationTest"].runtimeClasspath
    shouldRunAfter("test")
}

tasks.check { dependsOn(integrationTest) }

// Configuration des profils
tasks.register<JavaExec>("runDev") {
    group = "application"
    description = "Runs the application in development mode"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("com.example.Application")
    args("--spring.profiles.active=dev")
}

tasks.register<JavaExec>("runProd") {
    group = "application"
    description = "Runs the application in production mode"
    classpath = sourceSets.main.get().runtimeClasspath
    mainClass.set("com.example.Application")
    args("--spring.profiles.active=prod")
}

// Configuration de la publication
publishing {
    publications {
        create<MavenPublication>("maven") {
            from(components["java"])
        }
    }
}
```

### Gradle Wrapper et configuration

```properties
# gradle/wrapper/gradle-wrapper.properties
distributionBase=GRADLE_USER_HOME
distributionPath=wrapper/dists
distributionUrl=https\://services.gradle.org/distributions/gradle-8.5-bin.zip
networkTimeout=10000
validateDistributionUrl=true
zipStoreBase=GRADLE_USER_HOME
zipStorePath=wrapper/dists
```

```kotlin
// gradle.properties - Propriétés globales Gradle
org.gradle.jvmargs=-Xmx2048m -XX:MaxMetaspaceSize=512m
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.configureondemand=true
org.gradle.daemon=true

# Configuration du projet
project.name=java-modern-course
project.version=1.0.0-SNAPSHOT
project.group=com.example

# Configuration Spring Boot
springBootVersion=3.2.0
```

### Scripts Gradle personnalisés

```kotlin
// buildSrc/src/main/kotlin/VersionCatalog.kt
object VersionCatalog {
    const val springBoot = "3.2.0"
    const val junit = "5.10.0"
    const val jackson = "2.15.2"
    const val slf4j = "2.0.9"
    const val lombok = "1.18.30"
    const val testcontainers = "1.19.3"
}

// buildSrc/src/main/kotlin/Dependencies.kt
object Dependencies {
    object SpringBoot {
        const val starter = "org.springframework.boot:spring-boot-starter:${VersionCatalog.springBoot}"
        const val starterWeb = "org.springframework.boot:spring-boot-starter-web:${VersionCatalog.springBoot}"
        const val starterDataJpa = "org.springframework.boot:spring-boot-starter-data-jpa:${VersionCatalog.springBoot}"
        const val starterTest = "org.springframework.boot:spring-boot-starter-test:${VersionCatalog.springBoot}"
    }
    
    object Testing {
        const val junitJupiter = "org.junit.jupiter:junit-jupiter:${VersionCatalog.junit}"
        const val testcontainers = "org.testcontainers:junit-jupiter:${VersionCatalog.testcontainers}"
        const val testcontainersPostgres = "org.testcontainers:postgresql:${VersionCatalog.testcontainers}"
    }
    
    object Database {
        const val postgresql = "org.postgresql:postgresql"
        const val h2 = "com.h2database:h2"
    }
    
    object Json {
        const val jacksonDatabind = "com.fasterxml.jackson.core:jackson-databind:${VersionCatalog.jackson}"
        const val jacksonJsr310 = "com.fasterxml.jackson.datatype:jackson-datatype-jsr310:${VersionCatalog.jackson}"
    }
    
    object Logging {
        const val slf4jApi = "org.slf4j:slf4j-api:${VersionCatalog.slf4j}"
    }
    
    object Development {
        const val lombok = "org.projectlombok:lombok:${VersionCatalog.lombok}"
    }
}
```

---

## Projets modulaires

### Structure multi-modules Maven

```xml
<!-- pom.xml parent -->
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    
    <modelVersion>4.0.0</modelVersion>
    
    <groupId>com.example</groupId>
    <artifactId>java-modern-course-parent</artifactId>
    <version>1.0.0-SNAPSHOT</version>
    <packaging>pom</packaging>
    
    <name>Java Modern Course Parent</name>
    <description>Projet parent pour le cours Java moderne</description>
    
    <modules>
        <module>common</module>
        <module>api</module>
        <module>service</module>
        <module>web</module>
    </modules>
    
    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <spring-boot.version>3.2.0</spring-boot.version>
        <junit.version>5.10.0</junit.version>
    </properties>
    
    <dependencyManagement>
        <dependencies>
            <dependency>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-dependencies</artifactId>
                <version>${spring-boot.version}</version>
                <type>pom</type>
                <scope>import</scope>
            </dependency>
        </dependencies>
    </dependencyManagement>
    
    <build>
        <pluginManagement>
            <plugins>
                <plugin>
                    <groupId>org.apache.maven.plugins</groupId>
                    <artifactId>maven-compiler-plugin</artifactId>
                    <version>3.11.0</version>
                    <configuration>
                        <source>21</source>
                        <target>21</target>
                    </configuration>
                </plugin>
            </plugins>
        </pluginManagement>
    </build>
</project>
```

```xml
<!-- common/pom.xml - Module commun -->
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>com.example</groupId>
        <artifactId>java-modern-course-parent</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>
    
    <artifactId>common</artifactId>
    <packaging>jar</packaging>
    
    <name>Common Module</name>
    <description>Module commun avec les entités et utilitaires</description>
    
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
        
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
        </dependency>
        
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
    </dependencies>
</project>
```

```xml
<!-- web/pom.xml - Module web -->
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 
         http://maven.apache.org/xsd/maven-4.0.0.xsd">
    
    <modelVersion>4.0.0</modelVersion>
    
    <parent>
        <groupId>com.example</groupId>
        <artifactId>java-modern-course-parent</artifactId>
        <version>1.0.0-SNAPSHOT</version>
    </parent>
    
    <artifactId>web</artifactId>
    <packaging>jar</packaging>
    
    <name>Web Module</name>
    <description>Module web avec les contrôleurs REST</description>
    
    <dependencies>
        <!-- Dépendances internes -->
        <dependency>
            <groupId>com.example</groupId>
            <artifactId>common</artifactId>
            <version>${project.version}</version>
        </dependency>
        
        <dependency>
            <groupId>com.example</groupId>
            <artifactId>service</artifactId>
            <version>${project.version}</version>
        </dependency>
        
        <!-- Dépendances externes -->
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-actuator</artifactId>
        </dependency>
        
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-test</artifactId>
            <scope>test</scope>
        </dependency>
    </dependencies>
    
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
                <configuration>
                    <mainClass>com.example.web.Application</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### Structure multi-modules Gradle

```kotlin
// settings.gradle.kts
rootProject.name = "java-modern-course"

include(":common")
include(":api")
include(":service")
include(":web")

// Configuration des projets
gradle.settingsEvaluated {
    projectsLoaded {
        allprojects {
            group = "com.example"
            version = "1.0.0-SNAPSHOT"
        }
    }
}
```

```kotlin
// build.gradle.kts (racine)
plugins {
    java
    id("org.springframework.boot") version "3.2.0" apply false
    id("io.spring.dependency-management") version "1.1.4" apply false
}

allprojects {
    group = "com.example"
    version = "1.0.0-SNAPSHOT"
    
    repositories {
        mavenCentral()
    }
}

subprojects {
    apply(plugin = "java")
    apply(plugin = "io.spring.dependency-management")
    
    java {
        toolchain {
            languageVersion.set(JavaLanguageVersion.of(21))
        }
    }
    
    dependencies {
        "compileOnly"("org.projectlombok:lombok")
        "annotationProcessor"("org.projectlombok:lombok")
        "testImplementation"("org.springframework.boot:spring-boot-starter-test")
        "testImplementation"("org.junit.jupiter:junit-jupiter")
    }
}
```

```kotlin
// common/build.gradle.kts
dependencies {
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("com.fasterxml.jackson.core:jackson-databind")
}
```

```kotlin
// web/build.gradle.kts
plugins {
    id("org.springframework.boot")
}

dependencies {
    implementation(project(":common"))
    implementation(project(":service"))
    
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-actuator")
}

tasks.bootJar {
    archiveFileName.set("web-${project.version}.jar")
}
```

---

## Optimisation des builds

### Optimisation Maven

```xml
<!-- Configuration Maven optimisée -->
<build>
    <plugins>
        <!-- Maven Compiler Plugin optimisé -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-compiler-plugin</artifactId>
            <version>3.11.0</version>
            <configuration>
                <source>21</source>
                <target>21</target>
                <compilerArgs>
                    <arg>--enable-preview</arg>
                    <arg>-Xlint:all</arg>
                    <arg>-Xlint:-processing</arg>
                </compilerArgs>
                <annotationProcessorPaths>
                    <path>
                        <groupId>org.projectlombok</groupId>
                        <artifactId>lombok</artifactId>
                        <version>1.18.30</version>
                    </path>
                </annotationProcessorPaths>
            </configuration>
        </plugin>
        
        <!-- Maven Surefire Plugin optimisé -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-surefire-plugin</artifactId>
            <version>3.1.2</version>
            <configuration>
                <parallel>methods</parallel>
                <threadCount>4</threadCount>
                <forkCount>1</forkCount>
                <reuseForks>true</reuseForks>
                <argLine>-Xmx1024m -XX:MaxMetaspaceSize=256m</argLine>
                <includes>
                    <include>**/*Test.java</include>
                    <include>**/*Tests.java</include>
                </includes>
                <excludes>
                    <exclude>**/*IntegrationTest.java</exclude>
                </excludes>
            </configuration>
        </plugin>
        
        <!-- Maven Failsafe Plugin optimisé -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-failsafe-plugin</artifactId>
            <version>3.1.2</version>
            <configuration>
                <parallel>classes</parallel>
                <threadCount>2</threadCount>
                <includes>
                    <include>**/*IntegrationTest.java</include>
                </includes>
            </configuration>
            <executions>
                <execution>
                    <goals>
                        <goal>integration-test</goal>
                        <goal>verify</goal>
                    </goals>
                </execution>
            </executions>
        </plugin>
        
        <!-- Maven Resources Plugin optimisé -->
        <plugin>
            <groupId>org.apache.maven.plugins</groupId>
            <artifactId>maven-resources-plugin</artifactId>
            <version>3.3.1</version>
            <configuration>
                <encoding>UTF-8</encoding>
                <useDefaultDelimiters>false</useDefaultDelimiters>
                <delimiters>
                    <delimiter>@</delimiter>
                </delimiters>
            </configuration>
        </plugin>
    </plugins>
</build>
```

### Optimisation Gradle

```kotlin
// Configuration Gradle optimisée
gradle.settingsEvaluated {
    buildCache {
        local {
            isEnabled = true
        }
    }
}

// build.gradle.kts optimisé
tasks.withType<JavaCompile> {
    options.compilerArgs.addAll(listOf(
        "--enable-preview",
        "-Xlint:all",
        "-Xlint:-processing"
    ))
    options.isIncremental = true
    options.isFork = true
    options.forkOptions.memoryMaximumSize = "1g"
}

tasks.withType<Test> {
    useJUnitPlatform()
    maxParallelForks = Runtime.getRuntime().availableProcessors().div(2)
    forkEvery = 0
    minHeapSize = "512m"
    maxHeapSize = "1g"
    
    testLogging {
        events("passed", "skipped", "failed")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        showStandardStreams = false
    }
}

tasks.withType<org.springframework.boot.gradle.tasks.bundling.BootJar> {
    isZip64 = true
    archiveFileName.set("${project.name}-${project.version}.jar")
    
    // Optimisation du JAR
    isReproducibleFileOrder = true
    isPreserveFileTimestamps = false
}

// Configuration de la mémoire
tasks.withType<JavaExec> {
    jvmArgs = listOf(
        "-Xmx2g",
        "-XX:MaxMetaspaceSize=512m",
        "--enable-preview"
    )
}

// Configuration du cache
tasks.withType<AbstractCompile> {
    options.isIncremental = true
}

// Configuration des ressources
tasks.processResources {
    filteringCharset = "UTF-8"
    filesMatching("**/*.properties") {
        filter(org.apache.tools.ant.filters.ReplaceTokens::class, "tokens" to mapOf(
            "version" to project.version,
            "buildTime" to System.currentTimeMillis()
        ))
    }
}
```

---

## Création d'un projet Spring Boot

### Projet Spring Boot complet

```java
/**
 * Application Spring Boot principale.
 */
@SpringBootApplication
@EnableJpaRepositories
@EnableTransactionManagement
public class Application {
    
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
    
    @Bean
    @Profile("dev")
    public CommandLineRunner initData(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                User user1 = new User("Alice", "alice@example.com", 25);
                User user2 = new User("Bob", "bob@example.com", 30);
                User user3 = new User("Charlie", "charlie@example.com", 35);
                
                userRepository.saveAll(List.of(user1, user2, user3));
                System.out.println("Sample data initialized");
            }
        };
    }
}
```

```java
/**
 * Entité User.
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;
    
    @Column(nullable = false, unique = true, length = 255)
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @Column(nullable = false)
    @Min(value = 0, message = "Age must be positive")
    @Max(value = 150, message = "Age must be less than 150")
    private Integer age;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @Version
    private Long version;
}
```

```java
/**
 * Repository pour les utilisateurs.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    
    Optional<User> findByEmail(String email);
    
    List<User> findByNameContainingIgnoreCase(String name);
    
    List<User> findByAgeBetween(Integer minAge, Integer maxAge);
    
    @Query("SELECT u FROM User u WHERE u.age >= :minAge ORDER BY u.name ASC")
    List<User> findAdultsOrderByName(@Param("minAge") Integer minAge);
    
    @Modifying
    @Query("UPDATE User u SET u.age = :newAge WHERE u.id = :id")
    int updateUserAge(@Param("id") Long id, @Param("newAge") Integer newAge);
    
    @Query(value = "SELECT COUNT(*) FROM users WHERE age > :age", nativeQuery = true)
    long countUsersOlderThan(@Param("age") Integer age);
}
```

```java
/**
 * Service pour les utilisateurs.
 */
@Service
@Transactional(readOnly = true)
public class UserService {
    
    private final UserRepository userRepository;
    private final Logger logger = LoggerFactory.getLogger(UserService.class);
    
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }
    
    public List<User> getAllUsers() {
        logger.debug("Fetching all users");
        return userRepository.findAll();
    }
    
    public Optional<User> getUserById(Long id) {
        logger.debug("Fetching user by id: {}", id);
        return userRepository.findById(id);
    }
    
    public Optional<User> getUserByEmail(String email) {
        logger.debug("Fetching user by email: {}", email);
        return userRepository.findByEmail(email);
    }
    
    @Transactional
    public User createUser(CreateUserRequest request) {
        logger.info("Creating new user: {}", request.getName());
        
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new DuplicateEmailException("Email already exists: " + request.getEmail());
        }
        
        User user = User.builder()
            .name(request.getName())
            .email(request.getEmail())
            .age(request.getAge())
            .build();
        
        User savedUser = userRepository.save(user);
        logger.info("User created successfully with id: {}", savedUser.getId());
        
        return savedUser;
    }
    
    @Transactional
    public User updateUser(Long id, UpdateUserRequest request) {
        logger.info("Updating user with id: {}", id);
        
        User user = userRepository.findById(id)
            .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
        
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        
        if (request.getEmail() != null) {
            if (userRepository.findByEmail(request.getEmail())
                .filter(u -> !u.getId().equals(id))
                .isPresent()) {
                throw new DuplicateEmailException("Email already exists: " + request.getEmail());
            }
            user.setEmail(request.getEmail());
        }
        
        if (request.getAge() != null) {
            user.setAge(request.getAge());
        }
        
        User updatedUser = userRepository.save(user);
        logger.info("User updated successfully with id: {}", updatedUser.getId());
        
        return updatedUser;
    }
    
    @Transactional
    public void deleteUser(Long id) {
        logger.info("Deleting user with id: {}", id);
        
        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("User not found with id: " + id);
        }
        
        userRepository.deleteById(id);
        logger.info("User deleted successfully with id: {}", id);
    }
    
    public List<User> searchUsers(String name) {
        logger.debug("Searching users by name: {}", name);
        return userRepository.findByNameContainingIgnoreCase(name);
    }
    
    public List<User> getUsersByAgeRange(Integer minAge, Integer maxAge) {
        logger.debug("Fetching users by age range: {} - {}", minAge, maxAge);
        return userRepository.findByAgeBetween(minAge, maxAge);
    }
    
    public long getUserStatistics() {
        logger.debug("Fetching user statistics");
        return userRepository.count();
    }
}
```

```java
/**
 * Contrôleur REST pour les utilisateurs.
 */
@RestController
@RequestMapping("/api/users")
@Validated
@Slf4j
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<User> createUser(@Valid @RequestBody CreateUserRequest request) {
        try {
            User user = userService.createUser(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(user);
        } catch (DuplicateEmailException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, 
                                         @Valid @RequestBody UpdateUserRequest request) {
        try {
            User user = userService.updateUser(id, request);
            return ResponseEntity.ok(user);
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        } catch (DuplicateEmailException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
        } catch (UserNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<User>> searchUsers(@RequestParam String name) {
        List<User> users = userService.searchUsers(name);
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/age-range")
    public ResponseEntity<List<User>> getUsersByAgeRange(
            @RequestParam Integer minAge, 
            @RequestParam Integer maxAge) {
        List<User> users = userService.getUsersByAgeRange(minAge, maxAge);
        return ResponseEntity.ok(users);
    }
    
    @GetMapping("/statistics")
    public ResponseEntity<Map<String, Object>> getUserStatistics() {
        long totalUsers = userService.getUserStatistics();
        Map<String, Object> stats = Map.of(
            "totalUsers", totalUsers,
            "timestamp", LocalDateTime.now()
        );
        return ResponseEntity.ok(stats);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        return ResponseEntity.badRequest().body(errors);
    }
}
```

---

## Exercices pratiques

### Exercice 1 : Création d'un projet multi-modules

**Objectif :** Créer un projet multi-modules avec Maven et Gradle.

**Instructions :**
1. Créez un projet parent avec 4 modules : common, api, service, web
2. Configurez les dépendances entre modules
3. Implémentez des entités dans le module common
4. Créez des services dans le module service
5. Développez des contrôleurs REST dans le module web
6. Configurez les profils pour dev, test, et prod
7. Testez le build et l'exécution

### Exercice 2 : Optimisation des performances de build

**Objectif :** Optimiser les performances de build Maven et Gradle.

**Instructions :**
1. Configurez le build parallèle pour les tests
2. Optimisez la configuration de la mémoire
3. Implémentez le cache de build
4. Configurez les exclusions de dépendances
5. Mesurez les performances avant/après optimisation
6. Documentez les améliorations obtenues

### Exercice 3 : Système de CI/CD avec Maven/Gradle

**Objectif :** Créer un pipeline CI/CD complet.

**Instructions :**
1. Configurez GitHub Actions ou GitLab CI
2. Implémentez les étapes de build, test, et déploiement
3. Ajoutez la gestion des secrets et variables d'environnement
4. Configurez les notifications et rapports
5. Testez le pipeline avec différents scénarios
6. Documentez le processus de déploiement

---

## Quiz de validation

### Question 1
Quelle est la différence principale entre Maven et Gradle ?

**A)** Maven est plus rapide
**B)** Gradle utilise un DSL et est plus flexible
**C)** Maven est plus simple
**D)** Gradle ne supporte que Java

### Question 2
Quel est l'avantage des projets multi-modules ?

**A)** Ils sont plus rapides à compiler
**B)** Ils permettent de séparer les responsabilités et réutiliser le code
**C)** Ils consomment moins de mémoire
**D)** Ils sont plus simples à maintenir

### Question 3
Quelle est la meilleure pratique pour optimiser les builds ?

**A)** Compiler tout en une fois
**B)** Utiliser le cache et le build parallèle
**C)** Éviter les tests
**D)** Utiliser des dépendances système

### Question 4
Quel est l'avantage du Gradle Wrapper ?

**A)** Il est plus rapide que Maven
**B)** Il garantit que tous les développeurs utilisent la même version de Gradle
**C)** Il consomme moins de mémoire
**D)** Il évite les conflits de dépendances

---

## Résumé du chapitre

### Points clés à retenir

1. **Maven** : Standard de l'industrie avec cycle de vie défini et gestion centralisée des dépendances
2. **Gradle** : Build moderne avec DSL flexible et performances optimisées
3. **Projets modulaires** : Séparation des responsabilités et réutilisation du code
4. **Optimisation** : Build parallèle, cache, et configuration mémoire
5. **Spring Boot** : Intégration native avec Maven et Gradle

### Bonnes pratiques établies

- Utilisez des propriétés pour gérer les versions de dépendances
- Configurez des profils pour différents environnements
- Optimisez les builds avec le parallélisme et le cache
- Documentez vos configurations de build
- Utilisez le Wrapper pour garantir la cohérence des versions

### Prochaines étapes

Dans le chapitre suivant, nous explorerons :
- Spring Boot et l'architecture backend moderne
- L'injection de dépendances et les Beans
- Les contrôleurs REST et les services
- Un projet pratique : API CRUD complète

### Ressources complémentaires

- [Maven Documentation](https://maven.apache.org/guides/)
- [Gradle Documentation](https://docs.gradle.org/)
- [Spring Boot Maven Plugin](https://docs.spring.io/spring-boot/docs/current/maven-plugin/reference/htmlsingle/)
- [Gradle Build Optimization](https://docs.gradle.org/current/userguide/performance.html)

---

**🎯 Défi personnel :** Créez un projet multi-modules complet avec Maven et Gradle, puis comparez les performances de build. Implémentez un pipeline CI/CD et mesurez l'impact sur le développement.

**📝 Journal d'apprentissage :** Notez les différences entre Maven et Gradle que vous avez observées. Dans quels cas préféreriez-vous utiliser chaque outil ?
