import java.util.concurrent.ConcurrentHashMap;

public class RedisStore {

    private final ConcurrentHashMap<String, RedisValue>
            database = new ConcurrentHashMap<>();

    // Store a key-value pair
    public void set(String key, String value, long expiryTime) {

        database.put(key, new RedisValue(value, expiryTime));
    }

    // Retrieve a value using its key
    public String get(String key) {

        RedisValue storedValue = database.get(key);

        // Check whether the key exists
        if (storedValue == null) {
            return null;
        }

        // Check whether the value has expired
        if (storedValue.isExpired()) {

            database.remove(key, storedValue);

            return null;
        }

        return storedValue.getValue();
    }
}
