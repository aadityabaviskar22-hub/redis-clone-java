import socket
import time


# Send a Redis command using RESP
def send_command(client, *args):
    request = f"*{len(args)}\r\n".encode()

    for arg in args:
        data = arg.encode("utf-8")
        request += f"${len(data)}\r\n".encode()
        request += data + b"\r\n"

    client.sendall(request)


# Read the complete Redis response
def read_response(reader):
    line = reader.readline()

    if not line:
        raise ConnectionError("Server disconnected")

    if line.startswith(b"$"):
        length = int(line[1:-2])

        if length == -1:
            return None

        data = reader.read(length)
        reader.read(2)

        return data.decode("utf-8")

    return line[1:-2].decode("utf-8")


def execute(client, reader, *args):
    send_command(client, *args)
    return read_response(reader)


def check(name, actual, expected):
    if actual == expected:
        print(f"[PASS] {name}")
    else:
        raise AssertionError(
            f"[FAIL] {name}: Expected {expected}, got {actual}"
        )


with socket.create_connection(("127.0.0.1", 6379), timeout=5) as client:

    reader = client.makefile("rb")

    print("Connected to Java Redis Server\n")

    # Test 1: PING
    check("PING", execute(client, reader, "PING"), "PONG")

    # Test 2: Multiple PING commands
    for i in range(3):
        check(f"PING {i + 1}",
              execute(client, reader, "PING"), "PONG")

    # Test 3: ECHO
    check("ECHO",
          execute(client, reader, "ECHO", "Hello World"),
          "Hello World")

    # Test 4: SET
    check("SET",
          execute(client, reader, "SET", "name", "Aaditya"),
          "OK")

    # Test 5: GET
    check("GET",
          execute(client, reader, "GET", "name"),
          "Aaditya")

    # Test 6: Missing key
    check("Missing key",
          execute(client, reader, "GET", "unknown"),
          None)

    # Test 7: Overwrite value
    execute(client, reader, "SET", "name", "Java Developer")

    check("Overwrite value",
          execute(client, reader, "GET", "name"),
          "Java Developer")

    # Test 8: Key expiration
    execute(client, reader, "SET", "city", "Pune", "PX", "1000")

    check("Before expiration",
          execute(client, reader, "GET", "city"),
          "Pune")

    time.sleep(1.5)

    check("After expiration",
          execute(client, reader, "GET", "city"),
          None)

    # Test 9: Multiple connected clients
    with socket.create_connection(
            ("127.0.0.1", 6379), timeout=5) as client2:

        reader2 = client2.makefile("rb")

        check("Second client PING",
              execute(client2, reader2, "PING"),
              "PONG")

        check("Shared database",
              execute(client2, reader2, "GET", "name"),
              "Java Developer")

        check("First client still active",
              execute(client, reader, "PING"),
              "PONG")

    print("\nAll local Redis tests passed successfully!")