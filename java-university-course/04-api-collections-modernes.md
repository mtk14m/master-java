# Chapitre 4 : API et collections modernes

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Maîtriser les collections modernes de Java (List, Map, Set)
- Utiliser efficacement l'API Stream et les opérations fonctionnelles
- Comprendre les nouveautés depuis Java 8 à Java 21
- Optimiser les performances des collections
- Manipuler des datasets complexes avec les bonnes pratiques

## 📚 Table des matières

1. [Collections fondamentales](#collections-fondamentales)
2. [API Stream moderne](#api-stream-moderne)
3. [Nouveautés Java 8-21](#nouveautés-java-8-21)
4. [Performance et optimisations](#performance-et-optimisations)
5. [Manipulation de datasets](#manipulation-de-datasets)
6. [Exercices pratiques](#exercices-pratiques)
7. [Quiz de validation](#quiz-de-validation)
8. [Résumé du chapitre](#résumé-du-chapitre)

---

## Collections fondamentales

### 🔍 Explication théorique : Qu'est-ce qu'une Collection ?

Une **Collection** est un conteneur qui groupe des éléments de manière organisée. Java fournit plusieurs types selon les besoins :

**List** : Éléments ordonnés, avec doublons autorisés
**Set** : Éléments uniques, sans ordre garanti
**Map** : Paires clé-valeur, accès rapide par clé

### List : collections ordonnées

```java
/**
 * Exemples d'utilisation des List modernes.
 */
public class ListExamples {
    
    public void demonstrateLists() {
        // Création de listes immutables (Java 9+)
        List<String> immutableList = List.of("Alice", "Bob", "Charlie");
        
        // Création de listes mutables
        List<String> mutableList = new ArrayList<>();
        mutableList.add("David");
        mutableList.add("Eve");
        
        // List avec initialisation
        List<Integer> numbers = new ArrayList<>(List.of(1, 2, 3, 4, 5));
        
        // LinkedList pour les insertions/suppressions fréquentes
        List<String> linkedList = new LinkedList<>();
        linkedList.addFirst("First");
        linkedList.addLast("Last");
        
        // Vector (thread-safe mais moins performant)
        List<String> vector = new Vector<>();
        vector.add("Thread-safe");
    }
    
    /**
     * Opérations avancées sur les listes.
     */
    public void advancedListOperations() {
        List<String> names = new ArrayList<>(List.of("Alice", "Bob", "Charlie", "David"));
        
        // Recherche et filtrage
        boolean containsAlice = names.contains("Alice");
        int aliceIndex = names.indexOf("Alice");
        int lastIndex = names.lastIndexOf("Alice");
        
        // Sous-listes
        List<String> subList = names.subList(1, 3); // [Bob, Charlie]
        
        // Remplacement
        names.replaceAll(name -> name.toUpperCase());
        
        // Tri
        names.sort(String::compareTo);
        names.sort(Comparator.reverseOrder());
        
        // Suppression conditionnelle
        names.removeIf(name -> name.length() > 4);
        
        // Itération avec index
        for (int i = 0; i < names.size(); i++) {
            System.out.println(i + ": " + names.get(i));
        }
    }
}
```

### Set : collections sans doublons

```java
/**
 * Exemples d'utilisation des Set modernes.
 */
public class SetExamples {
    
    public void demonstrateSets() {
        // HashSet : accès rapide, ordre non garanti
        Set<String> hashSet = new HashSet<>();
        hashSet.add("Alice");
        hashSet.add("Bob");
        hashSet.add("Alice"); // Ignoré (déjà présent)
        
        // LinkedHashSet : maintient l'ordre d'insertion
        Set<String> linkedHashSet = new LinkedHashSet<>();
        linkedHashSet.add("First");
        linkedHashSet.add("Second");
        linkedHashSet.add("Third");
        
        // TreeSet : trié automatiquement
        Set<Integer> treeSet = new TreeSet<>();
        treeSet.add(5);
        treeSet.add(1);
        treeSet.add(3);
        // Résultat : [1, 3, 5]
        
        // Set immuable
        Set<String> immutableSet = Set.of("Alice", "Bob", "Charlie");
    }
    
    /**
     * Opérations ensemblistes.
     */
    public void setOperations() {
        Set<String> set1 = Set.of("Alice", "Bob", "Charlie");
        Set<String> set2 = Set.of("Bob", "Charlie", "David");
        
        // Union
        Set<String> union = new HashSet<>(set1);
        union.addAll(set2);
        
        // Intersection
        Set<String> intersection = new HashSet<>(set1);
        intersection.retainAll(set2);
        
        // Différence
        Set<String> difference = new HashSet<>(set1);
        difference.removeAll(set2);
        
        // Vérifications
        boolean isSubset = set1.containsAll(Set.of("Alice", "Bob"));
        boolean isEmpty = set1.isEmpty();
        int size = set1.size();
    }
}
```

### Map : collections clé-valeur

```java
/**
 * Exemples d'utilisation des Map modernes.
 */
public class MapExamples {
    
    public void demonstrateMaps() {
        // HashMap : accès rapide, ordre non garanti
        Map<String, Integer> hashMap = new HashMap<>();
        hashMap.put("Alice", 25);
        hashMap.put("Bob", 30);
        hashMap.put("Charlie", 35);
        
        // LinkedHashMap : maintient l'ordre d'insertion
        Map<String, Integer> linkedHashMap = new LinkedHashMap<>();
        linkedHashMap.put("First", 1);
        linkedHashMap.put("Second", 2);
        
        // TreeMap : trié par clé
        Map<String, Integer> treeMap = new TreeMap<>();
        treeMap.put("Charlie", 35);
        treeMap.put("Alice", 25);
        treeMap.put("Bob", 30);
        // Résultat : Alice=25, Bob=30, Charlie=35
        
        // Map immuable
        Map<String, Integer> immutableMap = Map.of(
            "Alice", 25,
            "Bob", 30,
            "Charlie", 35
        );
    }
    
    /**
     * Opérations avancées sur les maps.
     */
    public void advancedMapOperations() {
        Map<String, Integer> ages = new HashMap<>();
        ages.put("Alice", 25);
        ages.put("Bob", 30);
        ages.put("Charlie", 35);
        
        // Vérifications
        boolean hasAlice = ages.containsKey("Alice");
        boolean hasAge25 = ages.containsValue(25);
        
        // Accès avec valeur par défaut
        Integer aliceAge = ages.getOrDefault("Alice", 0);
        
        // Calcul conditionnel
        ages.computeIfAbsent("David", k -> 20);
        ages.computeIfPresent("Alice", (k, v) -> v + 1);
        
        // Fusion
        ages.merge("Bob", 1, Integer::sum);
        
        // Remplacement
        ages.replaceAll((name, age) -> age + 1);
        
        // Itération
        ages.forEach((name, age) -> 
            System.out.println(name + " is " + age + " years old"));
        
        // Transformation
        Map<String, String> descriptions = ages.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getKey() + " is " + entry.getValue() + " years old"
            ));
    }
}
```

---

## API Stream moderne

### 🔍 Explication théorique : Qu'est-ce qu'un Stream ?

Un **Stream** est une séquence d'éléments qui supporte des opérations fonctionnelles. Il permet de traiter les données de manière **déclarative** plutôt qu'impérative.

**Avantages** : Code plus lisible, parallélisation facile, optimisations automatiques
**Caractéristiques** : Lazy evaluation, pipeline d'opérations, immutabilité

### Stream de base

```java
/**
 * Exemples d'utilisation de l'API Stream moderne.
 */
public class StreamExamples {
    
    public void basicStreamOperations() {
        List<String> names = List.of("Alice", "Bob", "Charlie", "David", "Eve");
        
        // Filtrage
        List<String> longNames = names.stream()
            .filter(name -> name.length() > 4)
            .toList(); // Java 16+
        
        // Transformation
        List<String> upperNames = names.stream()
            .map(String::toUpperCase)
            .toList();
        
        // Tri
        List<String> sortedNames = names.stream()
            .sorted()
            .toList();
        
        // Limitation
        List<String> firstThree = names.stream()
            .limit(3)
            .toList();
        
        // Saut
        List<String> skipFirst = names.stream()
            .skip(2)
            .toList();
        
        // Suppression des doublons
        List<String> uniqueNames = names.stream()
            .distinct()
            .toList();
    }
    
    /**
     * Opérations terminales.
     */
    public void terminalOperations() {
        List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        
        // Collecte
        List<Integer> evenNumbers = numbers.stream()
            .filter(n -> n % 2 == 0)
            .collect(Collectors.toList());
        
        // Collecte dans un Set
        Set<Integer> uniqueNumbers = numbers.stream()
            .collect(Collectors.toSet());
        
        // Collecte dans une Map
        Map<Integer, String> numberMap = numbers.stream()
            .collect(Collectors.toMap(
                n -> n,
                n -> "Number " + n
            ));
        
        // Groupement
        Map<Boolean, List<Integer>> grouped = numbers.stream()
            .collect(Collectors.partitioningBy(n -> n % 2 == 0));
        
        // Réduction
        int sum = numbers.stream()
            .reduce(0, Integer::sum);
        
        Optional<Integer> max = numbers.stream()
            .max(Integer::compareTo);
        
        // Vérifications
        boolean allEven = numbers.stream()
            .allMatch(n -> n % 2 == 0);
        
        boolean anyEven = numbers.stream()
            .anyMatch(n -> n % 2 == 0);
        
        boolean noneNegative = numbers.stream()
            .noneMatch(n -> n < 0);
    }
}
```

### Stream avancé

```java
/**
 * Opérations avancées avec Stream.
 */
public class AdvancedStreamExamples {
    
    /**
     * FlatMap et opérations sur les collections imbriquées.
     */
    public void flatMapExample() {
        List<List<String>> nestedLists = List.of(
            List.of("Alice", "Bob"),
            List.of("Charlie", "David"),
            List.of("Eve", "Frank")
        );
        
        // Aplatir les listes
        List<String> allNames = nestedLists.stream()
            .flatMap(List::stream)
            .toList();
        
        // Exemple avec des objets complexes
        List<Person> people = List.of(
            new Person("Alice", List.of("Reading", "Swimming")),
            new Person("Bob", List.of("Gaming", "Cooking")),
            new Person("Charlie", List.of("Reading", "Gaming"))
        );
        
        // Tous les hobbies uniques
        Set<String> allHobbies = people.stream()
            .flatMap(person -> person.hobbies().stream())
            .collect(Collectors.toSet());
        
        // Personnes par hobby
        Map<String, List<Person>> peopleByHobby = people.stream()
            .flatMap(person -> 
                person.hobbies().stream()
                    .map(hobby -> new AbstractMap.SimpleEntry<>(hobby, person))
            )
            .collect(Collectors.groupingBy(
                Map.Entry::getKey,
                Collectors.mapping(Map.Entry::getValue, Collectors.toList())
            ));
    }
    
    /**
     * Stream parallèle pour les performances.
     */
    public void parallelStreamExample() {
        List<Integer> numbers = IntStream.range(1, 1_000_000)
            .boxed()
            .toList();
        
        // Stream séquentiel
        long startTime = System.currentTimeMillis();
        long sumSequential = numbers.stream()
            .mapToLong(Integer::longValue)
            .sum();
        long sequentialTime = System.currentTimeMillis() - startTime;
        
        // Stream parallèle
        startTime = System.currentTimeMillis();
        long sumParallel = numbers.parallelStream()
            .mapToLong(Integer::longValue)
            .sum();
        long parallelTime = System.currentTimeMillis() - startTime;
        
        System.out.println("Sequential: " + sequentialTime + "ms");
        System.out.println("Parallel: " + parallelTime + "ms");
        System.out.println("Sum: " + sumSequential + " = " + sumParallel);
    }
    
    /**
     * Collectors personnalisés.
     */
    public void customCollectors() {
        List<Person> people = List.of(
            new Person("Alice", 25),
            new Person("Bob", 30),
            new Person("Charlie", 35),
            new Person("David", 25)
        );
        
        // Collecteur personnalisé pour calculer la moyenne d'âge
        Double averageAge = people.stream()
            .collect(Collectors.averagingInt(Person::age));
        
        // Collecteur pour créer une statistique complète
        IntSummaryStatistics stats = people.stream()
            .collect(Collectors.summarizingInt(Person::age));
        
        // Collecteur pour joindre les noms
        String allNames = people.stream()
            .map(Person::name)
            .collect(Collectors.joining(", ", "[", "]"));
        
        // Collecteur pour créer une Map avec gestion des conflits
        Map<Integer, String> ageToName = people.stream()
            .collect(Collectors.toMap(
                Person::age,
                Person::name,
                (existing, replacement) -> existing + ", " + replacement
            ));
    }
    
    record Person(String name, int age, List<String> hobbies) {
        public Person(String name, int age) {
            this(name, age, List.of());
        }
    }
}
```

---

## Nouveautés Java 8-21

### Collectors.toList() vs toList()

```java
/**
 * Comparaison des méthodes de collecte modernes.
 */
public class ModernCollectors {
    
    public void demonstrateCollectors() {
        List<String> names = List.of("Alice", "Bob", "Charlie");
        
        // Java 8-15 : Collectors.toList()
        List<String> java8List = names.stream()
            .filter(name -> name.length() > 4)
            .collect(Collectors.toList());
        
        // Java 16+ : toList() direct
        List<String> java16List = names.stream()
            .filter(name -> name.length() > 4)
            .toList();
        
        // Différence importante : toList() retourne une liste immuable
        // java16List.add("New"); // ❌ UnsupportedOperationException
        
        // Pour une liste mutable, utilisez toujours Collectors.toList()
        List<String> mutableList = names.stream()
            .filter(name -> name.length() > 4)
            .collect(Collectors.toList());
        mutableList.add("New"); // ✅ OK
    }
    
    /**
     * Nouvelles méthodes utilitaires.
     */
    public void utilityMethods() {
        List<String> names = List.of("Alice", "Bob", "Charlie");
        
        // Java 9+ : List.of() pour les listes immutables
        List<String> immutableList = List.of("Alice", "Bob", "Charlie");
        
        // Java 9+ : Map.of() pour les maps immutables
        Map<String, Integer> immutableMap = Map.of(
            "Alice", 25,
            "Bob", 30,
            "Charlie", 35
        );
        
        // Java 9+ : Set.of() pour les sets immutables
        Set<String> immutableSet = Set.of("Alice", "Bob", "Charlie");
        
        // Java 10+ : var pour l'inférence de type
        var stream = names.stream();
        var filtered = stream.filter(name -> name.length() > 4);
        
        // Java 11+ : String methods
        String text = "  Hello World  ";
        String trimmed = text.strip(); // strip() vs trim()
        boolean isEmpty = text.isBlank(); // isBlank() vs isEmpty()
        
        // Java 14+ : Pattern matching avec instanceof
        Object obj = "Hello";
        if (obj instanceof String str) {
            System.out.println("Length: " + str.length());
        }
    }
}
```

### Optional moderne

```java
/**
 * Utilisation moderne d'Optional.
 */
public class OptionalExamples {
    
    public void demonstrateOptional() {
        List<String> names = List.of("Alice", "Bob", "Charlie");
        
        // Création d'Optional
        Optional<String> optionalName = names.stream()
            .filter(name -> name.startsWith("A"))
            .findFirst();
        
        // Vérifications
        if (optionalName.isPresent()) {
            String name = optionalName.get();
            System.out.println("Found: " + name);
        }
        
        // Utilisation moderne avec ifPresent
        optionalName.ifPresent(name -> 
            System.out.println("Found: " + name));
        
        // Valeur par défaut
        String result = optionalName.orElse("Not found");
        String result2 = optionalName.orElseGet(() -> "Default");
        
        // Transformation
        Optional<Integer> length = optionalName.map(String::length);
        
        // Filtrage
        Optional<String> longName = optionalName.filter(name -> name.length() > 4);
        
        // Chaînage
        String finalResult = optionalName
            .filter(name -> name.length() > 4)
            .map(String::toUpperCase)
            .orElse("DEFAULT");
        
        // Exception personnalisée
        String name = optionalName.orElseThrow(() -> 
            new RuntimeException("Name not found"));
    }
    
    /**
     * Optional avec Stream.
     */
    public void optionalWithStream() {
        List<Person> people = List.of(
            new Person("Alice", 25),
            new Person("Bob", 30),
            new Person("Charlie", 35)
        );
        
        // Trouver la personne la plus âgée
        Optional<Person> oldest = people.stream()
            .max(Comparator.comparing(Person::age));
        
        // Trouver toutes les personnes d'un certain âge
        List<Person> age25 = people.stream()
            .filter(person -> person.age() == 25)
            .toList();
        
        // Calculer la moyenne d'âge
        OptionalDouble averageAge = people.stream()
            .mapToInt(Person::age)
            .average();
        
        // Utilisation avec Optional
        averageAge.ifPresent(avg -> 
            System.out.println("Average age: " + avg));
    }
    
    record Person(String name, int age) {}
}
```

---

## Performance et optimisations

### Comparaison des performances

```java
/**
 * Exemples d'optimisation des collections.
 */
public class PerformanceExamples {
    
    /**
     * Comparaison des performances des différentes collections.
     */
    public void collectionPerformanceComparison() {
        int size = 100_000;
        
        // ArrayList vs LinkedList
        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();
        
        // Insertion au début
        long startTime = System.nanoTime();
        for (int i = 0; i < size; i++) {
            arrayList.add(0, i);
        }
        long arrayListTime = System.nanoTime() - startTime;
        
        startTime = System.nanoTime();
        for (int i = 0; i < size; i++) {
            linkedList.add(0, i);
        }
        long linkedListTime = System.nanoTime() - startTime;
        
        System.out.println("ArrayList insertion: " + arrayListTime / 1_000_000 + "ms");
        System.out.println("LinkedList insertion: " + linkedListTime / 1_000_000 + "ms");
    }
    
    /**
     * Optimisation des Stream.
     */
    public void streamOptimization() {
        List<Integer> numbers = IntStream.range(1, 1_000_000)
            .boxed()
            .toList();
        
        // Stream non optimisé
        long startTime = System.nanoTime();
        List<Integer> result1 = numbers.stream()
            .filter(n -> n % 2 == 0)
            .map(n -> n * 2)
            .filter(n -> n > 1000)
            .sorted()
            .limit(100)
            .collect(Collectors.toList());
        long time1 = System.nanoTime() - startTime;
        
        // Stream optimisé
        startTime = System.nanoTime();
        List<Integer> result2 = numbers.stream()
            .filter(n -> n % 2 == 0)
            .map(n -> n * 2)
            .filter(n -> n > 1000)
            .limit(100) // Limite avant le tri
            .sorted()
            .collect(Collectors.toList());
        long time2 = System.nanoTime() - startTime;
        
        System.out.println("Non optimisé: " + time1 / 1_000_000 + "ms");
        System.out.println("Optimisé: " + time2 / 1_000_000 + "ms");
    }
    
    /**
     * Utilisation efficace des Map.
     */
    public void mapOptimization() {
        // Initialisation avec capacité estimée
        Map<String, Integer> map = new HashMap<>(1000);
        
        // Utilisation de computeIfAbsent pour éviter les vérifications
        map.computeIfAbsent("key", k -> expensiveOperation());
        
        // Utilisation de merge pour les accumulations
        Map<String, Integer> counts = new HashMap<>();
        List<String> words = List.of("apple", "banana", "apple", "cherry", "banana");
        
        for (String word : words) {
            counts.merge(word, 1, Integer::sum);
        }
        
        // Éviter les get() multiples
        String key = "test";
        Integer value = map.get(key);
        if (value != null) {
            map.put(key, value + 1);
        }
        
        // Meilleur : utiliser computeIfPresent
        map.computeIfPresent(key, (k, v) -> v + 1);
    }
    
    private Integer expensiveOperation() {
        // Simulation d'une opération coûteuse
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return 42;
    }
}
```

---

## Manipulation de datasets

### Traitement de données complexes

```java
/**
 * Exemples de manipulation de datasets avec les collections modernes.
 */
public class DatasetExamples {
    
    /**
     * Traitement d'un dataset d'utilisateurs.
     */
    public void processUserDataset() {
        List<User> users = List.of(
            new User("Alice", 25, "Engineer", 75000),
            new User("Bob", 30, "Manager", 90000),
            new User("Charlie", 35, "Engineer", 80000),
            new User("David", 28, "Designer", 65000),
            new User("Eve", 32, "Manager", 95000)
        );
        
        // Statistiques par rôle
        Map<String, Double> averageSalaryByRole = users.stream()
            .collect(Collectors.groupingBy(
                User::role,
                Collectors.averagingDouble(User::salary)
            ));
        
        // Top 3 des salaires
        List<User> topEarners = users.stream()
            .sorted(Comparator.comparing(User::salary).reversed())
            .limit(3)
            .toList();
        
        // Utilisateurs par tranche d'âge
        Map<String, List<User>> usersByAgeGroup = users.stream()
            .collect(Collectors.groupingBy(user -> {
                int age = user.age();
                if (age < 30) return "20s";
                if (age < 40) return "30s";
                return "40s+";
            }));
        
        // Salaire médian par rôle
        Map<String, Double> medianSalaryByRole = users.stream()
            .collect(Collectors.groupingBy(
                User::role,
                Collectors.collectingAndThen(
                    Collectors.mapping(User::salary, Collectors.toList()),
                    salaries -> {
                        List<Double> sorted = salaries.stream()
                            .sorted()
                            .toList();
                        int size = sorted.size();
                        if (size % 2 == 0) {
                            return (sorted.get(size / 2 - 1) + sorted.get(size / 2)) / 2.0;
                        } else {
                            return sorted.get(size / 2).doubleValue();
                        }
                    }
                )
            ));
    }
    
    /**
     * Analyse de données de ventes.
     */
    public void analyzeSalesData() {
        List<Sale> sales = List.of(
            new Sale("Product A", 100.0, LocalDate.of(2023, 1, 15)),
            new Sale("Product B", 150.0, LocalDate.of(2023, 1, 16)),
            new Sale("Product A", 120.0, LocalDate.of(2023, 1, 17)),
            new Sale("Product C", 200.0, LocalDate.of(2023, 1, 18)),
            new Sale("Product B", 180.0, LocalDate.of(2023, 1, 19))
        );
        
        // Ventes par mois
        Map<YearMonth, Double> salesByMonth = sales.stream()
            .collect(Collectors.groupingBy(
                sale -> YearMonth.from(sale.date()),
                Collectors.summingDouble(Sale::amount)
            ));
        
        // Top produit par montant total
        Map<String, Double> totalByProduct = sales.stream()
            .collect(Collectors.groupingBy(
                Sale::product,
                Collectors.summingDouble(Sale::amount)
            ));
        
        String topProduct = totalByProduct.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("No sales");
        
        // Ventes moyennes par produit
        Map<String, Double> averageByProduct = sales.stream()
            .collect(Collectors.groupingBy(
                Sale::product,
                Collectors.averagingDouble(Sale::amount)
            ));
        
        // Tendances (croissance/décroissance)
        Map<String, List<Sale>> salesByProduct = sales.stream()
            .collect(Collectors.groupingBy(Sale::product));
        
        Map<String, String> trends = salesByProduct.entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> {
                    List<Sale> productSales = entry.getValue();
                    if (productSales.size() < 2) return "Insufficient data";
                    
                    double first = productSales.get(0).amount();
                    double last = productSales.get(productSales.size() - 1).amount();
                    
                    if (last > first) return "Growing";
                    if (last < first) return "Declining";
                    return "Stable";
                }
            ));
    }
    
    record User(String name, int age, String role, double salary) {}
    record Sale(String product, double amount, LocalDate date) {}
}
```

---

## Exercices pratiques

### Exercice 1 : Manipulation d'un dataset d'utilisateurs

**Objectif :** Créer un système complet de manipulation de données utilisateurs.

**Instructions :**
1. Créez un record `User` avec nom, âge, email, ville, et salaire
2. Générez un dataset de 1000 utilisateurs fictifs
3. Implémentez des méthodes pour :
   - Trouver les utilisateurs par ville
   - Calculer les statistiques de salaire par ville
   - Trouver les utilisateurs les mieux payés par tranche d'âge
   - Analyser la distribution des âges
4. Utilisez des Stream pour toutes les opérations
5. Mesurez les performances avec des datasets plus grands

### Exercice 2 : Système de recommandations

**Objectif :** Créer un système de recommandations basé sur les préférences utilisateurs.

**Instructions :**
1. Créez des records pour `User`, `Product`, `Rating`, et `Recommendation`
2. Générez des données de ratings entre utilisateurs et produits
3. Implémentez des algorithmes de recommandation :
   - Produits populaires (les mieux notés)
   - Recommandations basées sur les utilisateurs similaires
   - Recommandations basées sur les produits similaires
4. Utilisez des Map et des Stream pour les calculs
5. Optimisez les performances pour de gros volumes de données

### Exercice 3 : Analyse de logs

**Objectif :** Analyser des logs d'application pour détecter des patterns et anomalies.

**Instructions :**
1. Créez un record `LogEntry` avec timestamp, niveau, message, et utilisateur
2. Générez des logs fictifs avec différents patterns
3. Implémentez des analyses :
   - Fréquence des erreurs par heure
   - Utilisateurs avec le plus d'erreurs
   - Patterns d'erreurs récurrents
   - Détection d'anomalies (pics d'erreurs)
4. Utilisez des Stream et des Collectors avancés
5. Créez des rapports structurés

---

## Quiz de validation

### Question 1
Quelle est la différence entre `Collectors.toList()` et `toList()` ?

**A)** Aucune différence
**B)** `toList()` retourne une liste immuable
**C)** `Collectors.toList()` est plus rapide
**D)** `toList()` ne fonctionne qu'avec les Stream parallèles

### Question 2
Quand utiliser un `LinkedHashMap` ?

**A)** Quand vous avez besoin d'un accès rapide
**B)** Quand vous voulez maintenir l'ordre d'insertion
**C)** Quand vous avez besoin d'un tri automatique
**D)** Quand vous voulez économiser la mémoire

### Question 3
Quelle est la meilleure pratique pour optimiser les Stream ?

**A)** Toujours utiliser des Stream parallèles
**B)** Limiter les éléments avant les opérations coûteuses
**C)** Éviter les opérations intermédiaires
**D)** Utiliser des boucles traditionnelles

### Question 4
Quel est l'avantage des collections immutables créées avec `List.of()` ?

**A)** Elles sont plus rapides
**B)** Elles sont thread-safe par défaut
**C)** Elles consomment moins de mémoire
**D)** Elles permettent la modification

---

## Résumé du chapitre

### Points clés à retenir

1. **Collections modernes** : Choisissez la bonne collection selon vos besoins
2. **API Stream** : Puissante pour le traitement de données fonctionnel
3. **Nouveautés Java** : `toList()`, `List.of()`, pattern matching améliorent l'expressivité
4. **Performance** : Optimisez selon vos cas d'usage spécifiques
5. **Datasets** : Les Stream et Collectors sont parfaits pour l'analyse de données

### Bonnes pratiques établies

- Utilisez `toList()` pour les listes immuables, `Collectors.toList()` pour les mutables
- Préférez les collections immutables quand possible
- Optimisez les Stream en limitant les éléments tôt
- Utilisez des Map avec capacité estimée pour éviter les redimensionnements
- Documentez vos transformations de données complexes

### Prochaines étapes

Dans le chapitre suivant, nous explorerons :
- La programmation fonctionnelle avancée
- Les lambdas et method references
- Les interfaces fonctionnelles
- Les patterns Reactive Streams

### Ressources complémentaires

- [Oracle Stream Documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/package-summary.html)
- [Java Collections Framework](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/package-summary.html)
- [Effective Java - Collections](https://www.oreilly.com/library/view/effective-java-3rd/9780134686097/)

---

**🎯 Défi personnel :** Créez un système d'analyse de données financières qui traite des millions de transactions. Utilisez des Stream parallèles et mesurez les performances. Comparez avec une implémentation traditionnelle.

**📝 Journal d'apprentissage :** Notez les différences de performance que vous avez observées entre les différentes collections et opérations Stream. Quels sont vos cas d'usage préférés pour chaque type de collection ?
