import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class RESPParser {

    private static final int MAX_ARGUMENTS = 1024;
    private static final int MAX_BULK_SIZE = 1024 * 1024;

    // Read a RESP line
    private static String readLine(InputStream input)
            throws IOException {

        StringBuilder line = new StringBuilder();

        int b;

        while ((b = input.read()) != -1) {

            if (b == '\r') {

                if (input.read() != '\n') {
                    throw new IllegalArgumentException(
                            "Invalid line ending");
                }

                return line.toString();
            }

            if (line.length() >= 128) {
                throw new IllegalArgumentException(
                        "RESP header too long");
            }

            line.append((char) b);
        }

        if (line.length() == 0) {
            return null;
        }

        throw new IllegalArgumentException("Incomplete line");
    }

    // Parse and validate incoming commands
    public static String[] parseCommand(InputStream input)
            throws IOException {

        String header = readLine(input);

        if (header == null) {
            return null;
        }

        if (!header.startsWith("*")) {
            throw new IllegalArgumentException(
                    "Expected RESP array");
        }

        int count = Integer.parseInt(header.substring(1));

        if (count <= 0 || count > MAX_ARGUMENTS) {
            throw new IllegalArgumentException(
                    "Invalid array size");
        }

        String[] command = new String[count];

        for (int i = 0; i < count; i++) {

            String lengthLine = readLine(input);

            if (lengthLine == null ||
                    !lengthLine.startsWith("$")) {

                throw new IllegalArgumentException(
                        "Expected bulk string");
            }

            int length = Integer.parseInt(
                    lengthLine.substring(1));

            if (length < 0 || length > MAX_BULK_SIZE) {
                throw new IllegalArgumentException(
                        "Invalid bulk string size");
            }

            byte[] data = input.readNBytes(length);

            if (data.length != length) {
                throw new IllegalArgumentException(
                        "Incomplete command");
            }

            command[i] = new String(
                    data, StandardCharsets.UTF_8);

            if (input.read() != '\r' ||
                    input.read() != '\n') {

                throw new IllegalArgumentException(
                        "Invalid bulk string ending");
            }
        }

        return command;
    }

    // Send a RESP response
    public static void writeResponse(
            OutputStream output, String response)
            throws IOException {

        output.write(response.getBytes(
                StandardCharsets.UTF_8));
    }

    // Send an error response
    public static void writeError(
            OutputStream output, String message)
            throws IOException {

        writeResponse(output, "-ERR " + message + "\r\n");
    }

    // Send an argument error
    public static void writeArgumentError(
            OutputStream output, String command)
            throws IOException {

        writeError(output,
                "wrong number of arguments for '" +
                        command + "' command");
    }

    // Send a bulk string response
    public static void writeBulkString(
            OutputStream output, String value)
            throws IOException {

        byte[] data = value.getBytes(
                StandardCharsets.UTF_8);

        writeResponse(output, "$" + data.length + "\r\n");

        output.write(data);

        writeResponse(output, "\r\n");
    }
}