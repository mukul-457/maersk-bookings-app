# Simple single-stage Dockerfile for Maersk Bookings App
FROM maven:3.9.9-amazoncorretto-17

# Set working directory
WORKDIR /app

# Copy entire project
COPY . .

# Build the application (skip tests for faster build)
RUN mvn clean package -DskipTests

# Expose port 8181
EXPOSE 8181

# Run the application
CMD ["java", "-jar", "bookings-backend-api/target/bookings-backend-api-0.0.1-SNAPSHOT.jar"]
