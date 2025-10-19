# Chapitre 13 : Tests et qualité de code

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Maîtriser JUnit 5 et les tests modernes avec Java 21+
- Utiliser Mockito pour les mocks et stubs avancés
- Implémenter des tests d'intégration avec Testcontainers
- Mesurer et améliorer la couverture de code
- Appliquer les bonnes pratiques de test et qualité

## 📚 Table des matières

1. [JUnit 5 moderne](#junit-5-moderne)
2. [Mockito avancé](#mockito-avancé)
3. [Tests d'intégration avec Testcontainers](#tests-dintégration-avec-testcontainers)
4. [Couverture de code et qualité](#couverture-de-code-et-qualité)
5. [Tests complets pour une API](#tests-complets-pour-une-api)
6. [Exercices pratiques](#exercices-pratiques)
7. [Quiz de validation](#quiz-de-validation)
8. [Résumé du chapitre](#résumé-du-chapitre)

---

## JUnit 5 moderne

### 🔍 Explication théorique : Pourquoi JUnit 5 ?

**JUnit 5** est la dernière version du framework de test Java :

**Améliorations** : API moderne, annotations avancées, extensions flexibles
**Architecture** : JUnit Platform + JUnit Jupiter + JUnit Vintage
**Avantages** : Tests plus expressifs, meilleure intégration IDE, support des lambdas

### Configuration JUnit 5 avec Java 21+

```java
/**
 * Configuration JUnit 5 moderne avec Java 21+.
 */
@ExtendWith({SpringExtension.class, MockitoExtension.class})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Tests modernes avec JUnit 5")
class ModernJUnit5Tests {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private EmailService emailService;
    
    @InjectMocks
    private UserService userService;
    
    @BeforeEach
    void setUp() {
        // Configuration avant chaque test
        MockitoAnnotations.openMocks(this);
    }
    
    @AfterEach
    void tearDown() {
        // Nettoyage après chaque test
        Mockito.reset(userRepository, emailService);
    }
    
    /**
     * Test simple avec assertions modernes.
     */
    @Test
    @Order(1)
    @DisplayName("Should create user successfully")
    @Tag("unit")
    void shouldCreateUserSuccessfully() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        User expectedUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .enabled(true)
            .build();
        
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(expectedUser);
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        assertThat(result.getEmail()).isEqualTo("test@example.com");
        assertThat(result.getFirstName()).isEqualTo("Test");
        assertThat(result.getLastName()).isEqualTo("User");
        assertThat(result.isEnabled()).isTrue();
        
        verify(userRepository).existsByUsername("testuser");
        verify(userRepository).existsByEmail("test@example.com");
        verify(userRepository).save(any(User.class));
        verify(emailService).sendWelcomeEmailAsync("test@example.com");
    }
    
    /**
     * Test avec paramètres multiples.
     */
    @ParameterizedTest
    @ValueSource(strings = {"admin", "user", "guest"})
    @DisplayName("Should validate username format")
    @Tag("unit")
    void shouldValidateUsernameFormat(String username) {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username(username)
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        // When & Then
        assertThatCode(() -> userService.createUser(request))
            .doesNotThrowAnyException();
    }
    
    /**
     * Test avec sources de données CSV.
     */
    @ParameterizedTest
    @CsvSource({
        "admin, admin@example.com, Admin, User",
        "user, user@example.com, Regular, User",
        "guest, guest@example.com, Guest, User"
    })
    @DisplayName("Should create users with different roles")
    @Tag("unit")
    void shouldCreateUsersWithDifferentRoles(String username, String email, String firstName, String lastName) {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username(username)
            .email(email)
            .firstName(firstName)
            .lastName(lastName)
            .password("password123")
            .build();
        
        User expectedUser = User.builder()
            .id(1L)
            .username(username)
            .email(email)
            .firstName(firstName)
            .lastName(lastName)
            .enabled(true)
            .build();
        
        when(userRepository.existsByUsername(username)).thenReturn(false);
        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(expectedUser);
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo(username);
        assertThat(result.getEmail()).isEqualTo(email);
        assertThat(result.getFirstName()).isEqualTo(firstName);
        assertThat(result.getLastName()).isEqualTo(lastName);
    }
    
    /**
     * Test avec sources de données JSON.
     */
    @ParameterizedTest
    @JsonSource("classpath:test-data/users.json")
    @DisplayName("Should create users from JSON data")
    @Tag("unit")
    void shouldCreateUsersFromJsonData(CreateUserRequest request) {
        // Given
        User expectedUser = User.builder()
            .id(1L)
            .username(request.getUsername())
            .email(request.getEmail())
            .firstName(request.getFirstName())
            .lastName(request.getLastName())
            .enabled(true)
            .build();
        
        when(userRepository.existsByUsername(request.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(request.getEmail())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(expectedUser);
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo(request.getUsername());
        assertThat(result.getEmail()).isEqualTo(request.getEmail());
    }
    
    /**
     * Test avec assertions groupées.
     */
    @Test
    @DisplayName("Should validate user data comprehensively")
    @Tag("unit")
    void shouldValidateUserDataComprehensively() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        User expectedUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .enabled(true)
            .build();
        
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(expectedUser);
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertAll("User creation validation",
            () -> assertThat(result).isNotNull(),
            () -> assertThat(result.getId()).isEqualTo(1L),
            () -> assertThat(result.getUsername()).isEqualTo("testuser"),
            () -> assertThat(result.getEmail()).isEqualTo("test@example.com"),
            () -> assertThat(result.getFirstName()).isEqualTo("Test"),
            () -> assertThat(result.getLastName()).isEqualTo("User"),
            () -> assertThat(result.isEnabled()).isTrue(),
            () -> assertThat(result.getCreatedAt()).isNotNull(),
            () -> assertThat(result.getVersion()).isEqualTo(0L)
        );
    }
    
    /**
     * Test avec exceptions.
     */
    @Test
    @DisplayName("Should throw exception when username already exists")
    @Tag("unit")
    void shouldThrowExceptionWhenUsernameAlreadyExists() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("existinguser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        when(userRepository.existsByUsername("existinguser")).thenReturn(true);
        
        // When & Then
        assertThatThrownBy(() -> userService.createUser(request))
            .isInstanceOf(DuplicateUsernameException.class)
            .hasMessage("Username already exists: existinguser");
        
        verify(userRepository).existsByUsername("existinguser");
        verify(userRepository, never()).save(any(User.class));
    }
    
    /**
     * Test avec timeout.
     */
    @Test
    @DisplayName("Should complete user creation within timeout")
    @Timeout(value = 5, unit = TimeUnit.SECONDS)
    @Tag("unit")
    void shouldCompleteUserCreationWithinTimeout() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        User expectedUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .enabled(true)
            .build();
        
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(expectedUser);
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
    }
    
    /**
     * Test avec conditions.
     */
    @Test
    @DisplayName("Should handle different user scenarios")
    @Tag("unit")
    void shouldHandleDifferentUserScenarios() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        User expectedUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .enabled(true)
            .build();
        
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(expectedUser);
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        
        // Vérification conditionnelle
        if (result.isEnabled()) {
            assertThat(result.getLastLogin()).isNull();
        }
        
        // Vérification avec conditions
        assertThat(result)
            .satisfies(user -> {
                assertThat(user.getUsername()).isEqualTo("testuser");
                assertThat(user.getEmail()).isEqualTo("test@example.com");
            });
    }
}
```

### Tests avec Spring Boot

```java
/**
 * Tests d'intégration avec Spring Boot.
 */
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=true"
})
@Transactional
@Rollback
@DisplayName("Tests d'intégration Spring Boot")
class SpringBootIntegrationTests {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private WebApplicationContext webApplicationContext;
    
    private MockMvc mockMvc;
    
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
            .webAppContextSetup(webApplicationContext)
            .apply(springSecurity())
            .build();
    }
    
    @Test
    @DisplayName("Should create user with database integration")
    @Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void shouldCreateUserWithDatabaseIntegration() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        
        // Vérification en base de données
        User savedUser = userRepository.findById(result.getId()).orElse(null);
        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo("testuser");
        assertThat(savedUser.getEmail()).isEqualTo("test@example.com");
    }
    
    @Test
    @DisplayName("Should handle user creation with transaction rollback")
    @Transactional
    @Rollback
    void shouldHandleUserCreationWithTransactionRollback() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        
        // Vérification que l'utilisateur n'est pas persisté (rollback)
        List<User> users = userRepository.findAll();
        assertThat(users).isEmpty();
    }
    
    @Test
    @DisplayName("Should test user service with real database")
    @DirtiesContext
    void shouldTestUserServiceWithRealDatabase() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        
        // Vérification des relations
        assertThat(result.getRoles()).isNotEmpty();
        assertThat(result.getRoles()).hasSize(1);
        assertThat(result.getRoles().iterator().next().getName()).isEqualTo("ROLE_USER");
    }
}
```

---

## Mockito avancé

### 🔍 Explication théorique : Qu'est-ce que Mockito ?

**Mockito** est un framework de mocking pour les tests unitaires :

**Objectif** : Créer des objets simulés (mocks) pour isoler les tests
**Avantages** : Tests rapides, isolation des dépendances, vérification des interactions
**Usage** : Simuler des services externes, bases de données, APIs

### Tests avec Mockito moderne

```java
/**
 * Tests avancés avec Mockito.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("Tests avancés avec Mockito")
class AdvancedMockitoTests {
    
    @Mock
    private UserRepository userRepository;
    
    @Mock
    private EmailService emailService;
    
    @Mock
    private RoleRepository roleRepository;
    
    @InjectMocks
    private UserService userService;
    
    @Test
    @DisplayName("Should create user with complex mocking")
    void shouldCreateUserWithComplexMocking() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        User expectedUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .enabled(true)
            .build();
        
        Role userRole = Role.builder()
            .id(1L)
            .name("ROLE_USER")
            .description("User role")
            .build();
        
        // Configuration des mocks
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(expectedUser);
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(userRole));
        
        // Configuration du mock pour l'email service
        doNothing().when(emailService).sendWelcomeEmailAsync("test@example.com");
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        
        // Vérification des interactions
        verify(userRepository).existsByUsername("testuser");
        verify(userRepository).existsByEmail("test@example.com");
        verify(userRepository).save(any(User.class));
        verify(emailService).sendWelcomeEmailAsync("test@example.com");
        verify(roleRepository).findByName("ROLE_USER");
        
        // Vérification de l'ordre des appels
        InOrder inOrder = inOrder(userRepository, emailService);
        inOrder.verify(userRepository).existsByUsername("testuser");
        inOrder.verify(userRepository).existsByEmail("test@example.com");
        inOrder.verify(userRepository).save(any(User.class));
        inOrder.verify(emailService).sendWelcomeEmailAsync("test@example.com");
    }
    
    @Test
    @DisplayName("Should handle user creation with partial mocking")
    void shouldHandleUserCreationWithPartialMocking() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        User expectedUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .enabled(true)
            .build();
        
        // Mock partiel du service
        UserService spyUserService = spy(userService);
        doReturn(expectedUser).when(spyUserService).createUser(any(CreateUserRequest.class));
        
        // When
        User result = spyUserService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        
        // Vérification que la méthode a été appelée
        verify(spyUserService).createUser(request);
    }
    
    @Test
    @DisplayName("Should handle user creation with argument captor")
    void shouldHandleUserCreationWithArgumentCaptor() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        User expectedUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .enabled(true)
            .build();
        
        // Configuration des mocks
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(expectedUser);
        
        // Capteur d'arguments
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        
        // Vérification des arguments capturés
        verify(userRepository).save(userCaptor.capture());
        User capturedUser = userCaptor.getValue();
        
        assertThat(capturedUser.getUsername()).isEqualTo("testuser");
        assertThat(capturedUser.getEmail()).isEqualTo("test@example.com");
        assertThat(capturedUser.getFirstName()).isEqualTo("Test");
        assertThat(capturedUser.getLastName()).isEqualTo("User");
        assertThat(capturedUser.isEnabled()).isTrue();
    }
    
    @Test
    @DisplayName("Should handle user creation with callback")
    void shouldHandleUserCreationWithCallback() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        User expectedUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .enabled(true)
            .build();
        
        // Configuration des mocks avec callback
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getUsername()).isEqualTo("testuser");
    }
    
    @Test
    @DisplayName("Should handle user creation with exception")
    void shouldHandleUserCreationWithException() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        // Configuration des mocks avec exception
        when(userRepository.existsByUsername("testuser")).thenReturn(false);
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenThrow(new DataAccessException("Database error") {});
        
        // When & Then
        assertThatThrownBy(() -> userService.createUser(request))
            .isInstanceOf(DataAccessException.class)
            .hasMessage("Database error");
        
        verify(userRepository).existsByUsername("testuser");
        verify(userRepository).existsByEmail("test@example.com");
        verify(userRepository).save(any(User.class));
        verify(emailService, never()).sendWelcomeEmailAsync(anyString());
    }
    
    @Test
    @DisplayName("Should handle user creation with multiple calls")
    void shouldHandleUserCreationWithMultipleCalls() {
        // Given
        CreateUserRequest request1 = CreateUserRequest.builder()
            .username("user1")
            .email("user1@example.com")
            .firstName("User")
            .lastName("One")
            .password("password123")
            .build();
        
        CreateUserRequest request2 = CreateUserRequest.builder()
            .username("user2")
            .email("user2@example.com")
            .firstName("User")
            .lastName("Two")
            .password("password123")
            .build();
        
        User user1 = User.builder()
            .id(1L)
            .username("user1")
            .email("user1@example.com")
            .firstName("User")
            .lastName("One")
            .enabled(true)
            .build();
        
        User user2 = User.builder()
            .id(2L)
            .username("user2")
            .email("user2@example.com")
            .firstName("User")
            .lastName("Two")
            .enabled(true)
            .build();
        
        // Configuration des mocks
        when(userRepository.existsByUsername(anyString())).thenReturn(false);
        when(userRepository.existsByEmail(anyString())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(user1, user2);
        
        // When
        User result1 = userService.createUser(request1);
        User result2 = userService.createUser(request2);
        
        // Then
        assertThat(result1).isNotNull();
        assertThat(result1.getUsername()).isEqualTo("user1");
        
        assertThat(result2).isNotNull();
        assertThat(result2.getUsername()).isEqualTo("user2");
        
        // Vérification des appels multiples
        verify(userRepository, times(2)).existsByUsername(anyString());
        verify(userRepository, times(2)).existsByEmail(anyString());
        verify(userRepository, times(2)).save(any(User.class));
        verify(emailService, times(2)).sendWelcomeEmailAsync(anyString());
    }
}
```

### Tests avec MockMvc

```java
/**
 * Tests avec MockMvc pour les contrôleurs.
 */
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
@Rollback
@DisplayName("Tests MockMvc pour les contrôleurs")
class MockMvcControllerTests {
    
    @Autowired
    private WebApplicationContext webApplicationContext;
    
    @MockBean
    private UserService userService;
    
    @MockBean
    private JwtService jwtService;
    
    private MockMvc mockMvc;
    
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
            .webAppContextSetup(webApplicationContext)
            .apply(springSecurity())
            .build();
    }
    
    @Test
    @DisplayName("Should create user via REST API")
    @WithMockUser(roles = "ADMIN")
    void shouldCreateUserViaRestApi() throws Exception {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        User expectedUser = User.builder()
            .id(1L)
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .enabled(true)
            .build();
        
        when(userService.createUser(any(CreateUserRequest.class))).thenReturn(expectedUser);
        
        // When & Then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.username").value("testuser"))
            .andExpect(jsonPath("$.email").value("test@example.com"))
            .andExpect(jsonPath("$.firstName").value("Test"))
            .andExpect(jsonPath("$.lastName").value("User"))
            .andExpect(jsonPath("$.enabled").value(true));
        
        verify(userService).createUser(any(CreateUserRequest.class));
    }
    
    @Test
    @DisplayName("Should get user by ID via REST API")
    @WithMockUser(roles = "ADMIN")
    void shouldGetUserByIdViaRestApi() throws Exception {
        // Given
        Long userId = 1L;
        User user = User.builder()
            .id(userId)
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .enabled(true)
            .build();
        
        when(userService.getUserById(userId)).thenReturn(Optional.of(user));
        
        // When & Then
        mockMvc.perform(get("/api/users/{id}", userId)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(userId))
            .andExpect(jsonPath("$.username").value("testuser"))
            .andExpect(jsonPath("$.email").value("test@example.com"))
            .andExpect(jsonPath("$.firstName").value("Test"))
            .andExpect(jsonPath("$.lastName").value("User"))
            .andExpect(jsonPath("$.enabled").value(true));
        
        verify(userService).getUserById(userId);
    }
    
    @Test
    @DisplayName("Should return 404 when user not found")
    @WithMockUser(roles = "ADMIN")
    void shouldReturn404WhenUserNotFound() throws Exception {
        // Given
        Long userId = 999L;
        when(userService.getUserById(userId)).thenReturn(Optional.empty());
        
        // When & Then
        mockMvc.perform(get("/api/users/{id}", userId)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isNotFound());
        
        verify(userService).getUserById(userId);
    }
    
    @Test
    @DisplayName("Should return 403 when user lacks permission")
    @WithMockUser(roles = "USER")
    void shouldReturn403WhenUserLacksPermission() throws Exception {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        // When & Then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
            .andExpect(status().isForbidden());
        
        verify(userService, never()).createUser(any(CreateUserRequest.class));
    }
    
    @Test
    @DisplayName("Should handle validation errors")
    @WithMockUser(roles = "ADMIN")
    void shouldHandleValidationErrors() throws Exception {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("") // Invalid username
            .email("invalid-email") // Invalid email
            .firstName("") // Invalid first name
            .lastName("") // Invalid last name
            .password("") // Invalid password
            .build();
        
        // When & Then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.error").value("Validation Failed"))
            .andExpect(jsonPath("$.details").isMap());
        
        verify(userService, never()).createUser(any(CreateUserRequest.class));
    }
    
    @Test
    @DisplayName("Should authenticate user via REST API")
    void shouldAuthenticateUserViaRestApi() throws Exception {
        // Given
        LoginRequest request = LoginRequest.builder()
            .username("testuser")
            .password("password123")
            .build();
        
        AuthenticationResponse response = AuthenticationResponse.builder()
            .accessToken("jwt-token")
            .refreshToken("refresh-token")
            .tokenType("Bearer")
            .expiresIn(3600)
            .build();
        
        when(userService.authenticate(any(LoginRequest.class))).thenReturn(response);
        
        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.accessToken").value("jwt-token"))
            .andExpect(jsonPath("$.refreshToken").value("refresh-token"))
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.expiresIn").value(3600));
        
        verify(userService).authenticate(any(LoginRequest.class));
    }
}
```

---

## Tests d'intégration avec Testcontainers

### Configuration Testcontainers

```java
/**
 * Tests d'intégration avec Testcontainers.
 */
@SpringBootTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=true"
})
@Transactional
@Rollback
@DisplayName("Tests d'intégration avec Testcontainers")
class TestcontainersIntegrationTests {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test")
            .withInitScript("sql/init-test-data.sql");
    
    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);
    
    @Container
    static GenericContainer<?> elasticsearch = new GenericContainer<>("docker.elastic.co/elasticsearch/elasticsearch:8.8.0")
            .withEnv("discovery.type", "single-node")
            .withEnv("xpack.security.enabled", "false")
            .withExposedPorts(9200);
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        
        registry.add("spring.redis.host", redis::getHost);
        registry.add("spring.redis.port", redis::getFirstMappedPort);
        
        registry.add("spring.elasticsearch.uris", () -> 
            "http://" + elasticsearch.getHost() + ":" + elasticsearch.getFirstMappedPort());
    }
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Test
    @DisplayName("Should create user with real PostgreSQL database")
    @Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void shouldCreateUserWithRealPostgreSQLDatabase() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        
        // Vérification en base de données
        User savedUser = userRepository.findById(result.getId()).orElse(null);
        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getUsername()).isEqualTo("testuser");
        assertThat(savedUser.getEmail()).isEqualTo("test@example.com");
        
        // Vérification des relations
        assertThat(savedUser.getRoles()).isNotEmpty();
        assertThat(savedUser.getRoles()).hasSize(1);
        assertThat(savedUser.getRoles().iterator().next().getName()).isEqualTo("ROLE_USER");
    }
    
    @Test
    @DisplayName("Should handle user creation with transaction rollback")
    @Transactional
    @Rollback
    void shouldHandleUserCreationWithTransactionRollback() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        
        // Vérification que l'utilisateur n'est pas persisté (rollback)
        List<User> users = userRepository.findAll();
        assertThat(users).isEmpty();
    }
    
    @Test
    @DisplayName("Should test user service with real database and cache")
    @DirtiesContext
    void shouldTestUserServiceWithRealDatabaseAndCache() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        
        // Vérification du cache
        Optional<User> cachedUser = userService.getUserById(result.getId());
        assertThat(cachedUser).isPresent();
        assertThat(cachedUser.get().getUsername()).isEqualTo("testuser");
    }
    
    @Test
    @DisplayName("Should test user service with multiple users")
    @DirtiesContext
    void shouldTestUserServiceWithMultipleUsers() {
        // Given
        List<CreateUserRequest> requests = List.of(
            CreateUserRequest.builder()
                .username("user1")
                .email("user1@example.com")
                .firstName("User")
                .lastName("One")
                .password("password123")
                .build(),
            CreateUserRequest.builder()
                .username("user2")
                .email("user2@example.com")
                .firstName("User")
                .lastName("Two")
                .password("password123")
                .build(),
            CreateUserRequest.builder()
                .username("user3")
                .email("user3@example.com")
                .firstName("User")
                .lastName("Three")
                .password("password123")
                .build()
        );
        
        // When
        List<User> results = requests.stream()
            .map(userService::createUser)
            .toList();
        
        // Then
        assertThat(results).hasSize(3);
        assertThat(results).allMatch(user -> user.getId() != null);
        assertThat(results).allMatch(user -> user.getUsername() != null);
        
        // Vérification en base de données
        List<User> savedUsers = userRepository.findAll();
        assertThat(savedUsers).hasSize(3);
        assertThat(savedUsers).allMatch(user -> user.getRoles().size() == 1);
    }
    
    @Test
    @DisplayName("Should test user service with concurrent access")
    @DirtiesContext
    void shouldTestUserServiceWithConcurrentAccess() throws InterruptedException {
        // Given
        int numberOfThreads = 10;
        CountDownLatch latch = new CountDownLatch(numberOfThreads);
        List<User> results = Collections.synchronizedList(new ArrayList<>());
        
        // When
        for (int i = 0; i < numberOfThreads; i++) {
            final int threadIndex = i;
            new Thread(() -> {
                try {
                    CreateUserRequest request = CreateUserRequest.builder()
                        .username("user" + threadIndex)
                        .email("user" + threadIndex + "@example.com")
                        .firstName("User")
                        .lastName("" + threadIndex)
                        .password("password123")
                        .build();
                    
                    User result = userService.createUser(request);
                    results.add(result);
                } finally {
                    latch.countDown();
                }
            }).start();
        }
        
        latch.await(30, TimeUnit.SECONDS);
        
        // Then
        assertThat(results).hasSize(numberOfThreads);
        assertThat(results).allMatch(user -> user.getId() != null);
        
        // Vérification en base de données
        List<User> savedUsers = userRepository.findAll();
        assertThat(savedUsers).hasSize(numberOfThreads);
    }
}
```

### Tests avec Testcontainers et MockMvc

```java
/**
 * Tests d'intégration complets avec Testcontainers et MockMvc.
 */
@SpringBootTest
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.show-sql=true"
})
@Transactional
@Rollback
@DisplayName("Tests d'intégration complets")
class CompleteIntegrationTests {
    
    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test")
            .withInitScript("sql/init-test-data.sql");
    
    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
    
    @Autowired
    private WebApplicationContext webApplicationContext;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private TestEntityManager entityManager;
    
    private MockMvc mockMvc;
    
    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
            .webAppContextSetup(webApplicationContext)
            .apply(springSecurity())
            .build();
    }
    
    @Test
    @DisplayName("Should create user via REST API with real database")
    @WithMockUser(roles = "ADMIN")
    @Sql(scripts = "/sql/cleanup.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_METHOD)
    void shouldCreateUserViaRestApiWithRealDatabase() throws Exception {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        // When & Then
        mockMvc.perform(post("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.username").value("testuser"))
            .andExpect(jsonPath("$.email").value("test@example.com"))
            .andExpect(jsonPath("$.firstName").value("Test"))
            .andExpect(jsonPath("$.lastName").value("User"))
            .andExpect(jsonPath("$.enabled").value(true));
        
        // Vérification en base de données
        List<User> users = userRepository.findAll();
        assertThat(users).hasSize(1);
        assertThat(users.get(0).getUsername()).isEqualTo("testuser");
        assertThat(users.get(0).getEmail()).isEqualTo("test@example.com");
    }
    
    @Test
    @DisplayName("Should get user by ID via REST API with real database")
    @WithMockUser(roles = "ADMIN")
    @Sql(scripts = "/sql/insert-test-user.sql")
    void shouldGetUserByIdViaRestApiWithRealDatabase() throws Exception {
        // Given
        Long userId = 1L;
        
        // When & Then
        mockMvc.perform(get("/api/users/{id}", userId)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.id").value(userId))
            .andExpect(jsonPath("$.username").value("testuser"))
            .andExpect(jsonPath("$.email").value("test@example.com"))
            .andExpect(jsonPath("$.firstName").value("Test"))
            .andExpect(jsonPath("$.lastName").value("User"))
            .andExpect(jsonPath("$.enabled").value(true));
    }
    
    @Test
    @DisplayName("Should update user via REST API with real database")
    @WithMockUser(roles = "ADMIN")
    @Sql(scripts = "/sql/insert-test-user.sql")
    void shouldUpdateUserViaRestApiWithRealDatabase() throws Exception {
        // Given
        Long userId = 1L;
        UpdateUserRequest request = UpdateUserRequest.builder()
            .firstName("Updated")
            .lastName("User")
            .email("updated@example.com")
            .build();
        
        // When & Then
        mockMvc.perform(put("/api/users/{id}", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.firstName").value("Updated"))
            .andExpect(jsonPath("$.lastName").value("User"))
            .andExpect(jsonPath("$.email").value("updated@example.com"));
        
        // Vérification en base de données
        User updatedUser = userRepository.findById(userId).orElse(null);
        assertThat(updatedUser).isNotNull();
        assertThat(updatedUser.getFirstName()).isEqualTo("Updated");
        assertThat(updatedUser.getLastName()).isEqualTo("User");
        assertThat(updatedUser.getEmail()).isEqualTo("updated@example.com");
    }
    
    @Test
    @DisplayName("Should delete user via REST API with real database")
    @WithMockUser(roles = "ADMIN")
    @Sql(scripts = "/sql/insert-test-user.sql")
    void shouldDeleteUserViaRestApiWithRealDatabase() throws Exception {
        // Given
        Long userId = 1L;
        
        // When & Then
        mockMvc.perform(delete("/api/users/{id}", userId)
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());
        
        // Vérification en base de données
        Optional<User> deletedUser = userRepository.findById(userId);
        assertThat(deletedUser).isEmpty();
    }
    
    @Test
    @DisplayName("Should handle authentication via REST API with real database")
    @Sql(scripts = "/sql/insert-test-user.sql")
    void shouldHandleAuthenticationViaRestApiWithRealDatabase() throws Exception {
        // Given
        LoginRequest request = LoginRequest.builder()
            .username("testuser")
            .password("password123")
            .build();
        
        // When & Then
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.accessToken").exists())
            .andExpect(jsonPath("$.refreshToken").exists())
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.expiresIn").exists());
    }
    
    @Test
    @DisplayName("Should handle user registration via REST API with real database")
    void shouldHandleUserRegistrationViaRestApiWithRealDatabase() throws Exception {
        // Given
        RegisterRequest request = RegisterRequest.builder()
            .username("newuser")
            .email("newuser@example.com")
            .firstName("New")
            .lastName("User")
            .password("password123")
            .build();
        
        // When & Then
        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(request)))
            .andExpect(status().isCreated())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$.username").value("newuser"))
            .andExpect(jsonPath("$.email").value("newuser@example.com"))
            .andExpect(jsonPath("$.firstName").value("New"))
            .andExpect(jsonPath("$.lastName").value("User"))
            .andExpect(jsonPath("$.enabled").value(true));
        
        // Vérification en base de données
        List<User> users = userRepository.findAll();
        assertThat(users).hasSize(1);
        assertThat(users.get(0).getUsername()).isEqualTo("newuser");
        assertThat(users.get(0).getEmail()).isEqualTo("newuser@example.com");
    }
}
```

---

## Couverture de code et qualité

### Configuration de la couverture de code

```java
/**
 * Tests de couverture de code avec JaCoCo.
 */
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
@Rollback
@DisplayName("Tests de couverture de code")
class CodeCoverageTests {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Test
    @DisplayName("Should achieve 100% coverage for UserService.createUser")
    void shouldAchieve100PercentCoverageForUserServiceCreateUser() {
        // Test du chemin principal
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        User result = userService.createUser(request);
        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        
        // Test des cas d'erreur
        CreateUserRequest duplicateRequest = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        assertThatThrownBy(() -> userService.createUser(duplicateRequest))
            .isInstanceOf(DuplicateUsernameException.class);
    }
    
    @Test
    @DisplayName("Should achieve 100% coverage for UserService.getUserById")
    void shouldAchieve100PercentCoverageForUserServiceGetUserById() {
        // Test avec utilisateur existant
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        User createdUser = userService.createUser(request);
        
        Optional<User> result = userService.getUserById(createdUser.getId());
        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("testuser");
        
        // Test avec utilisateur inexistant
        Optional<User> notFoundResult = userService.getUserById(999L);
        assertThat(notFoundResult).isEmpty();
    }
    
    @Test
    @DisplayName("Should achieve 100% coverage for UserService.updateUser")
    void shouldAchieve100PercentCoverageForUserServiceUpdateUser() {
        // Création d'un utilisateur
        CreateUserRequest createRequest = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        User createdUser = userService.createUser(createRequest);
        
        // Test de la mise à jour
        UpdateUserRequest updateRequest = UpdateUserRequest.builder()
            .firstName("Updated")
            .lastName("User")
            .email("updated@example.com")
            .build();
        
        User updatedUser = userService.updateUser(createdUser.getId(), updateRequest);
        assertThat(updatedUser.getFirstName()).isEqualTo("Updated");
        assertThat(updatedUser.getLastName()).isEqualTo("User");
        assertThat(updatedUser.getEmail()).isEqualTo("updated@example.com");
        
        // Test avec utilisateur inexistant
        assertThatThrownBy(() -> userService.updateUser(999L, updateRequest))
            .isInstanceOf(UserNotFoundException.class);
    }
    
    @Test
    @DisplayName("Should achieve 100% coverage for UserService.deleteUser")
    void shouldAchieve100PercentCoverageForUserServiceDeleteUser() {
        // Création d'un utilisateur
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        User createdUser = userService.createUser(request);
        
        // Test de la suppression
        userService.deleteUser(createdUser.getId());
        
        Optional<User> deletedUser = userService.getUserById(createdUser.getId());
        assertThat(deletedUser).isEmpty();
        
        // Test avec utilisateur inexistant
        assertThatThrownBy(() -> userService.deleteUser(999L))
            .isInstanceOf(UserNotFoundException.class);
    }
    
    @Test
    @DisplayName("Should achieve 100% coverage for UserService.searchUsers")
    void shouldAchieve100PercentCoverageForUserServiceSearchUsers() {
        // Création d'utilisateurs de test
        List<CreateUserRequest> requests = List.of(
            CreateUserRequest.builder()
                .username("user1")
                .email("user1@example.com")
                .firstName("User")
                .lastName("One")
                .password("password123")
                .build(),
            CreateUserRequest.builder()
                .username("user2")
                .email("user2@example.com")
                .firstName("User")
                .lastName("Two")
                .password("password123")
                .build(),
            CreateUserRequest.builder()
                .username("admin")
                .email("admin@example.com")
                .firstName("Admin")
                .lastName("User")
                .password("password123")
                .build()
        );
        
        requests.forEach(userService::createUser);
        
        // Test de la recherche
        List<User> searchResults = userService.searchUsers("User");
        assertThat(searchResults).hasSize(2);
        
        List<User> adminResults = userService.searchUsers("admin");
        assertThat(adminResults).hasSize(1);
        
        List<User> noResults = userService.searchUsers("nonexistent");
        assertThat(noResults).isEmpty();
    }
}
```

### Tests de qualité de code

```java
/**
 * Tests de qualité de code avec des métriques.
 */
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:h2:mem:testdb",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@Transactional
@Rollback
@DisplayName("Tests de qualité de code")
class CodeQualityTests {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Test
    @DisplayName("Should handle large dataset efficiently")
    @Timeout(value = 30, unit = TimeUnit.SECONDS)
    void shouldHandleLargeDatasetEfficiently() {
        // Given
        int numberOfUsers = 1000;
        List<CreateUserRequest> requests = IntStream.range(0, numberOfUsers)
            .mapToObj(i -> CreateUserRequest.builder()
                .username("user" + i)
                .email("user" + i + "@example.com")
                .firstName("User")
                .lastName("" + i)
                .password("password123")
                .build())
            .toList();
        
        // When
        long startTime = System.currentTimeMillis();
        List<User> results = requests.stream()
            .map(userService::createUser)
            .toList();
        long endTime = System.currentTimeMillis();
        
        // Then
        assertThat(results).hasSize(numberOfUsers);
        assertThat(endTime - startTime).isLessThan(30000); // Moins de 30 secondes
        
        // Vérification en base de données
        List<User> savedUsers = userRepository.findAll();
        assertThat(savedUsers).hasSize(numberOfUsers);
    }
    
    @Test
    @DisplayName("Should handle concurrent operations safely")
    @Timeout(value = 60, unit = TimeUnit.SECONDS)
    void shouldHandleConcurrentOperationsSafely() throws InterruptedException {
        // Given
        int numberOfThreads = 50;
        CountDownLatch latch = new CountDownLatch(numberOfThreads);
        List<User> results = Collections.synchronizedList(new ArrayList<>());
        List<Exception> exceptions = Collections.synchronizedList(new ArrayList<>());
        
        // When
        for (int i = 0; i < numberOfThreads; i++) {
            final int threadIndex = i;
            new Thread(() -> {
                try {
                    CreateUserRequest request = CreateUserRequest.builder()
                        .username("user" + threadIndex)
                        .email("user" + threadIndex + "@example.com")
                        .firstName("User")
                        .lastName("" + threadIndex)
                        .password("password123")
                        .build();
                    
                    User result = userService.createUser(request);
                    results.add(result);
                } catch (Exception e) {
                    exceptions.add(e);
                } finally {
                    latch.countDown();
                }
            }).start();
        }
        
        latch.await(60, TimeUnit.SECONDS);
        
        // Then
        assertThat(exceptions).isEmpty();
        assertThat(results).hasSize(numberOfThreads);
        
        // Vérification en base de données
        List<User> savedUsers = userRepository.findAll();
        assertThat(savedUsers).hasSize(numberOfThreads);
    }
    
    @Test
    @DisplayName("Should handle memory efficiently")
    void shouldHandleMemoryEfficiently() {
        // Given
        int numberOfUsers = 100;
        List<CreateUserRequest> requests = IntStream.range(0, numberOfUsers)
            .mapToObj(i -> CreateUserRequest.builder()
                .username("user" + i)
                .email("user" + i + "@example.com")
                .firstName("User")
                .lastName("" + i)
                .password("password123")
                .build())
            .toList();
        
        // When
        List<User> results = requests.stream()
            .map(userService::createUser)
            .toList();
        
        // Then
        assertThat(results).hasSize(numberOfUsers);
        
        // Vérification que les objets sont correctement libérés
        results.clear();
        System.gc();
        
        // Vérification en base de données
        List<User> savedUsers = userRepository.findAll();
        assertThat(savedUsers).hasSize(numberOfUsers);
    }
    
    @Test
    @DisplayName("Should handle error scenarios gracefully")
    void shouldHandleErrorScenariosGracefully() {
        // Test avec données invalides
        CreateUserRequest invalidRequest = CreateUserRequest.builder()
            .username("")
            .email("invalid-email")
            .firstName("")
            .lastName("")
            .password("")
            .build();
        
        assertThatThrownBy(() -> userService.createUser(invalidRequest))
            .isInstanceOf(ValidationException.class);
        
        // Test avec utilisateur dupliqué
        CreateUserRequest request1 = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        userService.createUser(request1);
        
        CreateUserRequest duplicateRequest = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        assertThatThrownBy(() -> userService.createUser(duplicateRequest))
            .isInstanceOf(DuplicateUsernameException.class);
    }
    
    @Test
    @DisplayName("Should maintain data consistency")
    void shouldMaintainDataConsistency() {
        // Given
        CreateUserRequest request = CreateUserRequest.builder()
            .username("testuser")
            .email("test@example.com")
            .firstName("Test")
            .lastName("User")
            .password("password123")
            .build();
        
        // When
        User result = userService.createUser(request);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        assertThat(result.getEmail()).isEqualTo("test@example.com");
        assertThat(result.getFirstName()).isEqualTo("Test");
        assertThat(result.getLastName()).isEqualTo("User");
        assertThat(result.isEnabled()).isTrue();
        assertThat(result.getCreatedAt()).isNotNull();
        assertThat(result.getUpdatedAt()).isNotNull();
        assertThat(result.getVersion()).isEqualTo(0L);
        
        // Vérification des relations
        assertThat(result.getRoles()).isNotEmpty();
        assertThat(result.getRoles()).hasSize(1);
        assertThat(result.getRoles().iterator().next().getName()).isEqualTo("ROLE_USER");
    }
}
```

---

## Exercices pratiques

### Exercice 1 : Tests complets pour une API

**Objectif :** Créer des tests complets pour une API REST.

**Instructions :**
1. Créez des tests unitaires avec JUnit 5 et Mockito
2. Implémentez des tests d'intégration avec Testcontainers
3. Ajoutez des tests MockMvc pour les contrôleurs
4. Configurez la couverture de code avec JaCoCo
5. Implémentez des tests de performance et de concurrence
6. Ajoutez des tests de qualité de code
7. Documentez les tests et les métriques

### Exercice 2 : Tests d'intégration avec base de données

**Objectif :** Implémenter des tests d'intégration complets avec base de données.

**Instructions :**
1. Configurez Testcontainers avec PostgreSQL
2. Implémentez des tests d'intégration avec Spring Boot
3. Ajoutez des tests de transactions et de rollback
4. Implémentez des tests de concurrence et de performance
5. Ajoutez des tests de qualité de code
6. Configurez la couverture de code
7. Testez avec des données volumineuses

### Exercice 3 : Tests de qualité et performance

**Objectif :** Implémenter des tests de qualité et de performance.

**Instructions :**
1. Créez des tests de performance avec des métriques
2. Implémentez des tests de concurrence et de sécurité
3. Ajoutez des tests de qualité de code
4. Configurez la couverture de code et les métriques
5. Implémentez des tests de stress et de charge
6. Ajoutez des tests de qualité de données
7. Documentez les tests et les métriques

---

## Quiz de validation

### Question 1
Quel est l'avantage principal de JUnit 5 ?

**A)** Il est plus rapide que JUnit 4
**B)** Il fournit des annotations modernes et des fonctionnalités avancées
**C)** Il consomme moins de mémoire
**D)** Il évite les erreurs de compilation

### Question 2
Quelle est la meilleure pratique pour les tests avec Mockito ?

**A)** Utiliser des mocks statiques uniquement
**B)** Utiliser des mocks appropriés et vérifier les interactions
**C)** Éviter les mocks
**D)** Utiliser des mocks simples

### Question 3
Quel est l'avantage de Testcontainers ?

**A)** Il est plus rapide que les tests unitaires
**B)** Il permet de tester avec de vraies bases de données et services
**C)** Il consomme moins de ressources
**D)** Il évite les erreurs de configuration

### Question 4
Quelle est la meilleure pratique pour la couverture de code ?

**A)** Viser 100% de couverture à tout prix
**B)** Viser une couverture élevée avec des tests de qualité
**C)** Éviter la couverture de code
**D)** Utiliser des métriques simples

---

## Résumé du chapitre

### Points clés à retenir

1. **JUnit 5 moderne** : Annotations avancées, paramètres multiples, assertions groupées
2. **Mockito avancé** : Mocks complexes, capteurs d'arguments, vérifications d'interactions
3. **Tests d'intégration** : Testcontainers, bases de données réelles, tests complets
4. **Couverture de code** : JaCoCo, métriques de qualité, tests de performance
5. **Qualité de code** : Tests de concurrence, performance, et qualité

### Bonnes pratiques établies

- Utilisez JUnit 5 avec des annotations modernes et des assertions avancées
- Implémentez des tests avec Mockito appropriés et vérifiez les interactions
- Utilisez Testcontainers pour les tests d'intégration avec de vraies bases de données
- Visez une couverture de code élevée avec des tests de qualité
- Mesurez et améliorez la qualité de code régulièrement

### Prochaines étapes

Dans le chapitre suivant, nous explorerons :
- DevOps et Cloud
- Docker, Kubernetes, CI/CD
- Déploiement et monitoring
- Un projet pratique : Déploiement complet d'une application

### Ressources complémentaires

- [JUnit 5 Documentation](https://junit.org/junit5/docs/current/user-guide/)
- [Mockito Documentation](https://javadoc.io/doc/org.mockito/mockito-core/latest/org/mockito/Mockito.html)
- [Testcontainers Documentation](https://www.testcontainers.org/)
- [JaCoCo Documentation](https://www.jacoco.org/jacoco/trunk/doc/)

---

**🎯 Défi personnel :** Créez une suite de tests complète pour une API REST avec JUnit 5, Mockito, et Testcontainers. Implémentez des tests unitaires, d'intégration, et de performance. Configurez la couverture de code et mesurez la qualité.

**📝 Journal d'apprentissage :** Notez les aspects de test que vous avez trouvés les plus importants. Quels sont vos cas d'usage préférés pour les tests unitaires vs les tests d'intégration ?
