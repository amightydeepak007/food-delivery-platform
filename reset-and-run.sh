#!/usr/bin/env bash
set -e

SERVICES=(
  "discovery-server"
  "api-gateway"
  "user-service"
  "restaurant-service"
  "order-service"
  "payment-service"
  "delivery-service"
  "notification-service"
)

echo "=== 1. Stopping running Spring Boot services ==="
pkill -f "com.microservices.food" || true
pkill -f "spring-boot:run" || true

echo "=== 2. Tearing down Docker containers & wiping volumes ==="
docker compose down -v --remove-orphans

echo "=== 3. Starting Docker infrastructure ==="
docker compose up -d

echo "=== 4. Waiting for Postgres ==="
until docker compose exec -T postgres pg_isready -U foodapp_user -d postgres > /dev/null 2>&1; do
  sleep 2
done
echo "Postgres is ready!"

echo "=== 5. Waiting for Kafka 3-broker quorum ==="
until docker compose exec -T kafka-1 kafka-broker-api-versions --bootstrap-server localhost:9092 > /dev/null 2>&1; do
  sleep 2
done
echo "Kafka cluster is ready!"

echo "=== 6. Building all modules from root POM (includes common-events) ==="
mvn clean package -DskipTests

echo "=== 7. Starting Spring Boot services one by one ==="
mkdir -p logs
for svc in "${SERVICES[@]}"; do
  JAR_FILE=$(find "$svc/target" -maxdepth 1 -name "*.jar" ! -name "*.original" | head -n 1)
  echo "Starting $svc ($JAR_FILE)..."
  nohup java -jar "$JAR_FILE" > "logs/$svc.log" 2>&1 &

  if [ "$svc" == "discovery-server" ]; then
    echo "Waiting for Eureka Discovery Server on port 8761..."
    until curl -sf http://localhost:8761/actuator/health > /dev/null 2>&1; do
      sleep 2
    done
    echo "Eureka is UP!"
  else
    sleep 6
  fi
done

echo "=== 8. Verifying all 7 client services registered in Eureka ==="
EXPECTED_APPS=("API-GATEWAY" "USER-SERVICE" "RESTAURANT-SERVICE" "ORDER-SERVICE" "PAYMENT-SERVICE" "DELIVERY-SERVICE" "NOTIFICATION-SERVICE")
for app in "${EXPECTED_APPS[@]}"; do
  echo -n "Waiting for $app in Eureka... "
  until curl -sf "http://localhost:8761/eureka/apps/$app" > /dev/null 2>&1; do
    sleep 2
  done
  echo "REGISTERED"
done

echo "=== Platform Ready for Testing! ==="
echo "Eureka UI  : http://localhost:8761"
echo "AKHQ UI    : http://localhost:8089"
echo "Mailpit UI : http://localhost:8025"
