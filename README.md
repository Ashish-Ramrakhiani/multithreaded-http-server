# Multi-threaded HTTP Server

A high-performance, concurrent HTTP server implementation in Java featuring thread pool management, RESTful API endpoints, and a modern web interface. This project demonstrates advanced Java concurrency concepts, network programming, and full-stack web development skills.

## Technical Overview

This project implements a production-ready HTTP/1.1 server from scratch, showcasing expertise in:
- **Concurrent Programming**: Thread pool-based request handling with configurable pool size
- **Network Programming**: Low-level socket programming and HTTP protocol implementation
- **RESTful API Design**: JSON-based API endpoints with proper HTTP status codes
- **Security**: Input sanitization and directory traversal prevention
- **Resource Management**: Proper resource cleanup and memory management
- **Error Handling**: Comprehensive exception handling and custom error pages

## Architecture & Design Patterns

### Core Components

- **HttpServer.java**: Main server implementation with thread pool management
- **Request Handling**: Asynchronous request processing using ExecutorService
- **API Layer**: RESTful endpoints for server monitoring and statistics
- **Static File Serving**: Efficient file serving with MIME type detection
- **Web Interface**: Modern, responsive frontend with real-time features

### Key Technical Features

#### Concurrency & Performance
- Fixed-size thread pool for optimal resource utilization
- Thread-safe request counting using `AtomicLong`
- Non-blocking I/O operations with proper resource management
- Configurable pool size for different deployment scenarios

#### Security & Reliability
- Directory traversal attack prevention (`..` path sanitization)
- Input validation and error boundary handling
- Graceful degradation and comprehensive error responses
- CORS support for cross-origin requests

#### Monitoring & Observability
- Real-time server statistics and metrics
- Request tracking with unique identifiers
- Memory usage monitoring and uptime tracking
- Comprehensive logging for debugging and monitoring

## API Documentation

### Endpoints

| Endpoint | Method | Description | Response |
|----------|--------|-------------|----------|
| `/api/stats` | GET | Server statistics and metrics | JSON with request count, uptime, memory usage |
| `/api/time` | GET | Current server time with timezone | JSON with formatted time and timestamp |
| `/api/echo` | GET | Echo service for testing | JSON with method and timestamp |
| `/api/health` | GET | Health check endpoint | JSON with status and uptime |

### Example Response
```json
{
  "requests": 1247,
  "uptime": "3600 seconds",
  "activeThreads": 12,
  "startTime": "Mon Sep 22 10:30:00 PDT 2025",
  "currentTime": "Mon Sep 22 11:30:00 PDT 2025",
  "memoryUsed": "45231 KB",
  "memoryTotal": "131072 KB"
}
```

## Installation & Usage

### Prerequisites
- Java 17 or higher
- IntelliJ IDEA (recommended) or any Java IDE

### Quick Start

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd HttpServer
   ```

2. **Compile and run**
   ```bash
   javac -d out src/HttpServer.java
   java -cp out HttpServer
   ```

3. **Access the application**
    - Web Interface: `http://localhost:8080`
    - API Base URL: `http://localhost:8080/api/`

### Configuration

The server can be configured by modifying the constants in `HttpServer.java`:
- **Port**: Default 8080
- **Thread Pool Size**: Default 20 threads
- **Web Root**: `./webroot` directory

## Project Structure

```
HttpServer/
├── src/
│   └── HttpServer.java          # Main server implementation
├── webroot/                     # Static web content
│   ├── index.html              # Main web interface
│   ├── about.html              # About page
│   ├── style.css               # Styling
│   └── script.js               # Client-side JavaScript
├── .idea/                      # IntelliJ IDEA configuration
└── README.md
```

## Web Interface Features

The included web interface demonstrates:
- **Real-time Updates**: Live server statistics and time display
- **Interactive Testing**: Thread pool load testing capabilities
- **Modern UI/UX**: Responsive design with gradient backgrounds and animations
- **Form Handling**: Contact form with client-side validation
- **Browser Storage**: Visit counter using localStorage
- **Dynamic Content**: JavaScript-driven content manipulation

## Performance Characteristics

### Concurrency
- Handles multiple simultaneous connections efficiently
- Configurable thread pool prevents resource exhaustion
- Non-blocking request processing for optimal throughput

### Memory Management
- Efficient byte array handling for file transfers
- Proper resource cleanup with try-with-resources
- Memory usage monitoring and reporting

### Scalability
- Thread pool can be tuned for different workloads
- Stateless design enables horizontal scaling
- Efficient static file serving with proper caching headers

## Development Highlights

This project demonstrates several advanced software engineering practices:

1. **Clean Architecture**: Separation between HTTP handling, API logic, and file serving
2. **Error Handling**: Comprehensive exception handling with graceful degradation
3. **Code Quality**: Consistent formatting, meaningful variable names, and proper documentation
4. **Testing**: Built-in load testing capabilities and health check endpoints
5. **Security**: Input sanitization and attack vector prevention
6. **Monitoring**: Real-time metrics and logging for production readiness

## Technical Skills Demonstrated

- **Java Core**: Advanced OOP, exception handling, I/O streams, collections
- **Concurrency**: Thread pools, atomic operations, concurrent programming patterns
- **Network Programming**: Socket programming, HTTP protocol implementation
- **Web Development**: HTML5, CSS3, JavaScript ES6+, AJAX, DOM manipulation
- **API Design**: RESTful principles, JSON handling, proper HTTP status codes
- **Software Architecture**: Clean code principles, separation of concerns, modularity
- **DevOps**: Project structure, build configuration, deployment considerations

## Future Enhancements

Potential improvements that could be implemented:
- HTTPS/TLS support with certificate management
- Request routing framework with URL parameters
- Database integration with connection pooling
- Caching layer with TTL support
- Rate limiting and authentication middleware
- Docker containerization and Kubernetes deployment
- Comprehensive unit and integration test suite
- Configuration file support (YAML/JSON)
- Logging framework integration (SLF4J/Logback)
- Metrics collection and monitoring dashboard

## License

This project is available for educational and demonstration purposes.