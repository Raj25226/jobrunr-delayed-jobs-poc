package poc.processor;

public interface UserJob {
    void execute(String userId, String id, long dueMillis);
}
