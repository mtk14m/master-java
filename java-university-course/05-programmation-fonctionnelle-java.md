# Chapitre 5 : Programmation fonctionnelle en Java

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Maîtriser les lambdas et method references
- Utiliser efficacement les interfaces fonctionnelles
- Comprendre les patterns Reactive Streams
- Implémenter des pipelines de traitement de données
- Concevoir des APIs fonctionnelles robustes

## 📚 Table des matières

1. [Lambdas et method references](#lambdas-et-method-references)
2. [Interfaces fonctionnelles](#interfaces-fonctionnelles)
3. [Stream pipeline avancé](#stream-pipeline-avancé)
4. [Reactive Streams](#reactive-streams)
5. [Traitement de flux de données](#traitement-de-flux-de-données)
6. [Exercices pratiques](#exercices-pratiques)
7. [Quiz de validation](#quiz-de-validation)
8. [Résumé du chapitre](#résumé-du-chapitre)

---

## Lambdas et method references

### 🔍 Explication théorique : Qu'est-ce qu'une Lambda ?

Une **Lambda** est une fonction anonyme qui peut être passée comme argument. Elle permet d'écrire du code plus concis et expressif.

**Avant Java 8** : Classes anonymes lourdes pour les callbacks
**Avec Lambdas** : Syntaxe concise et lisible

**Syntaxe** : `(paramètres) -> expression` ou `(paramètres) -> { bloc }`

### Syntaxe des lambdas

```java
/**
 * Exemples d'utilisation des lambdas en Java moderne.
 */
public class LambdaExamples {
    
    public void demonstrateLambdas() {
        List<String> names = List.of("Alice", "Bob", "Charlie", "David");
        
        // Lambda simple
        names.forEach(name -> System.out.println(name));
        
        // Lambda avec bloc
        names.forEach(name -> {
            String upper = name.toUpperCase();
            System.out.println("Hello, " + upper);
        });
        
        // Lambda avec paramètres multiples
        List<Integer> numbers = List.of(1, 2, 3, 4, 5);
        numbers.sort((a, b) -> Integer.compare(a, b));
        
        // Lambda avec type explicite
        numbers.sort((Integer a, Integer b) -> Integer.compare(a, b));
        
        // Lambda avec return explicite
        List<String> upperNames = names.stream()
            .map(name -> {
                return name.toUpperCase();
            })
            .toList();
    }
    
    /**
     * Utilisation des lambdas avec des interfaces fonctionnelles.
     */
    public void lambdaWithFunctionalInterfaces() {
        // Predicate<T> : boolean test(T t)
        Predicate<String> isLong = name -> name.length() > 4;
        List<String> longNames = List.of("Alice", "Bob", "Charlie")
            .stream()
            .filter(isLong)
            .toList();
        
        // Function<T, R> : R apply(T t)
        Function<String, Integer> getLength = name -> name.length();
        List<Integer> lengths = List.of("Alice", "Bob", "Charlie")
            .stream()
            .map(getLength)
            .toList();
        
        // Consumer<T> : void accept(T t)
        Consumer<String> printer = name -> System.out.println("Name: " + name);
        List.of("Alice", "Bob", "Charlie").forEach(printer);
        
        // Supplier<T> : T get()
        Supplier<String> nameSupplier = () -> "Default Name";
        String defaultName = nameSupplier.get();
        
        // UnaryOperator<T> : T apply(T t)
        UnaryOperator<String> toUpper = name -> name.toUpperCase();
        List<String> upperNames = List.of("Alice", "Bob")
            .stream()
            .map(toUpper)
            .toList();
        
        // BinaryOperator<T> : T apply(T t1, T t2)
        BinaryOperator<Integer> add = (a, b) -> a + b;
        int sum = List.of(1, 2, 3, 4, 5)
            .stream()
            .reduce(0, add);
    }
}
```

### Method references

```java
/**
 * Exemples d'utilisation des method references.
 */
public class MethodReferenceExamples {
    
    public void demonstrateMethodReferences() {
        List<String> names = List.of("Alice", "Bob", "Charlie", "David");
        
        // Reference à une méthode statique
        List<String> upperNames = names.stream()
            .map(String::toUpperCase) // Equivalent à: name -> name.toUpperCase()
            .toList();
        
        // Reference à une méthode d'instance
        List<Integer> lengths = names.stream()
            .map(String::length) // Equivalent à: name -> name.length()
            .toList();
        
        // Reference à un constructeur
        List<Person> people = names.stream()
            .map(Person::new) // Equivalent à: name -> new Person(name)
            .toList();
        
        // Reference à une méthode d'instance d'un objet spécifique
        String prefix = "Hello, ";
        List<String> greetings = names.stream()
            .map(prefix::concat) // Equivalent à: name -> prefix.concat(name)
            .toList();
        
        // Reference à une méthode statique avec paramètres multiples
        List<Integer> numbers = List.of(1, 2, 3, 4, 5);
        numbers.sort(Integer::compare); // Equivalent à: (a, b) -> Integer.compare(a, b)
    }
    
    /**
     * Comparaison entre lambdas et method references.
     */
    public void lambdaVsMethodReference() {
        List<String> names = List.of("Alice", "Bob", "Charlie");
        
        // Lambda explicite
        List<String> result1 = names.stream()
            .filter(name -> name.length() > 4)
            .map(name -> name.toUpperCase())
            .toList();
        
        // Method reference (plus concis)
        List<String> result2 = names.stream()
            .filter(name -> name.length() > 4)
            .map(String::toUpperCase)
            .toList();
        
        // Lambda complexe
        List<String> result3 = names.stream()
            .map(name -> {
                if (name.length() > 4) {
                    return name.toUpperCase();
                } else {
                    return name.toLowerCase();
                }
            })
            .toList();
        
        // Method reference impossible ici (logique complexe)
        // Il faut garder la lambda
    }
    
    record Person(String name) {}
}
```

---

## Interfaces fonctionnelles

### 🔍 Explication théorique : Qu'est-ce qu'une Interface Fonctionnelle ?

Une **Interface Fonctionnelle** est une interface avec exactement **une méthode abstraite**. Elle peut être utilisée avec des lambdas.

**Annotation @FunctionalInterface** : Garantit qu'il n'y a qu'une seule méthode abstraite
**Types principaux** : Predicate, Function, Consumer, Supplier

### Interfaces fonctionnelles de base

```java
/**
 * Exemples d'utilisation des interfaces fonctionnelles principales.
 */
public class FunctionalInterfaceExamples {
    
    /**
     * Predicate<T> : tests conditionnels.
     */
    public void demonstratePredicate() {
        List<Integer> numbers = List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
        
        // Predicate simple
        Predicate<Integer> isEven = n -> n % 2 == 0;
        List<Integer> evenNumbers = numbers.stream()
            .filter(isEven)
            .toList();
        
        // Combinaison de predicates
        Predicate<Integer> isGreaterThan5 = n -> n > 5;
        Predicate<Integer> isEvenAndGreaterThan5 = isEven.and(isGreaterThan5);
        
        List<Integer> result = numbers.stream()
            .filter(isEvenAndGreaterThan5)
            .toList();
        
        // Negation
        Predicate<Integer> isOdd = isEven.negate();
        
        // Predicate avec méthode statique
        Predicate<String> isEmpty = String::isEmpty;
        Predicate<String> isNotEmpty = isEmpty.negate();
        
        // Predicate pour des objets complexes
        List<Person> people = List.of(
            new Person("Alice", 25),
            new Person("Bob", 30),
            new Person("Charlie", 35)
        );
        
        Predicate<Person> isAdult = person -> person.age() >= 18;
        Predicate<Person> hasLongName = person -> person.name().length() > 4;
        
        List<Person> adultWithLongNames = people.stream()
            .filter(isAdult.and(hasLongName))
            .toList();
    }
    
    /**
     * Function<T, R> : transformations.
     */
    public void demonstrateFunction() {
        List<String> names = List.of("Alice", "Bob", "Charlie");
        
        // Function simple
        Function<String, Integer> getLength = String::length;
        List<Integer> lengths = names.stream()
            .map(getLength)
            .toList();
        
        // Composition de functions
        Function<String, String> toUpper = String::toUpperCase;
        Function<String, Integer> getLengthAfterUpper = toUpper.andThen(String::length);
        
        List<Integer> upperLengths = names.stream()
            .map(getLengthAfterUpper)
            .toList();
        
        // Function avec identity
        Function<String, String> identity = Function.identity();
        List<String> sameNames = names.stream()
            .map(identity)
            .toList();
        
        // Function pour des transformations complexes
        Function<Person, String> personToDescription = person -> 
            person.name() + " is " + person.age() + " years old";
        
        List<Person> people = List.of(
            new Person("Alice", 25),
            new Person("Bob", 30)
        );
        
        List<String> descriptions = people.stream()
            .map(personToDescription)
            .toList();
    }
    
    /**
     * Consumer<T> : opérations sans retour.
     */
    public void demonstrateConsumer() {
        List<String> names = List.of("Alice", "Bob", "Charlie");
        
        // Consumer simple
        Consumer<String> printer = System.out::println;
        names.forEach(printer);
        
        // Consumer avec andThen
        Consumer<String> printer1 = name -> System.out.print("Name: ");
        Consumer<String> printer2 = System.out::println;
        Consumer<String> combinedPrinter = printer1.andThen(printer2);
        
        names.forEach(combinedPrinter);
        
        // Consumer pour des opérations complexes
        Consumer<Person> personLogger = person -> {
            System.out.println("=== Person Info ===");
            System.out.println("Name: " + person.name());
            System.out.println("Age: " + person.age());
            System.out.println("==================");
        };
        
        List<Person> people = List.of(
            new Person("Alice", 25),
            new Person("Bob", 30)
        );
        
        people.forEach(personLogger);
    }
    
    /**
     * Supplier<T> : générateurs de valeurs.
     */
    public void demonstrateSupplier() {
        // Supplier simple
        Supplier<String> nameSupplier = () -> "Default Name";
        String defaultName = nameSupplier.get();
        
        // Supplier avec état
        Supplier<Integer> counter = new Supplier<Integer>() {
            private int count = 0;
            
            @Override
            public Integer get() {
                return ++count;
            }
        };
        
        // Utilisation du supplier
        for (int i = 0; i < 5; i++) {
            System.out.println("Count: " + counter.get());
        }
        
        // Supplier pour des objets complexes
        Supplier<Person> personSupplier = () -> 
            new Person("Generated Person", (int) (Math.random() * 50) + 18);
        
        List<Person> generatedPeople = IntStream.range(0, 5)
            .mapToObj(i -> personSupplier.get())
            .toList();
    }
    
    record Person(String name, int age) {}
}
```

### Interfaces fonctionnelles spécialisées

```java
/**
 * Exemples d'interfaces fonctionnelles spécialisées.
 */
public class SpecializedFunctionalInterfaces {
    
    /**
     * Interfaces pour les types primitifs.
     */
    public void demonstratePrimitiveInterfaces() {
        List<Integer> numbers = List.of(1, 2, 3, 4, 5);
        
        // IntPredicate : évite l'autoboxing
        IntPredicate isEven = n -> n % 2 == 0;
        List<Integer> evenNumbers = numbers.stream()
            .mapToInt(Integer::intValue)
            .filter(isEven)
            .boxed()
            .toList();
        
        // IntFunction<R> : transformation int vers autre type
        IntFunction<String> intToString = n -> "Number: " + n;
        List<String> numberStrings = IntStream.range(1, 6)
            .mapToObj(intToString)
            .toList();
        
        // IntConsumer : consommation d'entiers
        IntConsumer intPrinter = n -> System.out.println("Int: " + n);
        IntStream.range(1, 6).forEach(intPrinter);
        
        // IntSupplier : génération d'entiers
        IntSupplier randomInt = () -> (int) (Math.random() * 100);
        List<Integer> randomNumbers = IntStream.generate(randomInt)
            .limit(5)
            .boxed()
            .toList();
        
        // IntUnaryOperator : transformation int vers int
        IntUnaryOperator square = n -> n * n;
        List<Integer> squares = IntStream.range(1, 6)
            .map(square)
            .boxed()
            .toList();
        
        // IntBinaryOperator : opération sur deux entiers
        IntBinaryOperator add = Integer::sum;
        int sum = IntStream.range(1, 6)
            .reduce(0, add);
    }
    
    /**
     * Interfaces pour les opérations binaires.
     */
    public void demonstrateBinaryInterfaces() {
        List<String> names = List.of("Alice", "Bob", "Charlie");
        
        // BinaryOperator<T> : opération sur deux éléments du même type
        BinaryOperator<String> concatenator = (s1, s2) -> s1 + ", " + s2;
        String allNames = names.stream()
            .reduce(concatenator)
            .orElse("");
        
        // BiFunction<T, U, R> : fonction à deux paramètres
        BiFunction<String, Integer, String> nameWithAge = 
            (name, age) -> name + " is " + age + " years old";
        
        Map<String, Integer> nameToAge = Map.of("Alice", 25, "Bob", 30);
        List<String> descriptions = nameToAge.entrySet().stream()
            .map(entry -> nameWithAge.apply(entry.getKey(), entry.getValue()))
            .toList();
        
        // BiPredicate<T, U> : prédicat à deux paramètres
        BiPredicate<String, Integer> isLongNameAndAdult = 
            (name, age) -> name.length() > 4 && age >= 18;
        
        List<Person> people = List.of(
            new Person("Alice", 25),
            new Person("Bob", 30),
            new Person("Charlie", 35)
        );
        
        List<Person> filtered = people.stream()
            .filter(person -> isLongNameAndAdult.test(person.name(), person.age()))
            .toList();
        
        // BiConsumer<T, U> : consommation de deux paramètres
        BiConsumer<String, Integer> nameAgePrinter = 
            (name, age) -> System.out.println(name + " is " + age);
        
        people.forEach(person -> 
            nameAgePrinter.accept(person.name(), person.age()));
    }
    
    record Person(String name, int age) {}
}
```

---

## Stream pipeline avancé

### Pipeline complexe

```java
/**
 * Exemples de pipelines Stream avancés.
 */
public class AdvancedStreamPipeline {
    
    /**
     * Pipeline de traitement de données complexes.
     */
    public void complexDataProcessing() {
        List<Transaction> transactions = List.of(
            new Transaction("Alice", "Groceries", 150.0, LocalDate.of(2023, 1, 15)),
            new Transaction("Bob", "Gas", 80.0, LocalDate.of(2023, 1, 16)),
            new Transaction("Alice", "Restaurant", 120.0, LocalDate.of(2023, 1, 17)),
            new Transaction("Charlie", "Groceries", 200.0, LocalDate.of(2023, 1, 18)),
            new Transaction("Bob", "Entertainment", 60.0, LocalDate.of(2023, 1, 19)),
            new Transaction("Alice", "Gas", 75.0, LocalDate.of(2023, 1, 20))
        );
        
        // Analyse complexe des transactions
        TransactionAnalysis analysis = transactions.stream()
            .collect(Collectors.collectingAndThen(
                Collectors.toList(),
                list -> {
                    // Calculs multiples en une seule passe
                    double totalAmount = list.stream()
                        .mapToDouble(Transaction::amount)
                        .sum();
                    
                    Map<String, Double> spendingByPerson = list.stream()
                        .collect(Collectors.groupingBy(
                            Transaction::person,
                            Collectors.summingDouble(Transaction::amount)
                        ));
                    
                    Map<String, Double> spendingByCategory = list.stream()
                        .collect(Collectors.groupingBy(
                            Transaction::category,
                            Collectors.summingDouble(Transaction::amount)
                        ));
                    
                    Optional<Transaction> largestTransaction = list.stream()
                        .max(Comparator.comparing(Transaction::amount));
                    
                    List<String> topSpenders = spendingByPerson.entrySet().stream()
                        .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                        .limit(3)
                        .map(Map.Entry::getKey)
                        .toList();
                    
                    return new TransactionAnalysis(
                        totalAmount,
                        spendingByPerson,
                        spendingByCategory,
                        largestTransaction,
                        topSpenders
                    );
                }
            ));
        
        // Affichage des résultats
        System.out.println("Total Amount: " + analysis.totalAmount());
        System.out.println("Top Spenders: " + analysis.topSpenders());
        analysis.largestTransaction().ifPresent(t -> 
            System.out.println("Largest Transaction: " + t));
    }
    
    /**
     * Pipeline avec gestion d'erreurs et fallbacks.
     */
    public void pipelineWithErrorHandling() {
        List<String> userInputs = List.of("123", "abc", "456", "def", "789");
        
        List<Integer> validNumbers = userInputs.stream()
            .map(this::safeParseInt)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
        
        // Alternative avec flatMap
        List<Integer> validNumbers2 = userInputs.stream()
            .map(this::safeParseInt)
            .flatMap(Optional::stream)
            .toList();
        
        // Pipeline avec validation et transformation
        List<ProcessedData> processedData = userInputs.stream()
            .map(this::parseAndValidate)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .map(this::enrichData)
            .toList();
    }
    
    /**
     * Pipeline avec optimisation des performances.
     */
    public void optimizedPipeline() {
        List<Person> people = generateLargePersonList(100_000);
        
        // Pipeline optimisé
        List<String> result = people.stream()
            .parallel() // Parallélisation pour de gros volumes
            .filter(person -> person.age() >= 18) // Filtrage précoce
            .filter(person -> person.name().length() > 4) // Filtrage supplémentaire
            .map(Person::name) // Transformation simple
            .map(String::toUpperCase) // Transformation supplémentaire
            .distinct() // Suppression des doublons
            .limit(1000) // Limitation pour éviter le traitement inutile
            .sorted() // Tri seulement sur les éléments nécessaires
            .toList();
        
        // Pipeline avec collecteur personnalisé pour de meilleures performances
        Map<String, List<Person>> peopleByCity = people.stream()
            .collect(Collectors.groupingByConcurrent(Person::city)); // Concurrent pour la parallélisation
    }
    
    private Optional<Integer> safeParseInt(String input) {
        try {
            return Optional.of(Integer.parseInt(input));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }
    
    private Optional<RawData> parseAndValidate(String input) {
        try {
            int value = Integer.parseInt(input);
            if (value > 0) {
                return Optional.of(new RawData(value, input));
            }
        } catch (NumberFormatException e) {
            // Log error
        }
        return Optional.empty();
    }
    
    private ProcessedData enrichData(RawData rawData) {
        return new ProcessedData(
            rawData.value(),
            rawData.original(),
            "Processed: " + rawData.value(),
            LocalDateTime.now()
        );
    }
    
    private List<Person> generateLargePersonList(int size) {
        return IntStream.range(0, size)
            .mapToObj(i -> new Person(
                "Person" + i,
                (int) (Math.random() * 50) + 18,
                "City" + (i % 10)
            ))
            .toList();
    }
    
    record Transaction(String person, String category, double amount, LocalDate date) {}
    record TransactionAnalysis(
        double totalAmount,
        Map<String, Double> spendingByPerson,
        Map<String, Double> spendingByCategory,
        Optional<Transaction> largestTransaction,
        List<String> topSpenders
    ) {}
    record RawData(int value, String original) {}
    record ProcessedData(int value, String original, String processed, LocalDateTime timestamp) {}
    record Person(String name, int age, String city) {}
}
```

---

## Reactive Streams

### Introduction aux Reactive Streams

```java
/**
 * Exemples d'utilisation des Reactive Streams avec Java Flow API.
 */
public class ReactiveStreamsExamples {
    
    /**
     * Publisher simple pour émettre des données.
     */
    public static class NumberPublisher implements Flow.Publisher<Integer> {
        private final List<Flow.Subscriber<? super Integer>> subscribers = new ArrayList<>();
        
        @Override
        public void subscribe(Flow.Subscriber<? super Integer> subscriber) {
            subscribers.add(subscriber);
            subscriber.onSubscribe(new NumberSubscription(subscriber));
        }
        
        public void publishNumbers(List<Integer> numbers) {
            for (Integer number : numbers) {
                for (Flow.Subscriber<? super Integer> subscriber : subscribers) {
                    subscriber.onNext(number);
                }
            }
        }
        
        private static class NumberSubscription implements Flow.Subscription {
            private final Flow.Subscriber<? super Integer> subscriber;
            private boolean cancelled = false;
            
            public NumberSubscription(Flow.Subscriber<? super Integer> subscriber) {
                this.subscriber = subscriber;
            }
            
            @Override
            public void request(long n) {
                // Logique de demande d'éléments
            }
            
            @Override
            public void cancel() {
                cancelled = true;
            }
        }
    }
    
    /**
     * Subscriber pour traiter les données émises.
     */
    public static class NumberSubscriber implements Flow.Subscriber<Integer> {
        private Flow.Subscription subscription;
        private final String name;
        
        public NumberSubscriber(String name) {
            this.name = name;
        }
        
        @Override
        public void onSubscribe(Flow.Subscription subscription) {
            this.subscription = subscription;
            subscription.request(1); // Demander le premier élément
        }
        
        @Override
        public void onNext(Integer item) {
            System.out.println(name + " received: " + item);
            subscription.request(1); // Demander l'élément suivant
        }
        
        @Override
        public void onError(Throwable throwable) {
            System.err.println(name + " error: " + throwable.getMessage());
        }
        
        @Override
        public void onComplete() {
            System.out.println(name + " completed");
        }
    }
    
    /**
     * Processor pour transformer les données en cours de route.
     */
    public static class NumberProcessor implements Flow.Processor<Integer, String> {
        private Flow.Subscriber<? super String> subscriber;
        private Flow.Subscription subscription;
        
        @Override
        public void subscribe(Flow.Subscriber<? super String> subscriber) {
            this.subscriber = subscriber;
            subscriber.onSubscribe(new ProcessorSubscription());
        }
        
        @Override
        public void onSubscribe(Flow.Subscription subscription) {
            this.subscription = subscription;
            subscription.request(1);
        }
        
        @Override
        public void onNext(Integer item) {
            String transformed = "Processed: " + item;
            subscriber.onNext(transformed);
            subscription.request(1);
        }
        
        @Override
        public void onError(Throwable throwable) {
            subscriber.onError(throwable);
        }
        
        @Override
        public void onComplete() {
            subscriber.onComplete();
        }
        
        private class ProcessorSubscription implements Flow.Subscription {
            @Override
            public void request(long n) {
                subscription.request(n);
            }
            
            @Override
            public void cancel() {
                subscription.cancel();
            }
        }
    }
}
```

### Backpressure et contrôle de flux

```java
/**
 * Exemples de gestion du backpressure dans les Reactive Streams.
 */
public class BackpressureExamples {
    
    /**
     * Publisher avec contrôle de backpressure.
     */
    public static class ControlledPublisher implements Flow.Publisher<String> {
        private final List<String> data;
        private final int bufferSize;
        
        public ControlledPublisher(List<String> data, int bufferSize) {
            this.data = data;
            this.bufferSize = bufferSize;
        }
        
        @Override
        public void subscribe(Flow.Subscriber<? super String> subscriber) {
            subscriber.onSubscribe(new ControlledSubscription(subscriber));
        }
        
        private class ControlledSubscription implements Flow.Subscription {
            private final Flow.Subscriber<? super String> subscriber;
            private final Iterator<String> iterator;
            private volatile boolean cancelled = false;
            private volatile long requested = 0;
            
            public ControlledSubscription(Flow.Subscriber<? super String> subscriber) {
                this.subscriber = subscriber;
                this.iterator = data.iterator();
            }
            
            @Override
            public void request(long n) {
                if (n <= 0) {
                    subscriber.onError(new IllegalArgumentException("Request must be positive"));
                    return;
                }
                
                requested += n;
                processItems();
            }
            
            @Override
            public void cancel() {
                cancelled = true;
            }
            
            private synchronized void processItems() {
                while (requested > 0 && iterator.hasNext() && !cancelled) {
                    String item = iterator.next();
                    subscriber.onNext(item);
                    requested--;
                }
                
                if (!iterator.hasNext() && !cancelled) {
                    subscriber.onComplete();
                }
            }
        }
    }
    
    /**
     * Subscriber avec gestion intelligente du backpressure.
     */
    public static class SmartSubscriber implements Flow.Subscriber<String> {
        private Flow.Subscription subscription;
        private final int batchSize;
        private final long processingDelayMs;
        
        public SmartSubscriber(int batchSize, long processingDelayMs) {
            this.batchSize = batchSize;
            this.processingDelayMs = processingDelayMs;
        }
        
        @Override
        public void onSubscribe(Flow.Subscription subscription) {
            this.subscription = subscription;
            subscription.request(batchSize); // Demander un batch initial
        }
        
        @Override
        public void onNext(String item) {
            // Simuler un traitement qui prend du temps
            try {
                Thread.sleep(processingDelayMs);
                System.out.println("Processed: " + item);
                
                // Demander le prochain batch quand on a presque fini
                subscription.request(1);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                subscription.cancel();
            }
        }
        
        @Override
        public void onError(Throwable throwable) {
            System.err.println("Error: " + throwable.getMessage());
        }
        
        @Override
        public void onComplete() {
            System.out.println("Processing completed");
        }
    }
}
```

---

## Traitement de flux de données

### Pipeline de traitement en temps réel

```java
/**
 * Exemples de traitement de flux de données en temps réel.
 */
public class RealTimeDataProcessing {
    
    /**
     * Pipeline de traitement de données de capteurs.
     */
    public void sensorDataPipeline() {
        // Simulation de données de capteurs
        List<SensorReading> readings = generateSensorReadings(1000);
        
        // Pipeline de traitement
        SensorAnalysis analysis = readings.stream()
            .collect(Collectors.collectingAndThen(
                Collectors.toList(),
                readingsList -> {
                    // Calculs en temps réel
                    double averageTemperature = readingsList.stream()
                        .mapToDouble(SensorReading::temperature)
                        .average()
                        .orElse(0.0);
                    
                    double maxTemperature = readingsList.stream()
                        .mapToDouble(SensorReading::temperature)
                        .max()
                        .orElse(0.0);
                    
                    Map<String, Double> temperatureBySensor = readingsList.stream()
                        .collect(Collectors.groupingBy(
                            SensorReading::sensorId,
                            Collectors.averagingDouble(SensorReading::temperature)
                        ));
                    
                    List<SensorReading> anomalies = readingsList.stream()
                        .filter(reading -> Math.abs(reading.temperature() - averageTemperature) > 2 * calculateStandardDeviation(readingsList))
                        .toList();
                    
                    return new SensorAnalysis(
                        averageTemperature,
                        maxTemperature,
                        temperatureBySensor,
                        anomalies
                    );
                }
            ));
        
        // Affichage des résultats
        System.out.println("Average Temperature: " + analysis.averageTemperature());
        System.out.println("Max Temperature: " + analysis.maxTemperature());
        System.out.println("Anomalies detected: " + analysis.anomalies().size());
    }
    
    /**
     * Pipeline de traitement de logs en temps réel.
     */
    public void logProcessingPipeline() {
        List<LogEntry> logs = generateLogEntries(5000);
        
        // Analyse des logs en temps réel
        LogAnalysis analysis = logs.stream()
            .collect(Collectors.collectingAndThen(
                Collectors.toList(),
                logList -> {
                    // Statistiques par niveau
                    Map<LogLevel, Long> countByLevel = logList.stream()
                        .collect(Collectors.groupingBy(
                            LogEntry::level,
                            Collectors.counting()
                        ));
                    
                    // Erreurs par heure
                    Map<LocalDateTime, Long> errorsByHour = logList.stream()
                        .filter(log -> log.level() == LogLevel.ERROR)
                        .collect(Collectors.groupingBy(
                            log -> log.timestamp().withMinute(0).withSecond(0),
                            Collectors.counting()
                        ));
                    
                    // Top utilisateurs avec erreurs
                    List<String> topErrorUsers = logList.stream()
                        .filter(log -> log.level() == LogLevel.ERROR)
                        .collect(Collectors.groupingBy(
                            LogEntry::userId,
                            Collectors.counting()
                        ))
                        .entrySet().stream()
                        .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                        .limit(5)
                        .map(Map.Entry::getKey)
                        .toList();
                    
                    // Patterns d'erreurs récurrents
                    Map<String, Long> errorPatterns = logList.stream()
                        .filter(log -> log.level() == LogLevel.ERROR)
                        .collect(Collectors.groupingBy(
                            LogEntry::message,
                            Collectors.counting()
                        ));
                    
                    return new LogAnalysis(
                        countByLevel,
                        errorsByHour,
                        topErrorUsers,
                        errorPatterns
                    );
                }
            ));
        
        // Génération de rapports
        generateLogReport(analysis);
    }
    
    /**
     * Pipeline de traitement de transactions financières.
     */
    public void financialTransactionPipeline() {
        List<FinancialTransaction> transactions = generateFinancialTransactions(10000);
        
        // Analyse des transactions en temps réel
        FinancialAnalysis analysis = transactions.stream()
            .collect(Collectors.collectingAndThen(
                Collectors.toList(),
                transactionList -> {
                    // Calculs financiers
                    double totalVolume = transactionList.stream()
                        .mapToDouble(FinancialTransaction::amount)
                        .sum();
                    
                    Map<String, Double> volumeByAccount = transactionList.stream()
                        .collect(Collectors.groupingBy(
                            FinancialTransaction::accountId,
                            Collectors.summingDouble(FinancialTransaction::amount)
                        ));
                    
                    // Détection de transactions suspectes
                    double averageAmount = transactionList.stream()
                        .mapToDouble(FinancialTransaction::amount)
                        .average()
                        .orElse(0.0);
                    
                    double standardDeviation = calculateStandardDeviation(transactionList.stream()
                        .mapToDouble(FinancialTransaction::amount)
                        .toArray());
                    
                    List<FinancialTransaction> suspiciousTransactions = transactionList.stream()
                        .filter(tx -> tx.amount() > averageAmount + 3 * standardDeviation)
                        .toList();
                    
                    // Analyse des patterns temporels
                    Map<LocalDateTime, Long> transactionsByHour = transactionList.stream()
                        .collect(Collectors.groupingBy(
                            tx -> tx.timestamp().withMinute(0).withSecond(0),
                            Collectors.counting()
                        ));
                    
                    return new FinancialAnalysis(
                        totalVolume,
                        volumeByAccount,
                        suspiciousTransactions,
                        transactionsByHour
                    );
                }
            ));
        
        // Alertes et rapports
        generateFinancialAlerts(analysis);
    }
    
    private List<SensorReading> generateSensorReadings(int count) {
        return IntStream.range(0, count)
            .mapToObj(i -> new SensorReading(
                "sensor-" + (i % 10),
                LocalDateTime.now().minusMinutes(i),
                20.0 + Math.random() * 10.0 // Température entre 20-30°C
            ))
            .toList();
    }
    
    private List<LogEntry> generateLogEntries(int count) {
        LogLevel[] levels = LogLevel.values();
        return IntStream.range(0, count)
            .mapToObj(i -> new LogEntry(
                LocalDateTime.now().minusMinutes(i),
                levels[i % levels.length],
                "user-" + (i % 100),
                "Log message " + i
            ))
            .toList();
    }
    
    private List<FinancialTransaction> generateFinancialTransactions(int count) {
        return IntStream.range(0, count)
            .mapToObj(i -> new FinancialTransaction(
                "account-" + (i % 50),
                LocalDateTime.now().minusMinutes(i),
                100.0 + Math.random() * 1000.0 // Montant entre 100-1100
            ))
            .toList();
    }
    
    private double calculateStandardDeviation(List<SensorReading> readings) {
        double mean = readings.stream()
            .mapToDouble(SensorReading::temperature)
            .average()
            .orElse(0.0);
        
        double variance = readings.stream()
            .mapToDouble(r -> Math.pow(r.temperature() - mean, 2))
            .average()
            .orElse(0.0);
        
        return Math.sqrt(variance);
    }
    
    private double calculateStandardDeviation(double[] values) {
        double mean = Arrays.stream(values).average().orElse(0.0);
        double variance = Arrays.stream(values)
            .map(v -> Math.pow(v - mean, 2))
            .average()
            .orElse(0.0);
        return Math.sqrt(variance);
    }
    
    private void generateLogReport(LogAnalysis analysis) {
        System.out.println("=== Log Analysis Report ===");
        System.out.println("Count by level: " + analysis.countByLevel());
        System.out.println("Top error users: " + analysis.topErrorUsers());
        System.out.println("Error patterns: " + analysis.errorPatterns());
    }
    
    private void generateFinancialAlerts(FinancialAnalysis analysis) {
        System.out.println("=== Financial Analysis ===");
        System.out.println("Total volume: " + analysis.totalVolume());
        System.out.println("Suspicious transactions: " + analysis.suspiciousTransactions().size());
    }
    
    record SensorReading(String sensorId, LocalDateTime timestamp, double temperature) {}
    record LogEntry(LocalDateTime timestamp, LogLevel level, String userId, String message) {}
    record FinancialTransaction(String accountId, LocalDateTime timestamp, double amount) {}
    
    enum LogLevel { DEBUG, INFO, WARN, ERROR }
    
    record SensorAnalysis(
        double averageTemperature,
        double maxTemperature,
        Map<String, Double> temperatureBySensor,
        List<SensorReading> anomalies
    ) {}
    
    record LogAnalysis(
        Map<LogLevel, Long> countByLevel,
        Map<LocalDateTime, Long> errorsByHour,
        List<String> topErrorUsers,
        Map<String, Long> errorPatterns
    ) {}
    
    record FinancialAnalysis(
        double totalVolume,
        Map<String, Double> volumeByAccount,
        List<FinancialTransaction> suspiciousTransactions,
        Map<LocalDateTime, Long> transactionsByHour
    ) {}
}
```

---

## Exercices pratiques

### Exercice 1 : Système de traitement de flux de données

**Objectif :** Créer un système complet de traitement de flux de données en temps réel.

**Instructions :**
1. Créez des records pour `DataPoint`, `ProcessedData`, et `AnalysisResult`
2. Implémentez un pipeline de traitement avec :
   - Filtrage des données aberrantes
   - Normalisation des valeurs
   - Calcul de statistiques en temps réel
   - Détection d'anomalies
3. Utilisez des lambdas et method references pour toutes les transformations
4. Implémentez un système de backpressure pour gérer les pics de données
5. Mesurez les performances avec différents volumes de données

### Exercice 2 : API fonctionnelle pour le traitement d'images

**Objectif :** Concevoir une API fonctionnelle pour le traitement d'images.

**Instructions :**
1. Créez des records pour `Image`, `Pixel`, et `ImageFilter`
2. Implémentez des opérations fonctionnelles :
   - Filtres de couleur (grayscale, sepia, etc.)
   - Opérations géométriques (rotation, redimensionnement)
   - Détection de contours et de formes
3. Utilisez des Function et UnaryOperator pour les transformations
4. Créez des pipelines composables pour les traitements complexes
5. Optimisez les performances avec des Stream parallèles

### Exercice 3 : Système de recommandations fonctionnel

**Objectif :** Implémenter un système de recommandations utilisant la programmation fonctionnelle.

**Instructions :**
1. Créez des records pour `User`, `Item`, `Rating`, et `Recommendation`
2. Implémentez des algorithmes de recommandation :
   - Filtrage collaboratif
   - Recommandations basées sur le contenu
   - Système de scoring personnalisé
3. Utilisez des Predicate pour les filtres et des Function pour les transformations
4. Créez des pipelines de traitement pour différents types de recommandations
5. Implémentez un système de cache fonctionnel pour optimiser les performances

---

## Quiz de validation

### Question 1
Quelle est la différence entre une lambda et une method reference ?

**A)** Aucune différence
**B)** Les method references sont plus concises pour les appels simples
**C)** Les lambdas sont plus rapides
**D)** Les method references ne fonctionnent qu'avec les méthodes statiques

### Question 2
Quel est l'avantage des interfaces fonctionnelles pour les types primitifs ?

**A)** Elles sont plus faciles à utiliser
**B)** Elles évitent l'autoboxing/unboxing
**C)** Elles sont plus rapides à compiler
**D)** Elles permettent plus de paramètres

### Question 3
Qu'est-ce que le backpressure dans les Reactive Streams ?

**A)** La pression exercée par le système
**B)** Le mécanisme de contrôle du flux de données
**C)** La vitesse de traitement des données
**D)** La taille du buffer de données

### Question 4
Quelle est la meilleure pratique pour optimiser un pipeline Stream ?

**A)** Toujours utiliser des Stream parallèles
**B)** Limiter les éléments avant les opérations coûteuses
**C)** Éviter les opérations intermédiaires
**D)** Utiliser des boucles traditionnelles

---

## Résumé du chapitre

### Points clés à retenir

1. **Lambdas et method references** : Améliorent la lisibilité et la concision du code
2. **Interfaces fonctionnelles** : Fournissent des abstractions puissantes pour la programmation fonctionnelle
3. **Stream pipeline** : Permettent un traitement de données déclaratif et composable
4. **Reactive Streams** : Gèrent efficacement les flux de données asynchrones
5. **Traitement de flux** : Les patterns fonctionnels sont idéaux pour l'analyse de données en temps réel

### Bonnes pratiques établies

- Utilisez des method references quand elles améliorent la lisibilité
- Préférez les interfaces fonctionnelles pour les types primitifs
- Composez des pipelines Stream modulaires et réutilisables
- Implémentez le backpressure pour les flux de données volumineux
- Documentez vos transformations fonctionnelles complexes

### Prochaines étapes

Dans le chapitre suivant, nous explorerons :
- La gestion des erreurs et exceptions
- Les bonnes pratiques de logging
- La gestion des erreurs dans les pipelines fonctionnels
- Un projet pratique : système de gestion d'erreurs

### Ressources complémentaires

- [Oracle Lambda Expressions](https://docs.oracle.com/javase/tutorial/java/javaOO/lambdaexpressions.html)
- [Java Flow API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/Flow.html)
- [Reactive Streams Specification](https://www.reactive-streams.org/)

---

**🎯 Défi personnel :** Créez un système de traitement de données en temps réel qui utilise des Reactive Streams pour traiter des millions d'événements. Implémentez le backpressure et mesurez les performances sous charge.

**📝 Journal d'apprentissage :** Notez les avantages de la programmation fonctionnelle que vous avez observés. Dans quels cas préféreriez-vous utiliser des lambdas vs des method references ?
