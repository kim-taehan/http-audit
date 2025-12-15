package develop.x.http_audit.bloackingqueue;

import develop.x.http_audit.model.HttpAudit;
import develop.x.http_audit.repository.HttpAuditRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@RequiredArgsConstructor
public class HttpAuditConsumer implements Runnable {

    private final HttpAuditBlockingQueue queue;
    private final HttpAuditRepository repository;

    @Override
    public void run() {
        Thread currentThread = Thread.currentThread();
        while (!currentThread.isInterrupted()) {
            try {
                HttpAudit httpAudit = queue.take();
                repository.save(httpAudit);
                log.info("consumeLoop {}", httpAudit);
            } catch (InterruptedException e) {
                log.error("{} interrupted", currentThread.getName());
                currentThread.interrupt();
                break;
            } catch (Exception e) {
                log.error("{} error: {}", currentThread.getName(), e.getMessage());
            }
        }
    }
}
