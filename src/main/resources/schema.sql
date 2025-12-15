CREATE TABLE tb_co_http_audit (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,

  request_uri VARCHAR(300),
  http_method VARCHAR(10),
  query_string VARCHAR(1000),
  client_ip VARCHAR(50),
  request_id VARCHAR(100),

  request_content_type VARCHAR(200),
  request_header CLOB,
  request_body CLOB,

  status_code INT,
  response_content_type VARCHAR(200),
  response_body CLOB,

  start_time TIMESTAMP,
  end_time TIMESTAMP,
  elapsed_ms BIGINT,

  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
