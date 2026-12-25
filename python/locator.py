"""ctypes bridge to the C++ plate locator."""
import ctypes, os
import numpy as np
from config import ROOT

lib = ctypes.CDLL(os.path.join(ROOT, "cpp", "libplate.so"))
lib.find_plate.argtypes = [ctypes.c_void_p, ctypes.c_int, ctypes.c_int,
                           ctypes.POINTER(ctypes.c_int)]

def locate(crop):
    crop = np.ascontiguousarray(crop)
    out = (ctypes.c_int * 4)()
    if not lib.find_plate(crop.ctypes.data, crop.shape[1], crop.shape[0], out):
        return None
    x, y, w, h = out
    return crop[y:y + h, x:x + w]
