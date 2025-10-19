# Chapitre 1 : Introduction à Java moderne

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Comprendre l'évolution de Java et pourquoi il reste dominant dans l'écosystème backend
- Installer et configurer un environnement de développement Java 21+
- Identifier les principales nouveautés de Java 21 à Java 25
- Créer votre premier programme Java moderne
- Comprendre les fondamentaux de la JVM, du JIT et du Garbage Collector

## 📚 Table des matières

1. [Historique et positionnement de Java](#historique-et-positionnement-de-java)
2. [Installation et configuration](#installation-et-configuration)
3. [Java 21 vs Java 25 : les nouveautés](#java-21-vs-java-25-les-nouveautés)
4. [Environnement de développement](#environnement-de-développement)
5. [Premier programme Java moderne](#premier-programme-java-moderne)
6. [Comprendre la JVM](#comprendre-la-jvm)
7. [Exercices pratiques](#exercices-pratiques)
8. [Quiz de validation](#quiz-de-validation)
9. [Résumé du chapitre](#résumé-du-chapitre)

---

## Historique et positionnement de Java

### Pourquoi Java reste-t-il dominant ?

Java, créé par James Gosling chez Sun Microsystems en 1995, a traversé près de trois décennies d'évolution. Contrairement à ce que certains prétendent, Java n'est pas un langage "legacy" mais un écosystème vivant qui s'adapte constamment aux besoins modernes.

#### 🔍 Explication théorique : Le paradigme "Write Once, Run Anywhere"

Le concept fondamental de Java repose sur la **portabilité** et l'**abstraction de la plateforme**. Contrairement aux langages compilés natifs (C, C++), Java utilise une approche hybride :

1. **Compilation en bytecode** : Le code source Java est compilé en bytecode (.class), un format intermédiaire
2. **Interprétation par la JVM** : Chaque plateforme (Windows, Linux, macOS) possède sa propre JVM qui interprète le bytecode
3. **Optimisation runtime** : La JVM optimise le code à l'exécution (JIT compilation)

Cette architecture explique pourquoi Java fonctionne sur plus de 3 milliards d'appareils, des smartphones aux supercalculateurs.

#### 🏗️ Architecture de la plateforme Java

```
┌─────────────────────────────────────────┐
│           Applications Java             │
├─────────────────────────────────────────┤
│         Java Standard Library          │
├─────────────────────────────────────────┤
│              Java API                   │
├─────────────────────────────────────────┤
│         Java Virtual Machine           │
├─────────────────────────────────────────┤
│         Operating System               │
└─────────────────────────────────────────┘
```

**Les raisons de sa pérennité :**

1. **Stabilité et compatibilité ascendante** : Un code Java 8 fonctionne toujours en Java 21+ avec des améliorations de performance
2. **Écosystème mature** : Spring Boot, Maven/Gradle, JUnit, Hibernate... des outils éprouvés en production
3. **Performance** : La JVM moderne rivalise avec C++ sur de nombreux benchmarks
4. **Sécurité** : Architecture sandboxée, gestion mémoire automatique, typage fort
5. **Scalabilité** : Utilisé par Netflix, Uber, LinkedIn, Amazon pour leurs systèmes critiques

#### 📊 Analyse comparative : Java vs autres langages

| Critère | Java | C# | Python | Go | Rust |
|---------|------|----|---------|----|----|
| Performance | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| Écosystème | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐ |
| Courbe d'apprentissage | ⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐ |
| Sécurité mémoire | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| Adoption entreprise | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ | ⭐⭐⭐ | ⭐⭐ | ⭐ |

### L'évolution récente (2017-2024)

#### 🔄 Cycle de publication moderne

Depuis Java 9, Oracle a adopté un **cycle de publication rapide** :
- **Version LTS** (Long Term Support) : Tous les 2 ans (Java 8, 11, 17, 21)
- **Versions intermédiaires** : Tous les 6 mois avec nouvelles fonctionnalités
- **Support** : LTS = 8 ans, intermédiaires = 6 mois

**Java 8 (2014)** : Lambda, Streams, Optional - révolution fonctionnelle
**Java 11 (2018)** : LTS, HTTP Client, Var, Modules
**Java 17 (2021)** : LTS, Records, Sealed Classes, Pattern Matching
**Java 21 (2023)** : LTS, Virtual Threads, Pattern Matching complet, String Templates
**Java 25 (2025)** : Preview features avancées, Foreign Function & Memory API

#### 🎯 Pourquoi Java 21 est révolutionnaire

Java 21 introduit les **Virtual Threads** (Project Loom), une innovation majeure :

**Problème traditionnel** : Un thread OS = 1-2 MB de mémoire, limite à ~1000 threads
**Solution Virtual Threads** : Des milliers de threads légers (quelques KB chacun)

```java
// Thread traditionnel (limité)
Thread thread = new Thread(() -> {
    // Traitement bloquant
    database.query(); // Bloque le thread OS
});

// Virtual Thread (illimité)
Thread virtualThread = Thread.ofVirtual().start(() -> {
    // Même traitement, mais thread léger
    database.query(); // Détache du thread OS
});
```

Cette innovation permet de gérer des millions de connexions simultanées avec des ressources limitées.

---

## Installation et configuration

### Installation du JDK 21+

**Option 1 : Oracle JDK (recommandé pour l'apprentissage)**
```bash
# macOS avec Homebrew
brew install openjdk@21

# Ubuntu/Debian
sudo apt update
sudo apt install openjdk-21-jdk

# Windows avec Chocolatey
choco install openjdk21
```

**Option 2 : Eclipse Temurin (OpenJDK)**
Téléchargez depuis [adoptium.net](https://adoptium.net/) - version gratuite et open source.

### Vérification de l'installation

```bash
java -version
javac -version
```

Vous devriez voir quelque chose comme :
```
openjdk version "21.0.1" 2023-10-17
OpenJDK Runtime Environment (build 21.0.1+12)
OpenJDK 64-Bit Server VM (build 21.0.1+12, mixed mode, sharing)
```

### Configuration des variables d'environnement

**macOS/Linux (.zshrc ou .bashrc) :**
```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
export PATH=$JAVA_HOME/bin:$PATH
```

**Windows :**
- Ajoutez `JAVA_HOME` dans les variables système
- Ajoutez `%JAVA_HOME%\bin` au PATH

---

## Java 21 vs Java 25 : les nouveautés

### Java 21 - Les Virtual Threads (Project Loom)

**Problème résolu :** Les threads traditionnels sont coûteux (1MB de stack par thread). Avec Virtual Threads, vous pouvez créer des millions de threads légers.

**Exemple conceptuel :**
```java
// Thread traditionnel (limité à ~1000-10000 threads)
Thread.ofPlatform().start(() -> {
    // traitement coûteux en mémoire
});

// Virtual Thread (peut créer des millions)
Thread.ofVirtual().start(() -> {
    // même traitement, mais thread léger
});
```

### Pattern Matching complet

**Avant Java 21 :**
```java
if (obj instanceof String str) {
    // str est automatiquement castée
    System.out.println(str.toUpperCase());
}
```

**Java 21+ :**
```java
// Pattern matching sur les switch expressions
String result = switch (obj) {
    case String s -> "String: " + s;
    case Integer i -> "Integer: " + i;
    case null -> "null";
    default -> "Unknown";
};
```

### Records et Sealed Classes

**Records (Java 14+) :** Classes immutables automatiques
```java
// Au lieu de créer une classe avec getters, equals, hashCode, toString
public record User(String name, int age, String email) {
    // Tout est généré automatiquement
}
```

**Sealed Classes (Java 17+) :** Contrôle fin de l'héritage
```java
public sealed class Shape 
    permits Circle, Rectangle, Triangle {
    // Seules ces classes peuvent hériter de Shape
}
```

### String Templates (Preview en Java 21)

```java
String name = "Alice";
int age = 30;
String message = STR."Hello \{name}, you are \{age} years old";
```

---

## Environnement de développement

### IntelliJ IDEA (recommandé)

**Community Edition** : Gratuit, suffisant pour l'apprentissage
**Ultimate Edition** : Payant, avec Spring Boot, Docker, Kubernetes

**Configuration recommandée :**
1. Installez le plugin "Extension Pack for Java"
2. Configurez le JDK 21 comme SDK par défaut
3. Activez les inspections modernes (Records, Pattern Matching)

### VS Code avec Extension Pack for Java

Alternative légère et gratuite :
1. Installez "Extension Pack for Java"
2. Configurez `java.home` dans settings.json
3. Installez "Spring Boot Extension Pack" pour plus tard

### Maven vs Gradle

**Maven** : Standard de l'industrie, XML, cycle de vie défini
**Gradle** : Plus flexible, DSL Kotlin/Groovy, builds plus rapides

Pour ce cours, nous utiliserons Maven car c'est le standard FAANG.

---

## Premier programme Java moderne

### Création du projet

```bash
mkdir java-modern-hello
cd java-modern-hello
```

Créez un fichier `HelloModern.java` :

```java
public class HelloModern {
    public static void main(String[] args) {
        // Utilisation de var (type inference)
        var message = "Hello, Modern Java!";
        
        // Utilisation de text blocks (Java 15+)
        var multiline = """
            This is a multiline string
            that preserves formatting
            """;
        
        System.out.println(message);
        System.out.println(multiline);
        
        // Utilisation d'un record moderne
        var user = new User("Alice", 25, "alice@example.com");
        System.out.println(user);
    }
    
    // Record moderne (remplace une classe avec getters/setters)
    public record User(String name, int age, String email) {
        // Constructeur, getters, equals, hashCode, toString générés automatiquement
    }
}
```

### Compilation et exécution

```bash
# Compilation
javac HelloModern.java

# Exécution
java HelloModern
```

**Réflexion pédagogique :** Pourquoi utilisons-nous `var` ? Que se passe-t-il si nous essayons de changer le type de `message` après sa déclaration ?

---

## Comprendre la JVM

### 🧠 Explication théorique : Qu'est-ce que la JVM ?

La **Java Virtual Machine (JVM)** est le cœur de la plateforme Java. Contrairement aux langages compilés natifs, Java utilise une approche hybride qui combine les avantages de la compilation et de l'interprétation :

#### 🔄 Processus d'exécution Java détaillé

```
Source Code (.java) 
    ↓ javac (compilation)
Bytecode (.class)
    ↓ ClassLoader (chargement)
JVM Memory Areas
    ↓ JIT Compiler (optimisation)
Native Code (optimisé)
    ↓ Operating System
Exécution finale
```

**Étapes détaillées :**

1. **Compilation** : `javac` transforme le code source en bytecode portable
2. **Chargement** : Le ClassLoader charge les classes dans la Method Area
3. **Vérification** : Le Bytecode Verifier valide la sécurité du code
4. **Interprétation** : Le code est d'abord interprété ligne par ligne
5. **Compilation JIT** : Les parties fréquemment utilisées sont compilées en code natif
6. **Optimisation** : Le code natif est optimisé selon l'architecture cible

#### 🏗️ Architecture interne de la JVM moderne

```
┌─────────────────────────────────────────┐
│              Class Loader              │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐   │
│  │Bootstrap│ │Extension│ │Application│  │
│  │  Loader │ │ Loader  │ │  Loader  │   │
│  └─────────┘ └─────────┘ └─────────┘   │
├─────────────────────────────────────────┤
│            Runtime Data Areas           │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐   │
│  │ Method  │ │  Heap   │ │  Stack  │   │
│  │  Area   │ │         │ │         │   │
│  │(Classes)│ │(Objects)│ │(Frames) │   │
│  └─────────┘ └─────────┘ └─────────┘   │
├─────────────────────────────────────────┤
│            Execution Engine            │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐   │
│  │Interpreter│ │   JIT   │ │   GC    │   │
│  │          │ │Compiler │ │         │   │
│  └─────────┘ └─────────┘ └─────────┘   │
├─────────────────────────────────────────┤
│           Native Method Interface       │
└─────────────────────────────────────────┘
```

#### 📊 Zones mémoire de la JVM expliquées

| Zone | Description | Taille | Gestion | Contenu |
|------|-------------|--------|---------|---------|
| **Method Area** | Code des méthodes, métadonnées | Fixe | JVM | Classes, constantes, méthodes |
| **Heap** | Objets et tableaux | Variable | GC | Instances, arrays |
| **Stack** | Variables locales, paramètres | Variable | JVM | Frames de méthodes |
| **PC Register** | Pointeur d'instruction | Fixe | JVM | Adresse courante |
| **Native Stack** | Méthodes natives | Variable | OS | Appels système |

#### 🔍 Le Heap : Gestion mémoire avancée

Le **Heap** est divisé en générations pour optimiser le Garbage Collection :

```
┌─────────────────────────────────────────┐
│              Young Generation           │
│  ┌─────────┐ ┌─────────┐ ┌─────────┐   │
│  │   Eden  │ │  S0     │ │   S1    │   │
│  │(nouveaux│ │(Survivor│ │(Survivor│   │
│  │ objets) │ │  Space) │ │  Space) │   │
│  └─────────┘ └─────────┘ └─────────┘   │
├─────────────────────────────────────────┤
│              Old Generation             │
│  ┌─────────────────────────────────────┐ │
│  │        Tenured Space                │ │
│  │    (objets longévifs)              │ │
│  └─────────────────────────────────────┘ │
└─────────────────────────────────────────┘
```

**Cycle de vie des objets :**
1. **Eden** : Nouveaux objets créés ici
2. **Survivor Spaces** : Objets survivants aux collections mineures
3. **Old Generation** : Objets longévifs, collectés moins fréquemment

### Architecture de la JVM moderne

```
┌─────────────────────────────────────────┐
│                Application               │
├─────────────────────────────────────────┤
│              Bytecode (.class)           │
├─────────────────────────────────────────┤
│  Class Loader │ Bytecode Verifier │ JIT  │
├─────────────────────────────────────────┤
│     Heap      │   Stack   │   Method    │
│   (Objects)   │ (Frames)  │   Area      │
├─────────────────────────────────────────┤
│              Garbage Collector           │
└─────────────────────────────────────────┘
```

### Le processus de compilation

1. **Source (.java)** → **Compiler (javac)** → **Bytecode (.class)**
2. **Bytecode** → **Class Loader** → **JVM**
3. **JIT Compiler** → **Machine Code** (optimisé)

### Garbage Collector moderne

#### 🗑️ Explication théorique : Pourquoi le Garbage Collection ?

Contrairement à C/C++ où le développeur gère manuellement la mémoire, Java utilise un **Garbage Collector automatique** pour :

1. **Éviter les fuites mémoire** : Les objets non référencés sont automatiquement libérés
2. **Simplifier le développement** : Pas de `malloc`/`free` manuels
3. **Optimiser les performances** : Le GC peut optimiser la mémoire selon l'usage

#### 🔄 Types de GC en Java 21

**G1GC (Garbage First)** : Par défaut depuis Java 9
- **Avantage** : Optimisé pour les applications avec heap > 6GB
- **Principe** : Divise le heap en régions, collecte les régions les plus pleines
- **Pause** : < 10ms pour la plupart des cas

**ZGC (Z Garbage Collector)** : Ultra-low latency
- **Avantage** : Pause < 1ms même avec des heaps de plusieurs TB
- **Principe** : Collecte concurrente sans arrêter l'application
- **Usage** : Applications critiques nécessitant une latence ultra-faible

**Parallel GC** : Throughput élevé
- **Avantage** : Maximise le débit d'application
- **Principe** : Utilise plusieurs threads pour la collecte
- **Pause** : Plus longues mais moins fréquentes

**Exemple de monitoring :**
```bash
java -XX:+UseG1GC -XX:+PrintGC HelloModern
```

### Just-In-Time (JIT) Compilation

#### ⚡ Explication théorique : Comment fonctionne le JIT ?

Le **JIT Compiler** est l'une des innovations les plus importantes de la JVM :

**Problème initial** : L'interprétation pure est lente
**Solution JIT** : Compiler les parties "chaudes" en code natif

#### 🔥 Phases d'optimisation JIT

1. **Interpreted Mode** : Code exécuté directement par l'interpréteur
2. **C1 Compiler (Client)** : Optimisations rapides, compilation rapide
3. **C2 Compiler (Server)** : Optimisations agressives, compilation lente

**Seuils d'optimisation :**
- **Tier 1** : 1,500 invocations → C1 Compiler
- **Tier 2** : 10,000 invocations → C2 Compiler
- **Tier 3** : 100,000 invocations → Optimisations maximales

#### 🎯 Optimisations JIT avancées

**Inlining** : Remplace les appels de méthodes par le code directement
**Loop Unrolling** : Déroule les boucles pour réduire les branchements
**Dead Code Elimination** : Supprime le code jamais exécuté
**Constant Folding** : Calcule les constantes à la compilation
**Escape Analysis** : Alloue les objets sur la stack si possible

---

## Exercices pratiques

### Exercice 1 : Exploration des nouveautés

**Objectif :** Créer un programme qui utilise les principales nouveautés de Java 21+

**Instructions :**
1. Créez une classe `ModernFeaturesDemo`
2. Utilisez `var` pour déclarer des variables
3. Créez un record `Person` avec nom, âge et ville
4. Utilisez un text block pour afficher une présentation
5. Implémentez un switch expression avec pattern matching

**Questions de réflexion :**
- Pourquoi les records sont-ils préférables aux classes traditionnelles dans certains cas ?
- Quels sont les avantages du pattern matching ?

### Exercice 2 : Performance et mémoire

**Objectif :** Comprendre l'impact de la JVM sur les performances

**Instructions :**
1. Créez un programme qui alloue beaucoup d'objets en boucle
2. Mesurez le temps d'exécution avec `System.currentTimeMillis()`
3. Exécutez avec différentes options de GC
4. Comparez les résultats

**Commandes à tester :**
```bash
java -XX:+UseG1GC -Xmx512m PerformanceTest
java -XX:+UseZGC -Xmx512m PerformanceTest
```

### Exercice 3 : Premier projet Maven

**Objectif :** Créer un projet Maven moderne

**Instructions :**
1. Utilisez `mvn archetype:generate` pour créer un projet
2. Configurez Java 21 dans le pom.xml
3. Ajoutez des dépendances modernes (Jackson, JUnit 5)
4. Créez une classe principale avec des records

---

## Quiz de validation

### Question 1
Quelle est la principale différence entre un Virtual Thread et un thread traditionnel ?

**A)** Les Virtual Threads sont plus rapides
**B)** Les Virtual Threads consomment moins de mémoire
**C)** Les Virtual Threads sont plus sécurisés
**D)** Les Virtual Threads ne peuvent pas être interrompus

### Question 2
Quel est l'avantage principal des records par rapport aux classes traditionnelles ?

**A)** Ils sont plus rapides à compiler
**B)** Ils génèrent automatiquement equals, hashCode, toString
**C)** Ils consomment moins de mémoire
**D)** Ils sont thread-safe par défaut

### Question 3
Quelle version de Java introduit les Virtual Threads ?

**A)** Java 17
**B)** Java 19
**C)** Java 21
**D)** Java 23

### Question 4
Que fait le JIT Compiler dans la JVM ?

**A)** Il compile le bytecode en machine code
**B)** Il gère la mémoire
**C)** Il charge les classes
**D)** Il vérifie le bytecode

---

## Résumé du chapitre

### Points clés à retenir

1. **Java moderne** : Java 21+ apporte des innovations majeures (Virtual Threads, Pattern Matching, Records)
2. **Écosystème mature** : Spring Boot, Maven, JUnit forment un stack robuste pour le backend
3. **Performance** : La JVM moderne rivalise avec les langages compilés
4. **Évolution continue** : Java s'adapte aux besoins modernes (cloud, microservices, performance)

### Prochaines étapes

Dans le chapitre suivant, nous approfondirons :
- La syntaxe de base et les types modernes
- Les bonnes pratiques de style de code
- Les exercices pratiques avec calculatrice et gestion d'étudiants

### Ressources complémentaires

- [Oracle Java Documentation](https://docs.oracle.com/en/java/)
- [OpenJDK Project Loom](https://openjdk.org/projects/loom/)
- [Java Performance Tuning Guide](https://docs.oracle.com/en/java/javase/21/gctuning/)

---

**🎯 Défi personnel :** Créez un programme qui utilise au moins 5 nouveautés de Java 21+ et mesurez ses performances avec différents GC. Documentez vos observations sur l'impact des choix techniques sur les performances.

**📝 Journal d'apprentissage :** Notez dans un fichier `learning-journal.md` vos découvertes, questions et observations sur Java moderne. Ce journal vous accompagnera tout au long du cours.
