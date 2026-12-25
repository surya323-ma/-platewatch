import base64, os

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAVA_URL = os.getenv("JAVA_URL", "http://127.0.0.1:8080/api/records")
PASSWORD = os.getenv("APP_PASSWORD", "")
AUTH = {"Authorization": "Basic " + base64.b64encode(f"admin:{PASSWORD}".encode()).decode()}
MODEL = os.getenv("YOLO_MODEL", "yolov8n.pt")
OCR_EVERY = int(os.getenv("OCR_EVERY", "5"))
CLASSES = {1: "bicycle", 2: "car", 3: "motorcycle", 5: "bus", 7: "truck"}
