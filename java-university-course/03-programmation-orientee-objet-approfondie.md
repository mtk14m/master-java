# Chapitre 3 : Programmation orientée objet approfondie

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Maîtriser les concepts avancés de la POO en Java moderne
- Utiliser les records, sealed classes et pattern matching
- Implémenter une encapsulation moderne et l'immutabilité
- Concevoir des hiérarchies de classes robustes
- Appliquer les principes SOLID dans vos designs

## 📚 Table des matières

1. [Classes et objets modernes](#classes-et-objets-modernes)
2. [Encapsulation et immutabilité](#encapsulation-et-immutabilité)
3. [Héritage et polymorphisme](#héritage-et-polymorphisme)
4. [Records : classes de données](#records-classes-de-données)
5. [Sealed classes et interfaces](#sealed-classes-et-interfaces)
6. [Pattern matching avancé](#pattern-matching-avancé)
7. [Exercices pratiques](#exercices-pratiques)
8. [Quiz de validation](#quiz-de-validation)
9. [Résumé du chapitre](#résumé-du-chapitre)

---

## Classes et objets modernes

### 🔍 Explication théorique : Qu'est-ce que la POO ?

La **Programmation Orientée Objet (POO)** est un paradigme qui organise le code autour d'**objets** qui encapsulent des données et des comportements.

**4 piliers fondamentaux :**
- **Encapsulation** : Masquer les détails internes
- **Héritage** : Réutiliser le code existant
- **Polymorphisme** : Un même nom, comportements différents
- **Abstraction** : Modéliser les concepts du monde réel

### Structure d'une classe moderne

```java
/**
 * Représente un utilisateur dans le système.
 * Cette classe démontre les bonnes pratiques de design moderne.
 */
public class User {
    // Champs privés avec initialisation
    private final String id;
    private final String email;
    private final LocalDateTime createdAt;
    private String name;
    private boolean isActive;
    
    // Constructeur principal
    public User(String id, String email, String name) {
        this.id = Objects.requireNonNull(id, "ID cannot be null");
        this.email = validateEmail(email);
        this.name = Objects.requireNonNull(name, "Name cannot be null");
        this.createdAt = LocalDateTime.now();
        this.isActive = true;
    }
    
    // Constructeur de copie
    public User(User other) {
        this.id = other.id;
        this.email = other.email;
        this.name = other.name;
        this.createdAt = other.createdAt;
        this.isActive = other.isActive;
    }
    
    // Getters (seulement ceux nécessaires)
    public String getId() { return id; }
    public String getEmail() { return email; }
    public String getName() { return name; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public boolean isActive() { return isActive; }
    
    // Setters avec validation
    public void setName(String name) {
        this.name = Objects.requireNonNull(name, "Name cannot be null");
    }
    
    public void setActive(boolean active) {
        this.isActive = active;
    }
    
    // Méthodes métier
    public void activate() {
        this.isActive = true;
    }
    
    public void deactivate() {
        this.isActive = false;
    }
    
    // Méthodes utilitaires
    private String validateEmail(String email) {
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        return email;
    }
    
    // equals, hashCode, toString
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        User user = (User) obj;
        return Objects.equals(id, user.id);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    
    @Override
    public String toString() {
        return String.format("User{id='%s', email='%s', name='%s', active=%s}", 
                           id, email, name, isActive);
    }
}
```

### Classes abstraites modernes

```java
/**
 * Classe abstraite pour les formes géométriques.
 * Démontre l'utilisation des méthodes abstraites et concrètes.
 */
public abstract class Shape {
    protected final String name;
    protected final Color color;
    
    protected Shape(String name, Color color) {
        this.name = Objects.requireNonNull(name);
        this.color = Objects.requireNonNull(color);
    }
    
    // Méthodes abstraites (doivent être implémentées)
    public abstract double getArea();
    public abstract double getPerimeter();
    
    // Méthodes concrètes (partagées)
    public String getName() { return name; }
    public Color getColor() { return color; }
    
    public void draw() {
        System.out.printf("Drawing %s %s with area %.2f%n", 
                         color, name, getArea());
    }
    
    // Méthode template
    public final void displayInfo() {
        System.out.println("=== Shape Information ===");
        System.out.println("Name: " + name);
        System.out.println("Color: " + color);
        System.out.println("Area: " + getArea());
        System.out.println("Perimeter: " + getPerimeter());
        draw();
    }
}
```

---

## Encapsulation et immutabilité

### Principe d'encapsulation moderne

```java
/**
 * Exemple d'encapsulation moderne avec validation et invariants.
 */
public class BankAccount {
    private final String accountNumber;
    private final String ownerName;
    private BigDecimal balance;
    private final LocalDateTime createdAt;
    private LocalDateTime lastModified;
    
    // Invariant : balance ne peut jamais être négative
    public BankAccount(String accountNumber, String ownerName, BigDecimal initialBalance) {
        this.accountNumber = validateAccountNumber(accountNumber);
        this.ownerName = Objects.requireNonNull(ownerName);
        this.balance = validateBalance(initialBalance);
        this.createdAt = LocalDateTime.now();
        this.lastModified = createdAt;
    }
    
    // Méthodes publiques contrôlées
    public void deposit(BigDecimal amount) {
        BigDecimal validatedAmount = validateAmount(amount);
        this.balance = this.balance.add(validatedAmount);
        updateLastModified();
    }
    
    public void withdraw(BigDecimal amount) {
        BigDecimal validatedAmount = validateAmount(amount);
        if (this.balance.compareTo(validatedAmount) < 0) {
            throw new InsufficientFundsException("Insufficient funds for withdrawal");
        }
        this.balance = this.balance.subtract(validatedAmount);
        updateLastModified();
    }
    
    // Getters avec protection
    public BigDecimal getBalance() {
        return balance; // BigDecimal est immutable
    }
    
    public String getAccountNumber() { return accountNumber; }
    public String getOwnerName() { return ownerName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getLastModified() { return lastModified; }
    
    // Méthodes privées de validation
    private String validateAccountNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.length() != 10) {
            throw new IllegalArgumentException("Account number must be 10 digits");
        }
        return accountNumber;
    }
    
    private BigDecimal validateBalance(BigDecimal balance) {
        if (balance == null || balance.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Balance cannot be negative");
        }
        return balance;
    }
    
    private BigDecimal validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        return amount;
    }
    
    private void updateLastModified() {
        this.lastModified = LocalDateTime.now();
    }
}
```

### Classes immutables avec Builder Pattern

```java
/**
 * Exemple d'une classe immuable utilisant le Builder Pattern.
 */
public final class ImmutablePerson {
    private final String firstName;
    private final String lastName;
    private final String email;
    private final LocalDate birthDate;
    private final List<String> hobbies;
    
    private ImmutablePerson(Builder builder) {
        this.firstName = builder.firstName;
        this.lastName = builder.lastName;
        this.email = builder.email;
        this.birthDate = builder.birthDate;
        this.hobbies = List.copyOf(builder.hobbies); // Copie défensive
    }
    
    // Getters
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public LocalDate getBirthDate() { return birthDate; }
    public List<String> getHobbies() { return hobbies; }
    
    // Builder class
    public static class Builder {
        private String firstName;
        private String lastName;
        private String email;
        private LocalDate birthDate;
        private List<String> hobbies = new ArrayList<>();
        
        public Builder firstName(String firstName) {
            this.firstName = Objects.requireNonNull(firstName);
            return this;
        }
        
        public Builder lastName(String lastName) {
            this.lastName = Objects.requireNonNull(lastName);
            return this;
        }
        
        public Builder email(String email) {
            this.email = validateEmail(email);
            return this;
        }
        
        public Builder birthDate(LocalDate birthDate) {
            this.birthDate = Objects.requireNonNull(birthDate);
            return this;
        }
        
        public Builder addHobby(String hobby) {
            this.hobbies.add(Objects.requireNonNull(hobby));
            return this;
        }
        
        public Builder hobbies(List<String> hobbies) {
            this.hobbies = new ArrayList<>(Objects.requireNonNull(hobbies));
            return this;
        }
        
        public ImmutablePerson build() {
            validateRequiredFields();
            return new ImmutablePerson(this);
        }
        
        private void validateRequiredFields() {
            if (firstName == null || lastName == null || email == null) {
                throw new IllegalStateException("Required fields missing");
            }
        }
        
        private String validateEmail(String email) {
            if (email == null || !email.contains("@")) {
                throw new IllegalArgumentException("Invalid email");
            }
            return email;
        }
    }
    
    // Utilisation
    public static void main(String[] args) {
        ImmutablePerson person = new ImmutablePerson.Builder()
            .firstName("Alice")
            .lastName("Johnson")
            .email("alice@example.com")
            .birthDate(LocalDate.of(1990, 5, 15))
            .addHobby("Reading")
            .addHobby("Swimming")
            .build();
    }
}
```

---

## Héritage et polymorphisme

### Hiérarchie de classes avec polymorphisme

```java
// Interface pour les animaux
public interface Animal {
    String makeSound();
    void move();
    boolean isDangerous();
}

// Classe abstraite de base
public abstract class Mammal implements Animal {
    protected final String name;
    protected final int age;
    protected final double weight;
    
    protected Mammal(String name, int age, double weight) {
        this.name = name;
        this.age = age;
        this.weight = weight;
    }
    
    // Méthode concrète partagée
    @Override
    public void move() {
        System.out.println(name + " is walking");
    }
    
    // Méthodes abstraites
    public abstract String getSpecies();
    public abstract String getHabitat();
    
    // Getters
    public String getName() { return name; }
    public int getAge() { return age; }
    public double getWeight() { return weight; }
}

// Implémentations concrètes
public class Dog extends Mammal {
    private final String breed;
    
    public Dog(String name, int age, double weight, String breed) {
        super(name, age, weight);
        this.breed = breed;
    }
    
    @Override
    public String makeSound() {
        return "Woof!";
    }
    
    @Override
    public boolean isDangerous() {
        return weight > 30.0; // Gros chiens considérés comme potentiellement dangereux
    }
    
    @Override
    public String getSpecies() {
        return "Canis lupus familiaris";
    }
    
    @Override
    public String getHabitat() {
        return "Domestic";
    }
    
    public String getBreed() { return breed; }
    
    // Méthode spécifique aux chiens
    public void fetch() {
        System.out.println(name + " is fetching!");
    }
}

public class Cat extends Mammal {
    private final boolean isIndoor;
    
    public Cat(String name, int age, double weight, boolean isIndoor) {
        super(name, age, weight);
        this.isIndoor = isIndoor;
    }
    
    @Override
    public String makeSound() {
        return "Meow!";
    }
    
    @Override
    public boolean isDangerous() {
        return false; // Les chats domestiques ne sont généralement pas dangereux
    }
    
    @Override
    public String getSpecies() {
        return "Felis catus";
    }
    
    @Override
    public String getHabitat() {
        return isIndoor ? "Indoor" : "Outdoor";
    }
    
    public boolean isIndoor() { return isIndoor; }
    
    // Méthode spécifique aux chats
    public void purr() {
        System.out.println(name + " is purring...");
    }
}
```

### Polymorphisme en action

```java
public class AnimalShelter {
    private final List<Animal> animals = new ArrayList<>();
    
    public void addAnimal(Animal animal) {
        animals.add(animal);
    }
    
    public void makeAllAnimalsSound() {
        for (Animal animal : animals) {
            System.out.println(animal.getName() + " says: " + animal.makeSound());
        }
    }
    
    public void moveAllAnimals() {
        for (Animal animal : animals) {
            animal.move();
        }
    }
    
    public List<Animal> getDangerousAnimals() {
        return animals.stream()
            .filter(Animal::isDangerous)
            .toList();
    }
    
    // Utilisation du polymorphisme avec pattern matching
    public void performSpecialActions() {
        for (Animal animal : animals) {
            switch (animal) {
                case Dog dog -> dog.fetch();
                case Cat cat -> cat.purr();
                default -> System.out.println("No special action for " + animal.getName());
            }
        }
    }
}
```

---

## Records : classes de données

### 🔍 Explication théorique : Pourquoi les Records ?

Les **Records** (Java 14+) résolvent le problème des **classes de données** répétitives. Avant les records, créer une classe simple pour transporter des données nécessitait beaucoup de code boilerplate.

**Problème résolu** : Classes avec seulement des champs, getters, constructeur, equals, hashCode, toString
**Solution Records** : Génération automatique de tout le code nécessaire

**Avantages** : Code concis, immutabilité par défaut, lisibilité améliorée

### Records de base

```java
/**
 * Record simple pour représenter un point 2D.
 */
public record Point(int x, int y) {
    // Constructeur compact avec validation
    public Point {
        if (x < 0 || y < 0) {
            throw new IllegalArgumentException("Coordinates must be non-negative");
        }
    }
    
    // Méthodes d'instance
    public double distanceFromOrigin() {
        return Math.sqrt(x * x + y * y);
    }
    
    public Point translate(int dx, int dy) {
        return new Point(x + dx, y + dy);
    }
    
    // Méthode statique
    public static Point origin() {
        return new Point(0, 0);
    }
}
```

### Records complexes avec composition

```java
/**
 * Record pour représenter une adresse complète.
 */
public record Address(
    String street,
    String city,
    String state,
    String zipCode,
    String country
) {
    public Address {
        Objects.requireNonNull(street, "Street cannot be null");
        Objects.requireNonNull(city, "City cannot be null");
        Objects.requireNonNull(state, "State cannot be null");
        Objects.requireNonNull(zipCode, "Zip code cannot be null");
        Objects.requireNonNull(country, "Country cannot be null");
    }
    
    public String getFullAddress() {
        return String.format("%s, %s, %s %s, %s", 
                            street, city, state, zipCode, country);
    }
    
    public boolean isInCountry(String countryCode) {
        return this.country.equalsIgnoreCase(countryCode);
    }
}

/**
 * Record pour représenter un utilisateur avec adresse.
 */
public record User(
    String id,
    String firstName,
    String lastName,
    String email,
    Address address,
    LocalDateTime createdAt
) {
    public User {
        Objects.requireNonNull(id, "ID cannot be null");
        Objects.requireNonNull(firstName, "First name cannot be null");
        Objects.requireNonNull(lastName, "Last name cannot be null");
        Objects.requireNonNull(email, "Email cannot be null");
        Objects.requireNonNull(address, "Address cannot be null");
        Objects.requireNonNull(createdAt, "Created at cannot be null");
        
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }
    
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public User withNewEmail(String newEmail) {
        return new User(id, firstName, lastName, newEmail, address, createdAt);
    }
    
    public User withNewAddress(Address newAddress) {
        return new User(id, firstName, lastName, email, newAddress, createdAt);
    }
}
```

### Records avec génériques

```java
/**
 * Record générique pour représenter une paire de valeurs.
 */
public record Pair<T, U>(T first, U second) {
    public Pair {
        Objects.requireNonNull(first, "First element cannot be null");
        Objects.requireNonNull(second, "Second element cannot be null");
    }
    
    public <V> Pair<V, U> mapFirst(Function<T, V> mapper) {
        return new Pair<>(mapper.apply(first), second);
    }
    
    public <V> Pair<T, V> mapSecond(Function<U, V> mapper) {
        return new Pair<>(first, mapper.apply(second));
    }
    
    public Pair<U, T> swap() {
        return new Pair<>(second, first);
    }
}

// Utilisation
public class PairExample {
    public static void main(String[] args) {
        Pair<String, Integer> nameAge = new Pair<>("Alice", 25);
        Pair<Integer, String> swapped = nameAge.swap();
        
        Pair<String, String> nameEmail = nameAge.mapSecond(age -> "age-" + age);
    }
}
```

---

## Sealed classes et interfaces

### Sealed classes pour contrôler l'héritage

```java
/**
 * Sealed class pour représenter différents types de véhicules.
 */
public sealed class Vehicle 
    permits Car, Motorcycle, Truck, Bicycle {
    
    protected final String brand;
    protected final String model;
    protected final int year;
    
    protected Vehicle(String brand, String model, int year) {
        this.brand = brand;
        this.model = model;
        this.year = year;
    }
    
    public abstract double getMaxSpeed();
    public abstract int getWheelCount();
    
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getYear() { return year; }
}

/**
 * Classe finale pour les voitures.
 */
public final class Car extends Vehicle {
    private final int doors;
    private final String fuelType;
    
    public Car(String brand, String model, int year, int doors, String fuelType) {
        super(brand, model, year);
        this.doors = doors;
        this.fuelType = fuelType;
    }
    
    @Override
    public double getMaxSpeed() {
        return 200.0; // km/h
    }
    
    @Override
    public int getWheelCount() {
        return 4;
    }
    
    public int getDoors() { return doors; }
    public String getFuelType() { return fuelType; }
}

/**
 * Classe finale pour les motos.
 */
public final class Motorcycle extends Vehicle {
    private final boolean hasWindshield;
    
    public Motorcycle(String brand, String model, int year, boolean hasWindshield) {
        super(brand, model, year);
        this.hasWindshield = hasWindshield;
    }
    
    @Override
    public double getMaxSpeed() {
        return 300.0; // km/h
    }
    
    @Override
    public int getWheelCount() {
        return 2;
    }
    
    public boolean hasWindshield() { return hasWindshield; }
}

/**
 * Classe sealed pour les camions (peut avoir des sous-classes).
 */
public sealed class Truck extends Vehicle 
    permits PickupTruck, SemiTruck {
    
    protected final double cargoCapacity;
    
    protected Truck(String brand, String model, int year, double cargoCapacity) {
        super(brand, model, year);
        this.cargoCapacity = cargoCapacity;
    }
    
    @Override
    public double getMaxSpeed() {
        return 120.0; // km/h
    }
    
    @Override
    public int getWheelCount() {
        return 6;
    }
    
    public double getCargoCapacity() { return cargoCapacity; }
}

public final class PickupTruck extends Truck {
    private final boolean hasFourWheelDrive;
    
    public PickupTruck(String brand, String model, int year, 
                      double cargoCapacity, boolean hasFourWheelDrive) {
        super(brand, model, year, cargoCapacity);
        this.hasFourWheelDrive = hasFourWheelDrive;
    }
    
    public boolean hasFourWheelDrive() { return hasFourWheelDrive; }
}

public final class SemiTruck extends Truck {
    private final int trailerCount;
    
    public SemiTruck(String brand, String model, int year, 
                    double cargoCapacity, int trailerCount) {
        super(brand, model, year, cargoCapacity);
        this.trailerCount = trailerCount;
    }
    
    public int getTrailerCount() { return trailerCount; }
}

public final class Bicycle extends Vehicle {
    private final int gears;
    
    public Bicycle(String brand, String model, int year, int gears) {
        super(brand, model, year);
        this.gears = gears;
    }
    
    @Override
    public double getMaxSpeed() {
        return 50.0; // km/h
    }
    
    @Override
    public int getWheelCount() {
        return 2;
    }
    
    public int getGears() { return gears; }
}
```

### Sealed interfaces

```java
/**
 * Sealed interface pour différents types de paiements.
 */
public sealed interface PaymentMethod 
    permits CreditCard, DebitCard, PayPal, BankTransfer {
    
    String getAccountIdentifier();
    boolean isSecure();
    double getProcessingFee();
}

public record CreditCard(String cardNumber, String expiryDate, String cvv) 
    implements PaymentMethod {
    
    public CreditCard {
        Objects.requireNonNull(cardNumber);
        Objects.requireNonNull(expiryDate);
        Objects.requireNonNull(cvv);
    }
    
    @Override
    public String getAccountIdentifier() {
        return "****" + cardNumber.substring(cardNumber.length() - 4);
    }
    
    @Override
    public boolean isSecure() {
        return cvv.length() == 3 && cardNumber.length() >= 13;
    }
    
    @Override
    public double getProcessingFee() {
        return 0.03; // 3%
    }
}

public record PayPal(String email) implements PaymentMethod {
    public PayPal {
        Objects.requireNonNull(email);
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Invalid email");
        }
    }
    
    @Override
    public String getAccountIdentifier() {
        return email;
    }
    
    @Override
    public boolean isSecure() {
        return true; // PayPal gère la sécurité
    }
    
    @Override
    public double getProcessingFee() {
        return 0.029; // 2.9%
    }
}
```

---

## Pattern matching avancé

### Pattern matching avec switch expressions

```java
/**
 * Utilisation du pattern matching avec les sealed classes.
 */
public class VehicleProcessor {
    
    public String processVehicle(Vehicle vehicle) {
        return switch (vehicle) {
            case Car car -> String.format(
                "Car: %s %s (%d) with %d doors, max speed %.1f km/h",
                car.getBrand(), car.getModel(), car.getYear(),
                car.getDoors(), car.getMaxSpeed()
            );
            
            case Motorcycle motorcycle -> String.format(
                "Motorcycle: %s %s (%d), windshield: %s, max speed %.1f km/h",
                motorcycle.getBrand(), motorcycle.getModel(), motorcycle.getYear(),
                motorcycle.hasWindshield() ? "yes" : "no", motorcycle.getMaxSpeed()
            );
            
            case Truck truck -> String.format(
                "Truck: %s %s (%d), cargo capacity: %.1f tons, max speed %.1f km/h",
                truck.getBrand(), truck.getModel(), truck.getYear(),
                truck.getCargoCapacity(), truck.getMaxSpeed()
            );
            
            case Bicycle bicycle -> String.format(
                "Bicycle: %s %s (%d) with %d gears, max speed %.1f km/h",
                bicycle.getBrand(), bicycle.getModel(), bicycle.getYear(),
                bicycle.getGears(), bicycle.getMaxSpeed()
            );
        };
    }
    
    public double calculateInsurancePremium(Vehicle vehicle) {
        return switch (vehicle) {
            case Car car -> {
                double basePremium = 1000.0;
                double speedFactor = car.getMaxSpeed() / 100.0;
                double doorFactor = car.getDoors() * 50.0;
                yield basePremium + speedFactor + doorFactor;
            }
            
            case Motorcycle motorcycle -> {
                double basePremium = 800.0;
                double speedFactor = motorcycle.getMaxSpeed() / 50.0;
                double windshieldDiscount = motorcycle.hasWindshield() ? 50.0 : 0.0;
                yield basePremium + speedFactor - windshieldDiscount;
            }
            
            case Truck truck -> {
                double basePremium = 2000.0;
                double cargoFactor = truck.getCargoCapacity() * 100.0;
                yield basePremium + cargoFactor;
            }
            
            case Bicycle bicycle -> {
                double basePremium = 100.0;
                double gearFactor = bicycle.getGears() * 10.0;
                yield basePremium + gearFactor;
            }
        };
    }
}
```

### Pattern matching avec guards

```java
/**
 * Pattern matching avec conditions supplémentaires.
 */
public class PaymentProcessor {
    
    public String processPayment(PaymentMethod paymentMethod, double amount) {
        return switch (paymentMethod) {
            case CreditCard card when card.isSecure() -> {
                double fee = amount * card.getProcessingFee();
                yield String.format("Processing credit card payment: $%.2f (fee: $%.2f)", 
                                  amount, fee);
            }
            
            case CreditCard card -> {
                yield "Credit card payment rejected: security validation failed";
            }
            
            case PayPal paypal when amount > 1000.0 -> {
                double fee = amount * paypal.getProcessingFee();
                yield String.format("Processing PayPal payment: $%.2f (fee: $%.2f)", 
                                  amount, fee);
            }
            
            case PayPal paypal -> {
                yield String.format("PayPal payment processed: $%.2f (no fee)", amount);
            }
            
            case DebitCard debitCard -> {
                yield String.format("Debit card payment processed: $%.2f", amount);
            }
            
            case BankTransfer transfer -> {
                yield String.format("Bank transfer initiated: $%.2f", amount);
            }
        };
    }
}
```

---

## Exercices pratiques

### Exercice 1 : Système de gestion d'étudiants

**Objectif :** Créer un système complet utilisant tous les concepts de POO moderne.

**Instructions :**
1. Créez une sealed class `Person` avec `Student` et `Teacher` comme sous-classes
2. Utilisez des records pour `Course`, `Grade`, et `Address`
3. Implémentez une classe `StudentManagementSystem` avec encapsulation
4. Utilisez le pattern matching pour traiter différents types de personnes
5. Ajoutez des méthodes pour calculer les moyennes et générer des rapports

**Structure suggérée :**
```java
public sealed class Person permits Student, Teacher {
    // Champs communs et méthodes abstraites
}

public record Course(String code, String name, int credits) {}

public record Grade(String studentId, String courseCode, double score) {}

public class StudentManagementSystem {
    // Gestion des étudiants et cours
}
```

### Exercice 2 : Système de bibliothèque

**Objectif :** Concevoir une hiérarchie de classes pour différents types de documents.

**Instructions :**
1. Créez une sealed interface `Document` avec `Book`, `Magazine`, `Journal`
2. Utilisez des records pour `Author`, `Publisher`, `ISBN`
3. Implémentez un système de prêt avec dates et pénalités
4. Utilisez le Builder Pattern pour créer des documents complexes
5. Ajoutez des méthodes de recherche et de tri

### Exercice 3 : Système de commandes e-commerce

**Objectif :** Modéliser un système de commandes avec différents types de produits.

**Instructions :**
1. Créez une sealed class `Product` avec `PhysicalProduct`, `DigitalProduct`, `Service`
2. Utilisez des records pour `Order`, `OrderItem`, `Customer`
3. Implémentez des calculs de prix avec taxes et remises
4. Utilisez le pattern matching pour traiter différents types de produits
5. Ajoutez des validations et des invariants

---

## Quiz de validation

### Question 1
Quelle est la principale différence entre une classe et un record ?

**A)** Les records sont plus rapides
**B)** Les records génèrent automatiquement equals, hashCode, toString
**C)** Les records ne peuvent pas avoir de méthodes
**D)** Les records ne peuvent pas être immutables

### Question 2
Quel est l'avantage des sealed classes ?

**A)** Elles sont plus rapides à compiler
**B)** Elles permettent de contrôler l'héritage
**C)** Elles consomment moins de mémoire
**D)** Elles sont thread-safe par défaut

### Question 3
Dans le pattern matching, que fait le mot-clé `yield` ?

**A)** Il termine l'exécution de la méthode
**B)** Il retourne une valeur dans un switch expression
**C)** Il lance une exception
**D)** Il continue l'exécution

### Question 4
Quelle est la meilleure pratique pour l'encapsulation ?

**A)** Rendre tous les champs publics
**B)** Utiliser des getters/setters pour tous les champs
**C)** Exposer seulement ce qui est nécessaire
**D)** Utiliser des champs package-private

---

## Résumé du chapitre

### Points clés à retenir

1. **Classes modernes** : Utilisez des constructeurs avec validation et des méthodes focalisées
2. **Encapsulation** : Protégez vos données avec des invariants et des validations
3. **Records** : Parfaits pour les classes de données immutables
4. **Sealed classes** : Contrôlent l'héritage et permettent un pattern matching exhaustif
5. **Pattern matching** : Révolutionne la façon de traiter les données avec des switch expressions

### Bonnes pratiques établies

- Utilisez des records pour les DTOs et les classes de données
- Implémentez des invariants dans vos constructeurs
- Préférez la composition à l'héritage quand c'est possible
- Utilisez le pattern matching pour traiter les sealed classes
- Documentez vos interfaces publiques avec JavaDoc

### Prochaines étapes

Dans le chapitre suivant, nous explorerons :
- Les collections modernes et l'API Stream
- Les nouveautés depuis Java 8 à Java 21
- Les performances et optimisations
- Un projet pratique : manipulation de datasets

### Ressources complémentaires

- [Oracle Records Documentation](https://docs.oracle.com/en/java/javase/21/language/records.html)
- [Sealed Classes Guide](https://docs.oracle.com/en/java/javase/21/language/sealed-classes-and-interfaces.html)
- [Pattern Matching Documentation](https://docs.oracle.com/en/java/javase/21/language/pattern-matching.html)

---

**🎯 Défi personnel :** Créez un système de gestion de bibliothèque complet en utilisant uniquement des records, sealed classes et pattern matching. Mesurez les performances et comparez avec une implémentation traditionnelle.

**📝 Journal d'apprentissage :** Notez les avantages et inconvénients des records vs classes traditionnelles que vous avez observés. Dans quels cas préféreriez-vous utiliser des sealed classes ?
