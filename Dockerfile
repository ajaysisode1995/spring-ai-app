# ==============================================================
#  Dockerfile — Production Container for AI Assistant Service
# ==============================================================
FROM eclipse-temurin:21-jre-alpine

LABEL maintainer="AI Platform Team <ai-team@company.com>"
LABEL description="Spring AI Assistant Service"
LABEL version="1.0.0"

WORKDIR /app

# Copy the built JAR
COPY target/spring-ai-assistant-1.0.0-SNAPSHOT.jar app.jar

# Non-root user for security
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
USER appuser

# Health check
HEALTHCHECK --interval=30s --timeout=10s --retries=3 \
  CMD wget --quiet --tries=1 --spider http://localhost:8080/actuator/health || exit 1

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0"]
