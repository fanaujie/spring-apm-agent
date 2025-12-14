# Spring APM Agent

A lightweight Java Agent for monitoring Spring Web API metrics using ByteBuddy. It intercepts Spring MVC's `DispatcherServlet` to collect API request metrics and stores them in MySQL for visualization with Grafana.

## Features

- **Zero-code instrumentation** - Just add the agent JAR to your JVM arguments
- **Real-time API monitoring** - Tracks request path, method, status code, and response time
- **Async batch processing** - Non-blocking metric collection with configurable batch size
- **Grafana Dashboard** - Pre-configured dashboard with request count, response time, and status code distribution

## Quick Start

### Prerequisites

- Docker & Docker Compose
- Java 17+ (for local development)
- Maven 3.9+ (for local development)

### Run with Docker

```bash
# Clone the repository
git clone https://github.com/your-username/spring-apm-agent.git
cd spring-apm-agent

# Start all services (MySQL, Grafana, Demo App with Agent)
docker compose -f docker/docker-compose.yml up --build -d

# Check services status
docker compose -f docker/docker-compose.yml ps
```

### Access Services

| Service | URL | Credentials |
|---------|-----|-------------|
| Demo API | http://localhost:8080 | - |
| Grafana | http://localhost:3000 | admin / test |
| MySQL | localhost:3306 | root / test |

### Test the API

```bash
# Hello endpoint
curl http://localhost:8080/api/greeting/hello

# Search endpoint
curl "http://localhost:8080/api/greeting/search?keyword=test"

# Submit endpoint
curl -X POST http://localhost:8080/api/greeting/submit \
  -H "Content-Type: application/json" \
  -d '{"message": "Hello"}'

# Error endpoint (returns 500)
curl http://localhost:8080/api/greeting/error

# Slow endpoint (2 second delay)
curl http://localhost:8080/api/greeting/slow
```

### Generate Test Data

```bash
# Install dependencies
pip install aiohttp

# Run load test (5 minutes, 10-30 requests per second)
python docker/load-test.py http://localhost:8080 5 10 30
```

### View Metrics in Grafana

1. Open http://localhost:3000
2. Login with `admin` / `test`
3. Navigate to **Dashboards** > **API Metrics Dashboard**

## Grafana Dashboard

The pre-configured dashboard includes:

| Panel | Description |
|-------|-------------|
| Request Count by API Path | Time series of requests per minute grouped by path |
| Average Response Time | Time series of avg response time per minute grouped by path |
| Status Code Distribution | Pie chart showing 2xx/4xx/5xx distribution |
| API Endpoint Statistics | Table with total requests, avg/max/min duration, success/error counts |

## Use Agent in Your Application

### Build the Agent

```bash
mvn clean package -pl agent
```

The agent JAR will be at `agent/target/agent-1.0.0.jar`

### Add to Your Application

```bash
java -javaagent:/path/to/agent-1.0.0.jar -jar your-spring-app.jar
```

### Configure Database Connection

Edit `agent/src/main/resources/mybatis-config.xml`:

```xml
<property name="url" value="jdbc:mysql://your-mysql-host:3306/apm"/>
<property name="username" value="your-username"/>
<property name="password" value="your-password"/>
```

## Database Schema

### api_metrics_raw

Stores raw API request metrics.

| Column | Type | Description |
|--------|------|-------------|
| id | BIGINT | Primary key |
| path | VARCHAR(255) | API path |
| method | VARCHAR(10) | HTTP method |
| timestamp | BIGINT | Request timestamp (ms) |
| status_code | INT | HTTP status code |
| duration | BIGINT | Response time (ms) |

## Configuration

### Agent Configuration

| Property | Default | Description |
|----------|---------|-------------|
| Queue Size | 10,000 | Max metrics in queue before dropping |
| Batch Size | 100 | Metrics per batch write |
| Flush Interval | 5,000ms | Batch write interval |

## Tech Stack

- **ByteBuddy** - Runtime bytecode manipulation
- **MyBatis** - Database access
- **Spring Boot 3.2** - Demo application framework
- **MySQL 8.0** - Metrics storage
- **Grafana** - Metrics visualization

## License

MIT License
