package develop.x.http_audit.bloackingqueue;

import develop.x.http_audit.model.HttpAudit;
import develop.x.http_audit.properties.HttpAuditProperties;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

@Slf4j
public class HttpAuditBlockingQueue {

    private final BlockingQueue<HttpAudit> queue;

    public HttpAuditBlockingQueue(HttpAuditProperties properties) {
        HttpAuditProperties.BlockingQueueInfo blockingQueueInfo = properties.blockingQueue();
        this.queue = new ArrayBlockingQueue<>(blockingQueueInfo.queueCapacity());
    }

    public boolean offer(HttpAudit httpAudit) {
        boolean success = queue.offer(httpAudit);
        if (!success) {
            log.warn("HttpAudit queue is full. queueSize={}, remaining={}", queue.size(), queue.remainingCapacity());
        }
        return success;
    }

    public void add(HttpAudit httpAudit) {
        queue.add(httpAudit);
    }

    public HttpAudit take() throws InterruptedException {
        return queue.take();
    }

    public int size() {
        return queue.size();
    }

    public int capacity() {
        return queue.remainingCapacity();
    }
}
