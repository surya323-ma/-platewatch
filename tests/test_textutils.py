import os, sys
sys.path.insert(0, os.path.join(os.path.dirname(__file__), "..", "python"))
from textutils import clean, is_plate

def test_clean():
    assert clean("up 78-ab 1234") == "UP78AB1234"

def test_plate_rules():
    assert is_plate("UP78AB1234")
    assert not is_plate("123456")
    assert not is_plate("AB1")
