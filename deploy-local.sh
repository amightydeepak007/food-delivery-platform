#!/bin/bash
set -e

JAVA_MODULES=(
  "discovery-server"
  "api-gateway"
  "user-service"
  "restaurant-service"
  "order-service"
  "payment-service"
  "delivery-service"
  "notification-service"
)

echo "1. Building all Maven JARs..."
mvn clean package -DskipTests

CONTEXT=$(kubectl config current-context)
echo "2. Active Kubernetes context: $CONTEXT"

for MODULE in "${JAVA_MODULES[@]}"; do
  IMAGE="food-delivery/${MODULE}:latest"
  echo "   Building $IMAGE using centralized Dockerfile..."
  docker build --build-arg SERVICE_NAME="$MODULE" -t "$IMAGE" .

  if [[ "$CONTEXT" == *"minikube"* ]]; then
    minikube image load "$IMAGE"
  elif [[ "$CONTEXT" == *"kind"* ]]; then
    kind load docker-image "$IMAGE"
  fi
done

echo "   Building food-delivery/ui-application:latest..."
docker build -t food-delivery/ui-application:latest ./ui-application

echo "3. Deploying Helm chart to namespace 'food-delivery'..."
helm upgrade --install food-delivery ./helm/food-delivery-platform \
  -f ./helm/food-delivery-platform/values-local.yaml \
  --namespace food-delivery \
  --create-namespace

echo "Done! Monitor startup with: kubectl get pods -n food-delivery -w"
