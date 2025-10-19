# Chapitre 14 : DevOps et Cloud

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Maîtriser Docker et la containerisation d'applications Java
- Utiliser Kubernetes pour l'orchestration de conteneurs
- Implémenter des pipelines CI/CD modernes
- Déployer des applications sur le cloud
- Monitorer et observer les applications en production

## 📚 Table des matières

1. [Docker et containerisation](#docker-et-containerisation)
2. [Kubernetes et orchestration](#kubernetes-et-orchestration)
3. [CI/CD avec GitHub Actions](#cicd-avec-github-actions)
4. [Déploiement sur le cloud](#déploiement-sur-le-cloud)
5. [Monitoring et observabilité](#monitoring-et-observabilité)
6. [Projet complet de déploiement](#projet-complet-de-déploiement)
7. [Exercices pratiques](#exercices-pratiques)
8. [Quiz de validation](#quiz-de-validation)
9. [Résumé du chapitre](#résumé-du-chapitre)

---

## Docker et containerisation

### 🔍 Explication théorique : Pourquoi Docker ?

**Docker** est une plateforme de containerisation qui permet de **packager** les applications avec leurs dépendances :

**Avantages** : Portabilité, isolation, scalabilité, déploiement simplifié
**Principe** : "Build once, run anywhere"
**Usage** : Développement, test, production avec la même image

### Dockerfile moderne pour Java 21+

```dockerfile
# Dockerfile moderne pour Spring Boot avec Java 21+
FROM eclipse-temurin:21-jdk-alpine AS builder

# Configuration des variables d'environnement
ENV MAVEN_VERSION=3.9.5
ENV MAVEN_HOME=/opt/maven
ENV PATH=$MAVEN_HOME/bin:$PATH

# Installation de Maven
RUN apk add --no-cache curl && \
    curl -fsSL https://archive.apache.org/dist/maven/maven-3/${MAVEN_VERSION}/binaries/apache-maven-${MAVEN_VERSION}-bin.tar.gz | tar xzf - -C /opt && \
    mv /opt/apache-maven-${MAVEN_VERSION} /opt/maven

# Configuration du répertoire de travail
WORKDIR /app

# Copie des fichiers de configuration Maven
COPY pom.xml .
COPY .mvn .mvn
COPY mvnw .

# Téléchargement des dépendances (cache layer)
RUN ./mvnw dependency:go-offline -B

# Copie du code source
COPY src src

# Build de l'application
RUN ./mvnw clean package -DskipTests

# Image de production
FROM eclipse-temurin:21-jre-alpine AS runtime

# Installation des outils nécessaires
RUN apk add --no-cache \
    curl \
    tini \
    && addgroup -g 1001 -S appgroup \
    && adduser -u 1001 -S appuser -G appgroup

# Configuration des variables d'environnement
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC -XX:+UseStringDeduplication"
ENV SPRING_PROFILES_ACTIVE=prod

# Configuration du répertoire de travail
WORKDIR /app

# Copie du JAR depuis l'image builder
COPY --from=builder /app/target/*.jar app.jar

# Changement de propriétaire
RUN chown -R appuser:appgroup /app

# Utilisateur non-root
USER appuser

# Exposition du port
EXPOSE 8080

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=5s --retries=3 \
    CMD curl -f http://localhost:8080/actuator/health || exit 1

# Point d'entrée avec tini
ENTRYPOINT ["tini", "--"]
CMD ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### Docker Compose pour développement

```yaml
# docker-compose.yml pour développement
version: '3.8'

services:
  app:
    build:
      context: .
      dockerfile: Dockerfile
      target: builder
    ports:
      - "8080:8080"
    environment:
      - SPRING_PROFILES_ACTIVE=dev
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/appdb
      - SPRING_DATASOURCE_USERNAME=appuser
      - SPRING_DATASOURCE_PASSWORD=apppass
      - SPRING_REDIS_HOST=redis
      - SPRING_REDIS_PORT=6379
    depends_on:
      postgres:
        condition: service_healthy
      redis:
        condition: service_healthy
    volumes:
      - ./logs:/app/logs
    networks:
      - app-network

  postgres:
    image: postgres:15-alpine
    environment:
      - POSTGRES_DB=appdb
      - POSTGRES_USER=appuser
      - POSTGRES_PASSWORD=apppass
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./sql/init.sql:/docker-entrypoint-initdb.d/init.sql
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U appuser -d appdb"]
      interval: 10s
      timeout: 5s
      retries: 5
    networks:
      - app-network

  redis:
    image: redis:7-alpine
    ports:
      - "6379:6379"
    volumes:
      - redis_data:/data
    healthcheck:
      test: ["CMD", "redis-cli", "ping"]
      interval: 10s
      timeout: 5s
      retries: 5
    networks:
      - app-network

  nginx:
    image: nginx:alpine
    ports:
      - "80:80"
      - "443:443"
    volumes:
      - ./nginx/nginx.conf:/etc/nginx/nginx.conf
      - ./nginx/ssl:/etc/nginx/ssl
    depends_on:
      - app
    networks:
      - app-network

volumes:
  postgres_data:
  redis_data:

networks:
  app-network:
    driver: bridge
```

### Configuration Docker avancée

```yaml
# docker-compose.prod.yml pour production
version: '3.8'

services:
  app:
    build:
      context: .
      dockerfile: Dockerfile
      target: runtime
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - SPRING_DATASOURCE_URL=${DATABASE_URL}
      - SPRING_DATASOURCE_USERNAME=${DATABASE_USERNAME}
      - SPRING_DATASOURCE_PASSWORD=${DATABASE_PASSWORD}
      - SPRING_REDIS_HOST=${REDIS_HOST}
      - SPRING_REDIS_PORT=${REDIS_PORT}
      - JWT_SECRET=${JWT_SECRET}
      - GOOGLE_CLIENT_ID=${GOOGLE_CLIENT_ID}
      - GOOGLE_CLIENT_SECRET=${GOOGLE_CLIENT_SECRET}
    deploy:
      replicas: 3
      resources:
        limits:
          memory: 1G
          cpus: '0.5'
        reservations:
          memory: 512M
          cpus: '0.25'
      restart_policy:
        condition: on-failure
        delay: 5s
        max_attempts: 3
    networks:
      - app-network
    logging:
      driver: "json-file"
      options:
        max-size: "10m"
        max-file: "3"

  postgres:
    image: postgres:15-alpine
    environment:
      - POSTGRES_DB=${POSTGRES_DB}
      - POSTGRES_USER=${POSTGRES_USER}
      - POSTGRES_PASSWORD=${POSTGRES_PASSWORD}
    volumes:
      - postgres_data:/var/lib/postgresql/data
    deploy:
      resources:
        limits:
          memory: 2G
          cpus: '1.0'
        reservations:
          memory: 1G
          cpus: '0.5'
    networks:
      - app-network

  redis:
    image: redis:7-alpine
    volumes:
      - redis_data:/data
    deploy:
      resources:
        limits:
          memory: 512M
          cpus: '0.25'
        reservations:
          memory: 256M
          cpus: '0.1'
    networks:
      - app-network

volumes:
  postgres_data:
  redis_data:

networks:
  app-network:
    driver: bridge
```

---

## Kubernetes et orchestration

### 🔍 Explication théorique : Qu'est-ce que Kubernetes ?

**Kubernetes** (K8s) est une plateforme d'orchestration de conteneurs :

**Objectif** : Automatiser le déploiement, la mise à l'échelle et la gestion des conteneurs
**Avantages** : Haute disponibilité, auto-scaling, auto-healing, gestion des ressources
**Composants** : Pods, Services, Deployments, ConfigMaps, Secrets

### Déploiement Kubernetes

```yaml
# k8s/deployment.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: java-modern-app
  labels:
    app: java-modern-app
    version: v1.0.0
spec:
  replicas: 3
  selector:
    matchLabels:
      app: java-modern-app
  template:
    metadata:
      labels:
        app: java-modern-app
        version: v1.0.0
    spec:
      containers:
      - name: java-modern-app
        image: java-modern-app:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
        - name: SPRING_DATASOURCE_URL
          valueFrom:
            secretKeyRef:
              name: app-secrets
              key: database-url
        - name: SPRING_DATASOURCE_USERNAME
          valueFrom:
            secretKeyRef:
              name: app-secrets
              key: database-username
        - name: SPRING_DATASOURCE_PASSWORD
          valueFrom:
            secretKeyRef:
              name: app-secrets
              key: database-password
        - name: JWT_SECRET
          valueFrom:
            secretKeyRef:
              name: app-secrets
              key: jwt-secret
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
          timeoutSeconds: 5
          failureThreshold: 3
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8080
          initialDelaySeconds: 5
          periodSeconds: 5
          timeoutSeconds: 3
          failureThreshold: 3
        volumeMounts:
        - name: logs
          mountPath: /app/logs
      volumes:
      - name: logs
        emptyDir: {}
      imagePullSecrets:
      - name: regcred
```

### Service et Ingress

```yaml
# k8s/service.yaml
apiVersion: v1
kind: Service
metadata:
  name: java-modern-app-service
  labels:
    app: java-modern-app
spec:
  selector:
    app: java-modern-app
  ports:
  - port: 80
    targetPort: 8080
    protocol: TCP
  type: ClusterIP

---
# k8s/ingress.yaml
apiVersion: networking.k8s.io/v1
kind: Ingress
metadata:
  name: java-modern-app-ingress
  annotations:
    kubernetes.io/ingress.class: nginx
    cert-manager.io/cluster-issuer: letsencrypt-prod
    nginx.ingress.kubernetes.io/ssl-redirect: "true"
    nginx.ingress.kubernetes.io/force-ssl-redirect: "true"
    nginx.ingress.kubernetes.io/rate-limit: "100"
    nginx.ingress.kubernetes.io/rate-limit-window: "1m"
spec:
  tls:
  - hosts:
    - api.example.com
    secretName: java-modern-app-tls
  rules:
  - host: api.example.com
    http:
      paths:
      - path: /
        pathType: Prefix
        backend:
          service:
            name: java-modern-app-service
            port:
              number: 80
```

### ConfigMap et Secrets

```yaml
# k8s/configmap.yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: app-config
data:
  application.yml: |
    spring:
      application:
        name: java-modern-app
      profiles:
        active: prod
      jackson:
        time-zone: UTC
        date-format: yyyy-MM-dd'T'HH:mm:ss.SSS'Z'
        serialization:
          write-dates-as-timestamps: false
        deserialization:
          fail-on-unknown-properties: false
      security:
        oauth2:
          client:
            registration:
              google:
                client-id: ${GOOGLE_CLIENT_ID}
                client-secret: ${GOOGLE_CLIENT_SECRET}
    
    app:
      name: Java Modern Application
      version: 1.0.0
      cache:
        enabled: true
        ttl: 3600
        max-size: 1000
      rate-limiting:
        enabled: true
        requests-per-minute: 100
    
    logging:
      level:
        com.example: INFO
        org.springframework.web: WARN
        org.hibernate.SQL: WARN
      pattern:
        console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
      file:
        name: /app/logs/application.log
        max-size: 10MB
        max-history: 30

---
# k8s/secrets.yaml
apiVersion: v1
kind: Secret
metadata:
  name: app-secrets
type: Opaque
data:
  database-url: cG9zdGdyZXNxbDovL3Bvc3RncmVzOjU0MzIvYXBwZGI=
  database-username: YXBwdXNlcg==
  database-password: YXBwcGFzcw==
  jwt-secret: bXlTZWNyZXRLZXk=
  google-client-id: R09PR0xFX0NMSUVOVF9JRA==
  google-client-secret: R09PR0xFX0NMSUVOVF9TRUNSRVQ=
```

---

## CI/CD avec GitHub Actions

### Pipeline CI/CD complet

```yaml
# .github/workflows/ci-cd.yml
name: CI/CD Pipeline

on:
  push:
    branches: [ main, develop ]
  pull_request:
    branches: [ main ]

env:
  REGISTRY: ghcr.io
  IMAGE_NAME: ${{ github.repository }}

jobs:
  test:
    runs-on: ubuntu-latest
    
    services:
      postgres:
        image: postgres:15
        env:
          POSTGRES_PASSWORD: postgres
          POSTGRES_DB: testdb
        options: >-
          --health-cmd pg_isready
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5
        ports:
          - 5432:5432
      
      redis:
        image: redis:7
        options: >-
          --health-cmd "redis-cli ping"
          --health-interval 10s
          --health-timeout 5s
          --health-retries 5
        ports:
          - 6379:6379

    steps:
    - name: Checkout code
      uses: actions/checkout@v4

    - name: Set up JDK 21
      uses: actions/setup-java@v4
      with:
        java-version: '21'
        distribution: 'temurin'

    - name: Cache Maven dependencies
      uses: actions/cache@v3
      with:
        path: ~/.m2
        key: ${{ runner.os }}-m2-${{ hashFiles('**/pom.xml') }}
        restore-keys: ${{ runner.os }}-m2

    - name: Run tests
      run: ./mvnw clean test
      env:
        SPRING_DATASOURCE_URL: jdbc:postgresql://localhost:5432/testdb
        SPRING_DATASOURCE_USERNAME: postgres
        SPRING_DATASOURCE_PASSWORD: postgres
        SPRING_REDIS_HOST: localhost
        SPRING_REDIS_PORT: 6379

    - name: Generate test report
      uses: dorny/test-reporter@v1
      if: success() || failure()
      with:
        name: Maven Tests
        path: target/surefire-reports/*.xml
        reporter: java-junit

    - name: Upload coverage to Codecov
      uses: codecov/codecov-action@v3
      with:
        file: target/site/jacoco/jacoco.xml
        flags: unittests
        name: codecov-umbrella

  build:
    needs: test
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main' || github.ref == 'refs/heads/develop'

    steps:
    - name: Checkout code
      uses: actions/checkout@v4

    - name: Set up JDK 21
      uses: actions/setup-java@v4
      with:
        java-version: '21'
        distribution: 'temurin'

    - name: Cache Maven dependencies
      uses: actions/cache@v3
      with:
        path: ~/.m2
        key: ${{ runner.os }}-m2-${{ hashFiles('**/pom.xml') }}
        restore-keys: ${{ runner.os }}-m2

    - name: Build application
      run: ./mvnw clean package -DskipTests

    - name: Set up Docker Buildx
      uses: docker/setup-buildx-action@v3

    - name: Log in to Container Registry
      uses: docker/login-action@v3
      with:
        registry: ${{ env.REGISTRY }}
        username: ${{ github.actor }}
        password: ${{ secrets.GITHUB_TOKEN }}

    - name: Extract metadata
      id: meta
      uses: docker/metadata-action@v5
      with:
        images: ${{ env.REGISTRY }}/${{ env.IMAGE_NAME }}
        tags: |
          type=ref,event=branch
          type=ref,event=pr
          type=sha,prefix={{branch}}-
          type=raw,value=latest,enable={{is_default_branch}}

    - name: Build and push Docker image
      uses: docker/build-push-action@v5
      with:
        context: .
        platforms: linux/amd64,linux/arm64
        push: true
        tags: ${{ steps.meta.outputs.tags }}
        labels: ${{ steps.meta.outputs.labels }}
        cache-from: type=gha
        cache-to: type=gha,mode=max

  deploy:
    needs: build
    runs-on: ubuntu-latest
    if: github.ref == 'refs/heads/main'
    environment: production

    steps:
    - name: Checkout code
      uses: actions/checkout@v4

    - name: Set up kubectl
      uses: azure/setup-kubectl@v3
      with:
        version: 'v1.28.0'

    - name: Configure kubectl
      run: |
        echo "${{ secrets.KUBE_CONFIG }}" | base64 -d > kubeconfig
        export KUBECONFIG=kubeconfig

    - name: Deploy to Kubernetes
      run: |
        export KUBECONFIG=kubeconfig
        kubectl set image deployment/java-modern-app java-modern-app=${{ env.REGISTRY }}/${{ env.IMAGE_NAME }}:latest
        kubectl rollout status deployment/java-modern-app
        kubectl get pods -l app=java-modern-app

    - name: Verify deployment
      run: |
        export KUBECONFIG=kubeconfig
        kubectl get services
        kubectl get ingress
```

### Pipeline de déploiement avancé

```yaml
# .github/workflows/deploy.yml
name: Advanced Deployment

on:
  workflow_dispatch:
    inputs:
      environment:
        description: 'Environment to deploy to'
        required: true
        default: 'staging'
        type: choice
        options:
        - staging
        - production
      version:
        description: 'Version to deploy'
        required: true
        default: 'latest'

jobs:
  deploy:
    runs-on: ubuntu-latest
    environment: ${{ github.event.inputs.environment }}

    steps:
    - name: Checkout code
      uses: actions/checkout@v4

    - name: Set up kubectl
      uses: azure/setup-kubectl@v3
      with:
        version: 'v1.28.0'

    - name: Configure kubectl
      run: |
        echo "${{ secrets.KUBE_CONFIG }}" | base64 -d > kubeconfig
        export KUBECONFIG=kubeconfig

    - name: Deploy to ${{ github.event.inputs.environment }}
      run: |
        export KUBECONFIG=kubeconfig
        export ENVIRONMENT=${{ github.event.inputs.environment }}
        export VERSION=${{ github.event.inputs.version }}
        
        # Update deployment
        kubectl set image deployment/java-modern-app java-modern-app=${{ env.REGISTRY }}/${{ env.IMAGE_NAME }}:$VERSION
        
        # Wait for rollout
        kubectl rollout status deployment/java-modern-app --timeout=300s
        
        # Verify deployment
        kubectl get pods -l app=java-modern-app
        kubectl get services
        kubectl get ingress

    - name: Run health checks
      run: |
        export KUBECONFIG=kubeconfig
        export ENVIRONMENT=${{ github.event.inputs.environment }}
        
        # Get service URL
        SERVICE_URL=$(kubectl get ingress java-modern-app-ingress -o jsonpath='{.spec.rules[0].host}')
        
        # Wait for service to be ready
        sleep 30
        
        # Run health checks
        curl -f https://$SERVICE_URL/actuator/health || exit 1
        curl -f https://$SERVICE_URL/actuator/health/readiness || exit 1

    - name: Notify deployment
      uses: 8398a7/action-slack@v3
      with:
        status: ${{ job.status }}
        channel: '#deployments'
        webhook_url: ${{ secrets.SLACK_WEBHOOK }}
        fields: repo,message,commit,author,action,eventName,ref,workflow
```

---

## Déploiement sur le cloud

### Configuration AWS EKS

```yaml
# aws/eks-cluster.yaml
apiVersion: eksctl.io/v1alpha5
kind: ClusterConfig

metadata:
  name: java-modern-cluster
  region: us-west-2
  version: "1.28"

nodeGroups:
  - name: ng-1
    instanceType: t3.medium
    desiredCapacity: 3
    minSize: 1
    maxSize: 5
    ssh:
      allow: true
    iam:
      withAddonPolicies:
        imageBuilder: true
        autoScaler: true
        externalDNS: true
        certManager: true
        appMesh: true
        ebs: true
        fsx: true
        cloudWatch: true

addons:
  - name: vpc-cni
    version: latest
  - name: coredns
    version: latest
  - name: kube-proxy
    version: latest
  - name: aws-ebs-csi-driver
    version: latest

cloudWatch:
  clusterLogging:
    enableTypes: ["*"]
    logRetentionInDays: 7
```

### Configuration Google Cloud GKE

```yaml
# gcp/gke-cluster.yaml
apiVersion: container.cnrm.cloud.google.com/v1beta1
kind: ContainerCluster
metadata:
  name: java-modern-cluster
  namespace: default
spec:
  location: us-central1
  initialNodeCount: 3
  nodeConfig:
    machineType: e2-medium
    diskSizeGb: 100
    diskType: pd-standard
    imageType: COS_CONTAINERD
    oauthScopes:
      - https://www.googleapis.com/auth/cloud-platform
  network: projects/my-project/global/networks/default
  subnetwork: projects/my-project/regions/us-central1/subnetworks/default
  loggingService: logging.googleapis.com/kubernetes
  monitoringService: monitoring.googleapis.com/kubernetes
  addonsConfig:
    httpLoadBalancing:
      disabled: false
    horizontalPodAutoscaling:
      disabled: false
    networkPolicyConfig:
      disabled: false
  masterAuth:
    clientCertificateConfig:
      issueClientCertificate: true
```

### Configuration Azure AKS

```yaml
# azure/aks-cluster.yaml
apiVersion: containerservice.azure.com/v1api20230201
kind: ManagedCluster
metadata:
  name: java-modern-cluster
  namespace: default
spec:
  location: East US
  properties:
    kubernetesVersion: "1.28.0"
    dnsPrefix: java-modern-cluster
    agentPoolProfiles:
      - name: agentpool
        count: 3
        vmSize: Standard_B2s
        osType: Linux
        osDiskSizeGB: 100
        osDiskType: Managed
        mode: System
    networkProfile:
      networkPlugin: azure
      serviceCidr: "10.0.0.0/16"
      dnsServiceIP: "10.0.0.10"
    addonProfiles:
      httpApplicationRouting:
        enabled: false
      azurePolicy:
        enabled: false
      azureKeyvaultSecretsProvider:
        enabled: true
        config:
          enableSecretRotation: true
          rotationPollInterval: 2m
```

---

## Monitoring et observabilité

### Configuration Prometheus et Grafana

```yaml
# monitoring/prometheus.yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: prometheus-config
data:
  prometheus.yml: |
    global:
      scrape_interval: 15s
      evaluation_interval: 15s
    
    rule_files:
      - "rules/*.yml"
    
    alerting:
      alertmanagers:
        - static_configs:
            - targets:
              - alertmanager:9093
    
    scrape_configs:
      - job_name: 'prometheus'
        static_configs:
          - targets: ['localhost:9090']
      
      - job_name: 'java-modern-app'
        kubernetes_sd_configs:
          - role: endpoints
        relabel_configs:
          - source_labels: [__meta_kubernetes_service_annotation_prometheus_io_scrape]
            action: keep
            regex: true
          - source_labels: [__meta_kubernetes_service_annotation_prometheus_io_path]
            action: replace
            target_label: __metrics_path__
            regex: (.+)
          - source_labels: [__address__, __meta_kubernetes_service_annotation_prometheus_io_port]
            action: replace
            regex: ([^:]+)(?::\d+)?;(\d+)
            replacement: $1:$2
            target_label: __address__
          - action: labelmap
            regex: __meta_kubernetes_service_label_(.+)
          - source_labels: [__meta_kubernetes_namespace]
            action: replace
            target_label: kubernetes_namespace
          - source_labels: [__meta_kubernetes_service_name]
            action: replace
            target_label: kubernetes_name

---
apiVersion: apps/v1
kind: Deployment
metadata:
  name: prometheus
spec:
  replicas: 1
  selector:
    matchLabels:
      app: prometheus
  template:
    metadata:
      labels:
        app: prometheus
    spec:
      containers:
      - name: prometheus
        image: prom/prometheus:latest
        ports:
        - containerPort: 9090
        volumeMounts:
        - name: config
          mountPath: /etc/prometheus
        - name: storage
          mountPath: /prometheus
        args:
          - '--config.file=/etc/prometheus/prometheus.yml'
          - '--storage.tsdb.path=/prometheus'
          - '--web.console.libraries=/etc/prometheus/console_libraries'
          - '--web.console.templates=/etc/prometheus/consoles'
          - '--storage.tsdb.retention.time=200h'
          - '--web.enable-lifecycle'
      volumes:
      - name: config
        configMap:
          name: prometheus-config
      - name: storage
        emptyDir: {}
```

### Configuration Jaeger pour le tracing

```yaml
# monitoring/jaeger.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: jaeger
spec:
  replicas: 1
  selector:
    matchLabels:
      app: jaeger
  template:
    metadata:
      labels:
        app: jaeger
    spec:
      containers:
      - name: jaeger
        image: jaegertracing/all-in-one:latest
        ports:
        - containerPort: 16686
        - containerPort: 14268
        env:
        - name: COLLECTOR_OTLP_ENABLED
          value: "true"
        - name: SPAN_STORAGE_TYPE
          value: "memory"
        - name: LOG_LEVEL
          value: "debug"

---
apiVersion: v1
kind: Service
metadata:
  name: jaeger
spec:
  selector:
    app: jaeger
  ports:
  - port: 16686
    targetPort: 16686
    name: ui
  - port: 14268
    targetPort: 14268
    name: http
```

---

## Exercices pratiques

### Exercice 1 : Containerisation complète

**Objectif :** Containeriser une application Spring Boot avec Docker.

**Instructions :**
1. Créez un Dockerfile optimisé pour Java 21+
2. Configurez Docker Compose pour le développement
3. Implémentez des health checks et des optimisations
4. Testez la containerisation avec des données volumineuses
5. Configurez la sécurité et les bonnes pratiques
6. Documentez le processus de containerisation
7. Testez le déploiement en production

### Exercice 2 : Déploiement Kubernetes

**Objectif :** Déployer une application sur Kubernetes.

**Instructions :**
1. Créez les manifests Kubernetes (Deployment, Service, Ingress)
2. Configurez les ConfigMaps et Secrets
3. Implémentez les health checks et la surveillance
4. Configurez l'autoscaling et la haute disponibilité
5. Testez le déploiement et les mises à jour
6. Configurez la surveillance et les alertes
7. Documentez le processus de déploiement

### Exercice 3 : Pipeline CI/CD complet

**Objectif :** Créer un pipeline CI/CD complet avec GitHub Actions.

**Instructions :**
1. Configurez le pipeline CI/CD avec GitHub Actions
2. Implémentez les tests automatisés et la qualité de code
3. Configurez le build et le push d'images Docker
4. Implémentez le déploiement automatique
5. Configurez la surveillance et les notifications
6. Testez le pipeline avec différents scénarios
7. Documentez le processus CI/CD

---

## Quiz de validation

### Question 1
Quel est l'avantage principal de Docker ?

**A)** Il est plus rapide que les machines virtuelles
**B)** Il fournit la portabilité et la cohérence des environnements
**C)** Il consomme moins de mémoire
**D)** Il évite les erreurs de configuration

### Question 2
Quelle est la meilleure pratique pour Kubernetes ?

**A)** Utiliser des pods directement
**B)** Utiliser des Deployments avec des Services et Ingress
**C)** Éviter les namespaces
**D)** Utiliser des configurations simples

### Question 3
Quel est l'avantage d'un pipeline CI/CD ?

**A)** Il est plus rapide que le déploiement manuel
**B)** Il automatise le processus de développement et de déploiement
**C)** Il consomme moins de ressources
**D)** Il évite les erreurs de compilation

### Question 4
Quelle est la meilleure pratique pour le monitoring ?

**A)** Utiliser des logs uniquement
**B)** Implémenter des métriques, logs et tracing
**C)** Éviter le monitoring
**D)** Utiliser des outils simples

---

## Résumé du chapitre

### Points clés à retenir

1. **Docker** : Containerisation moderne avec Java 21+, optimisations et sécurité
2. **Kubernetes** : Orchestration de conteneurs, déploiement et gestion
3. **CI/CD** : Pipelines automatisés avec GitHub Actions, tests et déploiement
4. **Cloud** : Déploiement sur AWS, GCP, Azure avec Kubernetes
5. **Monitoring** : Observabilité avec Prometheus, Grafana, Jaeger

### Bonnes pratiques établies

- Utilisez des images Docker optimisées avec des layers de cache
- Configurez Kubernetes avec des Deployments, Services et Ingress
- Implémentez des pipelines CI/CD automatisés et robustes
- Déployez sur le cloud avec des configurations sécurisées
- Surveillez les applications avec des métriques, logs et tracing

### Prochaines étapes

Dans le chapitre suivant, nous explorerons :
- Le projet final Backend FAANG-ready
- Architecture complète et moderne
- Déploiement et monitoring en production
- Un projet pratique : Application complète déployée

### Ressources complémentaires

- [Docker Documentation](https://docs.docker.com/)
- [Kubernetes Documentation](https://kubernetes.io/docs/)
- [GitHub Actions Documentation](https://docs.github.com/en/actions)
- [Prometheus Documentation](https://prometheus.io/docs/)

---

**🎯 Défi personnel :** Créez une application Spring Boot complète, containerisez-la avec Docker, déployez-la sur Kubernetes, et implémentez un pipeline CI/CD complet. Configurez la surveillance et le monitoring en production.

**📝 Journal d'apprentissage :** Notez les aspects DevOps que vous avez trouvés les plus importants. Quels sont vos cas d'usage préférés pour Docker vs Kubernetes ?
