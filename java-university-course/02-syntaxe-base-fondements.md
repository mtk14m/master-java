# Chapitre 2 : Syntaxe de base et fondements

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Maîtriser la syntaxe fondamentale de Java moderne
- Comprendre le système de types et l'autoboxing/unboxing
- Appliquer les bonnes pratiques de style de code
- Implémenter des structures de contrôle efficaces
- Créer des programmes simples mais robustes

## 📚 Table des matières

1. [Variables et types modernes](#variables-et-types-modernes)
2. [Opérateurs et expressions](#opérateurs-et-expressions)
3. [Structures de contrôle](#structures-de-contrôle)
4. [Typage fort et autoboxing](#typage-fort-et-autoboxing)
5. [Bonnes pratiques de style](#bonnes-pratiques-de-style)
6. [Exercices pratiques](#exercices-pratiques)
7. [Quiz de validation](#quiz-de-validation)
8. [Résumé du chapitre](#résumé-du-chapitre)

---

## Variables et types modernes

### 🔍 Explication théorique : Pourquoi deux systèmes de types ?

Java utilise un **système de types hybride** unique qui combine types primitifs et objets :

**Types primitifs** : Stockés directement en mémoire, accès ultra-rapide
**Types objets** : Wrappers avec méthodes, compatibles avec les collections

Cette dualité permet d'optimiser les performances tout en gardant la flexibilité orientée objet.

### Types primitifs vs types objets

**Types primitifs (8 types) :**
```java
// Types entiers
byte b = 127;        // 8 bits, -128 à 127
short s = 32767;     // 16 bits, -32,768 à 32,767
int i = 2147483647;  // 32 bits, -2^31 à 2^31-1
long l = 9223372036854775807L; // 64 bits, suffixe L

// Types flottants
float f = 3.14f;     // 32 bits, suffixe f
double d = 3.141592653589793; // 64 bits

// Types caractères et booléens
char c = 'A';        // 16 bits Unicode
boolean bool = true; // true ou false
```

**Types objets correspondants :**
```java
Byte bObj = Byte.valueOf((byte) 127);
Short sObj = Short.valueOf((short) 32767);
Integer iObj = Integer.valueOf(2147483647);
Long lObj = Long.valueOf(9223372036854775807L);
Float fObj = Float.valueOf(3.14f);
Double dObj = Double.valueOf(3.141592653589793);
Character cObj = Character.valueOf('A');
Boolean boolObj = Boolean.valueOf(true);
```

### Type inference avec `var` (Java 10+)

#### 🔍 Explication théorique : Qu'est-ce que l'inférence de type ?

`var` permet au compilateur de **déduire automatiquement le type** à partir de la valeur d'initialisation. C'est une fonctionnalité de **type inference** introduite en Java 10.

**Avantages** : Code plus concis, moins de répétition
**Limitations** : Le type doit être déductible à la compilation

**Utilisation recommandée :**
```java
// Bon usage de var
var list = new ArrayList<String>();
var map = new HashMap<String, Integer>();
var stream = list.stream();

// Éviter var quand le type n'est pas évident
var result = processData(); // ❌ Type non évident
List<String> result = processData(); // ✅ Type explicite
```

**Règles importantes :**
- `var` ne peut être utilisé que pour les variables locales
- Le type est inféré au moment de la compilation
- `var` ne peut pas être utilisé pour les paramètres de méthode ou les champs de classe

### Constantes et immutabilité

```java
// Constantes de classe
public static final int MAX_SIZE = 1000;
public static final String DEFAULT_NAME = "Unknown";

// Constantes locales (Java 10+)
final var immutableList = List.of("a", "b", "c");

// Records immutables (Java 14+)
public record Point(int x, int y) {
    // Immutable par défaut
}
```

---

## Opérateurs et expressions

### 🔍 Explication théorique : Classification des opérateurs

Les opérateurs Java sont classés par **priorité** et **associativité** :

**Priorité** : Ordre d'évaluation (multiplication avant addition)
**Associativité** : Direction d'évaluation (gauche à droite ou droite à gauche)

### Opérateurs arithmétiques

```java
int a = 10, b = 3;

// Opérations de base
int sum = a + b;        // 13
int diff = a - b;       // 7
int product = a * b;    // 30
int quotient = a / b;   // 3 (division entière)
int remainder = a % b;  // 1 (modulo)

// Opérateurs d'incrémentation
int preInc = ++a;       // a devient 11, preInc = 11
int postInc = a++;      // postInc = 11, a devient 12
```

### Opérateurs de comparaison

```java
int x = 5, y = 10;

boolean isEqual = (x == y);           // false
boolean isNotEqual = (x != y);        // true
boolean isLess = (x < y);             // true
boolean isLessOrEqual = (x <= y);     // true
boolean isGreater = (x > y);          // false
boolean isGreaterOrEqual = (x >= y);  // false
```

### Opérateurs logiques

```java
boolean p = true, q = false;

// Opérateurs logiques de base
boolean and = p && q;        // false (court-circuit)
boolean or = p || q;         // true (court-circuit)
boolean not = !p;            // false

// Opérateurs bit à bit (pour les entiers)
int a = 5;  // 101 en binaire
int b = 3;  // 011 en binaire
int bitwiseAnd = a & b;      // 001 = 1
int bitwiseOr = a | b;       // 111 = 7
int bitwiseXor = a ^ b;      // 110 = 6
int bitwiseNot = ~a;         // ...11111010 (complément à 2)
```

### Opérateurs d'assignation

```java
int x = 10;

x += 5;    // x = x + 5; → x = 15
x -= 3;    // x = x - 3; → x = 12
x *= 2;    // x = x * 2; → x = 24
x /= 4;    // x = x / 4; → x = 6
x %= 5;    // x = x % 5; → x = 1
```

---

## Structures de contrôle

### 🔍 Explication théorique : Contrôle de flux

Les structures de contrôle permettent de **modifier l'ordre d'exécution** du programme :

**Sélection** : `if-else`, `switch` - choisir entre plusieurs chemins
**Répétition** : `for`, `while`, `do-while` - exécuter du code plusieurs fois
**Saut** : `break`, `continue`, `return` - modifier le flux normal

### Conditions avec `if-else`

```java
public String getGrade(int score) {
    if (score >= 90) {
        return "A";
    } else if (score >= 80) {
        return "B";
    } else if (score >= 70) {
        return "C";
    } else if (score >= 60) {
        return "D";
    } else {
        return "F";
    }
}
```

**Bonnes pratiques :**
- Utilisez des conditions positives quand possible
- Évitez les conditions trop imbriquées (max 3 niveaux)
- Utilisez des méthodes pour simplifier les conditions complexes

### Switch expressions modernes (Java 14+)

```java
// Switch expression (retourne une valeur)
public String getDayType(DayOfWeek day) {
    return switch (day) {
        case MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY -> "Weekday";
        case SATURDAY, SUNDAY -> "Weekend";
    };
}

// Switch avec yield pour des cas complexes
public int getDaysInMonth(int month, boolean isLeapYear) {
    return switch (month) {
        case 1, 3, 5, 7, 8, 10, 12 -> 31;
        case 4, 6, 9, 11 -> 30;
        case 2 -> {
            if (isLeapYear) {
                yield 29;
            } else {
                yield 28;
            }
        }
        default -> throw new IllegalArgumentException("Invalid month: " + month);
    };
}
```

### Boucles modernes

**Boucle `for` traditionnelle :**
```java
for (int i = 0; i < 10; i++) {
    System.out.println("Iteration: " + i);
}
```

**Boucle `for-each` (enhanced for) :**
```java
List<String> names = List.of("Alice", "Bob", "Charlie");
for (String name : names) {
    System.out.println("Hello, " + name);
}
```

**Boucle `while` et `do-while` :**
```java
// While loop
int count = 0;
while (count < 5) {
    System.out.println("Count: " + count);
    count++;
}

// Do-while loop (exécute au moins une fois)
int userInput;
do {
    System.out.print("Enter a positive number: ");
    userInput = scanner.nextInt();
} while (userInput <= 0);
```

### Contrôle de flux avec `break` et `continue`

```java
// Break avec label
outer: for (int i = 0; i < 3; i++) {
    for (int j = 0; j < 3; j++) {
        if (i == 1 && j == 1) {
            break outer; // Sort des deux boucles
        }
        System.out.println("i=" + i + ", j=" + j);
    }
}

// Continue avec label
outer: for (int i = 0; i < 5; i++) {
    for (int j = 0; j < 5; j++) {
        if (i == 2) {
            continue outer; // Passe à l'itération suivante de la boucle externe
        }
        System.out.println("Processing: " + i + "," + j);
    }
}
```

---

## Typage fort et autoboxing

### Autoboxing et unboxing automatiques

```java
// Autoboxing : primitif → objet
Integer intObj = 42;        // int 42 devient Integer(42)
Double doubleObj = 3.14;    // double 3.14 devient Double(3.14)

// Unboxing : objet → primitif
int primitiveInt = intObj;     // Integer(42) devient int 42
double primitiveDouble = doubleObj; // Double(3.14) devient double 3.14
```

**Pièges à éviter :**
```java
// NullPointerException possible
Integer nullableInt = null;
int primitive = nullableInt; // ❌ NullPointerException

// Comparaisons avec ==
Integer a = 127;
Integer b = 127;
boolean same = (a == b); // ✅ true (cache de -128 à 127)

Integer c = 128;
Integer d = 128;
boolean different = (c == d); // ❌ false (pas dans le cache)

// Solution : utiliser equals()
boolean correct = c.equals(d); // ✅ true
```

### Conversions de types

**Conversions implicites (widening) :**
```java
byte b = 100;
short s = b;    // byte → short
int i = s;      // short → int
long l = i;     // int → long
float f = l;    // long → float
double d = f;   // float → double
```

**Conversions explicites (narrowing) :**
```java
double d = 3.14159;
float f = (float) d;    // double → float
long l = (long) f;      // float → long
int i = (int) l;        // long → int
short s = (short) i;    // int → short
byte b = (byte) s;      // short → byte
```

**Conversions avec perte de données :**
```java
int largeInt = 1000;
byte smallByte = (byte) largeInt; // Résultat: -24 (1000 % 256 - 256)
```

---

## Bonnes pratiques de style

### Convention de nommage

```java
// Classes : PascalCase
public class UserService { }

// Méthodes et variables : camelCase
public void calculateTotalPrice() {
    int itemCount = 0;
    double totalPrice = 0.0;
}

// Constantes : UPPER_SNAKE_CASE
public static final int MAX_RETRY_ATTEMPTS = 3;
public static final String DEFAULT_CONFIG_FILE = "config.properties";

// Packages : lowercase
package com.example.userservice;

// Interfaces : PascalCase (souvent avec suffixe -able)
public interface Comparable<T> { }
public interface Serializable { }
```

### Structure et lisibilité

```java
// ✅ Bon : méthode courte et focalisée
public boolean isValidEmail(String email) {
    if (email == null || email.isEmpty()) {
        return false;
    }
    return email.contains("@") && email.contains(".");
}

// ❌ Mauvais : méthode trop longue
public void processUserData(String name, String email, int age, String address, 
                          String phone, String company, String department) {
    // 50+ lignes de code...
}

// ✅ Bon : décomposition en méthodes plus petites
public void processUserData(UserData userData) {
    validateUserData(userData);
    saveUserData(userData);
    sendWelcomeEmail(userData);
}
```

### Commentaires et documentation

```java
/**
 * Calcule le prix total avec remise pour un panier d'achats.
 * 
 * @param items la liste des articles dans le panier
 * @param discountPercentage le pourcentage de remise (0-100)
 * @return le prix total après remise
 * @throws IllegalArgumentException si discountPercentage < 0 ou > 100
 */
public double calculateTotalWithDiscount(List<Item> items, double discountPercentage) {
    if (discountPercentage < 0 || discountPercentage > 100) {
        throw new IllegalArgumentException("Discount must be between 0 and 100");
    }
    
    double subtotal = items.stream()
        .mapToDouble(Item::getPrice)
        .sum();
    
    return subtotal * (1 - discountPercentage / 100);
}
```

---

## Exercices pratiques

### Exercice 1 : Mini calculatrice

**Objectif :** Créer une calculatrice simple qui démontre l'utilisation des opérateurs et structures de contrôle.

**Instructions :**
1. Créez une classe `Calculator`
2. Implémentez des méthodes pour les opérations de base (+, -, *, /, %)
3. Ajoutez une méthode `calculate` qui prend deux nombres et une opération
4. Gérez les cas d'erreur (division par zéro, opération invalide)
5. Utilisez des switch expressions pour déterminer l'opération

**Questions de réflexion :**
- Comment géreriez-vous les erreurs de division par zéro ?
- Pourquoi utiliser des switch expressions plutôt que des if-else ?

### Exercice 2 : Gestionnaire de boucles

**Objectif :** Explorer les différentes structures de boucles et leurs cas d'usage.

**Instructions :**
1. Créez une classe `LoopManager`
2. Implémentez une méthode qui trouve tous les nombres premiers jusqu'à N
3. Utilisez une boucle `for` pour l'itération principale
4. Ajoutez une méthode qui calcule la factorielle d'un nombre
5. Implémentez une méthode qui simule un jeu de devinettes avec `do-while`

**Défi supplémentaire :**
- Optimisez l'algorithme de recherche de nombres premiers
- Mesurez les performances avec `System.nanoTime()`

### Exercice 3 : Système de validation

**Objectif :** Créer un système de validation robuste utilisant les bonnes pratiques.

**Instructions :**
1. Créez une classe `Validator`
2. Implémentez des méthodes de validation pour :
   - Email (format basique)
   - Âge (entre 0 et 150)
   - Mot de passe (longueur minimale, caractères requis)
3. Utilisez des constantes pour les limites et règles
4. Retournez des messages d'erreur descriptifs

**Exemple de structure :**
```java
public class Validator {
    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_AGE = 150;
    
    public ValidationResult validateEmail(String email) {
        // Implémentation
    }
    
    public record ValidationResult(boolean isValid, String errorMessage) {}
}
```

---

## Quiz de validation

### Question 1
Quelle est la différence entre `++i` et `i++` ?

**A)** Aucune différence
**B)** `++i` incrémente avant l'évaluation, `i++` après
**C)** `++i` est plus rapide
**D)** `i++` ne fonctionne que dans les boucles

### Question 2
Quel est le résultat de `(5 == 5.0)` en Java ?

**A)** true
**B)** false
**C)** Erreur de compilation
**D)** Dépend du contexte

### Question 3
Quand utiliser `var` en Java ?

**A)** Toujours pour simplifier le code
**B)** Seulement quand le type est évident
**C)** Jamais, c'est une mauvaise pratique
**D)** Seulement dans les boucles

### Question 4
Quelle est la meilleure pratique pour les constantes ?

**A)** `final int maxSize = 1000;`
**B)** `public static final int MAX_SIZE = 1000;`
**C)** `const int MAX_SIZE = 1000;`
**D)** `static int MAX_SIZE = 1000;`

---

## Résumé du chapitre

### Points clés à retenir

1. **Types primitifs vs objets** : Comprendre quand utiliser chaque type
2. **Type inference** : `var` est utile mais à utiliser avec discernement
3. **Structures de contrôle** : Switch expressions modernes sont plus expressives
4. **Autoboxing** : Automatique mais peut causer des NullPointerException
5. **Style de code** : Conventions de nommage et structure claire sont essentielles

### Bonnes pratiques établies

- Utilisez des constantes pour les valeurs magiques
- Préférez les switch expressions aux if-else complexes
- Gérez toujours les cas d'erreur (division par zéro, valeurs nulles)
- Documentez vos méthodes publiques avec JavaDoc
- Gardez les méthodes courtes et focalisées

### Prochaines étapes

Dans le chapitre suivant, nous approfondirons :
- La programmation orientée objet moderne
- Les records, sealed classes et pattern matching
- L'encapsulation et l'immutabilité
- Un projet pratique : système de gestion d'étudiants

### Ressources complémentaires

- [Oracle Java Language Specification](https://docs.oracle.com/javase/specs/)
- [Google Java Style Guide](https://google.github.io/styleguide/javaguide.html)
- [Effective Java by Joshua Bloch](https://www.oreilly.com/library/view/effective-java-3rd/9780134686097/)

---

**🎯 Défi personnel :** Créez une calculatrice scientifique qui gère les opérations avancées (puissance, racine carrée, logarithmes) en utilisant uniquement les concepts de ce chapitre. Mesurez les performances et optimisez votre code.

**📝 Journal d'apprentissage :** Notez les différences entre les types primitifs et objets que vous avez observées. Quels sont les cas d'usage où vous préféreriez utiliser `var` vs un type explicite ?
