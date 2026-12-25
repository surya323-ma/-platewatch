import cv2, easyocr
from textutils import clean, is_plate

reader = easyocr.Reader(["en"])

def read(img):
    big = cv2.resize(img, None, fx=2, fy=2, interpolation=cv2.INTER_CUBIC)
    found = reader.readtext(big, allowlist="ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789")
    found.sort(key=lambda f: (round(f[0][0][1] / 40), f[0][0][0]))  # two-line plates
    text = clean("".join(f[1] for f in found))
    conf = min((f[2] for f in found), default=0)
    return (text, float(conf)) if is_plate(text) else ("", 0.0)
