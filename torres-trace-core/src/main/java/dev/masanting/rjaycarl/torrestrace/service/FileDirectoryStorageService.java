package dev.masanting.rjaycarl.torrestrace.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.exception.TraceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

/**
 * File-backed {@link StorageService} implementation that stores one JSON file per trace.
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public class FileDirectoryStorageService implements StorageService {

    private final Path storageDirectory;
    private final ObjectMapper objectMapper;
    private final ReentrantLock lock = new ReentrantLock();

    public FileDirectoryStorageService(Path storageDirectory, ObjectMapper objectMapper) {
        this.storageDirectory = storageDirectory.toAbsolutePath().normalize();
        this.objectMapper = objectMapper;
        ensureStorageDirectory();
    }

    @Override
    public TraceEntity saveTrace(TraceEntity traceEntity) {
        lock.lock();
        try {
            TraceEntity stored = normalize(traceEntity);
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(traceFile(stored.getId()).toFile(), stored);
            return stored;
        } catch (IOException e) {
            throw new IllegalStateException("Failed to persist trace to directory storage", e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Optional<TraceEntity> findById(Long id) {
        Path file = traceFile(id);
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(file.toFile(), TraceEntity.class));
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read trace from directory storage", e);
        }
    }

    @Override
    public List<TraceEntity> findAll() {
        lock.lock();
        try (var stream = Files.list(storageDirectory)) {
            return stream
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .map(this::readTrace)
                    .sorted(Comparator.comparing(TraceEntity::getId, Comparator.nullsLast(Long::compareTo)).reversed())
                    .toList();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read directory storage", e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteById(Long id) {
        lock.lock();
        try {
            Path file = traceFile(id);
            if (!Files.exists(file)) throw new TraceNotFoundException(id);
            Files.delete(file);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to delete trace from directory storage", e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteAll() {
        lock.lock();
        try (var stream = Files.list(storageDirectory)) {
            for (Path path : stream.toList()) {
                Files.deleteIfExists(path);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to clear directory storage", e);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Page<TraceEntity> findTraces(String url, String method, Integer status, Pageable pageable) {
        return StorageFilterUtils.filter(findAll(), url, method, status, pageable, objectMapper);
    }

    private void ensureStorageDirectory() {
        try {
            Files.createDirectories(storageDirectory);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to create storage directory: " + storageDirectory, e);
        }
    }

    private TraceEntity readTrace(Path path) {
        try {
            return objectMapper.readValue(path.toFile(), TraceEntity.class);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read trace file: " + path, e);
        }
    }

    private Path traceFile(Long id) {
        return storageDirectory.resolve(id + ".json");
    }

    private TraceEntity normalize(TraceEntity traceEntity) throws IOException {
        if (traceEntity.getId() == null) {
            long nextId;
            try (var stream = Files.list(storageDirectory)) {
                nextId = stream
                        .filter(path -> path.getFileName().toString().endsWith(".json"))
                        .map(path -> path.getFileName().toString().replace(".json", ""))
                        .filter(name -> name.chars().allMatch(Character::isDigit))
                        .mapToLong(Long::parseLong)
                        .max()
                        .orElse(0L) + 1;
            }
            traceEntity.setId(nextId);
        }
        if (traceEntity.getCreatedDate() == null) {
            traceEntity.setCreatedDate(Instant.now());
        }
        if (traceEntity.getCreatedBy() == null) {
            traceEntity.setCreatedBy("system");
        }
        return traceEntity;
    }
}
