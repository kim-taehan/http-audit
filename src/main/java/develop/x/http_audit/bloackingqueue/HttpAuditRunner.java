package develop.x.http_audit.bloackingqueue;

import develop.x.http_audit.properties.HttpAuditProperties;
import develop.x.http_audit.repository.H2HttpAuditRepository;
import develop.x.http_audit.repository.HttpAuditRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class HttpAuditRunner implements ApplicationRunner {

    private final HttpAuditBlockingQueue queue;
    private final HttpAuditRepository repository;
    private final HttpAuditProperties properties;
    private final ExecutorService executor;
    private final AtomicInteger threadSeq = new AtomicInteger(1);

    public HttpAuditRunner(HttpAuditBlockingQueue queue, HttpAuditRepository repository, HttpAuditProperties properties) {
        this.queue = queue;
        this.repository = repository;
        this.properties = properties;
        this.executor = createExecutorService();
    }

    @Override
    public void run(ApplicationArguments args) {
        for (int i = 0; i < 2; i++) {
            executor.submit(new HttpAuditConsumer(queue, repository));
        }
    }

    public void shutdown() {
        log.info("Shutting down HttpAuditBlockingQueue. Remaining queue size={}", queue.size());
        executor.shutdownNow();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                log.warn("Forcing executor shutdown...");
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            log.error("Shutdown interrupted", e);
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private ExecutorService createExecutorService() {
        HttpAuditProperties.BlockingQueueInfo info = properties.blockingQueue();
        return new ThreadPoolExecutor(
                info.threadPoolSize(),
                info.threadPoolSize(),
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(),  // executor internal queue (not audit queue)
                createThreadFactory(info.threadNamePrefix()),
                new ThreadPoolExecutor.AbortPolicy()
        );
    }

    private ThreadFactory createThreadFactory(String prefix) {
        return r -> {
            Thread t = new Thread(r);
            t.setName(prefix + "-" + threadSeq.getAndIncrement());
            t.setDaemon(false);
            return t;
        };
    }
}
