#!/usr/bin/env bash
# Ubuntu 22.04 一键部署脚本 (示例)
set -euo pipefail

APP_USER="openstackapp"
APP_DIR="/opt/openstack-app"
JAR_SRC="$1"
SERVICE_NAME="openstack-app"

if [ -z "$JAR_SRC" ]; then
  echo "Usage: $0 path/to/app.jar"
  exit 1
fi

sudo apt update
sudo apt install -y openjdk-17-jdk nginx certbot python3-certbot-nginx

sudo useradd -r -s /bin/false $APP_USER || true
sudo mkdir -p $APP_DIR
sudo mkdir -p /var/log/$SERVICE_NAME
sudo chown -R $APP_USER:$APP_USER $APP_DIR /var/log/$SERVICE_NAME

sudo cp "$JAR_SRC" "$APP_DIR/app.jar"
sudo chown $APP_USER:$APP_USER "$APP_DIR/app.jar"

sudo tee /etc/systemd/system/$SERVICE_NAME.service > /dev/null <<'EOF2'
[Unit]
Description=OpenStack Spring Boot App
After=network.target

[Service]
User=openstackapp
Group=openstackapp
WorkingDirectory=/opt/openstack-app
EnvironmentFile=/etc/default/openstack-app
ExecStart=/usr/bin/java -Xms256m -Xmx1024m -jar /opt/openstack-app/app.jar --spring.profiles.active=prod
SuccessExitStatus=143
Restart=always
RestartSec=5
LimitNOFILE=65536
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
EOF2

sudo tee /etc/default/$SERVICE_NAME > /dev/null <<'EOF2'
OPENSTACK_AUTH_URL="https://openstack.example.com:5000/v3"
OPENSTACK_AUTH_USERNAME="demo_user"
OPENSTACK_AUTH_PASSWORD="secret_password"
OPENSTACK_AUTH_DOMAIN="Default"
OPENSTACK_AUTH_PROJECT="demo_project"
OPENSTACK_REGION="RegionOne"
EOF2
sudo chmod 600 /etc/default/$SERVICE_NAME

sudo systemctl daemon-reload
sudo systemctl enable --now $SERVICE_NAME

echo "Deployment finished. Check logs: sudo journalctl -u $SERVICE_NAME -f"
