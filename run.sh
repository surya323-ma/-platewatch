#!/usr/bin/env bash
set -e
cd "$(dirname "$0")"
g++ -O2 -shared -fPIC cpp/plate.cpp -o cpp/libplate.so $(pkg-config --cflags --libs opencv4)
javac -d java/out java/Server.java
java -cp java/out Server & trap "kill $!" EXIT
python3 python/app.py
