# HTTP Audit System

## 개요
>  HTTP Audit System은 운영 중인 서비스에서 발생하는 모든 HTTP 요청/응답 내역을 안정적이고 일관된 방식으로 저장·검색하기 위한 모듈형 Audit 시스템입니다.
- 모든 HTTP Request/Response 전문(Body/Headers/Metadata)을 기록
- Request-ID 기반의 트랜잭션 단위 추적 가능
- 실시간 검색 시스템(ELK 등)과 별개로 법적 보관을 위한 안정적 DB 저장을 목표로 설계
- 필터 기반으로 서비스와 독립적인 레이어에서 동작
- 비동기 저장을 통한 서비스 성능 보호
- 확장 가능한 구조: 트랜잭션 ID 생성 전략 / 필터 예외 URL / 헤더 선택 등 설정 주입 가능
- 서비스 코드에 대한 침투 없이 쉽게 추가, 정확하게 기록, 운영 리스크 최소화가 핵심 철학임.

### 상세 조건
- streaming 방식의 데이터도 응답결과를 저장한다.
- 파일 다운로드 이력에 대해서 별도로 조회할 수 있다.
- **독립적인 Spring Boot Starter 형태로 배포 가능** 
- Audit 저장이 비동기라 Business 로직 성능을 건드리지 않음.

--- 
## HTTP Audit 저장 테이블
> **http_audit** 테이블은 HTTP 요청/응답 단위의 상세 로그를 저장하여 운영 중 발생하는 문제 분석, 트래킹, 성능 모니터링 등을 가능하게 하는 감사(Audit) 저장소입니다.
> HttpAuditRepository 구현체를 통해 redis or rdbms 등에 저장할 수 있습니다. (지금은 단순 메모리에만 저장합니다.)
- 클라이언트가 어떤 요청을 보냈는지
- 서버가 어떤 응답을 반환했는지
- 요청/응답 Body
- 처리 시간
- RequestId 기반 트랜잭션 추적

### **http_audit** 테이블 컬럼별 상세 설명
| 컬럼명                     | 설명                                          |
| ----------------------- |---------------------------------------------|
| `id`                    | PK, 단순 증가 ID                                |
| `request_uri`           | 요청 대상 URL (path 부분)                         |
| `http_method`           | GET / POST / PUT / DELETE                   |
| `query_string`          | `?key=value` 형태의 쿼리 문자열                     |
| `client_ip`             | 요청 클라이언트 IP                                 |
| `request_id`            | **트랜잭션 식별자**. MDC / 생성 / 커스텀 중 하나의 방식으로 획득됨 |
| `request_content_type`  | 요청 Body Content-Type                        |
| `request_header`        | JSONB 형태의 요청 헤더 저장                          |
| `request_body`          | 요청 바디 (최대 저장 크기 제한 가능)                      |
| `status_code`           | HTTP 응답 코드                                  |
| `response_content_type` | 응답 Content-Type                             |
| `response_body`         | 응답 바디 (최대 저장 크기 제한 가능)                      |
| `start_time`            | 요청이 필터에서 시작된 시각                             |
| `end_time`              | 요청 처리가 완료된 시각                               |
| `elapsed_ms`            | 총 처리 시간(ms)                                 |
| `created_at`            | 레코드 생성 시각                                   |

- request_id
    - 기존 시스템에 요청 아이디 유니크한 값을 저장
    - davis 2차 프로젝트에서는 mdc 에 저장된 requestId 를 저장합니다.
- request_header
    - 모든 http header 를 저장하지 않고, 필요한 헤더 객체만 저장한다. (yaml 파일로 설정 가능)
    - devis-project-id, devis-user-id 2개의 필드만 json 타입으로 저장합니다.
  ```yaml
  davis:
    http-audit:
      request-headers:
      - "project-id"
      - "user-id"
  ```
- request_body, response_body
    - 바디 데이터는 성능 이슈로 최대 저장 크기 제한 하여 저장하고 있습니다.

- response_content_type
    - application/json, text/event-stream, text/csv 등의 다양한 타입을 확인할 수 있다.

| URI                    | Method | RequestId         | Req CT              | Headers                              | Status | Resp CT           | Body(요약)                                    | Start Time              | Elapsed(ms) |
| ---------------------- | ------ | ----------------- | ------------------- |--------------------------------------| ------ | ----------------- | ------------------------------------------- | ----------------------- | ----------- |
| /api/co/test           | GET    | 16062190305038341 | —                   | {user-id=dugustjr98, project-id=427} | 200    | application/json  | {"agentCode":"rs","query":""... (items=140) | 2025-12-10 13:06:33.459 | 224         |
| /api/co/stream         | GET    | 16062198623653893 | —                   | {user-id=08368, project-id=427}      | 200    | text/event-stream | data:{type:ping...} + 긴 SSE 메시지             | 2025-12-10 13:07:05.172 | 22757       |
| /api/co/download/csv   | GET    | 16062206916055045 | —                   | {user-id=dugustjr98, project-id=427} | 200    | text/csv          | id,name,age... (3 rows)                     | 2025-12-10 13:07:36.804 | 5           |
| /api/co/personal-files | POST   | 16062213253910533 | multipart/form-data | {user-id=dugustjr98, project-id=427} | 200    | application/json  | {"id":"...","fileName":"이름변경대상.txt"...}     | 2025-12-10 13:08:00.986 | 18955       |


---
## 적용방식
> Davis HTTP Audit System은 Spring Boot Starter 형태로 제공되어, 기존 Spring Boot 애플리케이션에 손쉽게 통합할 수 있습니다.
- Spring Boot 의존성 추가
- application.yml 설정 추가
- 애플리케이션 재시작

### Spring Boot 의존성 추가
```groovy
dependencies {
    implementation project(":common:http-audit")
}
```

### application.yml 설정 추가

| 설정 경로                                       | 키                  | 값                                                                                      | 설명                                     |
| ------------------------------------------- | ------------------ | -------------------------------------------------------------------------------------- | -------------------------------------- |
| `http-audit`                          | enabled            | true                                                                                   | HTTP Audit 기능 전체 활성화 여부                |
| `http-audit.transaction-id-extractor` | method             | mdc                                                                                    | 요청 식별자 생성 방식 (mdc / new / custom)      |
| `http-audit.transaction-id-extractor` | mdc-key            | requestId                                                                              | MDC에서 RequestId를 읽어올 키                 |
| `http-audit`                          | excludes-url       | - "/**/swagger**"<br>- "/**/actuator/**"<br>- "/**/favicon.ico"<br>- "/**/api-docs/**" | 로깅 및 저장에서 제외할 URL 패턴                   |
| `http-audit.blocking-queue`           | queue-capacity     | 10000                                                                                  | 비동기 저장용 큐 크기                           |
| `http-audit.blocking-queue`           | thread-name-prefix | http-audit-blocking-queue                                                              | 저장 작업 Thread 이름 prefix                 |
| `http-audit.blocking-queue`           | thread-pool-size   | 2                                                                                      | 저장 작업 처리용 스레드 개수                       |
| `http-audit`                          | max-body-size      | 1024                                                                                   | 저장할 request/response Body 최대 크기 (byte) |
| `http-audit.request-headers`          | request-headers    | - devis-project-id<br>- devis-user-id                                                  | 저장할 요청 헤더 목록 (화이트리스트)                  |


```yaml
http-audit:
  enabled: true
  transaction-id-extractor:
    method: mdc # mdc, new, custom(주의 하위에서 정의하지 않는 경우 오류발생)
    mdc-key: requestId
  excludes-url:
    - "/**/swagger**"
    - "/**/actuator/**"
    - "/**/favicon.ico"
    - "/**/api-docs/**"
  blocking-queue:
    queue-capacity: 10000
    thread-name-prefix: http-audit-blocking-queue
    thread-pool-size: 2
  max-body-size: 1024
  request-headers:
    #      - "authorization"
    - "devis-project-id"
    - "devis-user-id"
```