package com.identity.verification.service;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.ObjectMetadata;
import com.amazonaws.services.s3.model.PutObjectRequest;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.Date;
import java.util.UUID;

@Service
public class S3Service {

    @Autowired private AmazonS3 amazonS3;

    @Value("${aws.s3.bucket}")
    private String bucket;

    public String uploadDocument(Long sessionId, String side, MultipartFile file) throws IOException {
        String ext = FilenameUtils.getExtension(file.getOriginalFilename());
        String key = "sessions/" + sessionId + "/" + side.toLowerCase() + "/" + UUID.randomUUID() + "." + ext;

        ObjectMetadata meta = new ObjectMetadata();
        meta.setContentType(file.getContentType());
        meta.setContentLength(file.getSize());
        amazonS3.putObject(new PutObjectRequest(bucket, key, file.getInputStream(), meta));
        return key;
    }

    public String getPresignedUrl(String key) {
        Date expiry = new Date(System.currentTimeMillis() + 3_600_000L);
        return amazonS3.generatePresignedUrl(bucket, key, expiry).toString();
    }

    public void deleteObject(String key) {
        amazonS3.deleteObject(bucket, key);
    }

    public String getBucket() { return bucket; }
}
