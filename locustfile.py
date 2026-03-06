import json
import random
import time
from threading import Event, Thread

from locust import HttpUser, between, events, task

try:
    from websocket import create_connection
except ImportError:  # pragma: no cover
    create_connection = None

SYMBOLS = ["AAPL", "MSFT", "GOOGL", "AMZN", "NVDA", "META", "TSLA"]


def random_row():
    return {
        "symbol": random.choice(SYMBOLS),
        "price": round(random.uniform(100, 500), 2),
        "volume": random.randint(100_000, 2_000_000),
    }


class RestUser(HttpUser):
    wait_time = between(0.2, 1.0)

    @task(3)
    def list_rows(self):
        self.client.get("/api/rows", name="GET /api/rows")

    @task(1)
    def create_row(self):
        self.client.post("/api/rows", json=random_row(), name="POST /api/rows")


class StompWebSocketClient:
    def __init__(self, host: str):
        self.host = host
        self.conn = None
        self.thread = None
        self.stop_event = Event()

    def connect_and_subscribe(self):
        if create_connection is None:
            return False

        ws_host = self.host.replace("http://", "ws://").replace("https://", "wss://")
        self.conn = create_connection(f"{ws_host}/ws/websocket")

        self.conn.send("CONNECT\naccept-version:1.2\nhost:localhost\n\n\x00")
        _ = self.conn.recv()
        self.conn.send("SUBSCRIBE\nid:sub-0\ndestination:/topic/rows\n\n\x00")

        self.thread = Thread(target=self._listen, daemon=True)
        self.thread.start()
        return True

    def send_add(self):
        if not self.conn:
            return
        payload = json.dumps(random_row())
        frame = f"SEND\ndestination:/app/rows.add\ncontent-type:application/json\ncontent-length:{len(payload)}\n\n{payload}\x00"
        self.conn.send(frame)

    def _listen(self):
        while not self.stop_event.is_set() and self.conn:
            try:
                _ = self.conn.recv()
            except Exception:
                break

    def close(self):
        self.stop_event.set()
        if self.conn:
            try:
                self.conn.send("DISCONNECT\n\n\x00")
                self.conn.close()
            except Exception:
                pass


_ws_clients = []


@events.test_start.add_listener
def on_test_start(environment, **kwargs):
    # Start one websocket listener per worker process.
    host = environment.host or "http://localhost:8080"
    client = StompWebSocketClient(host)
    if client.connect_and_subscribe():
        _ws_clients.append(client)


@events.test_stop.add_listener
def on_test_stop(environment, **kwargs):
    for client in _ws_clients:
        client.close()
    _ws_clients.clear()


class WsProducerUser(HttpUser):
    wait_time = between(0.5, 2.0)

    @task
    def publish_over_ws(self):
        if not _ws_clients:
            time.sleep(0.5)
            return
        _ws_clients[0].send_add()
