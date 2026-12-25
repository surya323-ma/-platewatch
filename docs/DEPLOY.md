# Deploy

## Local Docker
    cp .env.example .env      # then set your own password
    docker compose up -d --build
Open http://localhost:8080 and log in as `admin`.

## Cloud server (Ubuntu VM, at least 4 GB RAM)
    curl -fsSL https://get.docker.com | sudo sh
    git clone https://github.com/YOUR_USERNAME/platewatch.git && cd platewatch
    cp .env.example .env && nano .env
    sudo docker compose up -d --build

The dashboard listens only on the server itself. Reach it securely with
    ssh -L 8080:localhost:8080 user@SERVER_IP
For public access, put an HTTPS reverse proxy (for example Caddy) in front.
Do not expose port 8080 directly: the password would travel unencrypted.

## Update
    git pull && sudo docker compose up -d --build

A cloud server has no camera, so use video upload there.
One video source is shared by everyone who is logged in.
