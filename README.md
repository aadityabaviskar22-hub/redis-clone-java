
# JRedis - Redis Clone in Java

A lightweight, multithreaded Redis clone built in Java to explore database internals, network programming, concurrency, and backend system design.

![Java](https://img.shields.io/badge/Java-25-orange)
![Python](https://img.shields.io/badge/Python-Testing-blue)
![Maven](https://img.shields.io/badge/Build-Maven-red)
![Tests](https://img.shields.io/badge/Tests-23%2F23-brightgreen)
![Version](https://img.shields.io/badge/Version-1.0.0-blue)

## Overview

JRedis is an educational implementation of a subset of Redis, an in-memory key-value database.

The project implements TCP socket communication, Redis Serialization Protocol (RESP), concurrent client handling, thread-safe storage, key expiration, and command validation using Java's standard library.

The primary goal is to understand how databases and network-based backend systems work internally.

## Features

- TCP server running on port 6379
- RESP command parsing and response encoding
- Multiple simultaneous client connections
- Thread-safe in-memory key-value storage
- Key insertion, retrieval, and updates
- Time-to-live (TTL) using millisecond expiration
- Lazy expiration of expired keys
- Command argument validation
- Protocol error handling
- Modular object-oriented architecture
- Automated functional and error-handling tests
- Executable JAR packaging using Maven
- Independent execution without CodeCrafters tooling

## Supported Commands

| Command | Description | Example |
|---------|-------------|---------|
| PING | Check server availability | `PING` |
| PING message | Return a message | `PING hello` |
| ECHO | Return the supplied message | `ECHO Hello` |
| SET | Store a key-value pair | `SET name Aaditya` |
| GET | Retrieve a stored value | `GET name` |
| SET PX | Store a value with expiration | `SET city Pune PX 5000` |

## System Architecture

```mermaid
flowchart TD
    M[Main] --> B[RedisServer]
    A[Redis Clients] <-->|TCP / RESP| B
    B --> C[ClientHandler 1]
    B --> D[ClientHandler 2]
    B --> E[ClientHandler N]
    C --> F[RESPParser]
    D --> F
    E --> F
    C --> G[Shared RedisStore]
    D --> G
    E --> G
    G --> H[ConcurrentHashMap]
    H --> I[RedisValue]
```

## Architecture Components

| Component | Responsibility |
|-----------|----------------|
| Main.java | Application entry point |
| RedisServer.java | TCP server and client thread management |
| ClientHandler.java | Command execution and validation |
| RESPParser.java | Protocol parsing and response encoding |
| RedisStore.java | Thread-safe database operations |
| RedisValue.java | Value and expiration management |

## Technology Stack

| Technology | Purpose |
|------------|---------|
| Java 25 | Core server implementation |
| Java Socket API | TCP network communication |
| ConcurrentHashMap | Thread-safe storage |
| Java Threads | Concurrent client handling |
| Apache Maven | Build and executable JAR packaging |
| Python | Automated integration testing |
| Git | Version control |
| IntelliJ IDEA | Development environment |

## Project Structure

```text
redis-clone-java/
|
|-- src/
|   |-- main/
|       |-- java/
|           |-- Main.java
|           |-- RedisServer.java
|           |-- ClientHandler.java
|           |-- RESPParser.java
|           |-- RedisStore.java
|           |-- RedisValue.java
|
|-- test_redis.py
|-- test_errors.py
|-- pom.xml
|-- README.md
|-- .gitignore
```

## Getting Started

### Prerequisites

- Java JDK 25
- Apache Maven
- Python 3 (for testing)
- Git
- IntelliJ IDEA (optional)

Development and testing were performed using Java 25.0.2, Maven 3.10.3, Python 3.13, and Windows.

### 1. Clone the Repository

```bash
git clone https://github.com/aadityabaviskar22-hub/redis-clone-java.git
cd redis-clone-java
```

Repository access is required while the repository is private.

### 2. Build Using Maven

```bash
mvn clean package
```

Expected build result:

```text
[INFO] BUILD SUCCESS
```

The executable JAR is generated at:

```text
target/jredis-1.0.0.jar
```

### 3. Start the Server

```bash
java -jar target/jredis-1.0.0.jar
```

Expected output:

```text
Redis server started on port 6379
```

Keep the server running while executing the tests.

If port 6379 is already occupied, stop the existing server before starting JRedis.

### Alternative: Run Without Maven

Compile the Java source files:

```bash
javac -d out src/main/java/*.java
```

Start the server:

```bash
java -cp out Main
```

### Alternative: Run Using IntelliJ IDEA

1. Open the project in IntelliJ IDEA.
2. Import pom.xml as a Maven project.
3. Configure Java JDK 25.
4. Navigate to src/main/java/Main.java.
5. Run the main method.

## Example Usage

If redis-cli is installed, connect to the server:

```bash
redis-cli -h 127.0.0.1 -p 6379
```

Example commands and responses:

```text
> PING
PONG

> ECHO "Hello World"
"Hello World"

> SET name Aaditya
OK

> GET name
"Aaditya"

> GET unknown
(nil)

> SET city Pune PX 5000
OK
```

The city key expires after approximately five seconds.

## Automated Testing

The project includes two independent Python test scripts that communicate directly with the Java server using TCP sockets and RESP-formatted requests.

No external Python packages are required.

Start the server in one terminal and execute the following tests in a second terminal.

### Functional Testing

```bash
python test_redis.py
```

The functional test suite verifies:

- PING and repeated commands
- ECHO command
- SET and GET operations
- Missing keys
- Value overwriting
- Key expiration
- Multiple client connections
- Shared database access
- Connection continuity

Result: **14 out of 14 checks passed.**

### Error-Handling Testing

```bash
python test_errors.py
```

The error-handling test suite verifies:

- Missing command arguments
- Invalid expiration values
- Negative expiration durations
- Zero expiration durations
- Invalid SET syntax
- Unknown commands
- Connection stability after invalid commands

Result: **9 out of 9 checks passed.**

### Test Summary

| Test Suite | Checks | Passed | Failed |
|------------|--------|--------|--------|
| Functional testing | 14 | 14 | 0 |
| Error-handling testing | 9 | 9 | 0 |
| **Total** | **23** | **23** | **0** |

All 23 local test checks passed against the independently packaged Maven JAR.

The original implementation also passed all seven core CodeCrafters challenge stages before the modular architecture refactoring.

The Python tests are executed separately and are not automatically invoked by Maven.

## Technical Concepts Implemented

### TCP Socket Programming

The server uses Java ServerSocket and Socket classes to establish communication with clients over TCP.

### Multithreading

Each connected client is handled by a separate thread, allowing multiple clients to communicate concurrently.

### Thread-Safe Storage

ConcurrentHashMap provides shared, thread-safe key-value storage across client threads.

### Redis Serialization Protocol

RESP requests are parsed into Java string arrays. Responses are encoded using RESP-compatible simple strings, bulk strings, null values, and errors.

### Lazy Expiration

Each stored value can have an expiration timestamp. Expired entries are removed when accessed.

### Object-Oriented Design

The implementation separates networking, command execution, protocol parsing, and storage into individual classes following the Single Responsibility Principle.

### Error Handling

Invalid commands return meaningful error responses. Malformed protocol requests terminate the affected client connection.

### Build Management

Maven manages compilation and packages the application into an executable JAR, allowing the server to run independently of an IDE.

## Known Limitations

This is an educational Redis implementation, not a production-ready replacement for Redis.

- Data is lost when the server restarts.
- Only a subset of Redis commands is supported.
- Expiration cleanup is performed lazily.
- There is no authentication or TLS encryption.
- Client threads are not bounded.
- Storage is not fully binary-safe.
- Aggregate request size is not explicitly limited.
- Comprehensive load and malformed-packet testing has not yet been performed.
- Official CodeCrafters tests have not been rerun after refactoring.

Run the server only in a trusted development environment. The server binds to available network interfaces. Do not expose it to the public internet.

## Future Improvements

- [ ] DEL, EXISTS, and INCR commands
- [ ] EXPIRE and TTL commands
- [ ] Background expiration cleanup
- [ ] Bounded thread pool
- [ ] Binary-safe storage
- [ ] RDB or AOF persistence
- [ ] Authentication and access control
- [ ] Configurable bind address and port
- [ ] Performance benchmarking
- [ ] Docker support
- [ ] Continuous integration

## Learning Outcomes

Through this project, I explored:

- Database internals
- Backend system architecture
- Network protocols
- TCP socket programming
- Java concurrency
- Thread-safe data structures
- Object-oriented programming
- Automated integration testing
- Maven build lifecycle
- Executable JAR packaging
- Git-based software development

## Acknowledgements

This project was developed as a learning exercise using the CodeCrafters Build Your Own Redis challenge and learning resources from Reinventing D Wheel.

- [CodeCrafters](https://codecrafters.io/)
- [Reinventing D Wheel - Redis Implementation Tutorial](https://www.youtube.com/watch?v=04-lBU8k-5g)
- [Redis Official Website](https://redis.io/)
- [Redis Protocol Specification](https://redis.io/docs/latest/develop/reference/protocol-spec/)

This is an independent educational implementation and is not affiliated with the official Redis project.

## Author

**Aaditya Baviskar**

B.Tech Computer Science and Engineering

Interests: Backend Engineering, Cloud Computing, Artificial Intelligence, and System Design.

[GitHub Profile](https://github.com/aadityabaviskar22-hub)
