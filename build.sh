#!/bin/bash

# Build verification script for Credit Bureau Platform
# Usage: ./build.sh [clean|package|install|test]

set -e  # Exit on error

PROJECT_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BUILD_CMD="${1:-clean install}"

echo "======================================"
echo "Credit Bureau Platform - Build Script"
echo "======================================"
echo ""
echo "Build Command: mvn $BUILD_CMD -DskipTests"
echo "Project Root: $PROJECT_ROOT"
echo ""

# Check Maven installed
if ! command -v mvn &> /dev/null; then
    echo "ERROR: Maven not found. Please install Maven 3.8+ and add to PATH"
    exit 1
fi

# Check Java installed
if ! command -v java &> /dev/null; then
    echo "ERROR: Java not found. Please install Java 17+ and add to PATH"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -n 1)
echo "✓ Java found: $JAVA_VERSION"

MAVEN_VERSION=$(mvn --version | head -n 1)
echo "✓ Maven found: $MAVEN_VERSION"
echo ""

# Navigate to project root
cd "$PROJECT_ROOT"

# Clean previous build (if 'clean' in command)
if [[ "$BUILD_CMD" == *"clean"* ]]; then
    echo "Cleaning previous build artifacts..."
    rm -rf target/
    find . -name "target" -type d -exec rm -rf {} + 2>/dev/null || true
fi

echo ""
echo "Starting Maven build..."
echo "======================================"
echo ""

# Run Maven build
if mvn $BUILD_CMD -DskipTests; then
    echo ""
    echo "======================================"
    echo "✓ BUILD SUCCESSFUL"
    echo "======================================"
    echo ""

    # Show module information
    echo "Modules built:"
    for module in commons eureka-server config-server customer-service credit-score-service loan-eligibility-service report-service api-gateway; do
        if [ -d "$module/target" ]; then
            JAR_FILE=$(find "$module/target" -name "*.jar" -type f 2>/dev/null | head -1)
            if [ -n "$JAR_FILE" ]; then
                JAR_SIZE=$(du -h "$JAR_FILE" | cut -f1)
                echo "  ✓ $module ($JAR_SIZE)"
            fi
        fi
    done

    echo ""
    echo "Next steps:"
    echo "  1. Start Docker containers:    docker-compose up --build"
    echo "  2. Or start services locally:  cd customer-service && mvn spring-boot:run"
    echo "  3. Access API Gateway:         http://localhost:8080"
    echo "  4. View Eureka Dashboard:      http://localhost:8761"
    echo ""

    exit 0
else
    echo ""
    echo "======================================"
    echo "✗ BUILD FAILED"
    echo "======================================"
    echo ""
    echo "Please check the errors above and run again with:"
    echo "  mvn clean install"
    echo ""
    exit 1
fi

