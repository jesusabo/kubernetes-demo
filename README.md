# Kubernetes Demo App

Aplicacion Spring Boot preparada para:

- ejecutarse localmente con perfiles
- construir una imagen Docker
- desplegarse en Kubernetes con `Deployment`, `Service`, `Ingress` y `HPA`
- consumir configuracion desde `ConfigMap` y `Secret`

## Endpoints

- `GET /`: devuelve informacion general de la app
- `GET /health`: endpoint para `livenessProbe` y `readinessProbe`
- `GET /config`: muestra la configuracion cargada, el perfil activo y una vista enmascarada de los secretos

## Perfiles

La app incluye estos perfiles de Spring Boot:

- `local`
- `dev`
- `prod`

Archivos:

- `src/main/resources/application.properties`
- `src/main/resources/application-local.properties`
- `src/main/resources/application-dev.properties`
- `src/main/resources/application-prod.properties`

## Ejecutar local

```powershell
$env:SPRING_PROFILES_ACTIVE="local"
$env:APP_NAME="kubernetes-demo"
$env:APP_MESSAGE="Probando Spring Boot en local"
$env:FEATURE_FLAG="true"
$env:API_KEY="mi-api-key-local"
$env:DB_PASSWORD="mi-password-local"
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://TU_HOST/TU_BD?sslmode=require&channelBinding=require"
$env:SPRING_DATASOURCE_USERNAME="TU_USUARIO"
$env:SPRING_DATASOURCE_PASSWORD="TU_PASSWORD"
$env:SPRING_JPA_HIBERNATE_DDL_AUTO="update"
mvn spring-boot:run
```

Luego prueba:

- [http://localhost:8080/](http://localhost:8080/)
- [http://localhost:8080/health](http://localhost:8080/health)
- [http://localhost:8080/config](http://localhost:8080/config)

## Docker

```powershell
docker build -t kubernetes-demo:local .
docker run --rm -p 8080:8080 `
  -e SPRING_PROFILES_ACTIVE=local `
  -e APP_NAME=kubernetes-demo `
  -e APP_MESSAGE="Hola desde Docker" `
  -e FEATURE_FLAG=true `
  -e API_KEY=local-api-key `
  -e DB_PASSWORD=local-password `
  kubernetes-demo:local
```

## Kubernetes

Aplica los manifiestos:

```powershell
kubectl apply -f k8s/configmap.yaml
kubectl apply -f k8s/secret.yaml
kubectl apply -f k8s/deployment.yaml
kubectl apply -f k8s/service.yaml
kubectl apply -f k8s/ingress.yaml
kubectl apply -f k8s/hpa.yaml
```

Si ya tenias la version anterior desplegada, reconstruye la imagen y reinicia el deployment:

```powershell
docker build -t kubernetes-demo:local .
kubectl rollout restart deployment/kubernetes-demo
kubectl rollout status deployment/kubernetes-demo
```

Si usas Minikube, puedes cargar la imagen local con:

```powershell
minikube image load kubernetes-demo:local
```

Si usas Docker Desktop con Kubernetes habilitado, normalmente basta con construir la imagen con el mismo daemon local.

## Variables esperadas

Desde `ConfigMap`:

- `SPRING_PROFILES_ACTIVE`
- `APP_NAME`
- `APP_ENV`
- `APP_MESSAGE`
- `FEATURE_FLAG`
- `PORT`
- `EXCHANGE`
- `EXCHANGE_BASE_URL`
- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_DRIVER_CLASS_NAME`
- `SPRING_JPA_HIBERNATE_DDL_AUTO`
- `SPRING_JPA_PROPERTIES_HIBERNATE_DIALECT`

Desde `Secret`:

- `API_KEY`
- `DB_PASSWORD`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
