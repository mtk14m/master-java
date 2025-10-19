# Chapitre 8 : Entrées/Sorties et gestion des fichiers

## 🎯 Objectifs d'apprentissage

À la fin de ce chapitre, vous serez capable de :
- Maîtriser NIO.2 et l'API Files moderne
- Utiliser efficacement les Streams IO
- Traiter la sérialisation et la désérialisation
- Manipuler JSON avec Jackson
- Créer des systèmes de logging et de parsing de fichiers robustes

## 📚 Table des matières

1. [NIO.2 et API Files moderne](#nio2-et-api-files-moderne)
2. [Streams IO et gestion des fichiers](#streams-io-et-gestion-des-fichiers)
3. [Sérialisation et désérialisation](#sérialisation-et-désérialisation)
4. [Traitement JSON avec Jackson](#traitement-json-avec-jackson)
5. [Parser de fichiers et génération de logs](#parser-de-fichiers-et-génération-de-logs)
6. [Exercices pratiques](#exercices-pratiques)
7. [Quiz de validation](#quiz-de-validation)
8. [Résumé du chapitre](#résumé-du-chapitre)

---

## NIO.2 et API Files moderne

### 🔍 Explication théorique : Pourquoi NIO.2 ?

**NIO.2** (New I/O 2) améliore l'API I/O traditionnelle de Java :

**Avant** : `File` class avec limitations, API verbeuse
**Avec NIO.2** : `Path` interface, opérations atomiques, meilleures performances

**Avantages** : API plus moderne, opérations atomiques, gestion des attributs étendus, meilleure gestion des erreurs

### API Files moderne

```java
/**
 * Exemples d'utilisation de l'API Files moderne (NIO.2).
 */
public class ModernFilesAPI {
    
    /**
     * Opérations de base avec l'API Files.
     */
    public void demonstrateBasicFileOperations() {
        try {
            // Création de répertoires
            Path dataDir = Path.of("data");
            Path logsDir = Path.of("logs");
            
            Files.createDirectories(dataDir);
            Files.createDirectories(logsDir);
            
            // Création de fichiers
            Path configFile = dataDir.resolve("config.properties");
            Files.writeString(configFile, "app.name=MyApp\napp.version=1.0\n");
            
            // Lecture de fichiers
            String content = Files.readString(configFile);
            System.out.println("Config content: " + content);
            
            // Lecture ligne par ligne
            List<String> lines = Files.readAllLines(configFile);
            lines.forEach(System.out::println);
            
            // Copie de fichiers
            Path backupFile = dataDir.resolve("config.backup");
            Files.copy(configFile, backupFile, StandardCopyOption.REPLACE_EXISTING);
            
            // Déplacement de fichiers
            Path movedFile = logsDir.resolve("config.log");
            Files.move(backupFile, movedFile, StandardCopyOption.REPLACE_EXISTING);
            
            // Suppression de fichiers
            Files.deleteIfExists(movedFile);
            
        } catch (IOException e) {
            System.err.println("Error in file operations: " + e.getMessage());
        }
    }
    
    /**
     * Utilisation des Streams avec Files.
     */
    public void demonstrateFileStreams() {
        try {
            Path dataDir = Path.of("data");
            Files.createDirectories(dataDir);
            
            // Créer des fichiers de test
            for (int i = 1; i <= 5; i++) {
                Path file = dataDir.resolve("file" + i + ".txt");
                Files.writeString(file, "Content of file " + i + "\nLine 2\nLine 3");
            }
            
            // Lister les fichiers avec un Stream
            List<Path> files = Files.list(dataDir)
                .filter(Files::isRegularFile)
                .filter(path -> path.toString().endsWith(".txt"))
                .sorted()
                .toList();
            
            System.out.println("Found files: " + files.size());
            
            // Lire le contenu de tous les fichiers
            Map<Path, List<String>> fileContents = files.stream()
                .collect(Collectors.toMap(
                    path -> path,
                    path -> {
                        try {
                            return Files.readAllLines(path);
                        } catch (IOException e) {
                            return List.of("Error reading file: " + e.getMessage());
                        }
                    }
                ));
            
            fileContents.forEach((path, content) -> {
                System.out.println("File: " + path.getFileName());
                content.forEach(line -> System.out.println("  " + line));
            });
            
            // Recherche de fichiers avec Files.find
            List<Path> largeFiles = Files.find(dataDir, Integer.MAX_VALUE, 
                (path, attrs) -> attrs.size() > 50)
                .toList();
            
            System.out.println("Large files: " + largeFiles.size());
            
        } catch (IOException e) {
            System.err.println("Error in file streams: " + e.getMessage());
        }
    }
    
    /**
     * Gestion des attributs de fichiers.
     */
    public void demonstrateFileAttributes() {
        try {
            Path file = Path.of("data", "test.txt");
            Files.createDirectories(file.getParent());
            Files.writeString(file, "Test content");
            
            // Attributs de base
            BasicFileAttributes attrs = Files.readAttributes(file, BasicFileAttributes.class);
            
            System.out.println("File: " + file.getFileName());
            System.out.println("Size: " + attrs.size() + " bytes");
            System.out.println("Created: " + attrs.creationTime());
            System.out.println("Modified: " + attrs.lastModifiedTime());
            System.out.println("Accessed: " + attrs.lastAccessTime());
            System.out.println("Is directory: " + attrs.isDirectory());
            System.out.println("Is regular file: " + attrs.isRegularFile());
            System.out.println("Is symbolic link: " + attrs.isSymbolicLink());
            
            // Modification des attributs
            FileTime newTime = FileTime.from(Instant.now().minus(Duration.ofDays(1)));
            Files.setLastModifiedTime(file, newTime);
            
            // Vérification du changement
            BasicFileAttributes newAttrs = Files.readAttributes(file, BasicFileAttributes.class);
            System.out.println("New modified time: " + newAttrs.lastModifiedTime());
            
        } catch (IOException e) {
            System.err.println("Error with file attributes: " + e.getMessage());
        }
    }
    
    /**
     * Surveillance de fichiers avec WatchService.
     */
    public void demonstrateFileWatching() {
        try {
            Path watchDir = Path.of("watch");
            Files.createDirectories(watchDir);
            
            WatchService watchService = FileSystems.getDefault().newWatchService();
            
            // Enregistrer le répertoire pour surveillance
            WatchKey watchKey = watchDir.register(watchService,
                StandardWatchEventKinds.ENTRY_CREATE,
                StandardWatchEventKinds.ENTRY_MODIFY,
                StandardWatchEventKinds.ENTRY_DELETE);
            
            System.out.println("Watching directory: " + watchDir);
            
            // Créer un thread pour surveiller les événements
            Thread watcherThread = Thread.ofVirtual().start(() -> {
                try {
                    while (true) {
                        WatchKey key = watchService.take();
                        
                        for (WatchEvent<?> event : key.pollEvents()) {
                            WatchEvent.Kind<?> kind = event.kind();
                            Path context = (Path) event.context();
                            
                            System.out.println("Event: " + kind + " on " + context);
                        }
                        
                        boolean valid = key.reset();
                        if (!valid) {
                            break;
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            
            // Simuler des changements de fichiers
            Thread.sleep(1000);
            Files.writeString(watchDir.resolve("test1.txt"), "Content 1");
            
            Thread.sleep(1000);
            Files.writeString(watchDir.resolve("test2.txt"), "Content 2");
            
            Thread.sleep(1000);
            Files.deleteIfExists(watchDir.resolve("test1.txt"));
            
            Thread.sleep(2000);
            watcherThread.interrupt();
            watchService.close();
            
        } catch (IOException | InterruptedException e) {
            System.err.println("Error in file watching: " + e.getMessage());
        }
    }
}
```

### Gestion des chemins et répertoires

```java
/**
 * Exemples de gestion des chemins et répertoires.
 */
public class PathAndDirectoryExamples {
    
    /**
     * Manipulation des chemins.
     */
    public void demonstratePathManipulation() {
        // Création de chemins
        Path absolutePath = Path.of("/home/user/documents");
        Path relativePath = Path.of("data", "files", "document.txt");
        Path currentDir = Path.of(".");
        
        System.out.println("Absolute path: " + absolutePath);
        System.out.println("Relative path: " + relativePath);
        System.out.println("Current directory: " + currentDir.toAbsolutePath());
        
        // Normalisation des chemins
        Path normalizedPath = Path.of("data/../data/files/./document.txt").normalize();
        System.out.println("Normalized path: " + normalizedPath);
        
        // Résolution de chemins
        Path resolvedPath = Path.of("base").resolve("sub").resolve("file.txt");
        System.out.println("Resolved path: " + resolvedPath);
        
        // Relativisation
        Path base = Path.of("/home/user");
        Path target = Path.of("/home/user/documents/file.txt");
        Path relative = base.relativize(target);
        System.out.println("Relative path: " + relative);
        
        // Composants du chemin
        Path complexPath = Path.of("/home/user/documents/file.txt");
        System.out.println("Root: " + complexPath.getRoot());
        System.out.println("Parent: " + complexPath.getParent());
        System.out.println("FileName: " + complexPath.getFileName());
        System.out.println("Name count: " + complexPath.getNameCount());
        
        for (int i = 0; i < complexPath.getNameCount(); i++) {
            System.out.println("Name[" + i + "]: " + complexPath.getName(i));
        }
    }
    
    /**
     * Traversal de répertoires.
     */
    public void demonstrateDirectoryTraversal() {
        try {
            Path rootDir = Path.of("test-structure");
            createTestStructure(rootDir);
            
            // Parcours en profondeur avec Files.walk
            System.out.println("=== Files.walk (depth-first) ===");
            Files.walk(rootDir)
                .forEach(path -> {
                    try {
                        String indent = "  ".repeat(path.getNameCount() - rootDir.getNameCount());
                        if (Files.isDirectory(path)) {
                            System.out.println(indent + "[DIR] " + path.getFileName());
                        } else {
                            System.out.println(indent + "[FILE] " + path.getFileName() + 
                                             " (" + Files.size(path) + " bytes)");
                        }
                    } catch (IOException e) {
                        System.err.println("Error processing " + path + ": " + e.getMessage());
                    }
                });
            
            // Parcours en largeur avec Files.walk et tri
            System.out.println("\n=== Files.walk (breadth-first) ===");
            Files.walk(rootDir)
                .sorted(Comparator.comparing(path -> path.getNameCount()))
                .forEach(path -> {
                    try {
                        String indent = "  ".repeat(path.getNameCount() - rootDir.getNameCount());
                        if (Files.isDirectory(path)) {
                            System.out.println(indent + "[DIR] " + path.getFileName());
                        } else {
                            System.out.println(indent + "[FILE] " + path.getFileName());
                        }
                    } catch (IOException e) {
                        System.err.println("Error processing " + path + ": " + e.getMessage());
                    }
                });
            
            // Recherche de fichiers avec critères
            System.out.println("\n=== File search ===");
            List<Path> javaFiles = Files.find(rootDir, Integer.MAX_VALUE,
                (path, attrs) -> path.toString().endsWith(".java"))
                .toList();
            
            System.out.println("Java files found: " + javaFiles.size());
            javaFiles.forEach(path -> System.out.println("  " + path));
            
            // Nettoyage
            deleteDirectory(rootDir);
            
        } catch (IOException e) {
            System.err.println("Error in directory traversal: " + e.getMessage());
        }
    }
    
    /**
     * Gestion des répertoires temporaires.
     */
    public void demonstrateTemporaryDirectories() {
        try {
            // Création d'un répertoire temporaire
            Path tempDir = Files.createTempDirectory("java-course-");
            System.out.println("Temporary directory: " + tempDir);
            
            // Création de fichiers temporaires
            Path tempFile1 = Files.createTempFile(tempDir, "temp-", ".txt");
            Path tempFile2 = Files.createTempFile(tempDir, "temp-", ".log");
            
            Files.writeString(tempFile1, "Temporary file content 1");
            Files.writeString(tempFile2, "Temporary file content 2");
            
            System.out.println("Created temporary files:");
            Files.list(tempDir).forEach(path -> System.out.println("  " + path.getFileName()));
            
            // Utilisation avec try-with-resources pour nettoyage automatique
            try (var tempDirResource = new TempDirectoryResource()) {
                Path autoTempDir = tempDirResource.getPath();
                Path autoTempFile = Files.createTempFile(autoTempDir, "auto-", ".txt");
                Files.writeString(autoTempFile, "Auto-cleanup file");
                
                System.out.println("Auto-cleanup directory: " + autoTempDir);
                System.out.println("Auto-cleanup file: " + autoTempFile.getFileName());
                
                // Le répertoire sera automatiquement supprimé à la fin du try-with-resources
            }
            
            // Nettoyage manuel
            Files.deleteIfExists(tempFile1);
            Files.deleteIfExists(tempFile2);
            Files.deleteIfExists(tempDir);
            
        } catch (IOException e) {
            System.err.println("Error with temporary directories: " + e.getMessage());
        }
    }
    
    private void createTestStructure(Path rootDir) throws IOException {
        Files.createDirectories(rootDir);
        
        // Créer des sous-répertoires
        Path srcDir = rootDir.resolve("src");
        Path testDir = rootDir.resolve("test");
        Path docsDir = rootDir.resolve("docs");
        
        Files.createDirectories(srcDir);
        Files.createDirectories(testDir);
        Files.createDirectories(docsDir);
        
        // Créer des fichiers
        Files.writeString(srcDir.resolve("Main.java"), "public class Main { }");
        Files.writeString(srcDir.resolve("Utils.java"), "public class Utils { }");
        Files.writeString(testDir.resolve("MainTest.java"), "public class MainTest { }");
        Files.writeString(docsDir.resolve("README.md"), "# Project Documentation");
        Files.writeString(rootDir.resolve("pom.xml"), "<project>...</project>");
    }
    
    private void deleteDirectory(Path dir) throws IOException {
        Files.walk(dir)
            .sorted(Comparator.reverseOrder())
            .forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    System.err.println("Error deleting " + path + ": " + e.getMessage());
                }
            });
    }
    
    // Classe pour le nettoyage automatique des répertoires temporaires
    static class TempDirectoryResource implements AutoCloseable {
        private final Path tempDir;
        
        public TempDirectoryResource() throws IOException {
            this.tempDir = Files.createTempDirectory("auto-cleanup-");
        }
        
        public Path getPath() {
            return tempDir;
        }
        
        @Override
        public void close() throws IOException {
            deleteDirectory(tempDir);
        }
    }
}
```

---

## Streams IO et gestion des fichiers

### Streams IO modernes

```java
/**
 * Exemples d'utilisation des Streams IO modernes.
 */
public class ModernIOStreams {
    
    /**
     * Lecture efficace de gros fichiers.
     */
    public void demonstrateEfficientFileReading() {
        try {
            Path largeFile = Path.of("large-data.txt");
            createLargeFile(largeFile, 1_000_000); // 1 million de lignes
            
            System.out.println("=== Reading with Files.lines() ===");
            long startTime = System.currentTimeMillis();
            
            // Lecture avec Stream (lazy loading)
            long lineCount = Files.lines(largeFile)
                .count();
            
            long duration = System.currentTimeMillis() - startTime;
            System.out.println("Lines: " + lineCount + ", Duration: " + duration + "ms");
            
            // Lecture avec traitement
            startTime = System.currentTimeMillis();
            
            Map<String, Long> wordCount = Files.lines(largeFile)
                .flatMap(line -> Arrays.stream(line.split("\\s+")))
                .filter(word -> !word.isEmpty())
                .collect(Collectors.groupingBy(
                    String::toLowerCase,
                    Collectors.counting()
                ));
            
            duration = System.currentTimeMillis() - startTime;
            System.out.println("Word processing completed in: " + duration + "ms");
            System.out.println("Unique words: " + wordCount.size());
            
            // Lecture avec BufferedReader pour plus de contrôle
            startTime = System.currentTimeMillis();
            
            try (BufferedReader reader = Files.newBufferedReader(largeFile)) {
                String line;
                int processedLines = 0;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("special")) {
                        processedLines++;
                    }
                }
                System.out.println("Special lines found: " + processedLines);
            }
            
            duration = System.currentTimeMillis() - startTime;
            System.out.println("BufferedReader processing: " + duration + "ms");
            
            // Nettoyage
            Files.deleteIfExists(largeFile);
            
        } catch (IOException e) {
            System.err.println("Error in file reading: " + e.getMessage());
        }
    }
    
    /**
     * Écriture efficace de fichiers.
     */
    public void demonstrateEfficientFileWriting() {
        try {
            Path outputFile = Path.of("output.txt");
            
            // Écriture avec Files.writeString (simple)
            String content = "Line 1\nLine 2\nLine 3\n";
            Files.writeString(outputFile, content);
            
            // Écriture avec Files.write (bytes)
            byte[] data = "Binary data content".getBytes(StandardCharsets.UTF_8);
            Files.write(outputFile, data);
            
            // Écriture avec BufferedWriter (pour gros volumes)
            try (BufferedWriter writer = Files.newBufferedWriter(outputFile)) {
                for (int i = 0; i < 1000; i++) {
                    writer.write("Line " + i + "\n");
                }
            }
            
            // Écriture avec Stream
            List<String> lines = IntStream.range(0, 1000)
                .mapToObj(i -> "Stream line " + i)
                .toList();
            
            Files.write(outputFile, lines, StandardCharsets.UTF_8);
            
            System.out.println("File written: " + outputFile);
            System.out.println("File size: " + Files.size(outputFile) + " bytes");
            
            // Nettoyage
            Files.deleteIfExists(outputFile);
            
        } catch (IOException e) {
            System.err.println("Error in file writing: " + e.getMessage());
        }
    }
    
    /**
     * Copie de fichiers avec Stream.
     */
    public void demonstrateFileCopying() {
        try {
            Path sourceDir = Path.of("source");
            Path targetDir = Path.of("target");
            
            Files.createDirectories(sourceDir);
            Files.createDirectories(targetDir);
            
            // Créer des fichiers source
            for (int i = 1; i <= 5; i++) {
                Path sourceFile = sourceDir.resolve("file" + i + ".txt");
                Files.writeString(sourceFile, "Content of file " + i);
            }
            
            // Copie simple
            Path sourceFile = sourceDir.resolve("file1.txt");
            Path targetFile = targetDir.resolve("file1-copy.txt");
            Files.copy(sourceFile, targetFile);
            
            // Copie en masse avec Stream
            Files.list(sourceDir)
                .filter(Files::isRegularFile)
                .forEach(source -> {
                    try {
                        Path target = targetDir.resolve(source.getFileName());
                        Files.copy(source, target, StandardCopyOption.REPLACE_EXISTING);
                        System.out.println("Copied: " + source.getFileName());
                    } catch (IOException e) {
                        System.err.println("Error copying " + source + ": " + e.getMessage());
                    }
                });
            
            // Vérification
            long sourceCount = Files.list(sourceDir).count();
            long targetCount = Files.list(targetDir).count();
            System.out.println("Source files: " + sourceCount);
            System.out.println("Target files: " + targetCount);
            
            // Nettoyage
            deleteDirectory(sourceDir);
            deleteDirectory(targetDir);
            
        } catch (IOException e) {
            System.err.println("Error in file copying: " + e.getMessage());
        }
    }
    
    /**
     * Traitement de fichiers en parallèle.
     */
    public void demonstrateParallelFileProcessing() {
        try {
            Path dataDir = Path.of("parallel-data");
            Files.createDirectories(dataDir);
            
            // Créer des fichiers de données
            for (int i = 1; i <= 10; i++) {
                Path file = dataDir.resolve("data" + i + ".txt");
                List<String> lines = IntStream.range(0, 1000)
                    .mapToObj(j -> "File " + i + ", Line " + j + ", Data " + (i * j))
                    .toList();
                Files.write(file, lines);
            }
            
            // Traitement séquentiel
            long startTime = System.currentTimeMillis();
            
            List<String> sequentialResults = Files.list(dataDir)
                .filter(Files::isRegularFile)
                .map(this::processFile)
                .flatMap(List::stream)
                .toList();
            
            long sequentialTime = System.currentTimeMillis() - startTime;
            System.out.println("Sequential processing: " + sequentialTime + "ms");
            System.out.println("Sequential results: " + sequentialResults.size());
            
            // Traitement parallèle
            startTime = System.currentTimeMillis();
            
            List<String> parallelResults = Files.list(dataDir)
                .filter(Files::isRegularFile)
                .parallel()
                .map(this::processFile)
                .flatMap(List::stream)
                .toList();
            
            long parallelTime = System.currentTimeMillis() - startTime;
            System.out.println("Parallel processing: " + parallelTime + "ms");
            System.out.println("Parallel results: " + parallelResults.size());
            
            // Nettoyage
            deleteDirectory(dataDir);
            
        } catch (IOException e) {
            System.err.println("Error in parallel processing: " + e.getMessage());
        }
    }
    
    private void createLargeFile(Path file, int lineCount) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file)) {
            for (int i = 0; i < lineCount; i++) {
                writer.write("Line " + i + " with some random words and data\n");
            }
        }
    }
    
    private List<String> processFile(Path file) {
        try {
            return Files.lines(file)
                .filter(line -> line.contains("even"))
                .map(line -> "Processed: " + line)
                .toList();
        } catch (IOException e) {
            System.err.println("Error processing " + file + ": " + e.getMessage());
            return List.of();
        }
    }
    
    private void deleteDirectory(Path dir) throws IOException {
        Files.walk(dir)
            .sorted(Comparator.reverseOrder())
            .forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    System.err.println("Error deleting " + path + ": " + e.getMessage());
                }
            });
    }
}
```

---

## Sérialisation et désérialisation

### Sérialisation Java native

```java
/**
 * Exemples de sérialisation et désérialisation.
 */
public class SerializationExamples {
    
    /**
     * Sérialisation avec Serializable.
     */
    public void demonstrateJavaSerialization() {
        try {
            // Création d'objets à sérialiser
            User user = new User("Alice", 25, "alice@example.com");
            List<User> users = List.of(
                new User("Alice", 25, "alice@example.com"),
                new User("Bob", 30, "bob@example.com"),
                new User("Charlie", 35, "charlie@example.com")
            );
            
            // Sérialisation d'un objet
            Path userFile = Path.of("user.ser");
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(userFile))) {
                oos.writeObject(user);
            }
            
            // Désérialisation
            try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(userFile))) {
                User deserializedUser = (User) ois.readObject();
                System.out.println("Deserialized user: " + deserializedUser);
            }
            
            // Sérialisation d'une collection
            Path usersFile = Path.of("users.ser");
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(usersFile))) {
                oos.writeObject(users);
            }
            
            // Désérialisation de la collection
            try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(usersFile))) {
                @SuppressWarnings("unchecked")
                List<User> deserializedUsers = (List<User>) ois.readObject();
                System.out.println("Deserialized users: " + deserializedUsers.size());
                deserializedUsers.forEach(System.out::println);
            }
            
            // Nettoyage
            Files.deleteIfExists(userFile);
            Files.deleteIfExists(usersFile);
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error in serialization: " + e.getMessage());
        }
    }
    
    /**
     * Sérialisation personnalisée avec Externalizable.
     */
    public void demonstrateExternalizable() {
        try {
            CustomUser user = new CustomUser("Alice", 25, "alice@example.com");
            
            // Sérialisation
            Path file = Path.of("custom-user.ser");
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(file))) {
                oos.writeObject(user);
            }
            
            // Désérialisation
            try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(file))) {
                CustomUser deserializedUser = (CustomUser) ois.readObject();
                System.out.println("Custom deserialized user: " + deserializedUser);
            }
            
            // Nettoyage
            Files.deleteIfExists(file);
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error in externalizable: " + e.getMessage());
        }
    }
    
    /**
     * Sérialisation avec gestion de version.
     */
    public void demonstrateVersionedSerialization() {
        try {
            VersionedUser user = new VersionedUser("Alice", 25, "alice@example.com");
            
            // Sérialisation
            Path file = Path.of("versioned-user.ser");
            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(file))) {
                oos.writeObject(user);
            }
            
            // Désérialisation
            try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(file))) {
                VersionedUser deserializedUser = (VersionedUser) ois.readObject();
                System.out.println("Versioned deserialized user: " + deserializedUser);
            }
            
            // Nettoyage
            Files.deleteIfExists(file);
            
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error in versioned serialization: " + e.getMessage());
        }
    }
    
    // Classes de support
    static class User implements Serializable {
        private static final long serialVersionUID = 1L;
        
        private String name;
        private int age;
        private String email;
        
        public User(String name, int age, String email) {
            this.name = name;
            this.age = age;
            this.email = email;
        }
        
        @Override
        public String toString() {
            return String.format("User{name='%s', age=%d, email='%s'}", name, age, email);
        }
    }
    
    static class CustomUser implements Externalizable {
        private String name;
        private int age;
        private String email;
        
        public CustomUser() {
            // Constructeur par défaut requis pour Externalizable
        }
        
        public CustomUser(String name, int age, String email) {
            this.name = name;
            this.age = age;
            this.email = email;
        }
        
        @Override
        public void writeExternal(ObjectOutput out) throws IOException {
            out.writeUTF(name);
            out.writeInt(age);
            out.writeUTF(email);
        }
        
        @Override
        public void readExternal(ObjectInput in) throws IOException, ClassNotFoundException {
            name = in.readUTF();
            age = in.readInt();
            email = in.readUTF();
        }
        
        @Override
        public String toString() {
            return String.format("CustomUser{name='%s', age=%d, email='%s'}", name, age, email);
        }
    }
    
    static class VersionedUser implements Serializable {
        private static final long serialVersionUID = 2L; // Version 2
        
        private String name;
        private int age;
        private String email;
        private String department; // Nouveau champ ajouté dans la version 2
        
        public VersionedUser(String name, int age, String email) {
            this.name = name;
            this.age = age;
            this.email = email;
            this.department = "Default"; // Valeur par défaut
        }
        
        @Override
        public String toString() {
            return String.format("VersionedUser{name='%s', age=%d, email='%s', department='%s'}", 
                               name, age, email, department);
        }
    }
}
```

---

## Traitement JSON avec Jackson

### 🔍 Explication théorique : Pourquoi Jackson ?

**Jackson** est la bibliothèque de référence pour le traitement JSON en Java :

**Fonctionnalités** : Sérialisation/désérialisation, streaming, annotations
**Performance** : Très rapide, optimisé pour les gros volumes
**Flexibilité** : Support des types complexes, customisation avancée

### Jackson moderne

```java
/**
 * Exemples d'utilisation de Jackson pour le traitement JSON.
 */
public class JacksonExamples {
    
    private final ObjectMapper objectMapper;
    
    public JacksonExamples() {
        this.objectMapper = new ObjectMapper();
        // Configuration moderne de Jackson
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }
    
    /**
     * Sérialisation et désérialisation de base.
     */
    public void demonstrateBasicJsonProcessing() {
        try {
            // Création d'objets
            Person person = new Person("Alice", 25, "alice@example.com", 
                LocalDate.of(1998, 5, 15));
            
            List<Person> people = List.of(
                new Person("Alice", 25, "alice@example.com", LocalDate.of(1998, 5, 15)),
                new Person("Bob", 30, "bob@example.com", LocalDate.of(1993, 8, 20)),
                new Person("Charlie", 35, "charlie@example.com", LocalDate.of(1988, 12, 10))
            );
            
            // Sérialisation en JSON
            String personJson = objectMapper.writeValueAsString(person);
            System.out.println("Person JSON: " + personJson);
            
            // Désérialisation depuis JSON
            Person deserializedPerson = objectMapper.readValue(personJson, Person.class);
            System.out.println("Deserialized person: " + deserializedPerson);
            
            // Sérialisation de collection
            String peopleJson = objectMapper.writeValueAsString(people);
            System.out.println("People JSON: " + peopleJson);
            
            // Désérialisation de collection
            List<Person> deserializedPeople = objectMapper.readValue(peopleJson, 
                objectMapper.getTypeFactory().constructCollectionType(List.class, Person.class));
            System.out.println("Deserialized people: " + deserializedPeople.size());
            
        } catch (JsonProcessingException e) {
            System.err.println("Error in JSON processing: " + e.getMessage());
        }
    }
    
    /**
     * Traitement de fichiers JSON.
     */
    public void demonstrateJsonFileProcessing() {
        try {
            Path jsonFile = Path.of("people.json");
            
            // Création de données
            List<Person> people = List.of(
                new Person("Alice", 25, "alice@example.com", LocalDate.of(1998, 5, 15)),
                new Person("Bob", 30, "bob@example.com", LocalDate.of(1993, 8, 20)),
                new Person("Charlie", 35, "charlie@example.com", LocalDate.of(1988, 12, 10))
            );
            
            // Écriture dans un fichier JSON
            objectMapper.writerWithDefaultPrettyPrinter()
                .writeValue(jsonFile.toFile(), people);
            
            System.out.println("JSON file written: " + jsonFile);
            
            // Lecture depuis un fichier JSON
            List<Person> readPeople = objectMapper.readValue(jsonFile.toFile(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, Person.class));
            
            System.out.println("Read people from file: " + readPeople.size());
            readPeople.forEach(System.out::println);
            
            // Traitement avec Stream
            try (BufferedReader reader = Files.newBufferedReader(jsonFile)) {
                JsonNode rootNode = objectMapper.readTree(reader);
                
                if (rootNode.isArray()) {
                    rootNode.forEach(node -> {
                        String name = node.get("name").asText();
                        int age = node.get("age").asInt();
                        System.out.println("Stream processing: " + name + " (" + age + ")");
                    });
                }
            }
            
            // Nettoyage
            Files.deleteIfExists(jsonFile);
            
        } catch (IOException e) {
            System.err.println("Error in JSON file processing: " + e.getMessage());
        }
    }
    
    /**
     * Traitement JSON avec annotations.
     */
    public void demonstrateJsonAnnotations() {
        try {
            // Création d'objets avec annotations
            AnnotatedUser user = new AnnotatedUser("Alice", 25, "alice@example.com");
            
            // Sérialisation avec annotations
            String json = objectMapper.writeValueAsString(user);
            System.out.println("Annotated JSON: " + json);
            
            // Désérialisation avec annotations
            AnnotatedUser deserializedUser = objectMapper.readValue(json, AnnotatedUser.class);
            System.out.println("Deserialized annotated user: " + deserializedUser);
            
        } catch (JsonProcessingException e) {
            System.err.println("Error in annotated JSON processing: " + e.getMessage());
        }
    }
    
    /**
     * Traitement JSON avec des types complexes.
     */
    public void demonstrateComplexJsonProcessing() {
        try {
            // Création d'objets complexes
            Company company = new Company("TechCorp", "123 Tech Street");
            
            Employee employee1 = new Employee("Alice", "Developer", 75000, 
                LocalDate.of(2020, 1, 15));
            Employee employee2 = new Employee("Bob", "Manager", 90000, 
                LocalDate.of(2018, 6, 1));
            
            company.addEmployee(employee1);
            company.addEmployee(employee2);
            
            // Sérialisation
            String companyJson = objectMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(company);
            System.out.println("Company JSON:");
            System.out.println(companyJson);
            
            // Désérialisation
            Company deserializedCompany = objectMapper.readValue(companyJson, Company.class);
            System.out.println("Deserialized company: " + deserializedCompany.getName());
            System.out.println("Employees: " + deserializedCompany.getEmployees().size());
            
        } catch (JsonProcessingException e) {
            System.err.println("Error in complex JSON processing: " + e.getMessage());
        }
    }
    
    /**
     * Traitement JSON avec gestion d'erreurs.
     */
    public void demonstrateJsonErrorHandling() {
        try {
            // JSON invalide
            String invalidJson = "{ \"name\": \"Alice\", \"age\": \"invalid\" }";
            
            try {
                Person person = objectMapper.readValue(invalidJson, Person.class);
                System.out.println("Person: " + person);
            } catch (JsonProcessingException e) {
                System.err.println("JSON processing error: " + e.getMessage());
                
                // Tentative de récupération
                JsonNode node = objectMapper.readTree(invalidJson);
                String name = node.get("name").asText();
                System.out.println("Recovered name: " + name);
            }
            
            // JSON avec propriétés inconnues
            String jsonWithUnknownFields = """
                {
                    "name": "Alice",
                    "age": 25,
                    "email": "alice@example.com",
                    "unknownField": "unknown value"
                }
                """;
            
            try {
                Person person = objectMapper.readValue(jsonWithUnknownFields, Person.class);
                System.out.println("Person with unknown fields: " + person);
            } catch (JsonProcessingException e) {
                System.err.println("Error with unknown fields: " + e.getMessage());
            }
            
        } catch (JsonProcessingException e) {
            System.err.println("Error in JSON error handling: " + e.getMessage());
        }
    }
    
    // Classes de support
    static class Person {
        private String name;
        private int age;
        private String email;
        private LocalDate birthDate;
        
        public Person() {
            // Constructeur par défaut pour Jackson
        }
        
        public Person(String name, int age, String email, LocalDate birthDate) {
            this.name = name;
            this.age = age;
            this.email = email;
            this.birthDate = birthDate;
        }
        
        // Getters et setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public LocalDate getBirthDate() { return birthDate; }
        public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
        
        @Override
        public String toString() {
            return String.format("Person{name='%s', age=%d, email='%s', birthDate=%s}", 
                               name, age, email, birthDate);
        }
    }
    
    static class AnnotatedUser {
        @JsonProperty("user_name")
        private String name;
        
        @JsonProperty("user_age")
        private int age;
        
        @JsonProperty("email_address")
        private String email;
        
        @JsonIgnore
        private String password;
        
        public AnnotatedUser() {}
        
        public AnnotatedUser(String name, int age, String email) {
            this.name = name;
            this.age = age;
            this.email = email;
            this.password = "secret";
        }
        
        // Getters et setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public int getAge() { return age; }
        public void setAge(int age) { this.age = age; }
        
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        
        @Override
        public String toString() {
            return String.format("AnnotatedUser{name='%s', age=%d, email='%s'}", 
                               name, age, email);
        }
    }
    
    static class Company {
        private String name;
        private String address;
        private List<Employee> employees;
        
        public Company() {
            this.employees = new ArrayList<>();
        }
        
        public Company(String name, String address) {
            this.name = name;
            this.address = address;
            this.employees = new ArrayList<>();
        }
        
        public void addEmployee(Employee employee) {
            employees.add(employee);
        }
        
        // Getters et setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getAddress() { return address; }
        public void setAddress(String address) { this.address = address; }
        
        public List<Employee> getEmployees() { return employees; }
        public void setEmployees(List<Employee> employees) { this.employees = employees; }
    }
    
    static class Employee {
        private String name;
        private String position;
        private int salary;
        private LocalDate hireDate;
        
        public Employee() {}
        
        public Employee(String name, String position, int salary, LocalDate hireDate) {
            this.name = name;
            this.position = position;
            this.salary = salary;
            this.hireDate = hireDate;
        }
        
        // Getters et setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getPosition() { return position; }
        public void setPosition(String position) { this.position = position; }
        
        public int getSalary() { return salary; }
        public void setSalary(int salary) { this.salary = salary; }
        
        public LocalDate getHireDate() { return hireDate; }
        public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
        
        @Override
        public String toString() {
            return String.format("Employee{name='%s', position='%s', salary=%d, hireDate=%s}", 
                               name, position, salary, hireDate);
        }
    }
}
```

---

## Parser de fichiers et génération de logs

### Système de parsing et logging complet

```java
/**
 * Système complet de parsing de fichiers et génération de logs.
 */
public class FileParsingAndLoggingSystem {
    
    private static final Logger logger = LoggerFactory.getLogger(FileParsingAndLoggingSystem.class);
    
    /**
     * Parser de fichiers CSV.
     */
    public void demonstrateCSVParsing() {
        try {
            Path csvFile = Path.of("data.csv");
            createCSVFile(csvFile);
            
            // Parsing avec Stream
            List<Person> people = Files.lines(csvFile)
                .skip(1) // Skip header
                .map(this::parseCSVLine)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .toList();
            
            logger.info("Parsed {} people from CSV", people.size());
            people.forEach(person -> logger.debug("Person: {}", person));
            
            // Parsing avec gestion d'erreurs
            List<ParseResult<Person>> parseResults = Files.lines(csvFile)
                .skip(1)
                .map(line -> parseCSVLineWithErrorHandling(line))
                .toList();
            
            long successCount = parseResults.stream()
                .filter(ParseResult::isSuccess)
                .count();
            
            long errorCount = parseResults.stream()
                .filter(ParseResult::isError)
                .count();
            
            logger.info("CSV parsing results - Success: {}, Errors: {}", successCount, errorCount);
            
            // Log des erreurs
            parseResults.stream()
                .filter(ParseResult::isError)
                .forEach(result -> logger.warn("CSV parsing error: {}", result.getError()));
            
            // Nettoyage
            Files.deleteIfExists(csvFile);
            
        } catch (IOException e) {
            logger.error("Error in CSV parsing", e);
        }
    }
    
    /**
     * Parser de fichiers de configuration.
     */
    public void demonstrateConfigParsing() {
        try {
            Path configFile = Path.of("application.properties");
            createConfigFile(configFile);
            
            // Parsing des propriétés
            Properties properties = new Properties();
            try (InputStream input = Files.newInputStream(configFile)) {
                properties.load(input);
            }
            
            logger.info("Loaded {} configuration properties", properties.size());
            
            // Conversion en Map pour traitement moderne
            Map<String, String> configMap = properties.entrySet().stream()
                .collect(Collectors.toMap(
                    entry -> (String) entry.getKey(),
                    entry -> (String) entry.getValue()
                ));
            
            configMap.forEach((key, value) -> 
                logger.debug("Config: {} = {}", key, value));
            
            // Validation de la configuration
            validateConfiguration(configMap);
            
            // Nettoyage
            Files.deleteIfExists(configFile);
            
        } catch (IOException e) {
            logger.error("Error in config parsing", e);
        }
    }
    
    /**
     * Parser de fichiers JSON avec Jackson.
     */
    public void demonstrateJSONParsing() {
        try {
            Path jsonFile = Path.of("data.json");
            createJSONFile(jsonFile);
            
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
            
            // Parsing simple
            List<Person> people = objectMapper.readValue(jsonFile.toFile(),
                objectMapper.getTypeFactory().constructCollectionType(List.class, Person.class));
            
            logger.info("Parsed {} people from JSON", people.size());
            
            // Parsing avec Stream pour gros fichiers
            try (BufferedReader reader = Files.newBufferedReader(jsonFile)) {
                JsonNode rootNode = objectMapper.readTree(reader);
                
                if (rootNode.isArray()) {
                    rootNode.forEach(node -> {
                        try {
                            Person person = objectMapper.treeToValue(node, Person.class);
                            logger.debug("Stream parsed person: {}", person.getName());
                        } catch (JsonProcessingException e) {
                            logger.warn("Error parsing JSON node: {}", e.getMessage());
                        }
                    });
                }
            }
            
            // Nettoyage
            Files.deleteIfExists(jsonFile);
            
        } catch (IOException e) {
            logger.error("Error in JSON parsing", e);
        }
    }
    
    /**
     * Système de génération de logs.
     */
    public void demonstrateLogGeneration() {
        try {
            Path logDir = Path.of("logs");
            Files.createDirectories(logDir);
            
            // Configuration du logger pour fichier
            Logger fileLogger = LoggerFactory.getLogger("FileLogger");
            
            // Génération de logs de test
            generateTestLogs(fileLogger, 1000);
            
            // Analyse des logs générés
            analyzeLogFiles(logDir);
            
            // Nettoyage
            deleteDirectory(logDir);
            
        } catch (IOException e) {
            logger.error("Error in log generation", e);
        }
    }
    
    /**
     * Système de monitoring de fichiers.
     */
    public void demonstrateFileMonitoring() {
        try {
            Path monitorDir = Path.of("monitor");
            Files.createDirectories(monitorDir);
            
            // Configuration du WatchService
            WatchService watchService = FileSystems.getDefault().newWatchService();
            WatchKey watchKey = monitorDir.register(watchService,
                StandardWatchEventKinds.ENTRY_CREATE,
                StandardWatchEventKinds.ENTRY_MODIFY,
                StandardWatchEventKinds.ENTRY_DELETE);
            
            // Thread de monitoring
            Thread monitorThread = Thread.ofVirtual().start(() -> {
                try {
                    while (true) {
                        WatchKey key = watchService.take();
                        
                        for (WatchEvent<?> event : key.pollEvents()) {
                            WatchEvent.Kind<?> kind = event.kind();
                            Path context = (Path) event.context();
                            
                            logger.info("File event: {} on {}", kind, context);
                            
                            // Traitement automatique des fichiers
                            if (kind == StandardWatchEventKinds.ENTRY_CREATE) {
                                processNewFile(monitorDir.resolve(context));
                            }
                        }
                        
                        boolean valid = key.reset();
                        if (!valid) {
                            break;
                        }
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            
            // Simulation de changements de fichiers
            Thread.sleep(1000);
            Files.writeString(monitorDir.resolve("test1.txt"), "Content 1");
            
            Thread.sleep(1000);
            Files.writeString(monitorDir.resolve("test2.json"), 
                "[{\"name\":\"Alice\",\"age\":25}]");
            
            Thread.sleep(1000);
            Files.deleteIfExists(monitorDir.resolve("test1.txt"));
            
            Thread.sleep(2000);
            monitorThread.interrupt();
            watchService.close();
            
            // Nettoyage
            deleteDirectory(monitorDir);
            
        } catch (IOException | InterruptedException e) {
            logger.error("Error in file monitoring", e);
        }
    }
    
    // Méthodes utilitaires
    private void createCSVFile(Path file) throws IOException {
        List<String> lines = List.of(
            "name,age,email",
            "Alice,25,alice@example.com",
            "Bob,30,bob@example.com",
            "Charlie,35,charlie@example.com",
            "David,invalid,invalid-email"
        );
        Files.write(file, lines);
    }
    
    private void createConfigFile(Path file) throws IOException {
        List<String> lines = List.of(
            "app.name=MyApplication",
            "app.version=1.0.0",
            "database.url=jdbc:mysql://localhost:3306/mydb",
            "database.username=admin",
            "database.password=secret",
            "logging.level=INFO",
            "logging.file=logs/app.log"
        );
        Files.write(file, lines);
    }
    
    private void createJSONFile(Path file) throws IOException {
        String json = """
            [
                {
                    "name": "Alice",
                    "age": 25,
                    "email": "alice@example.com",
                    "birthDate": "1998-05-15"
                },
                {
                    "name": "Bob",
                    "age": 30,
                    "email": "bob@example.com",
                    "birthDate": "1993-08-20"
                },
                {
                    "name": "Charlie",
                    "age": 35,
                    "email": "charlie@example.com",
                    "birthDate": "1988-12-10"
                }
            ]
            """;
        Files.writeString(file, json);
    }
    
    private Optional<Person> parseCSVLine(String line) {
        try {
            String[] parts = line.split(",");
            if (parts.length >= 3) {
                String name = parts[0].trim();
                int age = Integer.parseInt(parts[1].trim());
                String email = parts[2].trim();
                return Optional.of(new Person(name, age, email, LocalDate.now()));
            }
        } catch (NumberFormatException e) {
            logger.debug("Invalid age in CSV line: {}", line);
        }
        return Optional.empty();
    }
    
    private ParseResult<Person> parseCSVLineWithErrorHandling(String line) {
        try {
            String[] parts = line.split(",");
            if (parts.length < 3) {
                return ParseResult.error("Insufficient columns in line: " + line);
            }
            
            String name = parts[0].trim();
            if (name.isEmpty()) {
                return ParseResult.error("Empty name in line: " + line);
            }
            
            int age = Integer.parseInt(parts[1].trim());
            if (age < 0 || age > 150) {
                return ParseResult.error("Invalid age " + age + " in line: " + line);
            }
            
            String email = parts[2].trim();
            if (!email.contains("@")) {
                return ParseResult.error("Invalid email " + email + " in line: " + line);
            }
            
            Person person = new Person(name, age, email, LocalDate.now());
            return ParseResult.success(person);
            
        } catch (NumberFormatException e) {
            return ParseResult.error("Number format error in line: " + line);
        } catch (Exception e) {
            return ParseResult.error("Unexpected error parsing line: " + line);
        }
    }
    
    private void validateConfiguration(Map<String, String> config) {
        // Validation des propriétés requises
        List<String> requiredProperties = List.of("app.name", "app.version", "database.url");
        
        for (String property : requiredProperties) {
            if (!config.containsKey(property) || config.get(property).trim().isEmpty()) {
                logger.error("Missing required configuration property: {}", property);
            }
        }
        
        // Validation des valeurs
        if (config.containsKey("app.version")) {
            String version = config.get("app.version");
            if (!version.matches("\\d+\\.\\d+\\.\\d+")) {
                logger.warn("Invalid version format: {}", version);
            }
        }
    }
    
    private void generateTestLogs(Logger logger, int count) {
        for (int i = 0; i < count; i++) {
            if (i % 100 == 0) {
                logger.info("Processing batch {}", i / 100);
            } else if (i % 50 == 0) {
                logger.warn("Warning: Item {} needs attention", i);
            } else if (i % 200 == 0) {
                logger.error("Error processing item {}", i);
            } else {
                logger.debug("Processing item {}", i);
            }
        }
    }
    
    private void analyzeLogFiles(Path logDir) throws IOException {
        List<Path> logFiles = Files.list(logDir)
            .filter(path -> path.toString().endsWith(".log"))
            .toList();
        
        logger.info("Found {} log files", logFiles.size());
        
        for (Path logFile : logFiles) {
            analyzeLogFile(logFile);
        }
    }
    
    private void analyzeLogFile(Path logFile) throws IOException {
        logger.info("Analyzing log file: {}", logFile.getFileName());
        
        Map<String, Long> levelCounts = Files.lines(logFile)
            .filter(line -> line.contains("INFO") || line.contains("WARN") || 
                           line.contains("ERROR") || line.contains("DEBUG"))
            .collect(Collectors.groupingBy(
                line -> {
                    if (line.contains("ERROR")) return "ERROR";
                    if (line.contains("WARN")) return "WARN";
                    if (line.contains("INFO")) return "INFO";
                    if (line.contains("DEBUG")) return "DEBUG";
                    return "OTHER";
                },
                Collectors.counting()
            ));
        
        levelCounts.forEach((level, count) -> 
            logger.info("  {}: {} entries", level, count));
    }
    
    private void processNewFile(Path file) {
        try {
            String fileName = file.getFileName().toString();
            logger.info("Processing new file: {}", fileName);
            
            if (fileName.endsWith(".json")) {
                processJSONFile(file);
            } else if (fileName.endsWith(".csv")) {
                processCSVFile(file);
            } else if (fileName.endsWith(".txt")) {
                processTextFile(file);
            } else {
                logger.warn("Unknown file type: {}", fileName);
            }
            
        } catch (IOException e) {
            logger.error("Error processing file: {}", file, e);
        }
    }
    
    private void processJSONFile(Path file) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode rootNode = objectMapper.readTree(file.toFile());
        logger.info("JSON file processed: {} nodes", rootNode.size());
    }
    
    private void processCSVFile(Path file) throws IOException {
        long lineCount = Files.lines(file).count();
        logger.info("CSV file processed: {} lines", lineCount);
    }
    
    private void processTextFile(Path file) throws IOException {
        String content = Files.readString(file);
        logger.info("Text file processed: {} characters", content.length());
    }
    
    private void deleteDirectory(Path dir) throws IOException {
        Files.walk(dir)
            .sorted(Comparator.reverseOrder())
            .forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    logger.error("Error deleting {}", path, e);
                }
            });
    }
    
    // Classes de support
    static class Person {
        private String name;
        private int age;
        private String email;
        private LocalDate birthDate;
        
        public Person() {}
        
        public Person(String name, int age, String email, LocalDate birthDate) {
            this.name = name;
            this.age = age;
            this.email = email;
            this.birthDate = birthDate;
        }
        
        public String getName() { return name; }
        public int getAge() { return age; }
        public String getEmail() { return email; }
        public LocalDate getBirthDate() { return birthDate; }
        
        @Override
        public String toString() {
            return String.format("Person{name='%s', age=%d, email='%s'}", name, age, email);
        }
    }
    
    static class ParseResult<T> {
        private final boolean success;
        private final T value;
        private final String error;
        
        private ParseResult(boolean success, T value, String error) {
            this.success = success;
            this.value = value;
            this.error = error;
        }
        
        public static <T> ParseResult<T> success(T value) {
            return new ParseResult<>(true, value, null);
        }
        
        public static <T> ParseResult<T> error(String error) {
            return new ParseResult<>(false, null, error);
        }
        
        public boolean isSuccess() { return success; }
        public boolean isError() { return !success; }
        public T getValue() { return value; }
        public String getError() { return error; }
    }
}
```

---

## Exercices pratiques

### Exercice 1 : Système de traitement de fichiers de données

**Objectif :** Créer un système complet de traitement de différents types de fichiers.

**Instructions :**
1. Créez un système qui traite des fichiers CSV, JSON et XML
2. Implémentez des parsers robustes avec gestion d'erreurs
3. Ajoutez la validation des données et la transformation
4. Utilisez des Virtual Threads pour le traitement parallèle
5. Implémentez un système de monitoring des fichiers
6. Testez avec des fichiers de différentes tailles

### Exercice 2 : Système de logging et d'analyse de logs

**Objectif :** Créer un système complet de logging et d'analyse de logs.

**Instructions :**
1. Configurez un système de logging avec SLF4J et Logback
2. Implémentez des appenders personnalisés pour différents types de logs
3. Créez un système d'analyse de logs en temps réel
4. Ajoutez des métriques et des alertes basées sur les logs
5. Implémentez la rotation et l'archivage des logs
6. Testez avec des volumes élevés de logs

### Exercice 3 : Système de synchronisation de fichiers

**Objectif :** Implémenter un système de synchronisation de fichiers entre répertoires.

**Instructions :**
1. Créez un système qui surveille les changements de fichiers
2. Implémentez la synchronisation bidirectionnelle entre répertoires
3. Ajoutez la gestion des conflits et la résolution automatique
4. Utilisez des checksums pour détecter les modifications
5. Implémentez un système de backup et de restauration
6. Testez avec des fichiers de différentes tailles et types

---

## Quiz de validation

### Question 1
Quel est l'avantage principal de NIO.2 par rapport à l'ancienne API IO ?

**A)** Elle est plus rapide
**B)** Elle fournit une API plus moderne et flexible
**C)** Elle consomme moins de mémoire
**D)** Elle est plus simple à utiliser

### Question 2
Quelle est la meilleure pratique pour lire de gros fichiers ?

**A)** Utiliser Files.readAllLines()
**B)** Utiliser Files.lines() avec des Stream
**C)** Utiliser BufferedReader avec des boucles
**D)** Charger tout en mémoire

### Question 3
Quel est l'avantage de Jackson par rapport à la sérialisation Java native ?

**A)** Jackson est plus rapide
**B)** Jackson produit du JSON lisible par d'autres langages
**C)** Jackson consomme moins de mémoire
**D)** Jackson est plus simple à utiliser

### Question 4
Quelle est la meilleure pratique pour la gestion des fichiers temporaires ?

**A)** Les supprimer manuellement
**B)** Utiliser try-with-resources avec des classes personnalisées
**C)** Les laisser s'accumuler
**D)** Utiliser des répertoires fixes

---

## Résumé du chapitre

### Points clés à retenir

1. **NIO.2** : API moderne et flexible pour la gestion des fichiers et répertoires
2. **Streams IO** : Utilisez Files.lines() et des Stream pour traiter efficacement les fichiers
3. **Sérialisation** : Comprendre les différences entre sérialisation Java et JSON
4. **Jackson** : Bibliothèque puissante pour le traitement JSON en Java
5. **Monitoring** : WatchService pour surveiller les changements de fichiers en temps réel

### Bonnes pratiques établies

- Utilisez NIO.2 pour toutes les opérations de fichiers modernes
- Préférez les Stream pour le traitement de gros fichiers
- Utilisez Jackson pour le traitement JSON professionnel
- Implémentez la gestion d'erreurs robuste dans vos parsers
- Configurez le logging structuré pour la production

### Prochaines étapes

Dans le chapitre suivant, nous explorerons :
- Maven et Gradle pour la gestion des dépendances
- La création de projets modulaires
- Les bonnes pratiques de build et packaging
- Un projet pratique : création d'un projet Spring Boot

### Ressources complémentaires

- [Oracle NIO.2 Tutorial](https://docs.oracle.com/javase/tutorial/essential/io/fileio.html)
- [Jackson Documentation](https://github.com/FasterXML/jackson-docs)
- [SLF4J Manual](http://www.slf4j.org/manual.html)
- [Logback Documentation](http://logback.qos.ch/documentation.html)

---

**🎯 Défi personnel :** Créez un système de traitement de fichiers qui gère des millions de fichiers avec des Virtual Threads. Implémentez le parsing, la validation, et la transformation de données en temps réel.

**📝 Journal d'apprentissage :** Notez les différences de performance que vous avez observées entre les différentes approches de traitement de fichiers. Quels sont vos cas d'usage préférés pour chaque méthode ?
