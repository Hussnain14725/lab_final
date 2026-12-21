package edu.scd.eventreg.processing;

import edu.scd.eventreg.registration.RegistrationRequest;
import edu.scd.eventreg.registration.RegistrationResult;
import edu.scd.eventreg.registration.RegistrationService;

import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

/**
 * Producer-Consumer registration pipeline.
 * <ul>
 *   <li><b>Producers</b> call {@link #submit}, which puts the request on a bounded
 *       {@link BlockingQueue} (it blocks when the queue is full: back-pressure) and
 *       immediately returns a {@link CompletableFuture}.</li>
 *   <li><b>Consumers</b> are worker threads of a fixed {@link ExecutorService}; each
 *       takes requests from the queue, processes them and completes the future.</li>
 * </ul>
 */
public class RegistrationProcessor implements AutoCloseable {

    private static final Logger LOG = Logger.getLogger(RegistrationProcessor.class.getName());
    /** Poison pill that tells one consumer to stop. */
    private static final PendingRegistration POISON = new PendingRegistration(null, null);

    private final RegistrationService service;
    private final BlockingQueue<PendingRegistration> queue;
    private final ExecutorService consumers;
    private final int consumerCount;
    private final AtomicBoolean closed = new AtomicBoolean(false);

    public RegistrationProcessor(RegistrationService service, int consumerCount, int queueCapacity) {
        if (consumerCount <= 0 || queueCapacity <= 0) {
            throw new IllegalArgumentException("consumerCount and queueCapacity must be positive");
        }
        this.service = service;
        this.consumerCount = consumerCount;
        this.queue = new ArrayBlockingQueue<>(queueCapacity);
        this.consumers = Executors.newFixedThreadPool(consumerCount, new NamedThreadFactory("consumer"));
        for (int i = 0; i < consumerCount; i++) {
            consumers.execute(this::consumeLoop);
        }
    }

    /** Producer side: enqueue a request and get a future for its result. */
    public CompletableFuture<RegistrationResult> submit(RegistrationRequest request) {
        if (closed.get()) {
            throw new IllegalStateException("Processor is closed");
        }
        CompletableFuture<RegistrationResult> future = new CompletableFuture<>();
        try {
            queue.put(new PendingRegistration(request, future));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            future.completeExceptionally(e);
        }
        return future;
    }

    /** Submits many requests and returns one future that completes when all are done. */
    public CompletableFuture<List<RegistrationResult>> submitAll(List<RegistrationRequest> requests) {
        List<CompletableFuture<RegistrationResult>> futures = requests.stream().map(this::submit).toList();
        return CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new))
                .thenApply(ignored -> futures.stream().map(CompletableFuture::join).toList());
    }

    private void consumeLoop() {
        try {
            while (true) {
                PendingRegistration pending = queue.take();
                if (pending == POISON) {
                    return;
                }
                process(pending);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void process(PendingRegistration pending) {
        try {
            pending.future().complete(service.register(pending.request()));
        } catch (RuntimeException e) {
            LOG.warning(() -> "Registration failed for " + pending.request() + ": " + e.getMessage());
            pending.future().completeExceptionally(e);
        }
    }

    /** Lets queued work finish, then stops the consumers. */
    @Override
    public void close() {
        if (!closed.compareAndSet(false, true)) {
            return; // already closed (safe if two threads call close at once)
        }
        try {
            for (int i = 0; i < consumerCount; i++) {
                queue.put(POISON);
            }
            consumers.shutdown();
            if (!consumers.awaitTermination(10, TimeUnit.SECONDS)) {
                consumers.shutdownNow();
            }
        } catch (InterruptedException e) {
            consumers.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private record PendingRegistration(RegistrationRequest request, CompletableFuture<RegistrationResult> future) {
    }
}
