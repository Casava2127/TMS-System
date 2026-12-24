package vn.vnpt.storage;

/**
 * Ngoại lệ tầng lưu trữ file (MinIO) — A.6.13.
 */
public class StorageException extends RuntimeException {

    public StorageException(String message, Throwable cause) {
        super(message, cause);
    }

    public StorageException(String message) {
        super(message);
    }
}
