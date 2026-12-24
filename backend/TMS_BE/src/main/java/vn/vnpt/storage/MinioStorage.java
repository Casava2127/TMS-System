package vn.vnpt.storage;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * Lưu trữ file trên MinIO (A.6.13) — dùng cho ảnh học viên (ĐT2) và bản sao chứng chỉ (ĐT10).
 * <p>Client tạo lazy để ứng dụng vẫn khởi động được khi chưa cấu hình/được kết nối MinIO;
 * lỗi kết nối được bọc {@link StorageException} để tầng Service quy về ApiResult.
 */
@Component
public class MinioStorage {

    @Value("${object-storage.url:http://127.0.0.1:9000}")
    private String url;

    @Value("${object-storage.access-key:minioadmin}")
    private String accessKey;

    @Value("${object-storage.secret-key:minioadmin}")
    private String secretKey;

    @Value("${object-storage.bucket:tms}")
    private String bucket;

    private volatile MinioClient client;

    private MinioClient client() {
        if (client == null) {
            synchronized (this) {
                if (client == null) {
                    client = MinioClient.builder().endpoint(url).credentials(accessKey, secretKey).build();
                }
            }
        }
        return client;
    }

    private void ensureBucket() throws Exception {
        MinioClient c = client();
        boolean found = c.bucketExists(BucketExistsArgs.builder().bucket(bucket).build());
        if (!found) {
            c.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
        }
    }

    /**
     * Upload mảng byte lên MinIO với tên object cho trước.
     *
     * @return URL tương đối {@code <url>/<bucket>/<object>} để lưu vào CSDL.
     */
    public String upload(String objectName, byte[] data, String contentType) {
        try {
            ensureBucket();
            try (InputStream is = new ByteArrayInputStream(data)) {
                client().putObject(PutObjectArgs.builder()
                        .bucket(bucket)
                        .object(objectName)
                        .stream(is, data.length, -1)
                        .contentType(contentType != null ? contentType : "application/octet-stream")
                        .build());
            }
            return url + "/" + bucket + "/" + objectName;
        } catch (Exception e) {
            throw new StorageException("Lỗi lưu file lên MinIO: " + e.getMessage(), e);
        }
    }

    /** Tải nội dung object từ MinIO về mảng byte. */
    public byte[] download(String objectName) {
        try (InputStream is = client().getObject(GetObjectArgs.builder()
                .bucket(bucket).object(objectName).build());
             java.io.ByteArrayOutputStream bos = new java.io.ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = is.read(buf)) != -1) {
                bos.write(buf, 0, n);
            }
            return bos.toByteArray();
        } catch (Exception e) {
            throw new StorageException("Lỗi tải file từ MinIO: " + e.getMessage(), e);
        }
    }

    public String getBucket() {
        return bucket;
    }
}
