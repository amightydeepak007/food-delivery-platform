#!/bin/bash
set -e

MODULES=(
  "discovery-server"
  "api-gateway"
  "user-service"
  "restaurant-service"
  "order-service"
  "payment-service"
  "delivery-service"
  "notification-service"
  "ui-application"
)

echo "1. Ensuring every module has a Java 21 Dockerfile..."
for MODULE in "${MODULES[@]}"; do
  if [ ! -f "./${MODULE}/Dockerfile" ]; then
    echo "   Creating Dockerfile for ${MODULE}..."
    cat << 'DOCKERFILE' > "./${MODULE}/Dockerfile"
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/*.jar app.jar
ENTRYPOINT ["java", "-XX:+UseZGC", "-jar", "app.jar"]
DOCKERFILE
  fi
done

echo "2. Building all Maven JARs..."
mvn clean package -DskipTests

CONTEXT=$(kubectl config current-context)
echo "3. Active Kubernetes context: $CONTEXT"

for MODULE in "${MODULES[@]}"; do
  IMAGE="food-delivery/${MODULE}:latest"
  echo "   Building Docker image: $IMAGE"
  docker build -t "$IMAGE" "./${MODULE}"

  if [[ "$CONTEXT" == *"minikube"* ]]; then
    echo "   Loading $IMAGE into Minikube..."
    minikube image load "$IMAGE"
  elif [[ "$CONTEXT" == *"kind"* ]]; then
    echo "   Loading $IMAGE into Kind..."
    kind load docker-image "$IMAGE"
  fi
done

echo "4. Deploying Helm chart to namespace 'food-delivery'..."
helm upgrade --install food-delivery ./helm/food-delivery-platform \
  -f ./helm/food-delivery-platform/values-local.yaml --namespace food-delivery \
  --create-namespace

echo "Done! Monitor startup with: kubectl get pods -n food-delivery -w"
