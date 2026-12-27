# Distributed Job Scheduler (Kafka + Redis + PostgreSQL + Spring Boot + React)

A distributed, fault-tolerant job scheduler and DAG workflow engine built with **Spring Boot**, **Apache Kafka**, **Redis**, **PostgreSQL**, and **React**.

## Key Features
- **Kafka-Backed Job Dispatching**: Decoupled job queueing and worker consumption via Apache Kafka (`scheduler.jobs` and `scheduler.jobs.dlq`).
- **Distributed Coordination & Leader Election**: Redis-based distributed locks, leader election (`LeaderElector`), and worker lease heartbeats (`LeaseManager`).
- **Cron & One-Time Scheduling**: Leader-only polling (`CronScheduler`, `OneTimeScheduler`) with priority ordering.
- **DAG Workflow Engine**: Cycle-validated DAG workflows (`WorkflowValidator`, `DependencyResolver`, `DAGExecutor`) with automatic downstream task triggering.
- **Retries & Dead-Letter Queue**: Exponential backoff (`BackoffCalculator`, `RetryPolicy`) and Kafka DLQ routing (`DeadLetterHandler`).
- **Stale Job Recovery**: Automatic detection and recovery of timed-out or crashed worker executions (`JobRecoveryService`).
- **Monitoring & React Dashboard**: Micrometer/Prometheus metrics, health checks, and a React frontend in `dashboard/`.

## Quick Start

### 1. Run with Docker Compose
```bash
./scripts/start.sh
```
To stop:
```bash
./scripts/stop.sh
```

### 2. Run Unit Tests
```bash
mvn test
```

### 3. Run React Dashboard
```bash
cd dashboard
npm install
npm run dev
```

## REST API Endpoints
- `POST /api/jobs` — Create a ONE_TIME or CRON job
- `GET /api/jobs` — List all jobs
- `GET /api/jobs/{id}/status` — Get job + latest execution status
- `POST /api/jobs/{id}/trigger` — Manually dispatch job to Kafka
- `POST /api/jobs/{id}/cancel` — Cancel job
- `POST /api/workflows` — Create and start a DAG workflow
- `GET /api/workflows` — List workflows
- `GET /api/dashboard/overview` — Cluster, metrics, health, and active workers
