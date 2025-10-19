# Chapitre 12 : Sécurité et Authentification

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Maîtriser Spring Security moderne avec Java 21+
- Implémenter l'authentification JWT et OAuth2
- Gérer les rôles et permissions de manière granulaire
- Sécuriser les APIs REST avec des bonnes pratiques
- Implémenter la sécurité moderne (CORS, CSRF, headers)

## 📚 Table des matières

1. [Spring Security moderne](#spring-security-moderne)
2. [Authentification JWT](#authentification-jwt)
3. [OAuth2 et OpenID Connect](#oauth2-et-openid-connect)
4. [Gestion des rôles et permissions](#gestion-des-rôles-et-permissions)
5. [Sécurisation des APIs](#sécurisation-des-apis)
6. [API sécurisée avec JWT](#api-sécurisée-avec-jwt)
7. [Exercices pratiques](#exercices-pratiques)
8. [Quiz de validation](#quiz-de-validation)
9. [Résumé du chapitre](#résumé-du-chapitre)

---

## Spring Security moderne

### 🔍 Explication théorique : Qu'est-ce que Spring Security ?

**Spring Security** est le framework de sécurité standard pour les applications Spring :

**Fonctionnalités** : Authentification, autorisation, protection CSRF, gestion des sessions
**Architecture** : Filter chain, Security Context, UserDetails
**Avantages** : Sécurité par défaut, configuration flexible, intégration Spring

### Configuration Spring Security 6.x

```java
/**
 * Configuration Spring Security moderne avec Java 21+.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@EnableConfigurationProperties(SecurityProperties.class)
public class SecurityConfiguration {
    
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtRequestFilter jwtRequestFilter;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final SecurityProperties securityProperties;
    
    public SecurityConfiguration(JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint,
                                JwtRequestFilter jwtRequestFilter,
                                UserDetailsService userDetailsService,
                                PasswordEncoder passwordEncoder,
                                SecurityProperties securityProperties) {
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
        this.jwtRequestFilter = jwtRequestFilter;
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.securityProperties = securityProperties;
    }
    
    /**
     * Configuration du filtre de sécurité.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/actuator/health").permitAll()
                .requestMatchers("/actuator/info").permitAll()
                .requestMatchers("/swagger-ui/**").permitAll()
                .requestMatchers("/v3/api-docs/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/users/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/api/products/**").hasAnyRole("USER", "ADMIN")
                .anyRequest().authenticated()
            )
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(jwtAuthenticationEntryPoint)
                .accessDeniedHandler(accessDeniedHandler())
            )
            .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class)
            .headers(headers -> headers
                .frameOptions().deny()
                .contentTypeOptions().and()
                .httpStrictTransportSecurity(hstsConfig -> hstsConfig
                    .maxAgeInSeconds(31536000)
                    .includeSubdomains(true)
                )
            );
        
        return http.build();
    }
    
    /**
     * Configuration CORS.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(securityProperties.getAllowedOrigins());
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
    
    /**
     * Configuration de l'authentification.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }
    
    /**
     * Configuration du gestionnaire d'accès refusé.
     */
    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            
            ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpServletResponse.SC_FORBIDDEN)
                .error("Access Denied")
                .message("You don't have permission to access this resource")
                .path(request.getRequestURI())
                .build();
            
            response.getWriter().write(new ObjectMapper().writeValueAsString(errorResponse));
        };
    }
    
    /**
     * Configuration du gestionnaire de succès d'authentification.
     */
    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return (request, response, authentication) -> {
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setStatus(HttpServletResponse.SC_OK);
            
            AuthenticationResponse authResponse = AuthenticationResponse.builder()
                .message("Authentication successful")
                .timestamp(LocalDateTime.now())
                .build();
            
            response.getWriter().write(new ObjectMapper().writeValueAsString(authResponse));
        };
    }
    
    /**
     * Configuration du gestionnaire d'échec d'authentification.
     */
    @Bean
    public AuthenticationFailureHandler authenticationFailureHandler() {
        return (request, response, exception) -> {
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            
            ErrorResponse errorResponse = ErrorResponse.builder()
                .timestamp(LocalDateTime.now())
                .status(HttpServletResponse.SC_UNAUTHORIZED)
                .error("Authentication Failed")
                .message("Invalid credentials")
                .path(request.getRequestURI())
                .build();
            
            response.getWriter().write(new ObjectMapper().writeValueAsString(errorResponse));
        };
    }
}
```

### Configuration des propriétés de sécurité

```java
/**
 * Propriétés de sécurité.
 */
@ConfigurationProperties(prefix = "app.security")
@Data
@Validated
public class SecurityProperties {
    
    @NotBlank
    private String jwtSecret = "mySecretKey";
    
    @Min(3600)
    private int jwtExpirationMs = 86400000; // 24 hours
    
    @Min(3600)
    private int refreshTokenExpirationMs = 604800000; // 7 days
    
    private List<String> allowedOrigins = List.of("*");
    
    private boolean enableCors = true;
    
    private boolean enableCsrf = false;
    
    private boolean enableHsts = true;
    
    private int maxLoginAttempts = 5;
    
    private int lockoutDurationMinutes = 30;
    
    private boolean enableRateLimiting = true;
    
    private int rateLimitRequestsPerMinute = 100;
}
```

### Entités de sécurité

```java
/**
 * Entité User pour la sécurité.
 */
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_user_email", columnList = "email"),
    @Index(name = "idx_user_username", columnList = "username")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class User extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 50)
    @NotBlank(message = "Username is required")
    @Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    private String username;
    
    @Column(nullable = false, unique = true, length = 255)
    @NotBlank(message = "Email is required")
    @Email(message = "Email should be valid")
    private String email;
    
    @Column(nullable = false, length = 100)
    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 100, message = "Password must be between 8 and 100 characters")
    private String password;
    
    @Column(nullable = false, length = 100)
    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
    private String firstName;
    
    @Column(nullable = false, length = 100)
    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
    private String lastName;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean accountNonExpired = true;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean accountNonLocked = true;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean credentialsNonExpired = true;
    
    @Column(name = "last_login")
    private LocalDateTime lastLogin;
    
    @Column(name = "failed_login_attempts")
    @Builder.Default
    private Integer failedLoginAttempts = 0;
    
    @Column(name = "account_locked_until")
    private LocalDateTime accountLockedUntil;
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @Builder.Default
    private Set<Role> roles = new HashSet<>();
    
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RefreshToken> refreshTokens = new ArrayList<>();
    
    // Méthodes métier
    public String getFullName() {
        return firstName + " " + lastName;
    }
    
    public boolean isAccountLocked() {
        return accountLockedUntil != null && accountLockedUntil.isAfter(LocalDateTime.now());
    }
    
    public void incrementFailedLoginAttempts() {
        this.failedLoginAttempts++;
    }
    
    public void resetFailedLoginAttempts() {
        this.failedLoginAttempts = 0;
        this.accountLockedUntil = null;
    }
    
    public void lockAccount(int lockoutDurationMinutes) {
        this.accountLockedUntil = LocalDateTime.now().plusMinutes(lockoutDurationMinutes);
    }
    
    public void addRole(Role role) {
        roles.add(role);
    }
    
    public void removeRole(Role role) {
        roles.remove(role);
    }
    
    public boolean hasRole(String roleName) {
        return roles.stream().anyMatch(role -> role.getName().equals(roleName));
    }
    
    public boolean hasAnyRole(String... roleNames) {
        return Arrays.stream(roleNames).anyMatch(this::hasRole);
    }
}

/**
 * Entité Role.
 */
@Entity
@Table(name = "roles", indexes = {
    @Index(name = "idx_role_name", columnList = "name")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class Role extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 50)
    @NotBlank(message = "Role name is required")
    @Size(min = 2, max = 50, message = "Role name must be between 2 and 50 characters")
    private String name;
    
    @Column(length = 200)
    @Size(max = 200, message = "Description must not exceed 200 characters")
    private String description;
    
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "role_permissions",
        joinColumns = @JoinColumn(name = "role_id"),
        inverseJoinColumns = @JoinColumn(name = "permission_id")
    )
    @Builder.Default
    private Set<Permission> permissions = new HashSet<>();
    
    @ManyToMany(mappedBy = "roles")
    @Builder.Default
    private Set<User> users = new HashSet<>();
    
    // Méthodes métier
    public void addPermission(Permission permission) {
        permissions.add(permission);
    }
    
    public void removePermission(Permission permission) {
        permissions.remove(permission);
    }
    
    public boolean hasPermission(String permissionName) {
        return permissions.stream().anyMatch(permission -> permission.getName().equals(permissionName));
    }
}

/**
 * Entité Permission.
 */
@Entity
@Table(name = "permissions", indexes = {
    @Index(name = "idx_permission_name", columnList = "name")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class Permission extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 100)
    @NotBlank(message = "Permission name is required")
    @Size(min = 2, max = 100, message = "Permission name must be between 2 and 100 characters")
    private String name;
    
    @Column(length = 200)
    @Size(max = 200, message = "Description must not exceed 200 characters")
    private String description;
    
    @Column(length = 100)
    private String resource;
    
    @Column(length = 50)
    private String action;
    
    @ManyToMany(mappedBy = "permissions")
    @Builder.Default
    private Set<Role> roles = new HashSet<>();
    
    // Méthodes métier
    public String getFullPermission() {
        return resource + ":" + action;
    }
}

/**
 * Entité RefreshToken.
 */
@Entity
@Table(name = "refresh_tokens", indexes = {
    @Index(name = "idx_refresh_token_token", columnList = "token"),
    @Index(name = "idx_refresh_token_user", columnList = "user_id")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(callSuper = false)
public class RefreshToken extends BaseEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true, length = 500)
    @NotBlank
    private String token;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(name = "expiry_date", nullable = false)
    private LocalDateTime expiryDate;
    
    @Column(nullable = false)
    @Builder.Default
    private Boolean revoked = false;
    
    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;
    
    // Méthodes métier
    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiryDate);
    }
    
    public boolean isActive() {
        return !revoked && !isExpired();
    }
    
    public void revoke() {
        this.revoked = true;
        this.revokedAt = LocalDateTime.now();
    }
}
```

---

## Authentification JWT

### 🔍 Explication théorique : Qu'est-ce que JWT ?

**JWT** (JSON Web Token) est un standard pour l'authentification stateless :

**Structure** : Header.Payload.Signature (3 parties séparées par des points)
**Avantages** : Stateless, scalable, portable, auto-contenu
**Usage** : Authentification API, échange d'informations sécurisées

### Service JWT moderne

```java
/**
 * Service JWT moderne avec Java 21+.
 */
@Service
@Slf4j
public class JwtService {
    
    private final SecurityProperties securityProperties;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    
    private final SecretKey secretKey;
    private final JwtParser jwtParser;
    
    public JwtService(SecurityProperties securityProperties, UserRepository userRepository, 
                     RefreshTokenRepository refreshTokenRepository) {
        this.securityProperties = securityProperties;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        
        this.secretKey = Keys.hmacShaKeyFor(securityProperties.getJwtSecret().getBytes(StandardCharsets.UTF_8));
        this.jwtParser = Jwts.parserBuilder()
            .setSigningKey(secretKey)
            .build();
    }
    
    /**
     * Génération d'un token JWT.
     */
    public String generateToken(UserDetails userDetails) {
        return generateToken(userDetails, new HashMap<>());
    }
    
    /**
     * Génération d'un token JWT avec claims personnalisés.
     */
    public String generateToken(UserDetails userDetails, Map<String, Object> extraClaims) {
        return Jwts.builder()
            .setClaims(extraClaims)
            .setSubject(userDetails.getUsername())
            .setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + securityProperties.getJwtExpirationMs()))
            .signWith(secretKey, SignatureAlgorithm.HS256)
            .compact();
    }
    
    /**
     * Génération d'un refresh token.
     */
    public RefreshToken generateRefreshToken(User user) {
        String token = UUID.randomUUID().toString();
        LocalDateTime expiryDate = LocalDateTime.now().plusMillis(securityProperties.getRefreshTokenExpirationMs());
        
        RefreshToken refreshToken = RefreshToken.builder()
            .token(token)
            .user(user)
            .expiryDate(expiryDate)
            .build();
        
        return refreshTokenRepository.save(refreshToken);
    }
    
    /**
     * Extraction du nom d'utilisateur depuis le token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    
    /**
     * Extraction de la date d'expiration depuis le token.
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    
    /**
     * Extraction d'un claim spécifique depuis le token.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    
    /**
     * Extraction de tous les claims depuis le token.
     */
    private Claims extractAllClaims(String token) {
        return jwtParser.parseClaimsJws(token).getBody();
    }
    
    /**
     * Vérification de la validité du token.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }
    
    /**
     * Vérification de l'expiration du token.
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    
    /**
     * Vérification de la validité du refresh token.
     */
    public boolean isRefreshTokenValid(String token) {
        Optional<RefreshToken> refreshToken = refreshTokenRepository.findByToken(token);
        return refreshToken.isPresent() && refreshToken.get().isActive();
    }
    
    /**
     * Révocation du refresh token.
     */
    public void revokeRefreshToken(String token) {
        refreshTokenRepository.findByToken(token)
            .ifPresent(refreshToken -> {
                refreshToken.revoke();
                refreshTokenRepository.save(refreshToken);
            });
    }
    
    /**
     * Révocation de tous les refresh tokens d'un utilisateur.
     */
    public void revokeAllRefreshTokens(User user) {
        List<RefreshToken> refreshTokens = refreshTokenRepository.findByUserAndRevokedFalse(user);
        refreshTokens.forEach(RefreshToken::revoke);
        refreshTokenRepository.saveAll(refreshTokens);
    }
    
    /**
     * Nettoyage des refresh tokens expirés.
     */
    @Scheduled(cron = "0 0 2 * * ?") // Tous les jours à 2h du matin
    public void cleanupExpiredRefreshTokens() {
        log.info("Starting cleanup of expired refresh tokens");
        
        List<RefreshToken> expiredTokens = refreshTokenRepository.findByExpiryDateBefore(LocalDateTime.now());
        refreshTokenRepository.deleteAll(expiredTokens);
        
        log.info("Cleaned up {} expired refresh tokens", expiredTokens.size());
    }
}
```

### Filtre JWT moderne

```java
/**
 * Filtre JWT moderne pour Spring Security.
 */
@Component
@Slf4j
public class JwtRequestFilter extends OncePerRequestFilter {
    
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final SecurityProperties securityProperties;
    
    public JwtRequestFilter(JwtService jwtService, UserDetailsService userDetailsService, 
                           SecurityProperties securityProperties) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
        this.securityProperties = securityProperties;
    }
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                  FilterChain filterChain) throws ServletException, IOException {
        
        final String requestTokenHeader = request.getHeader("Authorization");
        
        String username = null;
        String jwtToken = null;
        
        // Extraction du token depuis l'en-tête Authorization
        if (requestTokenHeader != null && requestTokenHeader.startsWith("Bearer ")) {
            jwtToken = requestTokenHeader.substring(7);
            try {
                username = jwtService.extractUsername(jwtToken);
            } catch (IllegalArgumentException e) {
                log.error("Unable to get JWT Token");
            } catch (ExpiredJwtException e) {
                log.error("JWT Token has expired");
            } catch (MalformedJwtException e) {
                log.error("JWT Token is malformed");
            } catch (SignatureException e) {
                log.error("JWT signature does not match locally computed signature");
            } catch (UnsupportedJwtException e) {
                log.error("JWT Token is unsupported");
            }
        } else {
            log.debug("JWT Token does not begin with Bearer String");
        }
        
        // Validation du token et création de l'authentification
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
            
            if (jwtService.isTokenValid(jwtToken, userDetails)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        
        filterChain.doFilter(request, response);
    }
}
```

### Gestionnaire d'entrée JWT

```java
/**
 * Gestionnaire d'entrée JWT pour les erreurs d'authentification.
 */
@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {
    
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationEntryPoint.class);
    
    @Override
    public void commence(HttpServletRequest request, HttpServletResponse response, 
                        AuthenticationException authException) throws IOException {
        
        logger.error("Unauthorized error: {}", authException.getMessage());
        
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        
        ErrorResponse errorResponse = ErrorResponse.builder()
            .timestamp(LocalDateTime.now())
            .status(HttpServletResponse.SC_UNAUTHORIZED)
            .error("Unauthorized")
            .message("Authentication required to access this resource")
            .path(request.getRequestURI())
            .build();
        
        response.getWriter().write(new ObjectMapper().writeValueAsString(errorResponse));
    }
}
```

---

## OAuth2 et OpenID Connect

### Configuration OAuth2 moderne

```java
/**
 * Configuration OAuth2 moderne avec Spring Security 6.x.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class OAuth2SecurityConfiguration {
    
    private final OAuth2UserService<OAuth2UserRequest, OAuth2User> oAuth2UserService;
    private final OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler;
    private final OAuth2AuthenticationFailureHandler oAuth2AuthenticationFailureHandler;
    
    public OAuth2SecurityConfiguration(OAuth2UserService<OAuth2UserRequest, OAuth2User> oAuth2UserService,
                                      OAuth2AuthenticationSuccessHandler oAuth2AuthenticationSuccessHandler,
                                      OAuth2AuthenticationFailureHandler oAuth2AuthenticationFailureHandler) {
        this.oAuth2UserService = oAuth2UserService;
        this.oAuth2AuthenticationSuccessHandler = oAuth2AuthenticationSuccessHandler;
        this.oAuth2AuthenticationFailureHandler = oAuth2AuthenticationFailureHandler;
    }
    
    @Bean
    public SecurityFilterChain oAuth2FilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/oauth2/**").permitAll()
                .requestMatchers("/login/oauth2/**").permitAll()
                .anyRequest().authenticated()
            )
            .oauth2Login(oauth2 -> oauth2
                .loginPage("/login")
                .authorizationEndpoint(authorization -> authorization
                    .baseUri("/oauth2/authorization")
                )
                .redirectionEndpoint(redirection -> redirection
                    .baseUri("/login/oauth2/code/*")
                )
                .userInfoEndpoint(userInfo -> userInfo
                    .userService(oAuth2UserService)
                )
                .successHandler(oAuth2AuthenticationSuccessHandler)
                .failureHandler(oAuth2AuthenticationFailureHandler)
            )
            .oauth2Client(oauth2 -> oauth2
                .clientRegistrationRepository(clientRegistrationRepository())
                .authorizedClientRepository(authorizedClientRepository())
            );
        
        return http.build();
    }
    
    @Bean
    public ClientRegistrationRepository clientRegistrationRepository() {
        return new InMemoryClientRegistrationRepository(
            googleClientRegistration(),
            githubClientRegistration()
        );
    }
    
    @Bean
    public OAuth2AuthorizedClientRepository authorizedClientRepository() {
        return new InMemoryOAuth2AuthorizedClientRepository();
    }
    
    private ClientRegistration googleClientRegistration() {
        return ClientRegistration.withRegistrationId("google")
            .clientId("${GOOGLE_CLIENT_ID}")
            .clientSecret("${GOOGLE_CLIENT_SECRET}")
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
            .scope("openid", "profile", "email")
            .authorizationUri("https://accounts.google.com/o/oauth2/v2/auth")
            .tokenUri("https://www.googleapis.com/oauth2/v4/token")
            .userInfoUri("https://www.googleapis.com/oauth2/v3/userinfo")
            .userNameAttributeName(IdTokenClaimNames.SUB)
            .clientName("Google")
            .build();
    }
    
    private ClientRegistration githubClientRegistration() {
        return ClientRegistration.withRegistrationId("github")
            .clientId("${GITHUB_CLIENT_ID}")
            .clientSecret("${GITHUB_CLIENT_SECRET}")
            .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
            .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
            .redirectUri("{baseUrl}/login/oauth2/code/{registrationId}")
            .scope("read:user", "user:email")
            .authorizationUri("https://github.com/login/oauth/authorize")
            .tokenUri("https://github.com/login/oauth/access_token")
            .userInfoUri("https://api.github.com/user")
            .userNameAttributeName("id")
            .clientName("GitHub")
            .build();
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
```

### Service OAuth2 personnalisé

```java
/**
 * Service OAuth2 personnalisé pour la gestion des utilisateurs.
 */
@Service
@Slf4j
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {
    
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    
    public CustomOAuth2UserService(UserRepository userRepository, RoleRepository roleRepository, 
                                  PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate = new DefaultOAuth2UserService();
        OAuth2User oAuth2User = delegate.loadUser(userRequest);
        
        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        String userNameAttributeName = userRequest.getClientRegistration()
            .getProviderDetails()
            .getUserInfoEndpoint()
            .getUserNameAttributeName();
        
        OAuth2UserInfo userInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(registrationId, oAuth2User.getAttributes());
        
        if (userInfo.getEmail() == null || userInfo.getEmail().isEmpty()) {
            throw new OAuth2AuthenticationException("Email not found from OAuth2 provider");
        }
        
        User user = processOAuth2User(userRequest, userInfo);
        
        return UserPrincipal.create(user, oAuth2User.getAttributes());
    }
    
    private User processOAuth2User(OAuth2UserRequest userRequest, OAuth2UserInfo userInfo) {
        Optional<User> userOptional = userRepository.findByEmail(userInfo.getEmail());
        
        User user;
        if (userOptional.isPresent()) {
            user = userOptional.get();
            user = updateExistingUser(user, userInfo);
        } else {
            user = registerNewUser(userRequest, userInfo);
        }
        
        return userRepository.save(user);
    }
    
    private User registerNewUser(OAuth2UserRequest userRequest, OAuth2UserInfo userInfo) {
        User user = User.builder()
            .username(userInfo.getEmail())
            .email(userInfo.getEmail())
            .firstName(userInfo.getFirstName())
            .lastName(userInfo.getLastName())
            .password(passwordEncoder.encode(UUID.randomUUID().toString()))
            .enabled(true)
            .accountNonExpired(true)
            .accountNonLocked(true)
            .credentialsNonExpired(true)
            .build();
        
        // Attribution du rôle USER par défaut
        Role userRole = roleRepository.findByName("ROLE_USER")
            .orElseThrow(() -> new RuntimeException("Role USER not found"));
        user.addRole(userRole);
        
        return user;
    }
    
    private User updateExistingUser(User existingUser, OAuth2UserInfo userInfo) {
        existingUser.setFirstName(userInfo.getFirstName());
        existingUser.setLastName(userInfo.getLastName());
        existingUser.setLastLogin(LocalDateTime.now());
        
        return existingUser;
    }
}

/**
 * Factory pour créer des objets OAuth2UserInfo.
 */
public class OAuth2UserInfoFactory {
    
    public static OAuth2UserInfo getOAuth2UserInfo(String registrationId, Map<String, Object> attributes) {
        return switch (registrationId.toLowerCase()) {
            case "google" -> new GoogleOAuth2UserInfo(attributes);
            case "github" -> new GitHubOAuth2UserInfo(attributes);
            default -> throw new OAuth2AuthenticationException("Sorry! Login with " + registrationId + " is not supported yet.");
        };
    }
}

/**
 * Interface pour les informations utilisateur OAuth2.
 */
public interface OAuth2UserInfo {
    String getId();
    String getName();
    String getEmail();
    String getFirstName();
    String getLastName();
    String getImageUrl();
}

/**
 * Implémentation pour Google OAuth2.
 */
public class GoogleOAuth2UserInfo implements OAuth2UserInfo {
    
    private final Map<String, Object> attributes;
    
    public GoogleOAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }
    
    @Override
    public String getId() {
        return (String) attributes.get("sub");
    }
    
    @Override
    public String getName() {
        return (String) attributes.get("name");
    }
    
    @Override
    public String getEmail() {
        return (String) attributes.get("email");
    }
    
    @Override
    public String getFirstName() {
        return (String) attributes.get("given_name");
    }
    
    @Override
    public String getLastName() {
        return (String) attributes.get("family_name");
    }
    
    @Override
    public String getImageUrl() {
        return (String) attributes.get("picture");
    }
}

/**
 * Implémentation pour GitHub OAuth2.
 */
public class GitHubOAuth2UserInfo implements OAuth2UserInfo {
    
    private final Map<String, Object> attributes;
    
    public GitHubOAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }
    
    @Override
    public String getId() {
        return String.valueOf(attributes.get("id"));
    }
    
    @Override
    public String getName() {
        return (String) attributes.get("name");
    }
    
    @Override
    public String getEmail() {
        return (String) attributes.get("email");
    }
    
    @Override
    public String getFirstName() {
        String name = getName();
        if (name != null && !name.isEmpty()) {
            String[] nameParts = name.split(" ");
            return nameParts[0];
        }
        return null;
    }
    
    @Override
    public String getLastName() {
        String name = getName();
        if (name != null && !name.isEmpty()) {
            String[] nameParts = name.split(" ");
            if (nameParts.length > 1) {
                return nameParts[nameParts.length - 1];
            }
        }
        return null;
    }
    
    @Override
    public String getImageUrl() {
        return (String) attributes.get("avatar_url");
    }
}
```

---

## Gestion des rôles et permissions

### Service de gestion des rôles et permissions

```java
/**
 * Service de gestion des rôles et permissions.
 */
@Service
@Transactional(readOnly = true)
@Slf4j
public class RolePermissionService {
    
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    
    public RolePermissionService(RoleRepository roleRepository, PermissionRepository permissionRepository, 
                                UserRepository userRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.userRepository = userRepository;
    }
    
    /**
     * Création d'un nouveau rôle.
     */
    @Transactional
    public Role createRole(CreateRoleRequest request) {
        log.info("Creating role: {}", request.getName());
        
        if (roleRepository.existsByName(request.getName())) {
            throw new DuplicateRoleException("Role already exists: " + request.getName());
        }
        
        Role role = Role.builder()
            .name(request.getName())
            .description(request.getDescription())
            .build();
        
        Role savedRole = roleRepository.save(role);
        log.info("Role created successfully with id: {}", savedRole.getId());
        
        return savedRole;
    }
    
    /**
     * Attribution de permissions à un rôle.
     */
    @Transactional
    public Role assignPermissionsToRole(Long roleId, List<Long> permissionIds) {
        log.info("Assigning permissions to role: {}", roleId);
        
        Role role = roleRepository.findById(roleId)
            .orElseThrow(() -> new RoleNotFoundException("Role not found with id: " + roleId));
        
        List<Permission> permissions = permissionRepository.findAllById(permissionIds);
        
        for (Permission permission : permissions) {
            role.addPermission(permission);
        }
        
        Role updatedRole = roleRepository.save(role);
        log.info("Permissions assigned successfully to role: {}", updatedRole.getName());
        
        return updatedRole;
    }
    
    /**
     * Attribution d'un rôle à un utilisateur.
     */
    @Transactional
    public User assignRoleToUser(Long userId, Long roleId) {
        log.info("Assigning role to user: {}", userId);
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UserNotFoundException("User not found with id: " + userId));
        
        Role role = roleRepository.findById(roleId)
            .orElseThrow(() -> new RoleNotFoundException("Role not found with id: " + roleId));
        
        user.addRole(role);
        
        User updatedUser = userRepository.save(user);
        log.info("Role assigned successfully to user: {}", updatedUser.getUsername());
        
        return updatedUser;
    }
    
    /**
     * Vérification des permissions d'un utilisateur.
     */
    public boolean hasPermission(String username, String permissionName) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        
        if (userOptional.isEmpty()) {
            return false;
        }
        
        User user = userOptional.get();
        return user.getRoles().stream()
            .anyMatch(role -> role.hasPermission(permissionName));
    }
    
    /**
     * Vérification des rôles d'un utilisateur.
     */
    public boolean hasRole(String username, String roleName) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        
        if (userOptional.isEmpty()) {
            return false;
        }
        
        User user = userOptional.get();
        return user.hasRole(roleName);
    }
    
    /**
     * Récupération des permissions d'un utilisateur.
     */
    public Set<String> getUserPermissions(String username) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        
        if (userOptional.isEmpty()) {
            return Collections.emptySet();
        }
        
        User user = userOptional.get();
        return user.getRoles().stream()
            .flatMap(role -> role.getPermissions().stream())
            .map(Permission::getName)
            .collect(Collectors.toSet());
    }
    
    /**
     * Récupération des rôles d'un utilisateur.
     */
    public Set<String> getUserRoles(String username) {
        Optional<User> userOptional = userRepository.findByUsername(username);
        
        if (userOptional.isEmpty()) {
            return Collections.emptySet();
        }
        
        User user = userOptional.get();
        return user.getRoles().stream()
            .map(Role::getName)
            .collect(Collectors.toSet());
    }
    
    /**
     * Initialisation des rôles et permissions par défaut.
     */
    @PostConstruct
    public void initializeDefaultRolesAndPermissions() {
        log.info("Initializing default roles and permissions");
        
        // Création des permissions
        List<Permission> permissions = List.of(
            Permission.builder().name("USER_READ").description("Read user information").resource("USER").action("READ").build(),
            Permission.builder().name("USER_WRITE").description("Write user information").resource("USER").action("WRITE").build(),
            Permission.builder().name("USER_DELETE").description("Delete user").resource("USER").action("DELETE").build(),
            Permission.builder().name("ROLE_READ").description("Read role information").resource("ROLE").action("READ").build(),
            Permission.builder().name("ROLE_WRITE").description("Write role information").resource("ROLE").action("WRITE").build(),
            Permission.builder().name("ROLE_DELETE").description("Delete role").resource("ROLE").action("DELETE").build(),
            Permission.builder().name("PRODUCT_READ").description("Read product information").resource("PRODUCT").action("READ").build(),
            Permission.builder().name("PRODUCT_WRITE").description("Write product information").resource("PRODUCT").action("WRITE").build(),
            Permission.builder().name("PRODUCT_DELETE").description("Delete product").resource("PRODUCT").action("DELETE").build(),
            Permission.builder().name("ORDER_READ").description("Read order information").resource("ORDER").action("READ").build(),
            Permission.builder().name("ORDER_WRITE").description("Write order information").resource("ORDER").action("WRITE").build(),
            Permission.builder().name("ORDER_DELETE").description("Delete order").resource("ORDER").action("DELETE").build()
        );
        
        for (Permission permission : permissions) {
            if (!permissionRepository.existsByName(permission.getName())) {
                permissionRepository.save(permission);
            }
        }
        
        // Création des rôles
        Role userRole = Role.builder()
            .name("ROLE_USER")
            .description("Standard user role")
            .build();
        
        Role adminRole = Role.builder()
            .name("ROLE_ADMIN")
            .description("Administrator role")
            .build();
        
        if (!roleRepository.existsByName("ROLE_USER")) {
            userRole = roleRepository.save(userRole);
            
            // Attribution des permissions USER et PRODUCT_READ
            List<Permission> userPermissions = permissionRepository.findByNameIn(
                List.of("USER_READ", "PRODUCT_READ", "ORDER_READ", "ORDER_WRITE")
            );
            userPermissions.forEach(userRole::addPermission);
            roleRepository.save(userRole);
        }
        
        if (!roleRepository.existsByName("ROLE_ADMIN")) {
            adminRole = roleRepository.save(adminRole);
            
            // Attribution de toutes les permissions
            List<Permission> allPermissions = permissionRepository.findAll();
            allPermissions.forEach(adminRole::addPermission);
            roleRepository.save(adminRole);
        }
        
        log.info("Default roles and permissions initialized successfully");
    }
}
```

### Contrôleur de sécurité

```java
/**
 * Contrôleur de sécurité pour l'authentification et l'autorisation.
 */
@RestController
@RequestMapping("/api/auth")
@Validated
@Slf4j
@Tag(name = "Authentication", description = "API pour l'authentification et l'autorisation")
public class AuthController {
    
    private final AuthService authService;
    private final JwtService jwtService;
    private final UserMapper userMapper;
    
    public AuthController(AuthService authService, JwtService jwtService, UserMapper userMapper) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.userMapper = userMapper;
    }
    
    /**
     * Authentification avec nom d'utilisateur et mot de passe.
     */
    @PostMapping("/login")
    @Operation(summary = "Authentification utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Authentification réussie"),
        @ApiResponse(responseCode = "401", description = "Identifiants invalides"),
        @ApiResponse(responseCode = "423", description = "Compte verrouillé")
    })
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());
        
        try {
            AuthenticationResponse response = authService.authenticate(request);
            return ResponseEntity.ok(response);
        } catch (BadCredentialsException e) {
            log.warn("Invalid credentials for user: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        } catch (AccountLockedException e) {
            log.warn("Account locked for user: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.LOCKED).build();
        }
    }
    
    /**
     * Inscription d'un nouvel utilisateur.
     */
    @PostMapping("/register")
    @Operation(summary = "Inscription utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Utilisateur créé avec succès"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "409", description = "Utilisateur déjà existant")
    })
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequest request) {
        log.info("Registration attempt for user: {}", request.getUsername());
        
        try {
            User user = authService.register(request);
            UserDto userDto = userMapper.toDto(user);
            
            return ResponseEntity.status(HttpStatus.CREATED).body(userDto);
        } catch (DuplicateUsernameException e) {
            log.warn("Duplicate username: {}", request.getUsername());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (DuplicateEmailException e) {
            log.warn("Duplicate email: {}", request.getEmail());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
    
    /**
     * Rafraîchissement du token JWT.
     */
    @PostMapping("/refresh")
    @Operation(summary = "Rafraîchissement du token JWT")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Token rafraîchi avec succès"),
        @ApiResponse(responseCode = "401", description = "Refresh token invalide")
    })
    public ResponseEntity<AuthenticationResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        log.info("Refresh token request");
        
        try {
            AuthenticationResponse response = authService.refreshToken(request.getRefreshToken());
            return ResponseEntity.ok(response);
        } catch (InvalidRefreshTokenException e) {
            log.warn("Invalid refresh token");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
    }
    
    /**
     * Déconnexion de l'utilisateur.
     */
    @PostMapping("/logout")
    @Operation(summary = "Déconnexion utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Déconnexion réussie"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    public ResponseEntity<LogoutResponse> logout(@Valid @RequestBody LogoutRequest request) {
        log.info("Logout request for user");
        
        authService.logout(request.getRefreshToken());
        
        LogoutResponse response = LogoutResponse.builder()
            .message("Logout successful")
            .timestamp(LocalDateTime.now())
            .build();
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * Récupération du profil utilisateur.
     */
    @GetMapping("/profile")
    @Operation(summary = "Récupération du profil utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Profil récupéré avec succès"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<UserDto> getProfile(Authentication authentication) {
        log.debug("Profile request for user: {}", authentication.getName());
        
        User user = authService.getCurrentUser(authentication.getName());
        UserDto userDto = userMapper.toDto(user);
        
        return ResponseEntity.ok(userDto);
    }
    
    /**
     * Mise à jour du profil utilisateur.
     */
    @PutMapping("/profile")
    @Operation(summary = "Mise à jour du profil utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Profil mis à jour avec succès"),
        @ApiResponse(responseCode = "400", description = "Données invalides"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<UserDto> updateProfile(@Valid @RequestBody UpdateProfileRequest request, 
                                             Authentication authentication) {
        log.info("Profile update request for user: {}", authentication.getName());
        
        User user = authService.updateProfile(authentication.getName(), request);
        UserDto userDto = userMapper.toDto(user);
        
        return ResponseEntity.ok(userDto);
    }
    
    /**
     * Changement de mot de passe.
     */
    @PostMapping("/change-password")
    @Operation(summary = "Changement de mot de passe")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Mot de passe changé avec succès"),
        @ApiResponse(responseCode = "400", description = "Mot de passe actuel invalide"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ChangePasswordResponse> changePassword(@Valid @RequestBody ChangePasswordRequest request, 
                                                               Authentication authentication) {
        log.info("Password change request for user: {}", authentication.getName());
        
        try {
            authService.changePassword(authentication.getName(), request);
            
            ChangePasswordResponse response = ChangePasswordResponse.builder()
                .message("Password changed successfully")
                .timestamp(LocalDateTime.now())
                .build();
            
            return ResponseEntity.ok(response);
        } catch (InvalidPasswordException e) {
            log.warn("Invalid current password for user: {}", authentication.getName());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
    
    /**
     * Récupération des rôles et permissions de l'utilisateur.
     */
    @GetMapping("/permissions")
    @Operation(summary = "Récupération des permissions utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Permissions récupérées avec succès"),
        @ApiResponse(responseCode = "401", description = "Non authentifié")
    })
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<UserPermissionsDto> getUserPermissions(Authentication authentication) {
        log.debug("Permissions request for user: {}", authentication.getName());
        
        UserPermissionsDto permissions = authService.getUserPermissions(authentication.getName());
        
        return ResponseEntity.ok(permissions);
    }
}
```

---

## Sécurisation des APIs

### Configuration de sécurité avancée

```java
/**
 * Configuration de sécurité avancée pour les APIs.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true, securedEnabled = true, jsr250Enabled = true)
public class AdvancedSecurityConfiguration {
    
    private final SecurityProperties securityProperties;
    private final RateLimiter rateLimiter;
    
    public AdvancedSecurityConfiguration(SecurityProperties securityProperties, RateLimiter rateLimiter) {
        this.securityProperties = securityProperties;
        this.rateLimiter = rateLimiter;
    }
    
    @Bean
    public SecurityFilterChain apiSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/**")
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/users/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/api/products/**").hasAnyRole("USER", "ADMIN")
                .requestMatchers("/api/orders/**").hasAnyRole("USER", "ADMIN")
                .anyRequest().authenticated()
            )
            .headers(headers -> headers
                .frameOptions().deny()
                .contentTypeOptions().and()
                .httpStrictTransportSecurity(hstsConfig -> hstsConfig
                    .maxAgeInSeconds(31536000)
                    .includeSubdomains(true)
                )
                .addHeaderWriter(new StaticHeadersWriter(
                    "X-Content-Type-Options", "nosniff",
                    "X-Frame-Options", "DENY",
                    "X-XSS-Protection", "1; mode=block"
                ))
            )
            .addFilterBefore(rateLimitingFilter(), UsernamePasswordAuthenticationFilter.class)
            .addFilterBefore(securityHeadersFilter(), UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
    
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(securityProperties.getAllowedOrigins());
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", configuration);
        return source;
    }
    
    @Bean
    public Filter rateLimitingFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                          FilterChain filterChain) throws ServletException, IOException {
                
                if (securityProperties.isEnableRateLimiting()) {
                    if (!rateLimiter.tryAcquire()) {
                        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
                        
                        ErrorResponse errorResponse = ErrorResponse.builder()
                            .timestamp(LocalDateTime.now())
                            .status(HttpStatus.TOO_MANY_REQUESTS.value())
                            .error("Too Many Requests")
                            .message("Rate limit exceeded")
                            .path(request.getRequestURI())
                            .build();
                        
                        response.getWriter().write(new ObjectMapper().writeValueAsString(errorResponse));
                        return;
                    }
                }
                
                filterChain.doFilter(request, response);
            }
        };
    }
    
    @Bean
    public Filter securityHeadersFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, 
                                          FilterChain filterChain) throws ServletException, IOException {
                
                response.setHeader("X-Content-Type-Options", "nosniff");
                response.setHeader("X-Frame-Options", "DENY");
                response.setHeader("X-XSS-Protection", "1; mode=block");
                response.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
                response.setHeader("Permissions-Policy", "geolocation=(), microphone=(), camera=()");
                
                filterChain.doFilter(request, response);
            }
        };
    }
}
```

### Contrôleur sécurisé avec annotations

```java
/**
 * Contrôleur utilisateur sécurisé avec annotations de sécurité.
 */
@RestController
@RequestMapping("/api/users")
@Validated
@Slf4j
@Tag(name = "Users", description = "API pour la gestion des utilisateurs")
@PreAuthorize("hasRole('ADMIN')")
public class SecureUserController {
    
    private final UserService userService;
    private final UserMapper userMapper;
    
    public SecureUserController(UserService userService, UserMapper userMapper) {
        this.userService = userService;
        this.userMapper = userMapper;
    }
    
    /**
     * Récupération de tous les utilisateurs (Admin seulement).
     */
    @GetMapping
    @Operation(summary = "Récupère tous les utilisateurs")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Utilisateurs récupérés avec succès"),
        @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasPermission('USER', 'READ')")
    public ResponseEntity<Page<UserDto>> getAllUsers(
            @Parameter(description = "Numéro de page") @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Taille de la page") @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Critère de tri") @RequestParam(defaultValue = "username") String sortBy,
            @Parameter(description = "Direction du tri") @RequestParam(defaultValue = "asc") String sortDir) {
        
        log.debug("Fetching all users - page: {}, size: {}", page, size);
        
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
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé"),
        @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasPermission('USER', 'READ') or @userService.isOwner(#id, authentication.name)")
    public ResponseEntity<UserDto> getUserById(@Parameter(description = "ID de l'utilisateur") @PathVariable Long id) {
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
        @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasPermission('USER', 'WRITE')")
    public ResponseEntity<UserDto> createUser(@Valid @RequestBody CreateUserRequest request) {
        log.info("Creating user: {}", request.getUsername());
        
        User user = userService.createUser(request);
        UserDto userDto = userMapper.toDto(user);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(userDto);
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
        @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasPermission('USER', 'WRITE') or @userService.isOwner(#id, authentication.name)")
    public ResponseEntity<UserDto> updateUser(@PathVariable Long id, @Valid @RequestBody UpdateUserRequest request) {
        log.info("Updating user with id: {}", id);
        
        User user = userService.updateUser(id, request);
        UserDto userDto = userMapper.toDto(user);
        
        return ResponseEntity.ok(userDto);
    }
    
    /**
     * Suppression d'un utilisateur.
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Supprime un utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Utilisateur supprimé avec succès"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé"),
        @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasPermission('USER', 'DELETE')")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        log.info("Deleting user with id: {}", id);
        
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
    
    /**
     * Attribution d'un rôle à un utilisateur.
     */
    @PostMapping("/{id}/roles")
    @Operation(summary = "Attribue un rôle à un utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Rôle attribué avec succès"),
        @ApiResponse(responseCode = "404", description = "Utilisateur ou rôle non trouvé"),
        @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasPermission('ROLE', 'WRITE')")
    public ResponseEntity<UserDto> assignRole(@PathVariable Long id, @Valid @RequestBody AssignRoleRequest request) {
        log.info("Assigning role to user: {}", id);
        
        User user = userService.assignRole(id, request.getRoleId());
        UserDto userDto = userMapper.toDto(user);
        
        return ResponseEntity.ok(userDto);
    }
    
    /**
     * Suppression d'un rôle d'un utilisateur.
     */
    @DeleteMapping("/{id}/roles/{roleId}")
    @Operation(summary = "Supprime un rôle d'un utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Rôle supprimé avec succès"),
        @ApiResponse(responseCode = "404", description = "Utilisateur ou rôle non trouvé"),
        @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasPermission('ROLE', 'WRITE')")
    public ResponseEntity<UserDto> removeRole(@PathVariable Long id, @PathVariable Long roleId) {
        log.info("Removing role from user: {}", id);
        
        User user = userService.removeRole(id, roleId);
        UserDto userDto = userMapper.toDto(user);
        
        return ResponseEntity.ok(userDto);
    }
    
    /**
     * Verrouillage/déverrouillage d'un compte utilisateur.
     */
    @PostMapping("/{id}/lock")
    @Operation(summary = "Verrouille un compte utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Compte verrouillé avec succès"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé"),
        @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasPermission('USER', 'WRITE')")
    public ResponseEntity<UserDto> lockUser(@PathVariable Long id) {
        log.info("Locking user with id: {}", id);
        
        User user = userService.lockUser(id);
        UserDto userDto = userMapper.toDto(user);
        
        return ResponseEntity.ok(userDto);
    }
    
    @PostMapping("/{id}/unlock")
    @Operation(summary = "Déverrouille un compte utilisateur")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Compte déverrouillé avec succès"),
        @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé"),
        @ApiResponse(responseCode = "403", description = "Accès refusé")
    })
    @PreAuthorize("hasPermission('USER', 'WRITE')")
    public ResponseEntity<UserDto> unlockUser(@PathVariable Long id) {
        log.info("Unlocking user with id: {}", id);
        
        User user = userService.unlockUser(id);
        UserDto userDto = userMapper.toDto(user);
        
        return ResponseEntity.ok(userDto);
    }
}
```

---

## Exercices pratiques

### Exercice 1 : API sécurisée avec JWT

**Objectif :** Créer une API sécurisée avec authentification JWT.

**Instructions :**
1. Configurez Spring Security avec JWT
2. Implémentez l'authentification et l'autorisation
3. Créez des endpoints sécurisés avec rôles et permissions
4. Ajoutez la gestion des refresh tokens
5. Implémentez la sécurité CORS et les headers
6. Testez la sécurité avec des outils comme Postman
7. Documentez les endpoints avec OpenAPI

### Exercice 2 : OAuth2 avec Google et GitHub

**Objectif :** Implémenter l'authentification OAuth2 avec des fournisseurs externes.

**Instructions :**
1. Configurez OAuth2 avec Google et GitHub
2. Implémentez la gestion des utilisateurs OAuth2
3. Créez des services personnalisés pour OAuth2
4. Ajoutez la gestion des sessions et tokens
5. Implémentez la synchronisation des données utilisateur
6. Testez l'intégration avec les fournisseurs
7. Documentez le processus d'authentification

### Exercice 3 : Système de rôles et permissions granulaire

**Objectif :** Créer un système de rôles et permissions granulaire.

**Instructions :**
1. Concevez un modèle de rôles et permissions
2. Implémentez la gestion des rôles et permissions
3. Créez des annotations de sécurité personnalisées
4. Ajoutez la vérification des permissions en temps réel
5. Implémentez l'audit des accès et actions
6. Testez les différents niveaux d'accès
7. Documentez le système de permissions

---

## Quiz de validation

### Question 1
Quel est l'avantage principal de JWT ?

**A)** Il est plus rapide que les sessions
**B)** Il est stateless et permet la scalabilité
**C)** Il consomme moins de mémoire
**D)** Il évite les erreurs d'authentification

### Question 2
Quelle est la meilleure pratique pour la sécurité des APIs ?

**A)** Utiliser des sessions uniquement
**B)** Implémenter JWT avec refresh tokens et sécurité CORS
**C)** Éviter l'authentification
**D)** Utiliser des mots de passe simples

### Question 3
Quel est l'avantage d'OAuth2 ?

**A)** Il est plus rapide que JWT
**B)** Il permet l'authentification avec des fournisseurs externes
**C)** Il consomme moins de ressources
**D)** Il évite les erreurs de configuration

### Question 4
Quelle est la meilleure pratique pour les rôles et permissions ?

**A)** Utiliser des rôles fixes uniquement
**B)** Implémenter un système granulaire avec rôles et permissions
**C)** Éviter les permissions
**D)** Utiliser des rôles simples

---

## Résumé du chapitre

### Points clés à retenir

1. **Spring Security moderne** : Configuration avec Java 21+, Virtual Threads, sécurité avancée
2. **Authentification JWT** : Tokens stateless, refresh tokens, gestion des sessions
3. **OAuth2 et OpenID Connect** : Intégration avec Google, GitHub, gestion des utilisateurs externes
4. **Rôles et permissions** : Système granulaire, annotations de sécurité, vérification en temps réel
5. **Sécurisation des APIs** : CORS, headers de sécurité, rate limiting, audit

### Bonnes pratiques établies

- Utilisez JWT avec refresh tokens pour la scalabilité
- Implémentez un système de rôles et permissions granulaire
- Configurez la sécurité CORS et les headers appropriés
- Utilisez des annotations de sécurité pour la protection des endpoints
- Auditez les accès et actions pour la sécurité

### Prochaines étapes

Dans le chapitre suivant, nous explorerons :
- Les tests et la qualité de code
- JUnit 5, Mockito, Testcontainers
- Tests unitaires, d'intégration et end-to-end
- Un projet pratique : Tests complets pour une API

### Ressources complémentaires

- [Spring Security Documentation](https://docs.spring.io/spring-security/reference/)
- [JWT Best Practices](https://tools.ietf.org/html/rfc7519)
- [OAuth2 Documentation](https://oauth.net/2/)
- [Spring Security OAuth2](https://docs.spring.io/spring-security/reference/servlet/oauth2/index.html)

---

**🎯 Défi personnel :** Créez une API sécurisée complète avec JWT, OAuth2, et un système de rôles et permissions granulaire. Implémentez la sécurité CORS, les headers, et le rate limiting. Testez la sécurité avec des outils appropriés.

**📝 Journal d'apprentissage :** Notez les aspects de sécurité que vous avez trouvés les plus importants. Quels sont vos cas d'usage préférés pour JWT vs OAuth2 ?
