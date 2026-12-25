FROM python:3.11-slim-bookworm
RUN apt-get update && apt-get install -y --no-install-recommends g++ pkg-config libopencv-dev libgl1 libglib2.0-0 && rm -rf /var/lib/apt/lists/*
WORKDIR /app
RUN pip install --no-cache-dir torch torchvision --index-url https://download.pytorch.org/whl/cpu
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt
COPY cpp cpp
COPY python python
RUN g++ -O2 -shared -fPIC cpp/plate.cpp -o cpp/libplate.so $(pkg-config --cflags --libs opencv4)
ENV BIND=0.0.0.0
CMD ["python", "python/app.py"]
