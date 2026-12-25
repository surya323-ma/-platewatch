import os
from flask import Flask, Response, request, jsonify
from config import ROOT
from tracker import frames

app = Flask(__name__)
app.config["MAX_CONTENT_LENGTH"] = 500 * 1024 * 1024
source = {"value": None}

@app.post("/source")
def set_source():
    file = request.files.get("video")
    if file:
        ext = os.path.splitext(file.filename)[1].lower()
        if ext not in {".mp4", ".avi", ".mov", ".mkv"}:
            return jsonify(error="Unsupported video type"), 400
        source["value"] = os.path.join(ROOT, "upload" + ext)
        file.save(source["value"])
    else:
        source["value"] = 0
    return jsonify(ok=True)

@app.get("/video")
def video():
    if source["value"] is None:
        return "Choose a source first", 400
    return Response(frames(source["value"]), mimetype="multipart/x-mixed-replace; boundary=f")

@app.get("/health")
def health():
    return jsonify(status="ok")

if __name__ == "__main__":
    app.run(host=os.getenv("BIND", "127.0.0.1"), port=5000, threaded=True)
