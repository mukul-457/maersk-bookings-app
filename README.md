# 🚢 Maersk Container Bookings API

A reactive Spring Boot WebFlux application for managing container bookings in the Maersk shipping system.

## 🛠️ Tech Stack

- **Java**: 17
- **Spring Boot**: 3.5.7
- **Spring WebFlux**: Reactive web framework
- **Spring Data MongoDB Reactive**: Reactive MongoDB integration
- **Spring Security**: HTTP Basic Authentication
- **Maven**: Build tool and dependency management

## 🚀 Getting Started

### Prerequisites
- Docker and Docker Compose
- Java 17 (for local development)
- Maven 3.6+ (for local development)

### Running with Docker Compose

#### Step 1: Start MongoDB Cluster
```bash
cd docker-compose
docker-compose -f common.yml -f mongo-cluster.yml up -d
```
⏳ **Wait for 2 minutes** to let MongoDB cluster initialize properly.

#### Step 2: Start Bookings Application
```bash
docker-compose -f common.yml -f bookings-app.yml up -d
```

#### Verify Services
```bash
# Check all containers are running
docker ps

# Check application logs
docker logs maersk-bookings-app
```

## 📡 API Endpoints

### Base URL
```
http://localhost:8181/api/bookings
```

### Authentication
All booking endpoints require **HTTP Basic Authentication**:
- **Username**: `maersk-user`
- **Password**: `booking123`

### Booking Endpoints

#### Check Container Availability
```http
POST /api/bookings/check-available
Content-Type: application/json
Authorization: Basic bWFlcnNrLXVzZXI6Ym9va2luZzEyMw==

{
  "containerSize": 20,
  "containerType": "DRY",
  "origin": "SHANGHAI",
  "destination": "ROTTERDAM",
  "quantity": 5
}
```

#### Create New Booking
```http
POST /api/bookings/create-booking
Content-Type: application/json
Authorization: Basic bWFlcnNrLXVzZXI6Ym9va2luZzEyMw==

{
  "containerSize": 40,
  "containerType": "REEFER",
  "origin": "HAMBURG",
  "destination": "NEW_YORK",
  "quantity": 3,
  "timestamp": "2025-11-05T10:30:00Z"
}
```

## 📚 API Documentation

### Swagger UI (Interactive Documentation)
```
http://localhost:8181/api/bookings/swagger-ui/index.html
```

### OpenAPI Specification
- **JSON Format**: `http://localhost:8181/api/bookings/v3/api-docs`
- **YAML Format**: `http://localhost:8181/api/bookings/v3/api-docs.yaml`

## 🧪 Testing

### Postman Collection
A comprehensive Postman collection is available at the root directory:
```
maersk-tests.postman_collection.json
```

Import this collection into Postman to test all API endpoints with pre-configured requests and authentication.

### Quick Health Check
```bash
curl http://localhost:8181/api/bookings/v3/api-docs
```

## 🏗️ Architecture

- **Reactive Architecture**: Built with Spring WebFlux for non-blocking I/O
- **MongoDB Replica Set**: 3-node MongoDB cluster for high availability
- **Microservices Ready**: Containerized application with Docker
- **API-First Design**: Comprehensive OpenAPI documentation
- **Security**: HTTP Basic Authentication with Spring Security

## 🔧 Development

### Local Development Setup
```bash
# Clone the repository
git clone <repository-url>

# Build the application
mvn clean package

# Run locally (requires local MongoDB)
java -jar bookings-backend-api/target/bookings-backend-api-0.0.1-SNAPSHOT.jar
```

### Docker Build
```bash
# Build Docker image
docker build -t maersk-bookings-app .
```

## 📝 Container Types & Validation

### Supported Container Types
- **DRY**: Standard containers for general cargo
- **REEFER**: Refrigerated containers for temperature-controlled cargo

### Container Sizes
- **20 feet**: Standard 20-foot containers
- **40 feet**: Standard 40-foot containers

### Port Code Format
- Length: 5-20 characters
- Format: Uppercase letters and underscores only
- Examples: `SHANGHAI`, `ROTTERDAM`, `NEW_YORK`, `HAMBURG`

## 🎯 Features

- ✅ **Container Availability Checking**
- ✅ **Booking Creation with Unique References**
- ✅ **Input Validation & Error Handling**
- ✅ **MongoDB Integration with Replica Set**
- ✅ **Reactive Programming with WebFlux**
- ✅ **HTTP Basic Authentication**
- ✅ **Comprehensive API Documentation**
- ✅ **Docker Containerization**
- ✅ **Health Checks & Monitoring**

---

🚢 **Happy Shipping with Maersk!** 🌊
