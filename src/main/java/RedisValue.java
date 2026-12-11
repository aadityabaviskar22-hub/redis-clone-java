public class RedisValue {

    private final String value;
    private final long expiryTime;

    public RedisValue(String value, long expiryTime) {
        this.value = value;
        this.expiryTime = expiryTime;
    }

    public String getValue() {
        return value;
    }

    public boolean isExpired() {
        return expiryTime != -1 &&
                System.currentTimeMillis() >= expiryTime;
    }
}
