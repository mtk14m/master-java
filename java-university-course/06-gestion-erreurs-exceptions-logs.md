# Chapitre 6 : Gestion des erreurs, exceptions et logs

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Maîtriser la gestion des exceptions checked et unchecked
- Implémenter des stratégies robustes de gestion d'erreurs
- Utiliser efficacement SLF4J et Logback pour le logging
- Concevoir des APIs résilientes aux erreurs
- Intégrer la gestion d'erreurs dans les pipelines fonctionnels

## 📚 Table des matières

1. [Exceptions : checked vs unchecked](#exceptions-checked-vs-unchecked)
2. [Stratégies de gestion d'erreurs](#stratégies-de-gestion-derreurs)
3. [Logging moderne avec SLF4J](#logging-moderne-avec-slf4j)
4. [APIs résilientes](#apis-résilientes)
5. [Gestion d'erreurs dans les Stream](#gestion-derreurs-dans-les-stream)
6. [Exercices pratiques](#exercices-pratiques)
7. [Quiz de validation](#quiz-de-validation)
8. [Résumé du chapitre](#résumé-du-chapitre)

---

## Exceptions : checked vs unchecked

### 🔍 Explication théorique : Pourquoi deux types d'exceptions ?

Java distingue deux types d'exceptions selon leur **nature** et leur **gestion** :

**Checked Exceptions** : Erreurs récupérables, le compilateur force leur gestion
**Unchecked Exceptions** : Erreurs de programmation, généralement non récupérables

Cette distinction permet d'écrire du code plus robuste en forçant la gestion des erreurs prévisibles.

### Comprendre les types d'exceptions

```java
/**
 * Exemples d'exceptions checked et unchecked.
 */
public class ExceptionTypes {
    
    /**
     * Exceptions checked : doivent être gérées explicitement.
     */
    public void demonstrateCheckedExceptions() {
        // IOException est une exception checked
        try {
            Files.readString(Path.of("nonexistent.txt"));
        } catch (IOException e) {
            // Obligatoire : doit être gérée
            System.err.println("File not found: " + e.getMessage());
        }
        
        // SQLException est une exception checked
        try {
            Connection conn = DriverManager.getConnection("jdbc:mysql://localhost/test");
            // Utilisation de la connexion...
        } catch (SQLException e) {
            // Obligatoire : doit être gérée
            System.err.println("Database error: " + e.getMessage());
        }
        
        // ParseException est une exception checked
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            sdf.parse("invalid-date");
        } catch (ParseException e) {
            // Obligatoire : doit être gérée
            System.err.println("Date parsing error: " + e.getMessage());
        }
    }
    
    /**
     * Exceptions unchecked : RuntimeException et ses sous-classes.
     */
    public void demonstrateUncheckedExceptions() {
        // NullPointerException
        String str = null;
        try {
            int length = str.length(); // NullPointerException
        } catch (NullPointerException e) {
            System.err.println("Null pointer: " + e.getMessage());
        }
        
        // IllegalArgumentException
        try {
            if (str == null) {
                throw new IllegalArgumentException("String cannot be null");
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid argument: " + e.getMessage());
        }
        
        // ArrayIndexOutOfBoundsException
        int[] array = {1, 2, 3};
        try {
            int value = array[10]; // ArrayIndexOutOfBoundsException
        } catch (ArrayIndexOutOfBoundsException e) {
            System.err.println("Array index error: " + e.getMessage());
        }
        
        // NumberFormatException
        try {
            int number = Integer.parseInt("not-a-number");
        } catch (NumberFormatException e) {
            System.err.println("Number format error: " + e.getMessage());
        }
    }
    
    /**
     * Création d'exceptions personnalisées.
     */
    public void demonstrateCustomExceptions() {
        try {
            validateAge(-5);
        } catch (InvalidAgeException e) {
            System.err.println("Age validation failed: " + e.getMessage());
        }
        
        try {
            processPayment(-100.0);
        } catch (PaymentException e) {
            System.err.println("Payment processing failed: " + e.getMessage());
            System.err.println("Error code: " + e.getErrorCode());
        }
    }
    
    private void validateAge(int age) throws InvalidAgeException {
        if (age < 0) {
            throw new InvalidAgeException("Age cannot be negative: " + age);
        }
    }
    
    private void processPayment(double amount) throws PaymentException {
        if (amount < 0) {
            throw new PaymentException("Payment amount cannot be negative", "INVALID_AMOUNT");
        }
    }
    
    // Exceptions personnalisées
    static class InvalidAgeException extends Exception {
        public InvalidAgeException(String message) {
            super(message);
        }
    }
    
    static class PaymentException extends Exception {
        private final String errorCode;
        
        public PaymentException(String message, String errorCode) {
            super(message);
            this.errorCode = errorCode;
        }
        
        public String getErrorCode() {
            return errorCode;
        }
    }
}
```

### Bonnes pratiques pour les exceptions

```java
/**
 * Bonnes pratiques pour la gestion des exceptions.
 */
public class ExceptionBestPractices {
    
    /**
     * Gestion appropriée des ressources avec try-with-resources.
     */
    public void properResourceManagement() {
        // ✅ Bon : try-with-resources
        try (FileInputStream fis = new FileInputStream("data.txt");
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
            
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
        // Les ressources sont automatiquement fermées
        
        // ❌ Mauvais : gestion manuelle des ressources
        FileInputStream fis = null;
        BufferedReader reader = null;
        try {
            fis = new FileInputStream("data.txt");
            reader = new BufferedReader(new InputStreamReader(fis));
            // ... traitement
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
        } finally {
            // Risque d'oublier de fermer les ressources
            try {
                if (reader != null) reader.close();
                if (fis != null) fis.close();
            } catch (IOException e) {
                // Gestion des erreurs de fermeture
            }
        }
    }
    
    /**
     * Propagation appropriée des exceptions.
     */
    public void properExceptionPropagation() {
        try {
            processUserData("invalid-data");
        } catch (ValidationException e) {
            // Gestion au niveau approprié
            System.err.println("Validation failed: " + e.getMessage());
            // Log l'erreur pour le debugging
            logError("User data validation failed", e);
        }
    }
    
    private void processUserData(String data) throws ValidationException {
        try {
            validateData(data);
            transformData(data);
        } catch (IllegalArgumentException e) {
            // Transformation d'une exception en exception métier
            throw new ValidationException("Invalid user data: " + e.getMessage(), e);
        }
    }
    
    private void validateData(String data) {
        if (data == null || data.trim().isEmpty()) {
            throw new IllegalArgumentException("Data cannot be null or empty");
        }
    }
    
    private void transformData(String data) {
        // Transformation des données
    }
    
    private void logError(String message, Exception e) {
        // Logging de l'erreur
        System.err.println(message + ": " + e.getMessage());
    }
    
    /**
     * Gestion des exceptions avec des valeurs de retour.
     */
    public Optional<String> safeDataProcessing(String input) {
        try {
            String processed = processData(input);
            return Optional.of(processed);
        } catch (ProcessingException e) {
            // Retour d'une valeur vide au lieu de propager l'exception
            logError("Data processing failed", e);
            return Optional.empty();
        }
    }
    
    private String processData(String input) throws ProcessingException {
        if (input == null) {
            throw new ProcessingException("Input cannot be null");
        }
        return input.toUpperCase();
    }
    
    static class ValidationException extends Exception {
        public ValidationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    
    static class ProcessingException extends Exception {
        public ProcessingException(String message) {
            super(message);
        }
    }
}
```

---

## Stratégies de gestion d'erreurs

### Pattern Result pour la gestion d'erreurs

```java
/**
 * Pattern Result pour une gestion d'erreurs fonctionnelle.
 */
public class ResultPattern {
    
    /**
     * Classe Result pour encapsuler succès ou échec.
     */
    public sealed interface Result<T> {
        record Success<T>(T value) implements Result<T> {}
        record Failure<T>(String error, Throwable cause) implements Result<T> {}
        
        // Méthodes utilitaires
        default boolean isSuccess() {
            return this instanceof Success;
        }
        
        default boolean isFailure() {
            return this instanceof Failure;
        }
        
        default T getValue() {
            return switch (this) {
                case Success<T> success -> success.value();
                case Failure<T> failure -> throw new IllegalStateException("Cannot get value from failure: " + failure.error());
            };
        }
        
        default String getError() {
            return switch (this) {
                case Success<T> success -> null;
                case Failure<T> failure -> failure.error();
            };
        }
        
        // Transformation fonctionnelle
        default <U> Result<U> map(Function<T, U> mapper) {
            return switch (this) {
                case Success<T> success -> new Success<>(mapper.apply(success.value()));
                case Failure<T> failure -> new Failure<>(failure.error(), failure.cause());
            };
        }
        
        default <U> Result<U> flatMap(Function<T, Result<U>> mapper) {
            return switch (this) {
                case Success<T> success -> mapper.apply(success.value());
                case Failure<T> failure -> new Failure<>(failure.error(), failure.cause());
            };
        }
        
        default Result<T> orElse(T defaultValue) {
            return switch (this) {
                case Success<T> success -> success;
                case Failure<T> failure -> new Success<>(defaultValue);
            };
        }
        
        default Result<T> orElseGet(Supplier<T> supplier) {
            return switch (this) {
                case Success<T> success -> success;
                case Failure<T> failure -> new Success<>(supplier.get());
            };
        }
    }
    
    /**
     * Utilisation du pattern Result.
     */
    public void demonstrateResultPattern() {
        // Opérations qui peuvent échouer
        Result<String> result1 = parseInteger("123");
        Result<String> result2 = parseInteger("abc");
        Result<String> result3 = parseInteger("456");
        
        // Chaînage d'opérations
        Result<Integer> finalResult = result1
            .map(Integer::parseInt)
            .flatMap(this::validateRange)
            .map(n -> n * 2);
        
        // Gestion des résultats
        if (finalResult.isSuccess()) {
            System.out.println("Success: " + finalResult.getValue());
        } else {
            System.err.println("Error: " + finalResult.getError());
        }
        
        // Combinaison de résultats
        Result<String> combined = combineResults(result1, result2, result3);
        System.out.println("Combined result: " + combined);
    }
    
    private Result<String> parseInteger(String input) {
        try {
            Integer.parseInt(input);
            return new Result.Success<>(input);
        } catch (NumberFormatException e) {
            return new Result.Failure<>("Invalid number: " + input, e);
        }
    }
    
    private Result<Integer> validateRange(Integer value) {
        if (value >= 0 && value <= 1000) {
            return new Result.Success<>(value);
        } else {
            return new Result.Failure<>("Value out of range: " + value, null);
        }
    }
    
    private Result<String> combineResults(Result<String> r1, Result<String> r2, Result<String> r3) {
        if (r1.isFailure()) return r1;
        if (r2.isFailure()) return r2;
        if (r3.isFailure()) return r3;
        
        return new Result.Success<>(
            r1.getValue() + ", " + r2.getValue() + ", " + r3.getValue()
        );
    }
}
```

### Retry et Circuit Breaker patterns

```java
/**
 * Patterns de résilience pour la gestion d'erreurs.
 */
public class ResiliencePatterns {
    
    /**
     * Pattern Retry avec backoff exponentiel.
     */
    public <T> T retryWithBackoff(Supplier<T> operation, int maxRetries, long baseDelayMs) {
        Exception lastException = null;
        
        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            try {
                return operation.get();
            } catch (Exception e) {
                lastException = e;
                
                if (attempt == maxRetries) {
                    break; // Dernière tentative échouée
                }
                
                // Backoff exponentiel avec jitter
                long delay = baseDelayMs * (1L << attempt) + (long) (Math.random() * 1000);
                try {
                    Thread.sleep(delay);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Retry interrupted", ie);
                }
            }
        }
        
        throw new RuntimeException("Operation failed after " + maxRetries + " retries", lastException);
    }
    
    /**
     * Circuit Breaker pattern.
     */
    public static class CircuitBreaker<T> {
        private enum State { CLOSED, OPEN, HALF_OPEN }
        
        private State state = State.CLOSED;
        private int failureCount = 0;
        private long lastFailureTime = 0;
        private final int failureThreshold;
        private final long timeoutMs;
        
        public CircuitBreaker(int failureThreshold, long timeoutMs) {
            this.failureThreshold = failureThreshold;
            this.timeoutMs = timeoutMs;
        }
        
        public T execute(Supplier<T> operation) {
            if (state == State.OPEN) {
                if (System.currentTimeMillis() - lastFailureTime > timeoutMs) {
                    state = State.HALF_OPEN;
                } else {
                    throw new RuntimeException("Circuit breaker is OPEN");
                }
            }
            
            try {
                T result = operation.get();
                onSuccess();
                return result;
            } catch (Exception e) {
                onFailure();
                throw e;
            }
        }
        
        private void onSuccess() {
            failureCount = 0;
            state = State.CLOSED;
        }
        
        private void onFailure() {
            failureCount++;
            lastFailureTime = System.currentTimeMillis();
            
            if (failureCount >= failureThreshold) {
                state = State.OPEN;
            }
        }
        
        public State getState() {
            return state;
        }
    }
    
    /**
     * Utilisation des patterns de résilience.
     */
    public void demonstrateResiliencePatterns() {
        // Retry pattern
        String result = retryWithBackoff(() -> {
            // Simulation d'une opération qui peut échouer
            if (Math.random() < 0.7) {
                throw new RuntimeException("Temporary failure");
            }
            return "Success!";
        }, 3, 1000);
        
        System.out.println("Retry result: " + result);
        
        // Circuit breaker pattern
        CircuitBreaker<String> circuitBreaker = new CircuitBreaker<>(3, 5000);
        
        for (int i = 0; i < 10; i++) {
            try {
                String cbResult = circuitBreaker.execute(() -> {
                    if (Math.random() < 0.8) {
                        throw new RuntimeException("Service unavailable");
                    }
                    return "Service response";
                });
                System.out.println("Circuit breaker result: " + cbResult);
            } catch (Exception e) {
                System.out.println("Circuit breaker state: " + circuitBreaker.getState() + 
                                 ", Error: " + e.getMessage());
            }
        }
    }
}
```

---

## Logging moderne avec SLF4J

### 🔍 Explication théorique : Pourquoi SLF4J ?

**SLF4J** (Simple Logging Facade for Java) est une façade qui permet de **découpler** le code de l'implémentation de logging spécifique.

**Avantages** : Flexibilité, performance, simplicité d'usage
**Implémentations** : Logback (recommandé), Log4j2, Java Util Logging

### Configuration et utilisation de SLF4J

```java
/**
 * Exemples d'utilisation de SLF4J pour le logging.
 */
public class LoggingExamples {
    
    // Logger statique
    private static final Logger logger = LoggerFactory.getLogger(LoggingExamples.class);
    
    /**
     * Utilisation basique du logging.
     */
    public void basicLogging() {
        // Différents niveaux de log
        logger.trace("Trace message - très détaillé");
        logger.debug("Debug message - informations de debugging");
        logger.info("Info message - informations générales");
        logger.warn("Warning message - avertissements");
        logger.error("Error message - erreurs");
        
        // Logging avec paramètres (plus efficace)
        String user = "Alice";
        int age = 25;
        logger.info("User {} is {} years old", user, age);
        
        // Logging conditionnel
        if (logger.isDebugEnabled()) {
            logger.debug("Expensive debug operation: {}", expensiveOperation());
        }
    }
    
    /**
     * Logging avec exceptions.
     */
    public void loggingWithExceptions() {
        try {
            riskyOperation();
        } catch (Exception e) {
            // Log de l'exception avec stack trace
            logger.error("Error in risky operation", e);
            
            // Log avec message personnalisé
            logger.error("Failed to process user data for user: {}", "Alice", e);
        }
    }
    
    /**
     * Logging structuré avec MDC (Mapped Diagnostic Context).
     */
    public void structuredLogging() {
        // Ajout de contexte
        MDC.put("userId", "12345");
        MDC.put("requestId", UUID.randomUUID().toString());
        MDC.put("operation", "userLogin");
        
        try {
            logger.info("User login attempt");
            
            // Simulation d'opérations
            validateUser("Alice");
            updateLastLogin("Alice");
            
            logger.info("User login successful");
        } catch (Exception e) {
            logger.error("User login failed", e);
        } finally {
            // Nettoyage du contexte
            MDC.clear();
        }
    }
    
    /**
     * Logging avec des objets complexes.
     */
    public void loggingComplexObjects() {
        User user = new User("Alice", 25, "alice@example.com");
        
        // Logging d'un objet (nécessite toString())
        logger.info("Processing user: {}", user);
        
        // Logging avec des détails spécifiques
        logger.info("User details - Name: {}, Age: {}, Email: {}", 
                   user.getName(), user.getAge(), user.getEmail());
        
        // Logging conditionnel avec des objets coûteux
        if (logger.isTraceEnabled()) {
            logger.trace("Full user object: {}", user);
        }
    }
    
    /**
     * Logging de performance.
     */
    public void performanceLogging() {
        long startTime = System.currentTimeMillis();
        
        try {
            // Simulation d'une opération coûteuse
            Thread.sleep(100);
            
            long duration = System.currentTimeMillis() - startTime;
            logger.info("Operation completed in {} ms", duration);
            
            // Logging avec seuils
            if (duration > 1000) {
                logger.warn("Slow operation detected: {} ms", duration);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Operation interrupted", e);
        }
    }
    
    private void riskyOperation() throws Exception {
        if (Math.random() < 0.5) {
            throw new RuntimeException("Random failure");
        }
    }
    
    private String expensiveOperation() {
        // Simulation d'une opération coûteuse
        return "Expensive result";
    }
    
    private void validateUser(String username) {
        logger.debug("Validating user: {}", username);
    }
    
    private void updateLastLogin(String username) {
        logger.debug("Updating last login for user: {}", username);
    }
    
    static class User {
        private final String name;
        private final int age;
        private final String email;
        
        public User(String name, int age, String email) {
            this.name = name;
            this.age = age;
            this.email = email;
        }
        
        public String getName() { return name; }
        public int getAge() { return age; }
        public String getEmail() { return email; }
        
        @Override
        public String toString() {
            return String.format("User{name='%s', age=%d, email='%s'}", name, age, email);
        }
    }
}
```

### Configuration Logback

```xml
<!-- logback.xml - Configuration Logback -->
<configuration>
    <!-- Console appender -->
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <!-- File appender -->
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>logs/application.log</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>logs/application.%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>30</maxHistory>
        </rollingPolicy>
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern>
        </encoder>
    </appender>
    
    <!-- JSON appender pour l'analyse -->
    <appender name="JSON" class="ch.qos.logback.core.ConsoleAppender">
        <encoder class="net.logstash.logback.encoder.LoggingEventCompositeJsonEncoder">
            <providers>
                <timestamp/>
                <logLevel/>
                <loggerName/>
                <message/>
                <mdc/>
                <stackTrace/>
            </providers>
        </encoder>
    </appender>
    
    <!-- Configuration des niveaux -->
    <logger name="com.example" level="DEBUG"/>
    <logger name="org.springframework" level="INFO"/>
    <logger name="org.hibernate" level="WARN"/>
    
    <!-- Root logger -->
    <root level="INFO">
        <appender-ref ref="CONSOLE"/>
        <appender-ref ref="FILE"/>
    </root>
</configuration>
```

---

## APIs résilientes

### Design d'APIs robustes

```java
/**
 * Exemples d'APIs résilientes aux erreurs.
 */
public class ResilientAPIs {
    
    private static final Logger logger = LoggerFactory.getLogger(ResilientAPIs.class);
    
    /**
     * API avec gestion d'erreurs robuste.
     */
    public static class UserService {
        private final UserRepository userRepository;
        private final EmailService emailService;
        private final CircuitBreaker<Boolean> emailCircuitBreaker;
        
        public UserService(UserRepository userRepository, EmailService emailService) {
            this.userRepository = userRepository;
            this.emailService = emailService;
            this.emailCircuitBreaker = new CircuitBreaker<>(5, 30000); // 5 échecs, 30s timeout
        }
        
        /**
         * Création d'utilisateur avec gestion d'erreurs complète.
         */
        public Result<User> createUser(CreateUserRequest request) {
            try {
                // Validation
                ValidationResult validation = validateUserRequest(request);
                if (!validation.isValid()) {
                    return new Result.Failure<>(validation.getErrorMessage(), null);
                }
                
                // Sauvegarde utilisateur
                User user = userRepository.save(new User(
                    request.getName(),
                    request.getEmail(),
                    request.getAge()
                ));
                
                // Envoi d'email (non critique)
                sendWelcomeEmailAsync(user);
                
                logger.info("User created successfully: {}", user.getId());
                return new Result.Success<>(user);
                
            } catch (DuplicateEmailException e) {
                logger.warn("Duplicate email attempt: {}", request.getEmail());
                return new Result.Failure<>("Email already exists", e);
            } catch (DatabaseException e) {
                logger.error("Database error creating user", e);
                return new Result.Failure<>("Unable to create user", e);
            } catch (Exception e) {
                logger.error("Unexpected error creating user", e);
                return new Result.Failure<>("Internal error", e);
            }
        }
        
        /**
         * Récupération d'utilisateur avec fallback.
         */
        public Optional<User> getUserById(String id) {
            try {
                return userRepository.findById(id);
            } catch (DatabaseException e) {
                logger.error("Database error retrieving user: {}", id, e);
                // Fallback vers cache ou service externe
                return getUserFromCache(id);
            }
        }
        
        /**
         * Mise à jour d'utilisateur avec retry.
         */
        public Result<User> updateUser(String id, UpdateUserRequest request) {
            return retryOperation(() -> {
                try {
                    User existingUser = userRepository.findById(id)
                        .orElseThrow(() -> new UserNotFoundException("User not found: " + id));
                    
                    User updatedUser = existingUser.withUpdates(request);
                    User savedUser = userRepository.save(updatedUser);
                    
                    logger.info("User updated successfully: {}", id);
                    return new Result.Success<>(savedUser);
                    
                } catch (UserNotFoundException e) {
                    return new Result.Failure<>("User not found", e);
                } catch (DatabaseException e) {
                    logger.error("Database error updating user: {}", id, e);
                    throw new RuntimeException("Database error", e);
                }
            }, 3, 1000);
        }
        
        private ValidationResult validateUserRequest(CreateUserRequest request) {
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                return ValidationResult.invalid("Name is required");
            }
            if (request.getEmail() == null || !request.getEmail().contains("@")) {
                return ValidationResult.invalid("Valid email is required");
            }
            if (request.getAge() < 0 || request.getAge() > 150) {
                return ValidationResult.invalid("Age must be between 0 and 150");
            }
            return ValidationResult.valid();
        }
        
        private void sendWelcomeEmailAsync(User user) {
            CompletableFuture.runAsync(() -> {
                try {
                    boolean sent = emailCircuitBreaker.execute(() -> 
                        emailService.sendWelcomeEmail(user.getEmail()));
                    
                    if (sent) {
                        logger.info("Welcome email sent to: {}", user.getEmail());
                    } else {
                        logger.warn("Failed to send welcome email to: {}", user.getEmail());
                    }
                } catch (Exception e) {
                    logger.error("Error sending welcome email to: {}", user.getEmail(), e);
                }
            });
        }
        
        private Optional<User> getUserFromCache(String id) {
            // Implémentation du fallback vers cache
            logger.info("Attempting to retrieve user from cache: {}", id);
            return Optional.empty(); // Placeholder
        }
        
        private <T> Result<T> retryOperation(Supplier<Result<T>> operation, int maxRetries, long delayMs) {
            Exception lastException = null;
            
            for (int attempt = 0; attempt <= maxRetries; attempt++) {
                try {
                    Result<T> result = operation.get();
                    if (result.isSuccess()) {
                        return result;
                    }
                    // Si c'est une erreur métier, ne pas retry
                    if (result.getError() != null && !result.getError().contains("Database error")) {
                        return result;
                    }
                } catch (Exception e) {
                    lastException = e;
                }
                
                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(delayMs * (1L << attempt)); // Backoff exponentiel
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return new Result.Failure<>("Operation interrupted", ie);
                    }
                }
            }
            
            return new Result.Failure<>("Operation failed after " + maxRetries + " retries", lastException);
        }
    }
    
    // Classes de support
    static class CreateUserRequest {
        private final String name;
        private final String email;
        private final int age;
        
        public CreateUserRequest(String name, String email, int age) {
            this.name = name;
            this.email = email;
            this.age = age;
        }
        
        public String getName() { return name; }
        public String getEmail() { return email; }
        public int getAge() { return age; }
    }
    
    static class UpdateUserRequest {
        private final String name;
        private final int age;
        
        public UpdateUserRequest(String name, int age) {
            this.name = name;
            this.age = age;
        }
        
        public String getName() { return name; }
        public int getAge() { return age; }
    }
    
    static class User {
        private final String id;
        private final String name;
        private final String email;
        private final int age;
        
        public User(String name, String email, int age) {
            this.id = UUID.randomUUID().toString();
            this.name = name;
            this.email = email;
            this.age = age;
        }
        
        public User(String id, String name, String email, int age) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.age = age;
        }
        
        public String getId() { return id; }
        public String getName() { return name; }
        public String getEmail() { return email; }
        public int getAge() { return age; }
        
        public User withUpdates(UpdateUserRequest request) {
            return new User(this.id, request.getName(), this.email, request.getAge());
        }
    }
    
    static class ValidationResult {
        private final boolean valid;
        private final String errorMessage;
        
        private ValidationResult(boolean valid, String errorMessage) {
            this.valid = valid;
            this.errorMessage = errorMessage;
        }
        
        public static ValidationResult valid() {
            return new ValidationResult(true, null);
        }
        
        public static ValidationResult invalid(String errorMessage) {
            return new ValidationResult(false, errorMessage);
        }
        
        public boolean isValid() { return valid; }
        public String getErrorMessage() { return errorMessage; }
    }
    
    // Interfaces de service
    interface UserRepository {
        User save(User user) throws DatabaseException;
        Optional<User> findById(String id) throws DatabaseException;
    }
    
    interface EmailService {
        boolean sendWelcomeEmail(String email) throws EmailException;
    }
    
    // Exceptions métier
    static class DuplicateEmailException extends Exception {
        public DuplicateEmailException(String message) {
            super(message);
        }
    }
    
    static class UserNotFoundException extends Exception {
        public UserNotFoundException(String message) {
            super(message);
        }
    }
    
    static class DatabaseException extends Exception {
        public DatabaseException(String message, Throwable cause) {
            super(message, cause);
        }
    }
    
    static class EmailException extends Exception {
        public EmailException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
```

---

## Gestion d'erreurs dans les Stream

### Gestion d'erreurs dans les pipelines fonctionnels

```java
/**
 * Gestion d'erreurs dans les pipelines Stream.
 */
public class StreamErrorHandling {
    
    private static final Logger logger = LoggerFactory.getLogger(StreamErrorHandling.class);
    
    /**
     * Gestion d'erreurs avec Optional.
     */
    public void streamWithOptional() {
        List<String> inputs = List.of("123", "abc", "456", "def", "789");
        
        // Transformation avec gestion d'erreurs
        List<Integer> validNumbers = inputs.stream()
            .map(this::safeParseInt)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
        
        System.out.println("Valid numbers: " + validNumbers);
        
        // Alternative avec flatMap
        List<Integer> validNumbers2 = inputs.stream()
            .map(this::safeParseInt)
            .flatMap(Optional::stream)
            .toList();
        
        System.out.println("Valid numbers (flatMap): " + validNumbers2);
    }
    
    /**
     * Gestion d'erreurs avec Result pattern.
     */
    public void streamWithResult() {
        List<String> inputs = List.of("123", "abc", "456", "def", "789");
        
        // Traitement avec Result pattern
        List<Result<Integer>> results = inputs.stream()
            .map(this::parseWithResult)
            .toList();
        
        // Séparation des succès et échecs
        List<Integer> successes = results.stream()
            .filter(Result::isSuccess)
            .map(Result::getValue)
            .toList();
        
        List<String> errors = results.stream()
            .filter(Result::isFailure)
            .map(Result::getError)
            .toList();
        
        System.out.println("Successes: " + successes);
        System.out.println("Errors: " + errors);
        
        // Logging des erreurs
        results.stream()
            .filter(Result::isFailure)
            .forEach(result -> logger.warn("Parsing failed: {}", result.getError()));
    }
    
    /**
     * Pipeline avec gestion d'erreurs et retry.
     */
    public void streamWithRetry() {
        List<String> urls = List.of("http://example.com", "http://invalid-url", "http://google.com");
        
        List<String> responses = urls.stream()
            .map(url -> retryOperation(() -> fetchUrl(url), 3, 1000))
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
        
        System.out.println("Successful responses: " + responses.size());
    }
    
    /**
     * Pipeline avec circuit breaker.
     */
    public void streamWithCircuitBreaker() {
        List<String> services = List.of("service1", "service2", "service3");
        CircuitBreaker<String> circuitBreaker = new CircuitBreaker<>(2, 5000);
        
        List<String> results = services.stream()
            .map(service -> {
                try {
                    return circuitBreaker.execute(() -> callService(service));
                } catch (Exception e) {
                    logger.warn("Service {} failed: {}", service, e.getMessage());
                    return "Service unavailable";
                }
            })
            .toList();
        
        System.out.println("Service results: " + results);
    }
    
    /**
     * Pipeline avec validation et transformation.
     */
    public void streamWithValidation() {
        List<UserInput> inputs = List.of(
            new UserInput("Alice", "alice@example.com", 25),
            new UserInput("", "invalid-email", -5),
            new UserInput("Bob", "bob@example.com", 30)
        );
        
        List<User> validUsers = inputs.stream()
            .map(this::validateAndTransform)
            .filter(Optional::isPresent)
            .map(Optional::get)
            .toList();
        
        System.out.println("Valid users: " + validUsers.size());
    }
    
    /**
     * Pipeline avec gestion d'erreurs et métriques.
     */
    public void streamWithMetrics() {
        List<String> data = generateTestData(1000);
        
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);
        
        List<String> processedData = data.stream()
            .map(input -> {
                try {
                    String result = processData(input);
                    successCount.incrementAndGet();
                    return result;
                } catch (Exception e) {
                    errorCount.incrementAndGet();
                    logger.warn("Processing failed for input: {}", input, e);
                    return null;
                }
            })
            .filter(Objects::nonNull)
            .toList();
        
        logger.info("Processing completed - Success: {}, Errors: {}, Processed: {}", 
                   successCount.get(), errorCount.get(), processedData.size());
    }
    
    // Méthodes utilitaires
    private Optional<Integer> safeParseInt(String input) {
        try {
            return Optional.of(Integer.parseInt(input));
        } catch (NumberFormatException e) {
            logger.debug("Failed to parse integer: {}", input);
            return Optional.empty();
        }
    }
    
    private Result<Integer> parseWithResult(String input) {
        try {
            return new Result.Success<>(Integer.parseInt(input));
        } catch (NumberFormatException e) {
            return new Result.Failure<>("Invalid number: " + input, e);
        }
    }
    
    private Optional<String> retryOperation(Supplier<String> operation, int maxRetries, long delayMs) {
        Exception lastException = null;
        
        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            try {
                return Optional.of(operation.get());
            } catch (Exception e) {
                lastException = e;
                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(delayMs * (1L << attempt));
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        return Optional.empty();
                    }
                }
            }
        }
        
        logger.warn("Operation failed after {} retries", maxRetries, lastException);
        return Optional.empty();
    }
    
    private String fetchUrl(String url) {
        if (url.contains("invalid")) {
            throw new RuntimeException("Invalid URL: " + url);
        }
        return "Response from " + url;
    }
    
    private String callService(String service) {
        if (Math.random() < 0.3) {
            throw new RuntimeException("Service " + service + " unavailable");
        }
        return "Response from " + service;
    }
    
    private Optional<User> validateAndTransform(UserInput input) {
        try {
            if (input.getName() == null || input.getName().trim().isEmpty()) {
                throw new ValidationException("Name is required");
            }
            if (input.getEmail() == null || !input.getEmail().contains("@")) {
                throw new ValidationException("Invalid email");
            }
            if (input.getAge() < 0 || input.getAge() > 150) {
                throw new ValidationException("Invalid age");
            }
            
            return Optional.of(new User(input.getName(), input.getEmail(), input.getAge()));
        } catch (ValidationException e) {
            logger.warn("Validation failed: {}", e.getMessage());
            return Optional.empty();
        }
    }
    
    private String processData(String input) {
        if (input.contains("error")) {
            throw new RuntimeException("Processing error for: " + input);
        }
        return "Processed: " + input;
    }
    
    private List<String> generateTestData(int count) {
        return IntStream.range(0, count)
            .mapToObj(i -> i % 10 == 0 ? "error-" + i : "data-" + i)
            .toList();
    }
    
    // Classes de support
    static class UserInput {
        private final String name;
        private final String email;
        private final int age;
        
        public UserInput(String name, String email, int age) {
            this.name = name;
            this.email = email;
            this.age = age;
        }
        
        public String getName() { return name; }
        public String getEmail() { return email; }
        public int getAge() { return age; }
    }
    
    static class User {
        private final String name;
        private final String email;
        private final int age;
        
        public User(String name, String email, int age) {
            this.name = name;
            this.email = email;
            this.age = age;
        }
        
        @Override
        public String toString() {
            return String.format("User{name='%s', email='%s', age=%d}", name, email, age);
        }
    }
    
    static class ValidationException extends Exception {
        public ValidationException(String message) {
            super(message);
        }
    }
}
```

---

## Exercices pratiques

### Exercice 1 : Système de gestion d'erreurs robuste

**Objectif :** Créer un système complet de gestion d'erreurs pour une API backend.

**Instructions :**
1. Créez des exceptions personnalisées pour différents types d'erreurs métier
2. Implémentez le pattern Result pour encapsuler les succès/échecs
3. Ajoutez un système de retry avec backoff exponentiel
4. Intégrez un circuit breaker pour les appels externes
5. Configurez le logging structuré avec SLF4J et Logback
6. Testez la résilience avec des simulations d'erreurs

### Exercice 2 : Pipeline de traitement de données avec gestion d'erreurs

**Objectif :** Créer un pipeline robuste pour traiter des données externes.

**Instructions :**
1. Créez un pipeline Stream qui traite des données JSON
2. Implémentez la validation des données avec gestion d'erreurs
3. Ajoutez des métriques de succès/échec
4. Utilisez des patterns de retry pour les opérations réseau
5. Implémentez un système de fallback pour les données manquantes
6. Mesurez les performances et la résilience

### Exercice 3 : Système de monitoring et alertes

**Objectif :** Implémenter un système de monitoring pour détecter les erreurs.

**Instructions :**
1. Créez un système de collecte de métriques d'erreurs
2. Implémentez des alertes basées sur des seuils
3. Ajoutez un dashboard de monitoring des erreurs
4. Intégrez des notifications (email, Slack, etc.)
5. Créez des rapports d'erreurs automatisés
6. Testez le système avec des simulations d'erreurs

---

## Quiz de validation

### Question 1
Quelle est la différence entre une exception checked et unchecked ?

**A)** Aucune différence
**B)** Les checked doivent être gérées explicitement
**C)** Les unchecked sont plus graves
**D)** Les checked sont plus rapides

### Question 2
Quel est l'avantage du pattern Result ?

**A)** Il est plus rapide que les exceptions
**B)** Il permet une gestion d'erreurs fonctionnelle
**C)** Il évite complètement les erreurs
**D)** Il est plus simple à utiliser

### Question 3
Qu'est-ce que le backpressure dans le logging ?

**A)** La pression exercée par les logs
**B)** Le contrôle du flux de logs
**C)** La vitesse d'écriture des logs
**D)** La taille des fichiers de logs

### Question 4
Quelle est la meilleure pratique pour le logging ?

**A)** Logger toutes les informations
**B)** Utiliser des paramètres plutôt que la concaténation
**C)** Toujours utiliser le niveau ERROR
**D)** Éviter le logging dans les boucles

---

## Résumé du chapitre

### Points clés à retenir

1. **Types d'exceptions** : Comprendre quand utiliser checked vs unchecked
2. **Pattern Result** : Alternative fonctionnelle aux exceptions pour la gestion d'erreurs
3. **Logging structuré** : SLF4J et Logback pour un logging professionnel
4. **Patterns de résilience** : Retry, Circuit Breaker pour des APIs robustes
5. **Gestion dans les Stream** : Intégration des patterns d'erreurs dans les pipelines fonctionnels

### Bonnes pratiques établies

- Utilisez des exceptions checked pour les erreurs récupérables
- Implémentez le pattern Result pour une gestion d'erreurs fonctionnelle
- Configurez le logging structuré avec des niveaux appropriés
- Intégrez des patterns de résilience pour les appels externes
- Documentez vos stratégies de gestion d'erreurs

### Prochaines étapes

Dans le chapitre suivant, nous explorerons :
- La concurrence et le parallélisme modernes
- Les Virtual Threads (Project Loom)
- La synchronisation et les deadlocks
- Un projet pratique : simulateur de tâches concurrentes

### Ressources complémentaires

- [Oracle Exception Handling](https://docs.oracle.com/javase/tutorial/essential/exceptions/)
- [SLF4J Documentation](http://www.slf4j.org/)
- [Logback Documentation](http://logback.qos.ch/)
- [Resilience4j](https://resilience4j.readme.io/)

---

**🎯 Défi personnel :** Créez un système de gestion d'erreurs complet pour une API REST qui gère des millions de requêtes. Implémentez tous les patterns de résilience et mesurez l'impact sur les performances.

**📝 Journal d'apprentissage :** Notez les différences entre les approches de gestion d'erreurs que vous avez observées. Dans quels cas préféreriez-vous utiliser des exceptions vs le pattern Result ?
