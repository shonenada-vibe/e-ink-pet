.PHONY: setup build test lint clean install run

# Setup development environment
setup:
	./setup.sh

# Build debug APK
build:
	./gradlew assembleDebug --no-daemon

# Build release APK
release:
	./gradlew assembleRelease --no-daemon

# Run unit tests
test:
	./gradlew test --no-daemon

# Run lint checks
lint:
	./gradlew lint --no-daemon

# Clean build artifacts
clean:
	./gradlew clean --no-daemon

# Install debug APK on connected device
install:
	./gradlew installDebug --no-daemon

# Build and install
run: build install
