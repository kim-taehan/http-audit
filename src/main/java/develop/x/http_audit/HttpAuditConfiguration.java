package develop.x.http_audit;

import develop.x.http_audit.bloackingqueue.HttpAuditBlockingQueue;
import develop.x.http_audit.bloackingqueue.HttpAuditRunner;
import develop.x.http_audit.extractor.BodyExtractor;
import develop.x.http_audit.extractor.RequestHeaderExtractor;
import develop.x.http_audit.filter.HttpAuditFilter;
import develop.x.http_audit.filter.HttpAuditWrapperInitializer;
import develop.x.http_audit.matcher.RequestLogExclusionMatcher;
import develop.x.http_audit.model.HttpAuditFactory;
import develop.x.http_audit.properties.HttpAuditProperties;
import develop.x.http_audit.repository.H2HttpAuditRepository;
import develop.x.http_audit.repository.HttpAuditRepository;
import develop.x.http_audit.repository.MemoryHttpAuditRepository;
import develop.x.http_audit.service.DefaultHttpAuditService;
import develop.x.http_audit.service.HttpAuditService;
import develop.x.http_audit.service.accessor.MdcRequestIdAccessor;
import develop.x.http_audit.service.accessor.RequestIdAccessor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@AutoConfiguration
@ConditionalOnProperty(
        value = "davis.http-audit.enabled",
        havingValue = "true",
        matchIfMissing = true
)
@EnableConfigurationProperties(HttpAuditProperties.class)
@RequiredArgsConstructor
public class HttpAuditConfiguration {

    private final HttpAuditProperties prop;

    @Bean
    public RequestLogExclusionMatcher requestLogExclusionMatcher() {
        return new RequestLogExclusionMatcher(prop);
    }

    @Bean
    public RequestIdAccessor requestIdAccessor() {
        if(prop.transactionIdExtractor().method().equalsIgnoreCase("mdc")){
            return new MdcRequestIdAccessor(prop);
        } else {
            return () -> Optional.of(UUID.randomUUID().toString());
        }
    }

    @Bean
    public RequestHeaderExtractor requestHeaderExtractor() {
        return new RequestHeaderExtractor(prop);
    }

    @Bean
    public BodyExtractor bodyExtractor() {
        return new BodyExtractor(prop);
    }

    @Bean
    public HttpAuditFactory httpAuditFactory(
            RequestHeaderExtractor requestHeaderExtractor,
            BodyExtractor bodyExtractor
    ) {
        return new HttpAuditFactory(requestHeaderExtractor, bodyExtractor);
    }

    @Bean
    public HttpAuditRepository httpAuditRepository(
            NamedParameterJdbcTemplate jdbcTemplate
    ) {
        return new MemoryHttpAuditRepository();
//        return new H2HttpAuditRepository(jdbcTemplate);
    }

    @Bean(destroyMethod = "shutdown")
    public HttpAuditRunner httpAuditRunner(HttpAuditBlockingQueue queue, HttpAuditRepository repository, HttpAuditProperties properties) {
        return new HttpAuditRunner(queue, repository, properties);
    }

    @Bean
    public HttpAuditBlockingQueue httpAuditBlockingQueue() {
        return new HttpAuditBlockingQueue(prop);
    }

    @Bean
    public HttpAuditService httpAuditService(
            HttpAuditBlockingQueue blockingQueue,
            HttpAuditFactory httpAuditFactory
    ) {
        return new DefaultHttpAuditService(blockingQueue, httpAuditFactory);
    }

    @Bean
    public HttpAuditWrapperInitializer httpAuditWrapperInitializer(RequestIdAccessor requestIdAccessor) {
        return new HttpAuditWrapperInitializer(requestIdAccessor);
    }

    @Bean
    public HttpAuditFilter httpAuditFilter(
            RequestLogExclusionMatcher matcher,
            HttpAuditService service,
            HttpAuditWrapperInitializer initializer
    ) {
        return new HttpAuditFilter(matcher, service, initializer);
    }

    @Bean
    FilterRegistrationBean<HttpAuditFilter> apiCaptureFilterReg(HttpAuditFilter filter) {
        var reg = new FilterRegistrationBean<>(filter);
        reg.addUrlPatterns("/*");
        return reg;
    }
}
