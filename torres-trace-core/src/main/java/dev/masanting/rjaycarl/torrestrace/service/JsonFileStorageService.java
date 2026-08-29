package dev.masanting.rjaycarl.torrestrace.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.masanting.rjaycarl.torrestrace.domain.TraceEntity;
import dev.masanting.rjaycarl.torrestrace.exception.TraceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantLock;

/**
 * File-backed {@link StorageService} implementation that stores all traces in a single JSON array file.
 *
 * @author r-jay.carl.torres
 * @since v1.0.0
 */
public class JsonFileStorageService implements StorageService {

    private static final TypeReference<List<TraceEntity>> TRACE_LIST = new TypeReference<>() {
    };

    private final Path filePath;
    private final ObjectMapper objectMapper;
    private final ReentrantLock lock = new ReentrantLock();

    public JsonFileStorageService(Path filePath, ObjectMapper objectMapper) {
        this.filePath = filePath.toAbsolutePath().normalize();
        this.objectMapper = objectMapper;
        ensureStorageFile();
    }

    @Override
    public TraceEntity saveTrace(TraceEntity traceEntity) {
        lock.lock();
        try {
            List<TraceEntity> traces = readAllInternal();
            TraceEntity stored = normalize(traceEntity, traces);
            traces.removeIf(t -> t.getId().equals(stored.getId()));
            traces.add(stored);
            writeAllInternal(traces);
            return stored;
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Optional<TraceEntity> findById(Long id) {
        return findAll().stream().filter(trace -> id.equals(trace.getId())).findFirst();
    }

    @Override
    public List<TraceEntity> findAll() {
        lock.lock();
        try {
            return readAllInternal();
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteById(Long id) {
        lock.lock();
        try {
            List<TraceEntity> traces = readAllInternal();
            boolean removed = traces.removeIf(trace -> id.equals(trace.getId()));
            if (!removed) throw new TraceNotFoundException(id);
            writeAllInternal(traces);
        } finally {
            lock.unlock();
        }
    }

    @Override
    public void deleteAll() {
        lock.lock();
        try {
            writeAllInternal(List.of());
        } finally {
            lock.unlock();
        }
    }

    @Override
    public Page<TraceEntity> findTraces(String url, String method, Integer status, Pageable pageable) {
        return StorageFilterUtils.filter(findAll(), url, method, status, pageable, objectMapper);
    }

    private TraceEntity normalize(TraceEntity traceEntity, List<TraceEntity> existing) {
        if (traceEntity.getId() == null) {
            long nextId = existing.stream()
                    .map(TraceEntity::getId)
                    .filter(id -> id != null)
                    .mapToLong(Long::longValue)
                    .max()
                    .orElse(0L) + 1L;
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

    private void ensureStorageFile() {
        try {
            Files.createDirectories(filePath.getParent());
            if (!Files.exists(filePath)) {
                Files.writeString(filePath, "[]");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to initialize JSON storage file: " + filePath, e);
        }
    }

    private List<TraceEntity> readAllInternal() {
        try {
            String content = Files.readString(filePath);
            if (content.isBlank()) {
                return List.of();
            }
            return objectMapper.readValue(content, TRACE_LIST);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read traces from JSON storage: " + filePath, e);
        }
    }

    private void writeAllInternal(List<TraceEntity> traces) {
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(filePath.toFile(), traces);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to write traces to JSON storage: " + filePath, e);
        }
    }
}
