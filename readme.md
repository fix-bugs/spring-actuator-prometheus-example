# spring 集成 prometheus 和 grafana

### pom.xml

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

### prometheus 配置

docker 部署脚本

```yaml
services:
  prometheus_YikP:
    image: prom/prometheus:${VERSION}
    #    container_name: ${CONTAINER_NAME}
    deploy:
      resources:
        limits:
          cpus: ${CPUS}
          memory: ${MEMORY_LIMIT}
    ports:
        - ${HOST_IP}:${WEB_HTTP_PORT}:9090
    restart: always
    volumes:
        - ${APP_PATH}/conf:/etc/prometheus/
        - ${APP_PATH}/prometheus:/prometheus
    command:
        - --config.file=/etc/prometheus/prometheus.yml
        - --storage.tsdb.path=/prometheus
        - --web.console.libraries=/etc/prometheus/console_libraries
        - --web.console.templates=/etc/prometheus/consoles
        - --storage.tsdb.retention.time=200h
    networks:
      - baota_net

networks:
  baota_net:
    external: true
```
配置 spring 应用的监控

- conf/prometheus.yml

```yaml
global:
  scrape_interval: 15s

rule_files:
  - /etc/prometheus/alert.rules.yml

scrape_configs:
  - job_name: 'spring-actuator'
    metrics_path: '/actuator/prometheus'
    static_configs:
            - targets: ['spring_app_host:8080']
    relabel_configs:
            - source_labels: [__address__]
              target_label: instance

alerting:
  alertmanagers:
  - static_configs:
    - targets: ['alertmanager:9093']
```

