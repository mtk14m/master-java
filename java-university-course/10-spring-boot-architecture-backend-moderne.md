# Chapitre 10 : Spring Boot & Architecture backend moderne

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Maîtriser Spring Boot et son écosystème moderne
- Comprendre l'injection de dépendances et la gestion des Beans
- Concevoir des APIs REST robustes et scalables
- Implémenter des architectures backend modernes
- Utiliser les bonnes pratiques de développement Spring Boot

## 📚 Table des matières

1. [Spring Boot moderne](#spring-boot-moderne)
2. [Injection de dépendances et Beans](#injection-de-dépendances-et-beans)
3. [Architecture REST moderne](#architecture-rest-moderne)
4. [Services et Repositories](#services-et-repositories)
5. [Configuration et profils](#configuration-et-profils)
6. [API CRUD complète](#api-crud-complète)
7. [Exercices pratiques](#exercices-pratiques)
8. [Quiz de validation](#quiz-de-validation)
9. [Résumé du chapitre](#résumé-du-chapitre)

---

## Spring Boot moderne

### 🔍 Explication théorique : Qu'est-ce que Spring Boot ?

**Spring Boot** est un framework qui simplifie le développement d'applications Spring :

**Problème résolu** : Configuration complexe et verbeuse de Spring
**Solution** : Auto-configuration, convention over configuration, starters
**Avantages** : Démarrage rapide, moins de configuration, intégration facile

### Configuration Spring Boot 3.x

```java
/**
 * Configuration Spring Boot moderne avec Java 21+.
 */
@SpringBootApplication
@EnableJpaRepositories
@EnableTransactionManagement
@EnableScheduling
@EnableAsync
public class ModernSpringBootApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(ModernSpringBootApplication.class, args);
    }
    
    /**
     * Configuration des Virtual Threads pour Spring Boot 3.x.
     */
    @Bean
    @ConditionalOnProperty(name = "app.virtual-threads.enabled", havingValue = "true")
    public TomcatProtocolHandlerCustomizer<?> protocolHandlerVirtualThreadsCustomizer() {
        return protocolHandler -> {
            protocolHandler.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        };
    }
    
    /**
     * Configuration Jackson moderne.
     */
    @Bean
    @Primary
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        mapper.setPropertyNamingStrategy(PropertyNamingStrategies.SNAKE_CASE);
        return mapper;
    }
    
    /**
     * Configuration des CORS.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
    
    /**
     * Configuration de la validation.
     */
    @Bean
    public Validator validator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        return factory.getValidator();
    }
}
```

### Configuration des propriétés

```yaml
# application.yml - Configuration moderne
spring:
  application:
    name: modern-spring-boot-app
  
  profiles:
    active: dev
  
  datasource:
    url: jdbc:postgresql://localhost:5432/modernapp
    username: ${DB_USERNAME:admin}
    password: ${DB_PASSWORD:secret}
    driver-class-name: org.postgresql.Driver
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
  
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        dialect: org.hibernate.dialect.PostgreSQLDialect
        format_sql: true
        use_sql_comments: true
    open-in-view: false
  
  jackson:
    time-zone: UTC
    date-format: yyyy-MM-dd'T'HH:mm:ss.SSS'Z'
    serialization:
      write-dates-as-timestamps: false
      fail-on-empty-beans: false
    deserialization:
      fail-on-unknown-properties: false
  
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID}
            client-secret: ${GOOGLE_CLIENT_SECRET}
            scope: openid,profile,email

# Configuration de l'application
app:
  name: Modern Spring Boot Application
  version: 1.0.0
  
  virtual-threads:
    enabled: true
  
  cache:
    ttl: 3600
    max-size: 1000
  
  rate-limiting:
    enabled: true
    requests-per-minute: 100
  
  monitoring:
    enabled: true
    metrics:
      enabled: true
    tracing:
      enabled: true

# Configuration du logging
logging:
  level:
    com.example: DEBUG
    org.springframework.web: INFO
    org.hibernate.SQL: DEBUG
    org.hibernate.type.descriptor.sql.BasicBinder: TRACE
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
    file: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
  file:
    name: logs/application.log
    max-size: 10MB
    max-history: 30

# Configuration Actuator
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus
      base-path: /actuator
  endpoint:
    health:
      show-details: when-authorized
  metrics:
    export:
      prometheus:
        enabled: true
  tracing:
    sampling:
      probability: 1.0
```

```yaml
# application-dev.yml
spring:
  datasource:
    url: jdbc:h2:mem:devdb
    driver-class-name: org.h2.Driver
    username: sa
    password: 
  
  jpa:
    hibernate:
      ddl-auto: create-drop
    show-sql: true
  
  h2:
    console:
      enabled: true

logging:
  level:
    com.example: DEBUG
    org.springframework.web: DEBUG
```

```yaml
# application-prod.yml
spring:
  datasource:
    url: ${DATABASE_URL}
    username: ${DATABASE_USERNAME}
    password: ${DATABASE_PASSWORD}
  
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false

logging:
  level:
    com.example: INFO
    org.springframework.web: WARN
  file:
    name: /var/log/app/application.log
```

---

## Injection de dépendances et Beans

### 🔍 Explication théorique : Qu'est-ce que l'Injection de Dépendances ?

L'**Injection de Dépendances (DI)** est un pattern qui permet de **découpler** les composants :

**Principe** : Un objet reçoit ses dépendances plutôt que de les créer lui-même
**Avantages** : Testabilité, flexibilité, maintenabilité
**Spring** : Gère automatiquement le cycle de vie des objets (Beans)

### Configuration des Beans modernes

```java
/**
 * Configuration des Beans avec Spring Boot moderne.
 */
@Configuration
@EnableConfigurationProperties({AppProperties.class, CacheProperties.class})
public class BeanConfiguration {
    
    private final AppProperties appProperties;
    private final CacheProperties cacheProperties;
    
    public BeanConfiguration(AppProperties appProperties, CacheProperties cacheProperties) {
        this.appProperties = appProperties;
        this.cacheProperties = cacheProperties;
    }
    
    /**
     * Configuration du cache avec Caffeine.
     */
    @Bean
    @ConditionalOnProperty(name = "app.cache.enabled", havingValue = "true")
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .maximumSize(cacheProperties.getMaxSize())
            .expireAfterWrite(Duration.ofSeconds(cacheProperties.getTtl()))
            .recordStats());
        return cacheManager;
    }
    
    /**
     * Configuration du rate limiting.
     */
    @Bean
    @ConditionalOnProperty(name = "app.rate-limiting.enabled", havingValue = "true")
    public RateLimiter rateLimiter() {
        return RateLimiter.create(appProperties.getRateLimiting().getRequestsPerMinute() / 60.0);
    }
    
    /**
     * Configuration des tâches asynchrones.
     */
    @Bean
    public TaskExecutor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("async-");
        executor.initialize();
        return executor;
    }
    
    /**
     * Configuration des tâches planifiées.
     */
    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(5);
        scheduler.setThreadNamePrefix("scheduled-");
        scheduler.initialize();
        return scheduler;
    }
    
    /**
     * Configuration des métriques personnalisées.
     */
    @Bean
    public MeterRegistry meterRegistry() {
        return new SimpleMeterRegistry();
    }
    
    /**
     * Configuration des intercepteurs.
     */
    @Bean
    public WebMvcConfigurer webMvcConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(new LoggingInterceptor())
                    .addPathPatterns("/api/**");
                registry.addInterceptor(new TimingInterceptor())
                    .addPathPatterns("/api/**");
            }
        };
    }
}
```

### Gestion des Beans avec annotations modernes

```java
/**
 * Service avec injection de dépendances moderne.
 */
@Service
@Transactional(readOnly = true)
@Slf4j
public class UserService {
    
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final CacheManager cacheManager;
    private final MeterRegistry meterRegistry;
    private final RateLimiter rateLimiter;
    
    private final Counter userCreatedCounter;
    private final Timer userOperationTimer;
    
    public UserService(UserRepository userRepository,
                      EmailService emailService,
                      CacheManager cacheManager,
                      MeterRegistry meterRegistry,
                      @Qualifier("rateLimiter") RateLimiter rateLimiter) {
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.cacheManager = cacheManager;
        this.meterRegistry = meterRegistry;
        this.rateLimiter = rateLimiter;
        
        // Configuration des métriques
        this.userCreatedCounter = Counter.builder("users.created")
            .description("Number of users created")
            .register(meterRegistry);
        
        this.userOperationTimer = Timer.builder("users.operation.duration")
            .description("Duration of user operations")
            .register(meterRegistry);
    }
    
    /**
     * Création d'utilisateur avec cache et métriques.
     */
    @Transactional
    @CacheEvict(value = "users", allEntries = true)
    public User createUser(CreateUserRequest request) {
        return Timer.Sample.start(meterRegistry)
            .stop(userOperationTimer, () -> {
                log.info("Creating user: {}", request.getEmail());
                
                // Vérification du rate limiting
                if (!rateLimiter.tryAcquire()) {
                    throw new RateLimitExceededException("Rate limit exceeded");
                }
                
                // Validation de l'unicité de l'email
                if (userRepository.existsByEmail(request.getEmail())) {
                    throw new DuplicateEmailException("Email already exists");
                }
                
                // Création de l'utilisateur
                User user = User.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .age(request.getAge())
                    .status(UserStatus.ACTIVE)
                    .build();
                
                User savedUser = userRepository.save(user);
                
                // Envoi d'email asynchrone
                emailService.sendWelcomeEmailAsync(savedUser.getEmail());
                
                // Mise à jour des métriques
                userCreatedCounter.increment();
                
                log.info("User created successfully with id: {}", savedUser.getId());
                return savedUser;
            });
    }
    
    /**
     * Récupération d'utilisateur avec cache.
     */
    @Cacheable(value = "users", key = "#id")
    public Optional<User> getUserById(Long id) {
        log.debug("Fetching user by id: {}", id);
        return userRepository.findById(id);
    }
    
    /**
     * Recherche d'utilisateurs avec cache.
     */
    @Cacheable(value = "users", key = "#name")
    public List<User> searchUsers(String name) {
        log.debug("Searching users by name: {}", name);
        return userRepository.findByNameContainingIgnoreCase(name);
    }
    
    /**
     * Mise à jour d'utilisateur avec cache.
     */
    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public User updateUser(Long id, UpdateUserRequest request) {
        return Timer.Sample.start(meterRegistry)
            .stop(userOperationTimer, () -> {
                log.info("Updating user with id: {}", id);
                
                User user = userRepository.findById(id)
                    .orElseThrow(() -> new UserNotFoundException("User not found"));
                
                // Mise à jour des champs
                if (request.getName() != null) {
                    user.setName(request.getName());
                }
                
                if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
                    if (userRepository.existsByEmail(request.getEmail())) {
                        throw new DuplicateEmailException("Email already exists");
                    }
                    user.setEmail(request.getEmail());
                }
                
                if (request.getAge() != null) {
                    user.setAge(request.getAge());
                }
                
                User updatedUser = userRepository.save(user);
                log.info("User updated successfully with id: {}", updatedUser.getId());
                
                return updatedUser;
            });
    }
    
    /**
     * Suppression d'utilisateur avec cache.
     */
    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public void deleteUser(Long id) {
        Timer.Sample.start(meterRegistry)
            .stop(userOperationTimer, () -> {
                log.info("Deleting user with id: {}", id);
                
                if (!userRepository.existsById(id)) {
                    throw new UserNotFoundException("User not found");
                }
                
                userRepository.deleteById(id);
                log.info("User deleted successfully with id: {}", id);
            });
    }
}
```

### Configuration des propriétés personnalisées

```java
/**
 * Propriétés de l'application.
 */
@ConfigurationProperties(prefix = "app")
@Data
@Validated
public class AppProperties {
    
    @NotBlank
    private String name;
    
    @NotBlank
    private String version;
    
    private VirtualThreads virtualThreads = new VirtualThreads();
    private Cache cache = new Cache();
    private RateLimiting rateLimiting = new RateLimiting();
    private Monitoring monitoring = new Monitoring();
    
    @Data
    public static class VirtualThreads {
        private boolean enabled = false;
    }
    
    @Data
    public static class Cache {
        private boolean enabled = true;
        private long ttl = 3600;
        private int maxSize = 1000;
    }
    
    @Data
    public static class RateLimiting {
        private boolean enabled = false;
        private int requestsPerMinute = 100;
    }
    
    @Data
    public static class Monitoring {
        private boolean enabled = true;
        private Metrics metrics = new Metrics();
        private Tracing tracing = new Tracing();
        
        @Data
        public static class Metrics {
            private boolean enabled = true;
        }
        
        @Data
        public static class Tracing {
            private boolean enabled = true;
        }
    }
}
```

---

## Architecture REST moderne

### Contrôleurs REST avec Spring Boot 3.x

```java
/**
 * Contrôleur REST moderne avec Spring Boot 3.x.
 */
@RestController
@RequestMapping("/api/v1/users")
@Validated
@Slf4j
@Tag(name = "Users", description = "API pour la gestion des utilisateurs")
public class UserController {
    
    private final UserService userService;
    private final UserMapper userMapper;
    
    public UserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }
    
    /**
     * Récupération de tous les utilisateurs avec pagination.
     */
    @GetMapping
    @Operation(summary = "Récupère tous les utilisateurs", description = "Retourne une liste paginée d'utilisateurs")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Utilisateurs récupérés avec succès"),
        @ApiResponse(responseCode = "400", description = "Paramètres de pagination invalides")
    })
    public ResponseEntity<Page<UserDto>> getAllUsers(
            @Parameter(description = "Numéro de page (0-based)") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Critère de tri") @RequestParam(defaultValue = "name") String sortBy,
            @Parameter(description = "Direction du tri") @RequestParam(defaultValue = "asc") String sortDir) {
        
        log.debug("Fetching users - page: {}, size: {}, sortBy: {}, sortDir: {}", 
                 page, size, sortBy, sortDir);
        
        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<User> users = userService.getAllUsers(pageable);
        Page<UserDto> userDtos = users.map(userMapper::toDto);
        
        return ResponseEntity.ok(userDtos);
    }
    
    /**
     * Récupération d'un utilisateur par ID.
     */
    @GetMapping("/{id}")
    @Operation(summary = "Récupère un utilisateur par ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Utilisateur trouvé"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<UserDto> getUserById(
            @Parameter(description = "ID de l'utilisateur") @PathVariable Long id) {
        
        log.debug("Fetching user by id: {}", id);
        
        return userService.getUserById(id)
            .map(userMapper::toDto)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    /**
     * Création d'un nouvel utilisateur.
     */
    @PostMapping
    @Operation(summary = "Crée un nouvel utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Utilisateur créé avec succès"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "409", description = "Email déjà existant"),
        @ApiResponse(responseCode = "429", description = "Limite de taux dépassée")
    })
    public ResponseEntity<UserDto> createUser(
            @Parameter(description = "Données de l'utilisateur à créer")
            @Valid @RequestBody CreateUserRequest request) {
        
        log.info("Creating user: {}", request.getEmail());
        
        try {
            User user = userService.createUser(request);
            UserDto userDto = userMapper.toDto(user);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                .header("Location", "/api/v1/users/" + user.getId())
                .body(userDto);
                
        } catch (DuplicateEmailException e) {
            log.warn("Duplicate email attempt: {}", request.getEmail());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
            
        } catch (RateLimitExceededException e) {
            log.warn("Rate limit exceeded for user creation");
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).build();
        }
    }
    
    /**
     * Mise à jour d'un utilisateur.
     */
    @PutMapping("/{id}")
    @Operation(summary = "Met à jour un utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Utilisateur mis à jour avec succès"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé"),
        @ApiResponse(responseCode = "409", description = "Email déjà existant")
    })
    public ResponseEntity<UserDto> updateUser(
            @Parameter(description = "ID de l'utilisateur") @PathVariable Long id,
            @Parameter(description = "Données de mise à jour")
            @Valid @RequestBody UpdateUserRequest request) {
        
        log.info("Updating user with id: {}", id);
        
        try {
            User user = userService.updateUser(id, request);
            UserDto userDto = userMapper.toDto(user);
            
            return ResponseEntity.ok(userDto);
            
        } catch (UserNotFoundException e) {
            log.warn("User not found for update: {}", id);
            return ResponseEntity.notFound().build();
            
        } catch (DuplicateEmailException e) {
            log.warn("Duplicate email attempt for user: {}", id);
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
    
    /**
     * Suppression d'un utilisateur.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprime un utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Utilisateur supprimé avec succès"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID de l'utilisateur") @PathVariable Long id) {
        
        log.info("Deleting user with id: {}", id);
        
        try {
            userService.deleteUser(id);
            return ResponseEntity.noContent().build();
            
        } catch (UserNotFoundException e) {
            log.warn("User not found for deletion: {}", id);
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * Recherche d'utilisateurs.
     */
    @GetMapping("/search")
    @Operation(summary = "Recherche des utilisateurs")
    public ResponseEntity<List<UserDto>> searchUsers(
            @Parameter(description = "Terme de recherche") @RequestParam String query,
            @Parameter(description = "Filtre par âge minimum") @RequestParam(required = false) Integer minAge,
            @Parameter(description = "Filtre par âge maximum") @RequestParam(required = false) Integer maxAge) {
        
        log.debug("Searching users with query: {}, minAge: {}, maxAge: {}", query, minAge, maxAge);
        
        List<User> users = userService.searchUsers(query, minAge, maxAge);
        List<UserDto> userDtos = users.stream()
            .map(userMapper::toDto)
            .toList();
        
        return ResponseEntity.ok(userDtos);
    }
    
    /**
     * Statistiques des utilisateurs.
     */
    @GetMapping("/statistics")
    @Operation(summary = "Récupère les statistiques des utilisateurs")
    public ResponseEntity<UserStatisticsDto> getUserStatistics() {
        log.debug("Fetching user statistics");
        
        UserStatisticsDto statistics = userService.getUserStatistics();
        return ResponseEntity.ok(statistics);
    }
    
    /**
     * Gestion des erreurs de validation.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidationExceptions(
            MethodArgumentNotValidException ex) {
        
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        ErrorResponseDto errorResponse = ErrorResponseDto.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpStatus.BAD_REQUEST.value())
            .error("Validation Failed")
            .message("Invalid input data")
            .details(errors)
            .build();
        
        return ResponseEntity.badRequest().body(errorResponse);
    }
    
    /**
     * Gestion des erreurs métier.
     */
    @ExceptionHandler({UserNotFoundException.class, DuplicateEmailException.class})
    public ResponseEntity<ErrorResponseDto> handleBusinessExceptions(Exception ex) {
        
        HttpStatus status = ex instanceof UserNotFoundException ? 
            HttpStatus.NOT_FOUND : HttpStatus.CONFLICT;
        
        ErrorResponseDto errorResponse = ErrorResponseDto.builder()
            .timestamp(LocalDateTime.now())
            .status(status.value())
            .error(status.getReasonPhrase())
            .message(ex.getMessage())
            .build();
        
        return ResponseEntity.status(status).body(errorResponse);
    }
}
```

### DTOs et Mappers modernes

```java
/**
 * DTOs pour les utilisateurs.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UserDto {
    
    private Long id;
    private String name;
    private String email;
    private Integer age;
    private UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Long version;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class CreateUserRequest {
    
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;
    
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @Min(value = 0, message = "Age must be positive")
    @Max(value = 150, message = "Age must be less than 150")
    private Integer age;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UpdateUserRequest {
    
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;
    
    @Email(message = "Email should be valid")
    private String email;
    
    @Min(value = 0, message = "Age must be positive")
    @Max(value = 150, message = "Age must be less than 150")
    private Integer age;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class UserStatisticsDto {
    
    private long totalUsers;
    private long activeUsers;
    private long inactiveUsers;
    private double averageAge;
    private Map<String, Long> usersByStatus;
    private LocalDateTime generatedAt;
}

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class ErrorResponseDto {
    
    private LocalDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String, String> details;
}
```

```java
/**
 * Mapper pour la conversion entre entités et DTOs.
 */
@Component
public class UserMapper {
    
    public UserDto toDto(User user) {
        if (user == null) {
            return null;
        }
        
        return UserDto.builder()
            .id(user.getId())
            .name(user.getName())
            .email(user.getEmail())
            .age(user.getAge())
            .status(user.getStatus())
            .createdAt(user.getCreatedAt())
            .updatedAt(user.getUpdatedAt())
            .version(user.getVersion())
            .build();
    }
    
    public User toEntity(CreateUserRequest request) {
        if (request == null) {
            return null;
        }
        
        return User.builder()
            .name(request.getName())
            .email(request.getEmail())
            .age(request.getAge())
            .status(UserStatus.ACTIVE)
            .build();
    }
    
    public void updateEntity(User user, UpdateUserRequest request) {
        if (user == null || request == null) {
            return;
        }
        
        if (request.getName() != null) {
            user.setName(request.getName());
        }
        
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }
        
        if (request.getAge() != null) {
            user.setAge(request.getAge());
        }
    }
    
    public List<UserDto> toDtoList(List<User> users) {
        if (users == null) {
            return Collections.emptyList();
        }
        
        return users.stream()
            .map(this::toDto)
            .toList();
    }
}
```

---

## Services et Repositories

### Repository moderne avec Spring Data JPA

```java
/**
 * Repository moderne avec Spring Data JPA.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {
    
    /**
     * Recherche par email.
     */
    Optional<User> findByEmail(String email);
    
    /**
     * Vérification de l'existence par email.
     */
    boolean existsByEmail(String email);
    
    /**
     * Recherche par nom (insensible à la casse).
     */
    List<User> findByNameContainingIgnoreCase(String name);
    
    /**
     * Recherche par tranche d'âge.
     */
    List<User> findByAgeBetween(Integer minAge, Integer maxAge);
    
    /**
     * Recherche par statut.
     */
    List<User> findByStatus(UserStatus status);
    
    /**
     * Recherche avec requête personnalisée.
     */
    @Query("SELECT u FROM User u WHERE u.age >= :minAge ORDER BY u.name ASC")
    List<User> findAdultsOrderByName(@Param("minAge") Integer minAge);
    
    /**
     * Recherche avec requête native.
     */
    @Query(value = "SELECT * FROM users WHERE age > :age AND status = 'ACTIVE'", nativeQuery = true)
    List<User> findActiveUsersOlderThan(@Param("age") Integer age);
    
    /**
     * Mise à jour avec requête personnalisée.
     */
    @Modifying
    @Query("UPDATE User u SET u.age = :newAge WHERE u.id = :id")
    int updateUserAge(@Param("id") Long id, @Param("newAge") Integer newAge);
    
    /**
     * Suppression avec requête personnalisée.
     */
    @Modifying
    @Query("DELETE FROM User u WHERE u.status = :status AND u.createdAt < :cutoffDate")
    int deleteInactiveUsersBefore(@Param("status") UserStatus status, @Param("cutoffDate") LocalDateTime cutoffDate);
    
    /**
     * Statistiques avec requête native.
     */
    @Query(value = "SELECT COUNT(*) FROM users WHERE age > :age", nativeQuery = true)
    long countUsersOlderThan(@Param("age") Integer age);
    
    /**
     * Recherche avec spécifications.
     */
    default List<User> findUsersByCriteria(String name, Integer minAge, Integer maxAge, UserStatus status) {
        return findAll(UserSpecifications.byCriteria(name, minAge, maxAge, status));
    }
    
    /**
     * Recherche avec pagination et spécifications.
     */
    default Page<User> findUsersByCriteria(String name, Integer minAge, Integer maxAge, UserStatus status, Pageable pageable) {
        return findAll(UserSpecifications.byCriteria(name, minAge, maxAge, status), pageable);
    }
}
```

### Spécifications pour des requêtes complexes

```java
/**
 * Spécifications pour des requêtes complexes.
 */
public class UserSpecifications {
    
    public static Specification<User> byCriteria(String name, Integer minAge, Integer maxAge, UserStatus status) {
        return Specification.where(hasName(name))
            .and(hasMinAge(minAge))
            .and(hasMaxAge(maxAge))
            .and(hasStatus(status));
    }
    
    public static Specification<User> hasName(String name) {
        return (root, query, criteriaBuilder) -> {
            if (name == null || name.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("name")),
                "%" + name.toLowerCase() + "%"
            );
        };
    }
    
    public static Specification<User> hasMinAge(Integer minAge) {
        return (root, query, criteriaBuilder) -> {
            if (minAge == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThanOrEqualTo(root.get("age"), minAge);
        };
    }
    
    public static Specification<User> hasMaxAge(Integer maxAge) {
        return (root, query, criteriaBuilder) -> {
            if (maxAge == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("age"), maxAge);
        };
    }
    
    public static Specification<User> hasStatus(UserStatus status) {
        return (root, query, criteriaBuilder) -> {
            if (status == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("status"), status);
        };
    }
    
    public static Specification<User> createdAfter(LocalDateTime date) {
        return (root, query, criteriaBuilder) -> {
            if (date == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThan(root.get("createdAt"), date);
        };
    }
    
    public static Specification<User> hasEmailDomain(String domain) {
        return (root, query, criteriaBuilder) -> {
            if (domain == null || domain.trim().isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(
                criteriaBuilder.lower(root.get("email")),
                "%@" + domain.toLowerCase()
            );
        };
    }
}
```

### Service avec gestion d'erreurs et métriques

```java
/**
 * Service utilisateur avec gestion d'erreurs et métriques.
 */
@Service
@Transactional(readOnly = true)
@Slf4j
public class UserService {
    
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final CacheManager cacheManager;
    private final MeterRegistry meterRegistry;
    
    private final Counter userCreatedCounter;
    private final Counter userUpdatedCounter;
    private final Counter userDeletedCounter;
    private final Timer userOperationTimer;
    private final Gauge userCountGauge;
    
    public UserService(UserRepository userRepository,
                      EmailService emailService,
                      CacheManager cacheManager,
                      MeterRegistry meterRegistry) {
        this.userRepository = userRepository;
        this.emailService = emailService;
        this.cacheManager = cacheManager;
        this.meterRegistry = meterRegistry;
        
        // Configuration des métriques
        this.userCreatedCounter = Counter.builder("users.created")
            .description("Number of users created")
            .register(meterRegistry);
        
        this.userUpdatedCounter = Counter.builder("users.updated")
            .description("Number of users updated")
            .register(meterRegistry);
        
        this.userDeletedCounter = Counter.builder("users.deleted")
            .description("Number of users deleted")
            .register(meterRegistry);
        
        this.userOperationTimer = Timer.builder("users.operation.duration")
            .description("Duration of user operations")
            .register(meterRegistry);
        
        this.userCountGauge = Gauge.builder("users.total")
            .description("Total number of users")
            .register(meterRegistry, this, UserService::getTotalUserCount);
    }
    
    /**
     * Récupération de tous les utilisateurs avec pagination.
     */
    public Page<User> getAllUsers(Pageable pageable) {
        log.debug("Fetching all users with pagination: {}", pageable);
        
        return Timer.Sample.start(meterRegistry)
            .stop(userOperationTimer, () -> userRepository.findAll(pageable));
    }
    
    /**
     * Récupération d'un utilisateur par ID avec cache.
     */
    @Cacheable(value = "users", key = "#id")
    public Optional<User> getUserById(Long id) {
        log.debug("Fetching user by id: {}", id);
        
        return Timer.Sample.start(meterRegistry)
            .stop(userOperationTimer, () -> userRepository.findById(id));
    }
    
    /**
     * Création d'utilisateur avec validation et métriques.
     */
    @Transactional
    @CacheEvict(value = "users", allEntries = true)
    public User createUser(CreateUserRequest request) {
        return Timer.Sample.start(meterRegistry)
            .stop(userOperationTimer, () -> {
                log.info("Creating user: {}", request.getEmail());
                
                // Validation de l'unicité de l'email
                if (userRepository.existsByEmail(request.getEmail())) {
                    throw new DuplicateEmailException("Email already exists: " + request.getEmail());
                }
                
                // Création de l'utilisateur
                User user = User.builder()
                    .name(request.getName())
                    .email(request.getEmail())
                    .age(request.getAge())
                    .status(UserStatus.ACTIVE)
                    .build();
                
                User savedUser = userRepository.save(user);
                
                // Envoi d'email asynchrone
                emailService.sendWelcomeEmailAsync(savedUser.getEmail());
                
                // Mise à jour des métriques
                userCreatedCounter.increment();
                
                log.info("User created successfully with id: {}", savedUser.getId());
                return savedUser;
            });
    }
    
    /**
     * Mise à jour d'utilisateur avec cache.
     */
    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public User updateUser(Long id, UpdateUserRequest request) {
        return Timer.Sample.start(meterRegistry)
            .stop(userOperationTimer, () -> {
                log.info("Updating user with id: {}", id);
                
                User user = userRepository.findById(id)
                    .orElseThrow(() -> new UserNotFoundException("User not found with id: " + id));
                
                // Validation de l'unicité de l'email si modifié
                if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
                    if (userRepository.existsByEmail(request.getEmail())) {
                        throw new DuplicateEmailException("Email already exists: " + request.getEmail());
                    }
                }
                
                // Mise à jour des champs
                if (request.getName() != null) {
                    user.setName(request.getName());
                }
                
                if (request.getEmail() != null) {
                    user.setEmail(request.getEmail());
                }
                
                if (request.getAge() != null) {
                    user.setAge(request.getAge());
                }
                
                User updatedUser = userRepository.save(user);
                
                // Mise à jour des métriques
                userUpdatedCounter.increment();
                
                log.info("User updated successfully with id: {}", updatedUser.getId());
                return updatedUser;
            });
    }
    
    /**
     * Suppression d'utilisateur avec cache.
     */
    @Transactional
    @CacheEvict(value = "users", key = "#id")
    public void deleteUser(Long id) {
        Timer.Sample.start(meterRegistry)
            .stop(userOperationTimer, () -> {
                log.info("Deleting user with id: {}", id);
                
                if (!userRepository.existsById(id)) {
                    throw new UserNotFoundException("User not found with id: " + id);
                }
                
                userRepository.deleteById(id);
                
                // Mise à jour des métriques
                userDeletedCounter.increment();
                
                log.info("User deleted successfully with id: {}", id);
            });
    }
    
    /**
     * Recherche d'utilisateurs avec critères multiples.
     */
    @Cacheable(value = "users", key = "#name + '_' + #minAge + '_' + #maxAge")
    public List<User> searchUsers(String name, Integer minAge, Integer maxAge) {
        log.debug("Searching users with criteria - name: {}, minAge: {}, maxAge: {}", name, minAge, maxAge);
        
        return Timer.Sample.start(meterRegistry)
            .stop(userOperationTimer, () -> 
                userRepository.findUsersByCriteria(name, minAge, maxAge, null));
    }
    
    /**
     * Statistiques des utilisateurs.
     */
    public UserStatisticsDto getUserStatistics() {
        log.debug("Fetching user statistics");
        
        return Timer.Sample.start(meterRegistry)
            .stop(userOperationTimer, () -> {
                long totalUsers = userRepository.count();
                long activeUsers = userRepository.countByStatus(UserStatus.ACTIVE);
                long inactiveUsers = userRepository.countByStatus(UserStatus.INACTIVE);
                
                // Calcul de l'âge moyen
                Double averageAge = userRepository.findAll()
                    .stream()
                    .mapToInt(User::getAge)
                    .average()
                    .orElse(0.0);
                
                // Répartition par statut
                Map<String, Long> usersByStatus = Map.of(
                    "ACTIVE", activeUsers,
                    "INACTIVE", inactiveUsers
                );
                
                return UserStatisticsDto.builder()
                    .totalUsers(totalUsers)
                    .activeUsers(activeUsers)
                    .inactiveUsers(inactiveUsers)
                    .averageAge(averageAge)
                    .usersByStatus(usersByStatus)
                    .generatedAt(LocalDateTime.now())
                    .build();
            });
    }
    
    /**
     * Nettoyage des utilisateurs inactifs.
     */
    @Scheduled(cron = "0 0 2 * * ?") // Tous les jours à 2h du matin
    @Transactional
    public void cleanupInactiveUsers() {
        log.info("Starting cleanup of inactive users");
        
        LocalDateTime cutoffDate = LocalDateTime.now().minusMonths(6);
        int deletedCount = userRepository.deleteInactiveUsersBefore(UserStatus.INACTIVE, cutoffDate);
        
        log.info("Cleaned up {} inactive users", deletedCount);
    }
    
    /**
     * Méthode pour le gauge des métriques.
     */
    private long getTotalUserCount() {
        return userRepository.count();
    }
}
```

---

## Configuration et profils

### Configuration moderne avec Spring Boot 3.x

```java
/**
 * Configuration moderne avec Spring Boot 3.x.
 */
@Configuration
@EnableConfigurationProperties({AppProperties.class, DatabaseProperties.class})
@EnableScheduling
@EnableAsync
@EnableCaching
public class ModernSpringBootConfiguration {
    
    private final AppProperties appProperties;
    private final DatabaseProperties databaseProperties;
    
    public ModernSpringBootConfiguration(AppProperties appProperties, DatabaseProperties databaseProperties) {
        this.appProperties = appProperties;
        this.databaseProperties = databaseProperties;
    }
    
    /**
     * Configuration de la base de données.
     */
    @Bean
    @ConfigurationProperties("spring.datasource.hikari")
    public HikariConfig hikariConfig() {
        HikariConfig config = new HikariConfig();
        config.setMaximumPoolSize(databaseProperties.getMaxPoolSize());
        config.setMinimumIdle(databaseProperties.getMinIdle());
        config.setConnectionTimeout(databaseProperties.getConnectionTimeout());
        config.setIdleTimeout(databaseProperties.getIdleTimeout());
        config.setMaxLifetime(databaseProperties.getMaxLifetime());
        config.setLeakDetectionThreshold(60000);
        return config;
    }
    
    /**
     * Configuration du cache avec Caffeine.
     */
    @Bean
    @ConditionalOnProperty(name = "app.cache.enabled", havingValue = "true")
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.setCaffeine(Caffeine.newBuilder()
            .maximumSize(appProperties.getCache().getMaxSize())
            .expireAfterWrite(Duration.ofSeconds(appProperties.getCache().getTtl()))
            .recordStats());
        return cacheManager;
    }
    
    /**
     * Configuration des métriques.
     */
    @Bean
    @ConditionalOnProperty(name = "app.monitoring.metrics.enabled", havingValue = "true")
    public MeterRegistry meterRegistry() {
        return new SimpleMeterRegistry();
    }
    
    /**
     * Configuration des intercepteurs.
     */
    @Bean
    public WebMvcConfigurer webMvcConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(new LoggingInterceptor())
                    .addPathPatterns("/api/**");
                registry.addInterceptor(new TimingInterceptor())
                    .addPathPatterns("/api/**");
            }
            
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                    .allowedOriginPatterns("*")
                    .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                    .allowedHeaders("*")
                    .allowCredentials(true);
            }
        };
    }
    
    /**
     * Configuration des tâches asynchrones.
     */
    @Bean
    @ConditionalOnProperty(name = "app.virtual-threads.enabled", havingValue = "true")
    public TaskExecutor taskExecutor() {
        return new VirtualThreadTaskExecutor("async-");
    }
    
    @Bean
    @ConditionalOnProperty(name = "app.virtual-threads.enabled", havingValue = "false")
    public TaskExecutor taskExecutorTraditional() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("async-");
        executor.initialize();
        return executor;
    }
    
    /**
     * Configuration des tâches planifiées.
     */
    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(5);
        scheduler.setThreadNamePrefix("scheduled-");
        scheduler.initialize();
        return scheduler;
    }
    
    /**
     * Configuration de la validation.
     */
    @Bean
    public Validator validator() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        return factory.getValidator();
    }
    
    /**
     * Configuration des propriétés de base de données.
     */
    @ConfigurationProperties(prefix = "spring.datasource")
    @Data
    public static class DatabaseProperties {
        private int maxPoolSize = 20;
        private int minIdle = 5;
        private long connectionTimeout = 30000;
        private long idleTimeout = 600000;
        private long maxLifetime = 1800000;
    }
}
```

### Gestion des profils et environnements

```java
/**
 * Configuration spécifique aux profils.
 */
@Configuration
@Profile("dev")
public class DevConfiguration {
    
    @Bean
    @Primary
    public DataSource dataSource() {
        H2ConsoleProperties h2Console = new H2ConsoleProperties();
        h2Console.setEnabled(true);
        
        return new EmbeddedDatabaseBuilder()
            .setType(EmbeddedDatabaseType.H2)
            .setName("devdb")
            .build();
    }
    
    @Bean
    public CommandLineRunner initDevData(UserRepository userRepository) {
        return args -> {
            if (userRepository.count() == 0) {
                List<User> users = List.of(
                    User.builder().name("Alice").email("alice@dev.com").age(25).build(),
                    User.builder().name("Bob").email("bob@dev.com").age(30).build(),
                    User.builder().name("Charlie").email("charlie@dev.com").age(35).build()
                );
                userRepository.saveAll(users);
                System.out.println("Dev data initialized");
            }
        };
    }
}

@Configuration
@Profile("test")
public class TestConfiguration {
    
    @Bean
    @Primary
    public DataSource testDataSource() {
        return new EmbeddedDatabaseBuilder()
            .setType(EmbeddedDatabaseType.H2)
            .setName("testdb")
            .build();
    }
    
    @Bean
    public TestPropertySource testPropertySource() {
        return new TestPropertySource("classpath:test.properties");
    }
}

@Configuration
@Profile("prod")
public class ProdConfiguration {
    
    @Bean
    @Primary
    public DataSource prodDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(System.getenv("DATABASE_URL"));
        config.setUsername(System.getenv("DATABASE_USERNAME"));
        config.setPassword(System.getenv("DATABASE_PASSWORD"));
        config.setMaximumPoolSize(20);
        config.setMinimumIdle(5);
        return new HikariDataSource(config);
    }
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/actuator/health").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth2 -> oauth2
                .defaultSuccessUrl("/dashboard")
            );
        return http.build();
    }
}
```

---

## Exercices pratiques

### Exercice 1 : API REST complète avec Spring Boot

**Objectif :** Créer une API REST complète avec Spring Boot 3.x.

**Instructions :**
1. Créez un projet Spring Boot avec les dépendances nécessaires
2. Implémentez des entités JPA avec validation
3. Créez des repositories avec requêtes personnalisées
4. Développez des services avec gestion d'erreurs
5. Implémentez des contrôleurs REST avec documentation OpenAPI
6. Ajoutez la pagination, le tri et la recherche
7. Configurez les profils pour dev, test et prod
8. Testez l'API avec des tests d'intégration

### Exercice 2 : Système de cache et métriques

**Objectif :** Implémenter un système de cache et de métriques.

**Instructions :**
1. Configurez le cache avec Caffeine
2. Implémentez des métriques personnalisées avec Micrometer
3. Ajoutez des intercepteurs pour le logging et le timing
4. Configurez la surveillance avec Actuator
5. Implémentez des alertes basées sur les métriques
6. Testez les performances avec et sans cache
7. Documentez les métriques disponibles

### Exercice 3 : Architecture microservices

**Objectif :** Concevoir une architecture microservices avec Spring Boot.

**Instructions :**
1. Créez plusieurs microservices (user, order, payment)
2. Implémentez la communication entre services
3. Configurez la découverte de services
4. Ajoutez la gestion des erreurs et la résilience
5. Implémentez la sécurité inter-services
6. Configurez le monitoring et le tracing
7. Testez l'architecture complète

---

## Quiz de validation

### Question 1
Quel est l'avantage principal de Spring Boot ?

**A)** Il est plus rapide que les autres frameworks
**B)** Il fournit une configuration automatique et des starters
**C)** Il consomme moins de mémoire
**D)** Il est plus simple à apprendre

### Question 2
Quelle est la meilleure pratique pour l'injection de dépendances ?

**A)** Utiliser l'injection par constructeur
**B)** Utiliser l'injection par setter
**C)** Utiliser l'injection par champ
**D)** Utiliser des singletons statiques

### Question 3
Quel est l'avantage des DTOs dans une API REST ?

**A)** Ils sont plus rapides à sérialiser
**B)** Ils découplent l'API de l'entité et permettent la validation
**C)** Ils consomment moins de mémoire
**D)** Ils évitent les erreurs de compilation

### Question 4
Quelle est la meilleure pratique pour la gestion des erreurs ?

**A)** Utiliser des exceptions génériques
**B)** Créer des exceptions métier spécifiques et les gérer globalement
**C)** Ignorer les erreurs
**D)** Utiliser des codes de retour

---

## Résumé du chapitre

### Points clés à retenir

1. **Spring Boot 3.x** : Framework moderne avec configuration automatique et starters
2. **Injection de dépendances** : Utilisez l'injection par constructeur pour l'immutabilité
3. **Architecture REST** : DTOs, validation, pagination et gestion d'erreurs
4. **Services et Repositories** : Séparation des responsabilités et requêtes optimisées
5. **Configuration** : Profils, propriétés et Beans pour différents environnements

### Bonnes pratiques établies

- Utilisez l'injection par constructeur pour l'immutabilité
- Implémentez des DTOs pour découpler l'API des entités
- Configurez des profils pour différents environnements
- Utilisez des exceptions métier spécifiques
- Documentez vos APIs avec OpenAPI/Swagger

### Prochaines étapes

Dans le chapitre suivant, nous explorerons :
- La persistance et les bases de données
- JPA/Hibernate et les requêtes optimisées
- Les migrations et la gestion des schémas
- Un projet pratique : système de gestion produit/commande

### Ressources complémentaires

- [Spring Boot Documentation](https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/docs/current/reference/html/)
- [Spring Web MVC](https://docs.spring.io/spring-framework/docs/current/reference/html/web.html)
- [OpenAPI Documentation](https://springdoc.org/)

---

**🎯 Défi personnel :** Créez une API REST complète avec Spring Boot 3.x qui gère des milliers d'utilisateurs. Implémentez le cache, les métriques, et la surveillance. Testez les performances et optimisez selon les besoins.

**📝 Journal d'apprentissage :** Notez les avantages de Spring Boot que vous avez observés. Dans quels cas préféreriez-vous utiliser Spring Boot vs d'autres frameworks ?
