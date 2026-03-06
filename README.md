# AG Grid + Spring Boot + STOMP Demo

This project includes:

- **Spring Boot backend** exposing REST APIs and STOMP-over-WebSocket endpoints.
- **AG Grid frontend** served as static content by Spring Boot.
- **Locust load test** script for REST and STOMP traffic.

## Run the app

```bash
mvn spring-boot:run
```

Open: `http://localhost:8080`

## Endpoints

### REST

- `GET /api/rows` - list rows
- `POST /api/rows` - create row and broadcast update to `/topic/rows`

Sample payload:

```json
{
  "symbol": "NVDA",
  "price": 126.22,
  "volume": 500000
}
```

### STOMP over WebSocket

- SockJS endpoint: `/ws`
- Application destination: `/app/rows.add`
- Topic subscription: `/topic/rows`

## Run load test

Install dependencies:

```bash
pip install locust websocket-client
```

Run Locust:

```bash
locust -f locustfile.py --host http://localhost:8080
```

Example headless run:

```bash
locust -f locustfile.py --host http://localhost:8080 --headless -u 20 -r 5 -t 1m
```
