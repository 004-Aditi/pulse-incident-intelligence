
import random
import uuid
import time
import requests

from datetime import datetime, timezone


API_URL = "http://localhost:8080/api/v1/events"

SERVICES = [
    "PAYMENT",
    "ORDER",
    "AUTHENTICATION",
    "INVENTORY"
]

EVENT_CONFIG = {
    "REQUEST_SUCCESS": {
        "weight": 85,
        "severity": "INFO",
        "latency": (50, 400),
        "message": "Request completed successfully"
    },
    "REQUEST_FAILED": {
        "weight": 6,
        "severity": "ERROR",
        "latency": (100, 1000),
        "message": "Request processing failed"
    },
    "REQUEST_TIMEOUT": {
        "weight": 3,
        "severity": "CRITICAL",
        "latency": (5000, 10000),
        "message": "Request timed out"
    },
    "HIGH_LATENCY": {
        "weight": 4,
        "severity": "WARN",
        "latency": (1500, 4000),
        "message": "Response time exceeded threshold"
    },
    "DATABASE_CONNECTION_ERROR": {
        "weight": 2,
        "severity": "ERROR",
        "latency": (100, 2000),
        "message": "Database connection failed"
    }
}


def generate_event():

    event_type = random.choices(
        list(EVENT_CONFIG.keys()),
        weights=[config["weight"] for config in EVENT_CONFIG.values()],
        k=1
    )[0]

    config = EVENT_CONFIG[event_type]

    return {
        "eventId": f"evt_{uuid.uuid4().hex[:12]}",
        "serviceName": random.choice(SERVICES),
        "eventType": event_type,
        "severity": config["severity"],
        "timestamp": datetime.now(timezone.utc).isoformat(),
        "traceId": str(uuid.uuid4()),
        "message": config["message"],
        "latencyMs": random.randint(*config["latency"])
    }


def send_event(event):

    try:
        response = requests.post(
            API_URL,
            json=event,
            timeout=5
        )

        if response.status_code == 201:
            print(
                f"SUCCESS | {event['eventId']} | "
                f"{event['serviceName']} | {event['eventType']}"
            )
        else:
            print(
                f"FAILED | {event['eventId']} | "
                f"Status: {response.status_code} | {response.text}"
            )

    except requests.exceptions.RequestException as error:
        print(f"API connection error: {error}")


def run_simulator(number_of_events=50):

    print("Starting Pulse Event Simulator...")
    print(f"Generating {number_of_events} events\n")

    for i in range(number_of_events):

        event = generate_event()
        send_event(event)

        time.sleep(0.5)

    print("\nSimulation completed!")


if __name__ == "__main__":
    run_simulator(50)
