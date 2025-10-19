# Chapitre 7 : Concurrence et parallélisme modernes

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Maîtriser les Virtual Threads (Project Loom) de Java 21
- Comprendre la Structured Concurrency
- Utiliser efficacement ExecutorService et CompletableFuture
- Éviter les deadlocks et problèmes de synchronisation
- Concevoir des applications concurrentes performantes

## 📚 Table des matières

1. [Virtual Threads (Project Loom)](#virtual-threads-project-loom)
2. [Structured Concurrency](#structured-concurrency)
3. [ExecutorService et CompletableFuture](#executorservice-et-completablefuture)
4. [Synchronisation et immutabilité](#synchronisation-et-immutabilité)
5. [Simulateur de tâches concurrentes](#simulateur-de-tâches-concurrentes)
6. [Exercices pratiques](#exercices-pratiques)
7. [Quiz de validation](#quiz-de-validation)
8. [Résumé du chapitre](#résumé-du-chapitre)

---

## Virtual Threads (Project Loom)

### 🔍 Explication théorique : Pourquoi les Virtual Threads ?

Les **Virtual Threads** (Java 21+) résolvent le problème de **scalabilité** des threads traditionnels :

**Problème** : 1 thread OS = 1-2 MB mémoire, limite ~1000 threads simultanés
**Solution** : Virtual Threads légers (quelques KB), millions de threads possibles

**Avantage principal** : Gestion massive de connexions I/O bloquantes sans consommer beaucoup de ressources.

### Introduction aux Virtual Threads

```java
/**
 * Exemples d'utilisation des Virtual Threads en Java 21+.
 */
public class VirtualThreadsExamples {
    
    /**
     * Comparaison entre threads traditionnels et Virtual Threads.
     */
    public void demonstrateVirtualThreads() {
        // Threads traditionnels (platform threads)
        System.out.println("=== Platform Threads ===");
        long startTime = System.currentTimeMillis();
        
        List<Thread> platformThreads = new ArrayList<>();
        for (int i = 0; i < 10_000; i++) {
            Thread thread = Thread.ofPlatform().start(() -> {
                try {
                    Thread.sleep(1000); // Simulation d'I/O
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            platformThreads.add(thread);
        }
        
        // Attendre la fin des threads
        platformThreads.forEach(thread -> {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        
        long platformTime = System.currentTimeMillis() - startTime;
        System.out.println("Platform threads completed in: " + platformTime + "ms");
        
        // Virtual Threads
        System.out.println("\n=== Virtual Threads ===");
        startTime = System.currentTimeMillis();
        
        List<Thread> virtualThreads = new ArrayList<>();
        for (int i = 0; i < 10_000; i++) {
            Thread thread = Thread.ofVirtual().start(() -> {
                try {
                    Thread.sleep(1000); // Simulation d'I/O
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            virtualThreads.add(thread);
        }
        
        // Attendre la fin des threads
        virtualThreads.forEach(thread -> {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        
        long virtualTime = System.currentTimeMillis() - startTime;
        System.out.println("Virtual threads completed in: " + virtualTime + "ms");
    }
    
    /**
     * Utilisation des Virtual Threads avec ExecutorService.
     */
    public void virtualThreadsWithExecutor() {
        // ExecutorService avec Virtual Threads
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            
            List<CompletableFuture<String>> futures = new ArrayList<>();
            
            for (int i = 0; i < 1000; i++) {
                final int taskId = i;
                CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
                    try {
                        Thread.sleep(100); // Simulation d'I/O
                        return "Task " + taskId + " completed";
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return "Task " + taskId + " interrupted";
                    }
                }, executor);
                
                futures.add(future);
            }
            
            // Attendre tous les résultats
            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
            );
            
            allFutures.join();
            
            // Collecter les résultats
            List<String> results = futures.stream()
                .map(CompletableFuture::join)
                .toList();
            
            System.out.println("Completed " + results.size() + " tasks");
        }
    }
    
    /**
     * Virtual Threads pour les opérations I/O intensives.
     */
    public void virtualThreadsForIO() {
        List<String> urls = List.of(
            "https://httpbin.org/delay/1",
            "https://httpbin.org/delay/2",
            "https://httpbin.org/delay/1",
            "https://httpbin.org/delay/3"
        );
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            
            List<CompletableFuture<String>> futures = urls.stream()
                .map(url -> CompletableFuture.supplyAsync(() -> {
                    try {
                        // Simulation d'appel HTTP
                        Thread.sleep(1000 + (int)(Math.random() * 2000));
                        return "Response from " + url;
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return "Interrupted: " + url;
                    }
                }, executor))
                .toList();
            
            // Attendre le premier résultat
            CompletableFuture<Object> firstResult = CompletableFuture.anyOf(
                futures.toArray(new CompletableFuture[0])
            );
            
            System.out.println("First result: " + firstResult.join());
            
            // Attendre tous les résultats
            CompletableFuture<Void> allResults = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
            );
            
            allResults.join();
            
            List<String> allResponses = futures.stream()
                .map(CompletableFuture::join)
                .toList();
            
            System.out.println("All responses: " + allResponses);
        }
    }
}
```

### Configuration et monitoring des Virtual Threads

```java
/**
 * Configuration et monitoring des Virtual Threads.
 */
public class VirtualThreadsConfiguration {
    
    /**
     * Configuration personnalisée des Virtual Threads.
     */
    public void configureVirtualThreads() {
        // Configuration des Virtual Threads
        Thread.Builder virtualThreadBuilder = Thread.ofVirtual()
            .name("custom-virtual-thread-", 0)
            .inheritInheritableThreadLocals(false);
        
        // Création de threads avec configuration personnalisée
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Thread thread = virtualThreadBuilder.start(() -> {
                System.out.println("Virtual thread: " + Thread.currentThread().getName());
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            threads.add(thread);
        }
        
        // Attendre la fin
        threads.forEach(thread -> {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
    
    /**
     * Monitoring des Virtual Threads.
     */
    public void monitorVirtualThreads() {
        ThreadMXBean threadBean = ManagementFactory.getThreadMXBean();
        
        // Informations sur les threads
        int threadCount = threadBean.getThreadCount();
        int peakThreadCount = threadBean.getPeakThreadCount();
        long totalStartedThreadCount = threadBean.getTotalStartedThreadCount();
        
        System.out.println("Thread Count: " + threadCount);
        System.out.println("Peak Thread Count: " + peakThreadCount);
        System.out.println("Total Started Thread Count: " + totalStartedThreadCount);
        
        // Informations détaillées sur les threads
        ThreadInfo[] threadInfos = threadBean.getThreadInfo(threadBean.getAllThreadIds());
        for (ThreadInfo info : threadInfos) {
            if (info != null) {
                System.out.println("Thread: " + info.getThreadName() + 
                                 ", State: " + info.getThreadState() +
                                 ", CPU Time: " + threadBean.getThreadCpuTime(info.getThreadId()));
            }
        }
    }
    
    /**
     * Test de performance des Virtual Threads.
     */
    public void performanceTest() {
        int taskCount = 100_000;
        
        // Test avec Virtual Threads
        long startTime = System.currentTimeMillis();
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<Void>> futures = new ArrayList<>();
            
            for (int i = 0; i < taskCount; i++) {
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    try {
                        Thread.sleep(1); // Simulation d'I/O très courte
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }, executor);
                futures.add(future);
            }
            
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        }
        
        long virtualThreadTime = System.currentTimeMillis() - startTime;
        System.out.println("Virtual Threads (" + taskCount + " tasks): " + virtualThreadTime + "ms");
        
        // Test avec Platform Threads (pour comparaison)
        startTime = System.currentTimeMillis();
        
        try (ExecutorService executor = Executors.newFixedThreadPool(100)) {
            List<CompletableFuture<Void>> futures = new ArrayList<>();
            
            for (int i = 0; i < taskCount; i++) {
                CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                    try {
                        Thread.sleep(1);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }, executor);
                futures.add(future);
            }
            
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        }
        
        long platformThreadTime = System.currentTimeMillis() - startTime;
        System.out.println("Platform Threads (" + taskCount + " tasks): " + platformThreadTime + "ms");
    }
}
```

---

## Structured Concurrency

### 🔍 Explication théorique : Qu'est-ce que la Structured Concurrency ?

La **Structured Concurrency** (Java 21+) organise les tâches concurrentes de manière **hiérarchique** et **structurée**.

**Principe** : Les tâches enfants doivent se terminer avant leur parent
**Avantage** : Évite les "thread leaks" et facilite la gestion des erreurs
**Pattern** : try-with-resources pour la gestion automatique des ressources

### Introduction à la Structured Concurrency

```java
/**
 * Exemples d'utilisation de la Structured Concurrency.
 */
public class StructuredConcurrencyExamples {
    
    /**
     * Structured Concurrency avec des tâches liées.
     */
    public void demonstrateStructuredConcurrency() {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            
            // Création de tâches liées
            Future<String> userTask = scope.fork(() -> fetchUser("123"));
            Future<String> profileTask = scope.fork(() -> fetchProfile("123"));
            Future<String> settingsTask = scope.fork(() -> fetchSettings("123"));
            
            // Attendre toutes les tâches ou la première échec
            scope.join();
            scope.throwIfFailed();
            
            // Collecter les résultats
            String user = userTask.resultNow();
            String profile = profileTask.resultNow();
            String settings = settingsTask.resultNow();
            
            System.out.println("User: " + user);
            System.out.println("Profile: " + profile);
            System.out.println("Settings: " + settings);
            
        } catch (Exception e) {
            System.err.println("Error in structured concurrency: " + e.getMessage());
        }
    }
    
    /**
     * Structured Concurrency avec gestion d'erreurs.
     */
    public void structuredConcurrencyWithErrorHandling() {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            
            Future<String> primaryTask = scope.fork(() -> fetchFromPrimaryService());
            Future<String> fallbackTask = scope.fork(() -> fetchFromFallbackService());
            
            // Attendre la première tâche qui réussit
            try {
                scope.join();
                scope.throwIfFailed();
                
                String result = primaryTask.resultNow();
                System.out.println("Primary service result: " + result);
                
            } catch (Exception e) {
                // Si la tâche primaire échoue, essayer le fallback
                try {
                    String fallbackResult = fallbackTask.resultNow();
                    System.out.println("Fallback service result: " + fallbackResult);
                } catch (Exception fallbackError) {
                    System.err.println("Both services failed: " + fallbackError.getMessage());
                }
            }
        }
    }
    
    /**
     * Structured Concurrency avec timeout.
     */
    public void structuredConcurrencyWithTimeout() {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            
            Future<String> slowTask = scope.fork(() -> slowOperation());
            Future<String> fastTask = scope.fork(() -> fastOperation());
            
            // Attendre avec timeout
            try {
                scope.joinUntil(Instant.now().plusSeconds(2));
                scope.throwIfFailed();
                
                // Vérifier quelles tâches ont réussi
                if (fastTask.isDone()) {
                    System.out.println("Fast task result: " + fastTask.resultNow());
                }
                if (slowTask.isDone()) {
                    System.out.println("Slow task result: " + slowTask.resultNow());
                }
                
            } catch (TimeoutException e) {
                System.out.println("Timeout reached, cancelling remaining tasks");
                scope.shutdown();
            }
        }
    }
    
    /**
     * Structured Concurrency pour le traitement de données.
     */
    public void structuredConcurrencyForDataProcessing() {
        List<String> dataSources = List.of("source1", "source2", "source3", "source4");
        
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            
            // Créer une tâche pour chaque source de données
            List<Future<List<String>>> futures = dataSources.stream()
                .map(source -> scope.fork(() -> fetchDataFromSource(source)))
                .toList();
            
            // Attendre toutes les tâches
            scope.join();
            scope.throwIfFailed();
            
            // Collecter tous les résultats
            List<List<String>> allData = futures.stream()
                .map(Future::resultNow)
                .toList();
            
            // Traiter les données collectées
            List<String> processedData = allData.stream()
                .flatMap(List::stream)
                .map(this::processData)
                .toList();
            
            System.out.println("Processed " + processedData.size() + " items");
            
        } catch (Exception e) {
            System.err.println("Error processing data: " + e.getMessage());
        }
    }
    
    // Méthodes de simulation
    private String fetchUser(String userId) {
        try {
            Thread.sleep(1000);
            return "User " + userId;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted", e);
        }
    }
    
    private String fetchProfile(String userId) {
        try {
            Thread.sleep(800);
            return "Profile " + userId;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted", e);
        }
    }
    
    private String fetchSettings(String userId) {
        try {
            Thread.sleep(600);
            return "Settings " + userId;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted", e);
        }
    }
    
    private String fetchFromPrimaryService() {
        try {
            Thread.sleep(1000);
            if (Math.random() < 0.3) {
                throw new RuntimeException("Primary service unavailable");
            }
            return "Primary service response";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted", e);
        }
    }
    
    private String fetchFromFallbackService() {
        try {
            Thread.sleep(500);
            return "Fallback service response";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted", e);
        }
    }
    
    private String slowOperation() {
        try {
            Thread.sleep(3000);
            return "Slow operation completed";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted", e);
        }
    }
    
    private String fastOperation() {
        try {
            Thread.sleep(500);
            return "Fast operation completed";
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted", e);
        }
    }
    
    private List<String> fetchDataFromSource(String source) {
        try {
            Thread.sleep(1000 + (int)(Math.random() * 1000));
            return List.of("data1-" + source, "data2-" + source, "data3-" + source);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("Interrupted", e);
        }
    }
    
    private String processData(String data) {
        return "processed-" + data;
    }
}
```

---

## ExecutorService et CompletableFuture

### ExecutorService moderne

```java
/**
 * Exemples d'utilisation moderne d'ExecutorService.
 */
public class ExecutorServiceExamples {
    
    /**
     * Différents types d'ExecutorService.
     */
    public void demonstrateExecutorTypes() {
        // ExecutorService avec Virtual Threads (Java 21+)
        try (ExecutorService virtualExecutor = Executors.newVirtualThreadPerTaskExecutor()) {
            System.out.println("Virtual Thread Executor");
            executeTasks(virtualExecutor, "Virtual");
        }
        
        // ExecutorService avec pool de threads fixe
        try (ExecutorService fixedExecutor = Executors.newFixedThreadPool(4)) {
            System.out.println("Fixed Thread Pool Executor");
            executeTasks(fixedExecutor, "Fixed");
        }
        
        // ExecutorService avec pool de threads cache
        try (ExecutorService cachedExecutor = Executors.newCachedThreadPool()) {
            System.out.println("Cached Thread Pool Executor");
            executeTasks(cachedExecutor, "Cached");
        }
        
        // ExecutorService avec pool de threads planifiés
        try (ScheduledExecutorService scheduledExecutor = Executors.newScheduledThreadPool(2)) {
            System.out.println("Scheduled Thread Pool Executor");
            executeScheduledTasks(scheduledExecutor);
        }
    }
    
    /**
     * ExecutorService avec gestion de lifecycle.
     */
    public void executorWithLifecycleManagement() {
        ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
        
        try {
            // Soumission de tâches
            List<Future<String>> futures = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
                final int taskId = i;
                Future<String> future = executor.submit(() -> {
                    try {
                        Thread.sleep(1000);
                        return "Task " + taskId + " completed";
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return "Task " + taskId + " interrupted";
                    }
                });
                futures.add(future);
            }
            
            // Attendre tous les résultats
            for (Future<String> future : futures) {
                try {
                    String result = future.get(5, TimeUnit.SECONDS);
                    System.out.println(result);
                } catch (TimeoutException e) {
                    System.out.println("Task timed out");
                    future.cancel(true);
                }
            }
            
        } finally {
            // Arrêt propre de l'executor
            executor.shutdown();
            try {
                if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                    executor.shutdownNow();
                }
            } catch (InterruptedException e) {
                executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
    
    /**
     * ExecutorService avec monitoring.
     */
    public void executorWithMonitoring() {
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
            2, 4, 60L, TimeUnit.SECONDS,
            new LinkedBlockingQueue<>(),
            new ThreadFactory() {
                private final AtomicInteger threadNumber = new AtomicInteger(1);
                
                @Override
                public Thread newThread(Runnable r) {
                    Thread thread = new Thread(r, "custom-thread-" + threadNumber.getAndIncrement());
                    thread.setDaemon(false);
                    return thread;
                }
            }
        );
        
        // Monitoring des métriques
        ScheduledExecutorService monitor = Executors.newScheduledThreadPool(1);
        monitor.scheduleAtFixedRate(() -> {
            System.out.println("Pool size: " + executor.getPoolSize());
            System.out.println("Active threads: " + executor.getActiveCount());
            System.out.println("Completed tasks: " + executor.getCompletedTaskCount());
            System.out.println("Queue size: " + executor.getQueue().size());
        }, 0, 2, TimeUnit.SECONDS);
        
        try {
            // Exécution de tâches
            for (int i = 0; i < 20; i++) {
                final int taskId = i;
                executor.submit(() -> {
                    try {
                        Thread.sleep(2000);
                        System.out.println("Task " + taskId + " completed");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });
            }
            
            Thread.sleep(10000); // Laisser le temps aux tâches de s'exécuter
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            monitor.shutdown();
            executor.shutdown();
        }
    }
    
    private void executeTasks(ExecutorService executor, String type) {
        List<CompletableFuture<String>> futures = new ArrayList<>();
        
        for (int i = 0; i < 5; i++) {
            final int taskId = i;
            CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
                try {
                    Thread.sleep(1000);
                    return type + " task " + taskId + " completed";
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return type + " task " + taskId + " interrupted";
                }
            }, executor);
            futures.add(future);
        }
        
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        
        futures.forEach(future -> System.out.println(future.join()));
    }
    
    private void executeScheduledTasks(ScheduledExecutorService executor) {
        // Tâche périodique
        executor.scheduleAtFixedRate(() -> {
            System.out.println("Periodic task executed at " + LocalDateTime.now());
        }, 0, 2, TimeUnit.SECONDS);
        
        // Tâche avec délai
        executor.schedule(() -> {
            System.out.println("Delayed task executed");
        }, 5, TimeUnit.SECONDS);
        
        try {
            Thread.sleep(10000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
```

### CompletableFuture avancé

```java
/**
 * Exemples avancés d'utilisation de CompletableFuture.
 */
public class CompletableFutureExamples {
    
    /**
     * Chaînage de CompletableFuture.
     */
    public void demonstrateChaining() {
        CompletableFuture<String> future = CompletableFuture
            .supplyAsync(() -> "Hello")
            .thenApply(s -> s + " World")
            .thenApply(String::toUpperCase)
            .thenCompose(s -> CompletableFuture.supplyAsync(() -> s + "!"))
            .thenApply(s -> s + " - Processed at " + LocalDateTime.now());
        
        System.out.println("Chained result: " + future.join());
    }
    
    /**
     * Combinaison de CompletableFuture.
     */
    public void demonstrateCombination() {
        CompletableFuture<String> future1 = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(1000);
                return "Result 1";
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        });
        
        CompletableFuture<String> future2 = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(800);
                return "Result 2";
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        });
        
        CompletableFuture<String> future3 = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(600);
                return "Result 3";
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        });
        
        // Combinaison de deux futures
        CompletableFuture<String> combined = future1.thenCombine(future2, (r1, r2) -> r1 + " + " + r2);
        System.out.println("Combined result: " + combined.join());
        
        // Attendre tous les résultats
        CompletableFuture<Void> allOf = CompletableFuture.allOf(future1, future2, future3);
        allOf.thenRun(() -> {
            System.out.println("All tasks completed");
            System.out.println("Result 1: " + future1.join());
            System.out.println("Result 2: " + future2.join());
            System.out.println("Result 3: " + future3.join());
        }).join();
        
        // Attendre le premier résultat
        CompletableFuture<Object> anyOf = CompletableFuture.anyOf(future1, future2, future3);
        System.out.println("First completed: " + anyOf.join());
    }
    
    /**
     * Gestion d'erreurs avec CompletableFuture.
     */
    public void demonstrateErrorHandling() {
        CompletableFuture<String> future = CompletableFuture
            .supplyAsync(() -> {
                if (Math.random() < 0.5) {
                    throw new RuntimeException("Random failure");
                }
                return "Success";
            })
            .handle((result, throwable) -> {
                if (throwable != null) {
                    System.out.println("Error occurred: " + throwable.getMessage());
                    return "Fallback value";
                }
                return result;
            })
            .exceptionally(throwable -> {
                System.out.println("Exception in exceptionally: " + throwable.getMessage());
                return "Exception fallback";
            });
        
        System.out.println("Result: " + future.join());
    }
    
    /**
     * CompletableFuture avec timeout.
     */
    public void demonstrateTimeout() {
        CompletableFuture<String> future = CompletableFuture.supplyAsync(() -> {
            try {
                Thread.sleep(3000); // Tâche lente
                return "Slow result";
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException(e);
            }
        });
        
        try {
            String result = future.get(2, TimeUnit.SECONDS);
            System.out.println("Result: " + result);
        } catch (TimeoutException e) {
            System.out.println("Task timed out");
            future.cancel(true);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
    
    /**
     * CompletableFuture avec retry.
     */
    public CompletableFuture<String> retryOperation(Supplier<String> operation, int maxRetries) {
        return CompletableFuture.supplyAsync(() -> {
            Exception lastException = null;
            
            for (int attempt = 0; attempt <= maxRetries; attempt++) {
                try {
                    return operation.get();
                } catch (Exception e) {
                    lastException = e;
                    if (attempt < maxRetries) {
                        try {
                            Thread.sleep(1000 * (1L << attempt)); // Backoff exponentiel
                        } catch (InterruptedException ie) {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException("Retry interrupted", ie);
                        }
                    }
                }
            }
            
            throw new RuntimeException("Operation failed after " + maxRetries + " retries", lastException);
        });
    }
    
    /**
     * Pipeline de traitement avec CompletableFuture.
     */
    public void demonstrateProcessingPipeline() {
        List<String> inputs = List.of("input1", "input2", "input3", "input4");
        
        List<CompletableFuture<String>> futures = inputs.stream()
            .map(input -> CompletableFuture
                .supplyAsync(() -> fetchData(input))
                .thenApply(this::processData)
                .thenApply(this::enrichData)
                .thenApply(this::formatData)
            )
            .toList();
        
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
            futures.toArray(new CompletableFuture[0])
        );
        
        allFutures.thenRun(() -> {
            List<String> results = futures.stream()
                .map(CompletableFuture::join)
                .toList();
            
            System.out.println("All processing completed:");
            results.forEach(System.out::println);
        }).join();
    }
    
    // Méthodes de simulation
    private String fetchData(String input) {
        try {
            Thread.sleep(500 + (int)(Math.random() * 1000));
            return "raw-" + input;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
    
    private String processData(String data) {
        try {
            Thread.sleep(200);
            return "processed-" + data;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
    
    private String enrichData(String data) {
        try {
            Thread.sleep(300);
            return "enriched-" + data;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
    
    private String formatData(String data) {
        return data.toUpperCase() + " - " + LocalDateTime.now();
    }
}
```

---

## Synchronisation et immutabilité

### Synchronisation moderne

```java
/**
 * Exemples de synchronisation moderne en Java.
 */
public class SynchronizationExamples {
    
    /**
     * Utilisation de synchronized moderne.
     */
    public void demonstrateSynchronized() {
        Counter counter = new Counter();
        
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Thread thread = Thread.ofVirtual().start(() -> {
                for (int j = 0; j < 1000; j++) {
                    counter.increment();
                }
            });
            threads.add(thread);
        }
        
        threads.forEach(thread -> {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        
        System.out.println("Final count: " + counter.getCount());
    }
    
    /**
     * Utilisation de ReentrantLock.
     */
    public void demonstrateReentrantLock() {
        CounterWithLock counter = new CounterWithLock();
        
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Thread thread = Thread.ofVirtual().start(() -> {
                for (int j = 0; j < 1000; j++) {
                    counter.increment();
                }
            });
            threads.add(thread);
        }
        
        threads.forEach(thread -> {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        
        System.out.println("Final count with lock: " + counter.getCount());
    }
    
    /**
     * Utilisation d'AtomicInteger.
     */
    public void demonstrateAtomicInteger() {
        AtomicInteger counter = new AtomicInteger(0);
        
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Thread thread = Thread.ofVirtual().start(() -> {
                for (int j = 0; j < 1000; j++) {
                    counter.incrementAndGet();
                }
            });
            threads.add(thread);
        }
        
        threads.forEach(thread -> {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        
        System.out.println("Final atomic count: " + counter.get());
    }
    
    /**
     * Utilisation de ConcurrentHashMap.
     */
    public void demonstrateConcurrentHashMap() {
        ConcurrentHashMap<String, AtomicInteger> map = new ConcurrentHashMap<>();
        
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            final int threadId = i;
            Thread thread = Thread.ofVirtual().start(() -> {
                for (int j = 0; j < 1000; j++) {
                    String key = "key" + (j % 5);
                    map.computeIfAbsent(key, k -> new AtomicInteger(0)).incrementAndGet();
                }
            });
            threads.add(thread);
        }
        
        threads.forEach(thread -> {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        
        System.out.println("ConcurrentHashMap contents:");
        map.forEach((key, value) -> System.out.println(key + ": " + value.get()));
    }
    
    /**
     * Utilisation de Semaphore.
     */
    public void demonstrateSemaphore() {
        Semaphore semaphore = new Semaphore(3); // Maximum 3 accès simultanés
        AtomicInteger activeCount = new AtomicInteger(0);
        
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            final int threadId = i;
            Thread thread = Thread.ofVirtual().start(() -> {
                try {
                    semaphore.acquire();
                    int currentActive = activeCount.incrementAndGet();
                    System.out.println("Thread " + threadId + " acquired permit. Active: " + currentActive);
                    
                    Thread.sleep(2000); // Simulation d'opération
                    
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    int currentActive = activeCount.decrementAndGet();
                    System.out.println("Thread " + threadId + " released permit. Active: " + currentActive);
                    semaphore.release();
                }
            });
            threads.add(thread);
        }
        
        threads.forEach(thread -> {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
    
    // Classes de support
    static class Counter {
        private int count = 0;
        
        public synchronized void increment() {
            count++;
        }
        
        public synchronized int getCount() {
            return count;
        }
    }
    
    static class CounterWithLock {
        private int count = 0;
        private final ReentrantLock lock = new ReentrantLock();
        
        public void increment() {
            lock.lock();
            try {
                count++;
            } finally {
                lock.unlock();
            }
        }
        
        public int getCount() {
            lock.lock();
            try {
                return count;
            } finally {
                lock.unlock();
            }
        }
    }
}
```

### Immutabilité et thread-safety

```java
/**
 * Exemples d'immutabilité et thread-safety.
 */
public class ImmutabilityExamples {
    
    /**
     * Classes immutables avec records.
     */
    public void demonstrateImmutableRecords() {
        // Record immuable par défaut
        record Point(int x, int y) {
            public Point {
                if (x < 0 || y < 0) {
                    throw new IllegalArgumentException("Coordinates must be non-negative");
                }
            }
            
            public double distanceFromOrigin() {
                return Math.sqrt(x * x + y * y);
            }
        }
        
        Point p1 = new Point(3, 4);
        Point p2 = new Point(0, 0);
        
        System.out.println("Distance from origin: " + p1.distanceFromOrigin());
        
        // Les records sont thread-safe par défaut
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Thread thread = Thread.ofVirtual().start(() -> {
                Point p = new Point(i, i);
                System.out.println("Thread " + Thread.currentThread().getName() + 
                                 " created point: " + p);
            });
            threads.add(thread);
        }
        
        threads.forEach(thread -> {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
    
    /**
     * Collections immutables.
     */
    public void demonstrateImmutableCollections() {
        // Collections immutables
        List<String> immutableList = List.of("Alice", "Bob", "Charlie");
        Set<String> immutableSet = Set.of("Alice", "Bob", "Charlie");
        Map<String, Integer> immutableMap = Map.of("Alice", 25, "Bob", 30, "Charlie", 35);
        
        // Tentative de modification (lèvera une exception)
        try {
            immutableList.add("David"); // UnsupportedOperationException
        } catch (UnsupportedOperationException e) {
            System.out.println("Cannot modify immutable list: " + e.getMessage());
        }
        
        // Création de nouvelles collections immutables
        List<String> newList = List.of("Alice", "Bob", "Charlie", "David");
        System.out.println("New immutable list: " + newList);
    }
    
    /**
     * Builder pattern pour des objets immutables complexes.
     */
    public void demonstrateImmutableBuilder() {
        ImmutableUser user = ImmutableUser.builder()
            .name("Alice")
            .email("alice@example.com")
            .age(25)
            .addHobby("Reading")
            .addHobby("Swimming")
            .build();
        
        System.out.println("Immutable user: " + user);
        
        // Tentative de modification
        try {
            user.getHobbies().add("Gaming"); // UnsupportedOperationException
        } catch (UnsupportedOperationException e) {
            System.out.println("Cannot modify immutable user: " + e.getMessage());
        }
    }
    
    /**
     * Thread-safe avec immutabilité.
     */
    public void demonstrateThreadSafeImmutability() {
        List<ImmutableUser> users = List.of(
            ImmutableUser.builder().name("Alice").email("alice@example.com").age(25).build(),
            ImmutableUser.builder().name("Bob").email("bob@example.com").age(30).build(),
            ImmutableUser.builder().name("Charlie").email("charlie@example.com").age(35).build()
        );
        
        // Partage sécurisé entre threads
        List<Thread> threads = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            Thread thread = Thread.ofVirtual().start(() -> {
                for (ImmutableUser user : users) {
                    System.out.println("Thread " + Thread.currentThread().getName() + 
                                     " processing: " + user.getName());
                    // Pas besoin de synchronisation car les objets sont immutables
                }
            });
            threads.add(thread);
        }
        
        threads.forEach(thread -> {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }
    
    // Classe immuable avec Builder
    static class ImmutableUser {
        private final String name;
        private final String email;
        private final int age;
        private final List<String> hobbies;
        
        private ImmutableUser(Builder builder) {
            this.name = builder.name;
            this.email = builder.email;
            this.age = builder.age;
            this.hobbies = List.copyOf(builder.hobbies); // Copie défensive
        }
        
        public String getName() { return name; }
        public String getEmail() { return email; }
        public int getAge() { return age; }
        public List<String> getHobbies() { return hobbies; }
        
        public static Builder builder() {
            return new Builder();
        }
        
        @Override
        public String toString() {
            return String.format("ImmutableUser{name='%s', email='%s', age=%d, hobbies=%s}", 
                               name, email, age, hobbies);
        }
        
        static class Builder {
            private String name;
            private String email;
            private int age;
            private List<String> hobbies = new ArrayList<>();
            
            public Builder name(String name) {
                this.name = name;
                return this;
            }
            
            public Builder email(String email) {
                this.email = email;
                return this;
            }
            
            public Builder age(int age) {
                this.age = age;
                return this;
            }
            
            public Builder addHobby(String hobby) {
                this.hobbies.add(hobby);
                return this;
            }
            
            public ImmutableUser build() {
                if (name == null || email == null) {
                    throw new IllegalStateException("Name and email are required");
                }
                return new ImmutableUser(this);
            }
        }
    }
}
```

---

## Simulateur de tâches concurrentes

### Système de simulation complet

```java
/**
 * Simulateur de tâches concurrentes utilisant les concepts modernes.
 */
public class ConcurrentTaskSimulator {
    
    private static final Logger logger = LoggerFactory.getLogger(ConcurrentTaskSimulator.class);
    
    /**
     * Simulation de tâches avec Virtual Threads.
     */
    public void simulateVirtualThreadTasks() {
        logger.info("Starting Virtual Thread simulation");
        
        List<Task> tasks = generateTasks(1000);
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            long startTime = System.currentTimeMillis();
            
            List<CompletableFuture<TaskResult>> futures = tasks.stream()
                .map(task -> CompletableFuture.supplyAsync(() -> executeTask(task), executor))
                .toList();
            
            CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
            );
            
            allFutures.join();
            
            long duration = System.currentTimeMillis() - startTime;
            
            List<TaskResult> results = futures.stream()
                .map(CompletableFuture::join)
                .toList();
            
            analyzeResults(results, duration, "Virtual Threads");
        }
    }
    
    /**
     * Simulation avec Structured Concurrency.
     */
    public void simulateStructuredConcurrency() {
        logger.info("Starting Structured Concurrency simulation");
        
        List<Task> tasks = generateTasks(100);
        
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            long startTime = System.currentTimeMillis();
            
            List<Future<TaskResult>> futures = tasks.stream()
                .map(task -> scope.fork(() -> executeTask(task)))
                .toList();
            
            scope.join();
            scope.throwIfFailed();
            
            long duration = System.currentTimeMillis() - startTime;
            
            List<TaskResult> results = futures.stream()
                .map(Future::resultNow)
                .toList();
            
            analyzeResults(results, duration, "Structured Concurrency");
        } catch (Exception e) {
            logger.error("Error in structured concurrency simulation", e);
        }
    }
    
    /**
     * Simulation avec gestion de ressources partagées.
     */
    public void simulateSharedResourceAccess() {
        logger.info("Starting Shared Resource simulation");
        
        SharedResource resource = new SharedResource();
        List<Task> tasks = generateTasks(500);
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            long startTime = System.currentTimeMillis();
            
            List<CompletableFuture<TaskResult>> futures = tasks.stream()
                .map(task -> CompletableFuture.supplyAsync(() -> 
                    executeTaskWithResource(task, resource), executor))
                .toList();
            
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
            
            long duration = System.currentTimeMillis() - startTime;
            
            List<TaskResult> results = futures.stream()
                .map(CompletableFuture::join)
                .toList();
            
            analyzeResults(results, duration, "Shared Resource");
            
            logger.info("Resource final state: {}", resource.getState());
        }
    }
    
    /**
     * Simulation avec patterns de résilience.
     */
    public void simulateResilientTasks() {
        logger.info("Starting Resilient Task simulation");
        
        List<Task> tasks = generateTasks(200);
        CircuitBreaker<TaskResult> circuitBreaker = new CircuitBreaker<>(5, 10000);
        
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            long startTime = System.currentTimeMillis();
            
            List<CompletableFuture<TaskResult>> futures = tasks.stream()
                .map(task -> CompletableFuture.supplyAsync(() -> {
                    try {
                        return circuitBreaker.execute(() -> executeTaskWithFailure(task));
                    } catch (Exception e) {
                        logger.warn("Task {} failed: {}", task.getId(), e.getMessage());
                        return new TaskResult(task.getId(), TaskStatus.FAILED, 
                                            "Circuit breaker open", 0);
                    }
                }, executor))
                .toList();
            
            CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
            
            long duration = System.currentTimeMillis() - startTime;
            
            List<TaskResult> results = futures.stream()
                .map(CompletableFuture::join)
                .toList();
            
            analyzeResults(results, duration, "Resilient Tasks");
        }
    }
    
    // Méthodes utilitaires
    private List<Task> generateTasks(int count) {
        return IntStream.range(0, count)
            .mapToObj(i -> new Task(
                "task-" + i,
                TaskType.values()[i % TaskType.values().length],
                (int) (Math.random() * 5000) + 1000, // Durée entre 1-6 secondes
                (int) (Math.random() * 100) + 1      // Priorité entre 1-100
            ))
            .toList();
    }
    
    private TaskResult executeTask(Task task) {
        try {
            logger.debug("Executing task: {}", task.getId());
            
            // Simulation de l'exécution
            Thread.sleep(task.getDuration());
            
            logger.debug("Task {} completed successfully", task.getId());
            return new TaskResult(task.getId(), TaskStatus.COMPLETED, 
                                "Task completed successfully", task.getDuration());
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Task {} was interrupted", task.getId());
            return new TaskResult(task.getId(), TaskStatus.INTERRUPTED, 
                                "Task was interrupted", 0);
        } catch (Exception e) {
            logger.error("Task {} failed with error", task.getId(), e);
            return new TaskResult(task.getId(), TaskStatus.FAILED, 
                                "Task failed: " + e.getMessage(), 0);
        }
    }
    
    private TaskResult executeTaskWithResource(Task task, SharedResource resource) {
        try {
            logger.debug("Executing task {} with resource access", task.getId());
            
            // Accès à la ressource partagée
            resource.access(task.getId());
            
            // Simulation de l'exécution
            Thread.sleep(task.getDuration());
            
            logger.debug("Task {} completed with resource", task.getId());
            return new TaskResult(task.getId(), TaskStatus.COMPLETED, 
                                "Task completed with resource", task.getDuration());
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new TaskResult(task.getId(), TaskStatus.INTERRUPTED, 
                                "Task was interrupted", 0);
        } catch (Exception e) {
            logger.error("Task {} failed with resource", task.getId(), e);
            return new TaskResult(task.getId(), TaskStatus.FAILED, 
                                "Task failed: " + e.getMessage(), 0);
        }
    }
    
    private TaskResult executeTaskWithFailure(Task task) {
        try {
            logger.debug("Executing task {} with potential failure", task.getId());
            
            // Simulation d'échec aléatoire
            if (Math.random() < 0.2) { // 20% de chance d'échec
                throw new RuntimeException("Simulated failure for task " + task.getId());
            }
            
            Thread.sleep(task.getDuration());
            
            return new TaskResult(task.getId(), TaskStatus.COMPLETED, 
                                "Task completed successfully", task.getDuration());
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new TaskResult(task.getId(), TaskStatus.INTERRUPTED, 
                                "Task was interrupted", 0);
        } catch (Exception e) {
            throw new RuntimeException("Task execution failed", e);
        }
    }
    
    private void analyzeResults(List<TaskResult> results, long duration, String simulationType) {
        logger.info("=== {} Analysis ===", simulationType);
        logger.info("Total tasks: {}", results.size());
        logger.info("Duration: {} ms", duration);
        
        Map<TaskStatus, Long> statusCounts = results.stream()
            .collect(Collectors.groupingBy(TaskResult::getStatus, Collectors.counting()));
        
        statusCounts.forEach((status, count) -> 
            logger.info("{}: {}", status, count));
        
        double successRate = (double) statusCounts.getOrDefault(TaskStatus.COMPLETED, 0L) / results.size() * 100;
        logger.info("Success rate: {:.2f}%", successRate);
        
        double throughput = (double) results.size() / duration * 1000; // tâches par seconde
        logger.info("Throughput: {:.2f} tasks/second", throughput);
        
        OptionalDouble avgDuration = results.stream()
            .filter(r -> r.getStatus() == TaskStatus.COMPLETED)
            .mapToLong(TaskResult::getDuration)
            .average();
        
        if (avgDuration.isPresent()) {
            logger.info("Average task duration: {:.2f} ms", avgDuration.getAsDouble());
        }
    }
    
    // Classes de support
    static class Task {
        private final String id;
        private final TaskType type;
        private final int duration;
        private final int priority;
        
        public Task(String id, TaskType type, int duration, int priority) {
            this.id = id;
            this.type = type;
            this.duration = duration;
            this.priority = priority;
        }
        
        public String getId() { return id; }
        public TaskType getType() { return type; }
        public int getDuration() { return duration; }
        public int getPriority() { return priority; }
    }
    
    static class TaskResult {
        private final String taskId;
        private final TaskStatus status;
        private final String message;
        private final long duration;
        
        public TaskResult(String taskId, TaskStatus status, String message, long duration) {
            this.taskId = taskId;
            this.status = status;
            this.message = message;
            this.duration = duration;
        }
        
        public String getTaskId() { return taskId; }
        public TaskStatus getStatus() { return status; }
        public String getMessage() { return message; }
        public long getDuration() { return duration; }
    }
    
    static class SharedResource {
        private final AtomicInteger accessCount = new AtomicInteger(0);
        private final AtomicInteger concurrentAccess = new AtomicInteger(0);
        private final Semaphore semaphore = new Semaphore(5); // Maximum 5 accès simultanés
        
        public void access(String taskId) throws InterruptedException {
            semaphore.acquire();
            try {
                int current = concurrentAccess.incrementAndGet();
                logger.debug("Task {} accessing resource. Concurrent: {}", taskId, current);
                
                // Simulation d'utilisation de la ressource
                Thread.sleep(100);
                
                accessCount.incrementAndGet();
                
            } finally {
                concurrentAccess.decrementAndGet();
                semaphore.release();
            }
        }
        
        public int getState() {
            return accessCount.get();
        }
    }
    
    enum TaskType {
        CPU_INTENSIVE, IO_INTENSIVE, MEMORY_INTENSIVE, NETWORK_INTENSIVE
    }
    
    enum TaskStatus {
        COMPLETED, FAILED, INTERRUPTED, TIMEOUT
    }
}
```

---

## Exercices pratiques

### Exercice 1 : Système de traitement de requêtes concurrentes

**Objectif :** Créer un système qui traite des milliers de requêtes simultanément.

**Instructions :**
1. Créez un système de traitement de requêtes HTTP simulées
2. Utilisez des Virtual Threads pour gérer la concurrence
3. Implémentez un système de priorités pour les requêtes
4. Ajoutez des métriques de performance (latence, throughput)
5. Testez avec différents volumes de requêtes (1000, 10000, 100000)
6. Comparez les performances avec des threads traditionnels

### Exercice 2 : Système de cache distribué

**Objectif :** Implémenter un système de cache thread-safe avec Virtual Threads.

**Instructions :**
1. Créez un cache distribué simulé avec plusieurs nœuds
2. Utilisez des Virtual Threads pour les opérations de cache
3. Implémentez la cohérence des données entre nœuds
4. Ajoutez des stratégies d'éviction (LRU, TTL)
5. Testez la concurrence avec des lectures/écritures simultanées
6. Mesurez les performances et la cohérence des données

### Exercice 3 : Système de traitement de données en temps réel

**Objectif :** Créer un pipeline de traitement de données avec Structured Concurrency.

**Instructions :**
1. Créez un pipeline qui traite des flux de données en temps réel
2. Utilisez Structured Concurrency pour coordonner les tâches
3. Implémentez des patterns de retry et circuit breaker
4. Ajoutez des mécanismes de backpressure
5. Testez la résilience avec des simulations d'erreurs
6. Mesurez les performances sous différentes charges

---

## Quiz de validation

### Question 1
Quel est le principal avantage des Virtual Threads ?

**A)** Ils sont plus rapides que les threads traditionnels
**B)** Ils consomment moins de mémoire et permettent de créer des millions de threads
**C)** Ils sont plus faciles à programmer
**D)** Ils évitent complètement les deadlocks

### Question 2
Qu'est-ce que la Structured Concurrency ?

**A)** Une façon d'organiser le code concurrent
**B)** Un mécanisme de contrôle du lifecycle des tâches concurrentes
**C)** Un type de thread spécial
**D)** Une bibliothèque externe

### Question 3
Quand utiliser CompletableFuture vs Virtual Threads ?

**A)** CompletableFuture pour les opérations asynchrones, Virtual Threads pour la concurrence
**B)** Virtual Threads sont toujours meilleurs
**C)** CompletableFuture est obsolète
**D)** Aucune différence

### Question 4
Quelle est la meilleure pratique pour éviter les deadlocks ?

**A)** Utiliser des Virtual Threads
**B)** Éviter la synchronisation
**C)** Utiliser des objets immutables et éviter les verrous imbriqués
**D)** Utiliser des threads locaux

---

## Résumé du chapitre

### Points clés à retenir

1. **Virtual Threads** : Révolutionnent la concurrence en permettant des millions de threads légers
2. **Structured Concurrency** : Contrôle le lifecycle des tâches concurrentes de manière organisée
3. **ExecutorService moderne** : Utilisez des Virtual Threads pour les tâches I/O intensives
4. **CompletableFuture** : Puissant pour les opérations asynchrones et leur combinaison
5. **Immutabilité** : Clé pour éviter les problèmes de synchronisation

### Bonnes pratiques établies

- Utilisez des Virtual Threads pour les tâches I/O intensives
- Préférez l'immutabilité à la synchronisation complexe
- Utilisez Structured Concurrency pour coordonner des tâches liées
- Évitez les verrous imbriqués pour prévenir les deadlocks
- Mesurez toujours les performances de vos solutions concurrentes

### Prochaines étapes

Dans le chapitre suivant, nous explorerons :
- Les entrées/sorties et la gestion des fichiers
- NIO.2 et l'API Files moderne
- La sérialisation et le traitement JSON
- Un projet pratique : parser de fichiers et génération de logs

### Ressources complémentaires

- [Oracle Virtual Threads](https://docs.oracle.com/en/java/javase/21/core/virtual-threads.html)
- [Structured Concurrency JEP](https://openjdk.org/jeps/428)
- [Java Concurrency in Practice](https://jcip.net/)
- [Project Loom Documentation](https://openjdk.org/projects/loom/)

---

**🎯 Défi personnel :** Créez un système de traitement de requêtes qui gère 100,000 requêtes simultanées en utilisant des Virtual Threads. Comparez les performances avec une implémentation traditionnelle et mesurez l'utilisation mémoire.

**📝 Journal d'apprentissage :** Notez les différences de performance que vous avez observées entre les Virtual Threads et les threads traditionnels. Dans quels cas préféreriez-vous utiliser chaque approche ?
