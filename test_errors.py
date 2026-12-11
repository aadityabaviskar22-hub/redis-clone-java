import socket


def execute(client, reader, *args):

    request = f"*{len(args)}\r\n".encode()

    for arg in args:
        data = arg.encode("utf-8")
        request += f"${len(data)}\r\n".encode()
        request += data + b"\r\n"

    client.sendall(request)

    return reader.readline().decode("utf-8").strip()


def check(name, actual, expected):

    if actual != expected:
        raise AssertionError(
            f"[FAIL] {name}: {actual}"
        )

    print(f"[PASS] {name}")


with socket.create_connection(
        ("127.0.0.1", 6379), timeout=5) as client:

    reader = client.makefile("rb")

    print("Testing Redis error handling\n")

    check("SET missing value",
          execute(client, reader, "SET", "name"),
          "-ERR wrong number of arguments for 'set' command")

    check("GET missing key",
          execute(client, reader, "GET"),
          "-ERR wrong number of arguments for 'get' command")

    check("ECHO missing message",
          execute(client, reader, "ECHO"),
          "-ERR wrong number of arguments for 'echo' command")

    check("Invalid expiration",
          execute(client, reader, "SET", "name", "Aaditya", "PX", "abc"),
          "-ERR invalid expire time in 'set' command")

    check("Negative expiration",
          execute(client, reader, "SET", "name", "Aaditya", "PX", "-100"),
          "-ERR invalid expire time in 'set' command")

    check("Zero expiration",
          execute(client, reader, "SET", "name", "Aaditya", "PX", "0"),
          "-ERR invalid expire time in 'set' command")

    check("Invalid SET syntax",
          execute(client, reader, "SET", "name", "Aaditya", "XX"),
          "-ERR syntax error")

    check("Unknown command",
          execute(client, reader, "HELLO123"),
          "-ERR unknown command")

    check("Connection still active",
          execute(client, reader, "PING"),
          "+PONG")

    print("\nAll error-handling tests passed!")