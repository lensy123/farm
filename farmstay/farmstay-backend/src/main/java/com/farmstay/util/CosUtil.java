package com.farmstay.util;

import com.farmstay.config.properties.CosProperties;
import com.qcloud.cos.COSClient;
import com.qcloud.cos.ClientConfig;
import com.qcloud.cos.auth.BasicCOSCredentials;
import com.qcloud.cos.auth.COSCredentials;
import com.qcloud.cos.http.HttpProtocol;
import com.qcloud.cos.model.PutObjectRequest;
import com.qcloud.cos.model.PutObjectResult;
import com.qcloud.cos.region.Region;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Slf4j
@Component
public class CosUtil {

    private final CosProperties cosProperties;
    private final COSClient cosClient;

    public CosUtil(CosProperties cosProperties) {
        this.cosProperties = cosProperties;

        COSCredentials cred = new BasicCOSCredentials(
                cosProperties.getSecretId(),
                cosProperties.getSecretKey());
        ClientConfig clientConfig = new ClientConfig(new Region(cosProperties.getRegion()));
        clientConfig.setHttpProtocol(HttpProtocol.https);
        this.cosClient = new COSClient(cred, clientConfig);
    }

    /**
     * 上传文件到 COS
     *
     * @param file   上传的文件
     * @param module 存储模块名（如 dish、banner、avatar）
     * @return 文件访问 URL
     */
    public String upload(MultipartFile file, String module) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String key = module + "/" + dateStr + "/" + UUID.randomUUID() + extension;

        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    cosProperties.getBucket(), key,
                    file.getInputStream(), null);
            PutObjectResult result = cosClient.putObject(putObjectRequest);
            log.info("文件上传成功: key={}, etag={}", key, result.getETag());
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new RuntimeException("文件上传失败", e);
        }

        return cosProperties.getBaseUrl() + "/" + key;
    }

    /**
     * 上传字节数组到 COS（用于二维码等非文件上传场景）
     *
     * @param data      字节数组
     * @param module    存储模块名
     * @param extension 文件扩展名（如 png、jpg）
     * @return 文件访问 URL
     */
    public String uploadBytes(byte[] data, String module, String extension) {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String key = module + "/" + dateStr + "/" + UUID.randomUUID() + "." + extension;

        try {
            PutObjectRequest putObjectRequest = new PutObjectRequest(
                    cosProperties.getBucket(), key,
                    new java.io.ByteArrayInputStream(data), null);
            PutObjectResult result = cosClient.putObject(putObjectRequest);
            log.info("字节数组上传成功: key={}, etag={}", key, result.getETag());
        } catch (Exception e) {
            log.error("字节数组上传失败", e);
            throw new RuntimeException("上传失败", e);
        }

        return cosProperties.getBaseUrl() + "/" + key;
    }
}
