import time, requests
from config import JAVA_URL, AUTH

def send(record_id, kind, plate):
    try:
        requests.post(JAVA_URL, timeout=1, headers=AUTH, data={
            "id": record_id, "type": kind, "plate": plate,
            "time": time.strftime("%H:%M:%S")}).raise_for_status()
    except requests.RequestException as error:
        print("Could not save record:", error)
