import re

def clean(text):
    return re.sub(r"[^A-Z0-9]", "", text.upper())

def is_plate(text):
    return bool(6 <= len(text) <= 11 and re.search(r"\d", text) and re.search(r"[A-Z]", text))
