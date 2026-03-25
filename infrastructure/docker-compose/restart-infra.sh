#!/bin/bash

# --- Configuración de colores para la terminal ---
GREEN='\033[0;32m'
BLUE='\033[0;34m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${YELLOW}Cerrando contenedores activos...${NC}"
docker compose -f common.yml -f postgres.yml -f zookeeper.yml -f kafka_cluster.yml -f init_kafka.yml down

echo -e "${YELLOW}Borrando datos de volúmenes...${NC}"
# Borramos el contenido, pero mantenemos las carpetas base
rm -rf volumes/kafka/broker-1/*
rm -rf volumes/kafka/broker-2/*
rm -rf volumes/kafka/broker-3/*
rm -rf volumes/postgres/data/*
rm -rf volumes/zookeeper/data/*
rm -rf volumes/zookeeper/transactions/*

echo -e "${GREEN}¡Limpieza completada!${NC}"

# --- Inicio Secuencial ---

echo -e "${BLUE}1. Iniciando Postgres...${NC}"
docker compose -f common.yml -f postgres.yml up -d
sleep 5 # Esperamos un poco para que el puerto esté listo

echo -e "${BLUE}2. Iniciando Zookeeper...${NC}"
docker compose -f common.yml -f zookeeper.yml up -d
sleep 5

echo -e "${BLUE}3. Iniciando Kafka Cluster...${NC}"
docker compose -f common.yml -f kafka_cluster.yml up -d
sleep 10 # Kafka tarda un poco más en registrarse en Zookeeper

echo -e "${BLUE}4. Ejecutando Init Kafka (Tópicos)...${NC}"
docker compose -f common.yml -f init_kafka.yml up

echo -e "${GREEN}Infraestructura levantada con éxito.${NC}"