import uuid
import cv2
from ultralytics import YOLO
from config import CLASSES, MODEL, OCR_EVERY
from locator import locate
from ocr import read
import client

def read_vehicle(crop):
    plate = locate(crop)
    result = read(plate) if plate is not None else ("", 0.0)
    return result if result[0] else read(crop[crop.shape[0] // 2:])

def frames(src):
    model, cap = YOLO(MODEL), cv2.VideoCapture(src)
    session, best, seen = uuid.uuid4().hex[:4], {}, {}
    try:
        while True:
            ok, frame = cap.read()
            if not ok:
                break
            result = model.track(frame, persist=True, classes=list(CLASSES), verbose=False)[0]
            view = frame.copy()
            if result.boxes.id is not None:
                for box, tid, cls in zip(result.boxes.xyxy.int().tolist(),
                                         result.boxes.id.int().tolist(),
                                         result.boxes.cls.int().tolist()):
                    x1, y1, x2, y2 = box
                    seen[tid] = seen.get(tid, 0) + 1
                    if (seen[tid] - 1) % OCR_EVERY == 0 and x2 - x1 > 60:
                        text, conf = read_vehicle(frame[y1:y2, x1:x2])
                        if tid not in best or conf > best[tid][1]:
                            best[tid] = (text, conf)
                            client.send(f"{session}-{tid}", CLASSES[cls], text)
                    label = f"{CLASSES[cls]} #{tid} {best.get(tid, ('',))[0]}"
                    cv2.rectangle(view, (x1, y1), (x2, y2), (0, 200, 255), 2)
                    cv2.putText(view, label, (x1, max(20, y1 - 6)),
                                cv2.FONT_HERSHEY_SIMPLEX, 0.6, (0, 200, 255), 2)
            jpg = cv2.imencode(".jpg", view)[1].tobytes()
            yield b"--f\r\nContent-Type: image/jpeg\r\n\r\n" + jpg + b"\r\n"
    finally:
        cap.release()
