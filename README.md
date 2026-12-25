# PlateWatch: vehicle tracking and number plate recognition

| Part | Language | Job |
|---|---|---|
| cpp/plate.cpp | C++ / OpenCV | finds the plate region |
| python/app.py | Python 3 | YOLOv8 detection and tracking, EasyOCR, video stream |
| java/Server.java | Java 17 | records API, CSV export, dashboard |
| ui/index.html | HTML/CSS/JS | dashboard |

## Run (Ubuntu or Windows WSL)
    sudo apt install g++ pkg-config libopencv-dev default-jdk python3-venv
    python3 -m venv .venv && source .venv/bin/activate
    pip install -r requirements.txt
    bash run.sh
Open http://localhost:8080. The first run downloads the model weights.

## Limits
- The standard model has no separate jeep or van class; they show as car or truck. Train YOLO on your own labelled images to separate them.
- Accuracy depends on resolution, lighting and camera angle.
- Records are held in memory; download the CSV before stopping.
- "Use camera" means the camera of the computer running Python (not available in plain WSL).
- For local use only: there is no login. Record only footage you are allowed to.
