package com.Ecommerce.Trends.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Service to manage uploading files to a remote storage provider.
 */
@Service
public class FileUploadService {

    @Value("${FILE_ZONE}")
    private String storageBucket;

    @Value("${FILE_UPLOAD_API_KEY}")
    private String accessKey;

    @Value("${FILE_UPLOAD_HOST_URL}")
    private String hostUrl;

    /**
     * Uploads the given file using HTTP PUT to the external storage zone.
     * Returns the HTTP status code of the operation.
     */
    public int uploadFile(MultipartFile file, String targetFileName) {
        try {
            String fullEndpoint = String.format("%s/%s/%s", hostUrl, storageBucket, targetFileName);
            URL uploadUrl = new URL(fullEndpoint);

            HttpURLConnection httpConnection = (HttpURLConnection) uploadUrl.openConnection();
            httpConnection.setRequestMethod("PUT");
            httpConnection.setRequestProperty("AccessKey", accessKey);
            httpConnection.setRequestProperty("Content-Type", "application/octet-stream");
            httpConnection.setDoOutput(true);

            // Stream the file contents in chunks
            try (BufferedInputStream inStream = new BufferedInputStream(file.getInputStream());
                 BufferedOutputStream outStream = new BufferedOutputStream(httpConnection.getOutputStream())) {

                byte[] dataChunk = new byte[8192];
                int readBytes;
                while ((readBytes = inStream.read(dataChunk)) != -1) {
                    outStream.write(dataChunk, 0, readBytes);
                }
            }

            return httpConnection.getResponseCode();

        } catch (Exception ex) {
            System.err.println("Upload failed: " + ex.getMessage());
            return 500;
        }
    }
}
