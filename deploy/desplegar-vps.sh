#!/bin/bash
# Despliegue de jmeact3_t4 en el VPS (puerto 8102, sin tocar Act. 1 y 2).
# Uso (desde tu PC, en la raiz del proyecto):
#   ./deploy/desplegar-vps.sh TU_VPS_O_IP
# Requisitos en el VPS: Java 21, MySQL/MariaDB con la BD jmeact3_t4 creada.
set -e
VPS="${1:?Uso: $0 <usuario@ip-o-dominio-del-vps>}"
echo "== 1. Compilando el .jar =="
./mvnw -q clean package -DskipTests
echo "== 2. Subiendo el .jar al VPS (/opt/jmeact3_t4) =="
ssh "$VPS" "sudo mkdir -p /opt/jmeact3_t4 && sudo chown \$USER /opt/jmeact3_t4"
scp target/jmeact3_t4-0.0.1-SNAPSHOT.jar "$VPS:/opt/jmeact3_t4/"
scp deploy/jmeact3_t4.service "$VPS:/tmp/jmeact3_t4.service"
echo "== 3. Instalando el servicio systemd =="
ssh "$VPS" "sudo cp /tmp/jmeact3_t4.service /etc/systemd/system/jmeact3_t4.service && sudo systemctl daemon-reload && sudo systemctl enable jmeact3_t4 && sudo systemctl restart jmeact3_t4"
echo "== 4. Estado =="
ssh "$VPS" "sleep 5; sudo systemctl status jmeact3_t4 --no-pager | head -15; curl -s http://localhost:8102/api/productos | head -c 500; echo"
echo "Listo. Prueba desde fuera: http://TU_VPS:8102/  y  http://TU_VPS:8102/api/productos"
