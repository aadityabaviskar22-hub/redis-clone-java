import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.BufferedInputStream;
import java.net.Socket;
import java.util.Locale;

public class ClientHandler implements Runnable {

    private final Socket clientSocket;
    private final RedisStore store;

    // Constructor
    public ClientHandler(Socket clientSocket, RedisStore store) {

        this.clientSocket = clientSocket;
        this.store = store;
    }

    // Handle individual client connections
    @Override
    public void run() {

        try (Socket socket = clientSocket) {

            InputStream input = new BufferedInputStream(
                    socket.getInputStream());

            OutputStream output = socket.getOutputStream();

            while (true) {

                String[] command;

                try {

                    command = RESPParser.parseCommand(input);

                } catch (IllegalArgumentException e) {

                    RESPParser.writeError(output, "Protocol error");

                    output.flush();
                    break;
                }

                if (command == null) {
                    break;
                }

                executeCommand(command, output);

                output.flush();
            }

        } catch (IOException e) {

            System.out.println("Client error: " + e.getMessage());
        }
    }

    // Identify and execute Redis commands
    private void executeCommand(
            String[] command, OutputStream output)
            throws IOException {

        String commandName =
                command[0].toUpperCase(Locale.ROOT);

        switch (commandName) {

            case "PING":

                if (command.length == 1) {

                    RESPParser.writeResponse(output, "+PONG\r\n");

                } else if (command.length == 2) {

                    RESPParser.writeBulkString(output, command[1]);

                } else {

                    RESPParser.writeArgumentError(output, "ping");
                }

                break;

            case "ECHO":

                if (command.length != 2) {

                    RESPParser.writeArgumentError(output, "echo");
                    break;
                }

                RESPParser.writeBulkString(output, command[1]);

                break;

            case "SET":

                handleSet(command, output);
                break;

            case "GET":

                handleGet(command, output);
                break;

            default:

                RESPParser.writeError(output, "unknown command");
        }
    }

    // Handle SET command
    private void handleSet(
            String[] command, OutputStream output)
            throws IOException {

        if (command.length < 3) {

            RESPParser.writeArgumentError(output, "set");
            return;
        }

        if (command.length != 3 && command.length != 5) {

            RESPParser.writeError(output, "syntax error");
            return;
        }

        String key = command[1];
        String value = command[2];

        long expiryTime = -1;

        if (command.length == 5) {

            if (!command[3].equalsIgnoreCase("PX")) {

                RESPParser.writeError(output, "syntax error");
                return;
            }

            try {

                long duration = Long.parseLong(command[4]);

                if (duration <= 0) {

                    RESPParser.writeError(output,
                            "invalid expire time in 'set' command");

                    return;
                }

                expiryTime = Math.addExact(
                        System.currentTimeMillis(), duration);

            } catch (NumberFormatException | ArithmeticException e) {

                RESPParser.writeError(output,
                        "invalid expire time in 'set' command");

                return;
            }
        }

        store.set(key, value, expiryTime);

        RESPParser.writeResponse(output, "+OK\r\n");
    }

    // Handle GET command
    private void handleGet(
            String[] command, OutputStream output)
            throws IOException {

        if (command.length != 2) {

            RESPParser.writeArgumentError(output, "get");
            return;
        }

        String value = store.get(command[1]);

        if (value == null) {

            RESPParser.writeResponse(output, "$-1\r\n");

        } else {

            RESPParser.writeBulkString(output, value);
        }
    }
}