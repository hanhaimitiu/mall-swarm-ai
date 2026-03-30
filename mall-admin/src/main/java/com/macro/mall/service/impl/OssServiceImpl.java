package com.macro.mall.service.impl;

import cn.hutool.json.JSONUtil;
import com.macro.mall.dto.OssCallbackParam;
import com.macro.mall.dto.OssCallbackResult;
import com.macro.mall.dto.OssPolicyResult;
import com.macro.mall.service.OssService;
import io.minio.MinioClient;
import io.minio.PostPolicy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import jakarta.servlet.http.HttpServletRequest;
import java.text.SimpleDateFormat;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Map;

/**
 * MinIO 上传管理 Service 实现类
 * 替换阿里云 OSS，接口完全兼容
 */
@Service
public class OssServiceImpl implements OssService {

    private static final Logger LOGGER = LoggerFactory.getLogger(OssServiceImpl.class);

    @Value("${minio.policy.expire}")
    private int MINIO_EXPIRE;

    @Value("${minio.maxSize}")
    private int MINIO_MAX_SIZE;

    @Value("${minio.callback}")
    private String MINIO_CALLBACK;

    @Value("${minio.bucketName}")
    private String MINIO_BUCKET_NAME;

    @Value("${minio.endpoint}")
    private String MINIO_ENDPOINT;

    @Value("${minio.dir.prefix}")
    private String MINIO_DIR_PREFIX;

    @Autowired
    private MinioClient minioClient;

    /**
     * 生成 MinIO 前端直传签名（同 OSS 接口）
     */
    @Override
    public OssPolicyResult policy() {
        OssPolicyResult result = new OssPolicyResult();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        String dir = MINIO_DIR_PREFIX + sdf.format(new Date());
        long expireEndTime = System.currentTimeMillis() + MINIO_EXPIRE * 1000L;
        Date expiration = new Date(expireEndTime);
        ZonedDateTime zonedDateTime = expiration.toInstant().atZone(ZoneId.systemDefault());
        long maxSize = (long) MINIO_MAX_SIZE * 1024 * 1024;

        try {
            // 1. 创建 Post 策略
            PostPolicy policy = new PostPolicy(MINIO_BUCKET_NAME, zonedDateTime);
            policy.addContentLengthRangeCondition(0,maxSize);
            policy.addStartsWithCondition("key", dir);

            // 2. 获取签名表单
            Map<String, String> policyMap = minioClient.getPresignedPostFormData(policy);

            // 3. 回调参数
            OssCallbackParam callback = new OssCallbackParam();
            callback.setCallbackUrl(MINIO_CALLBACK);
            callback.setCallbackBody("filename=${object}&size=${size}&mimeType=${mimeType}");
            callback.setCallbackBodyType("application/x-www-form-urlencoded");

            String callbackBase64 = java.util.Base64.getEncoder()
                    .encodeToString(JSONUtil.toJsonStr(callback).getBytes());

            // 4. 封装返回（和 OSS 字段完全一致）
            result.setAccessKeyId(policyMap.get("AWSAccessKeyId"));
            result.setPolicy(policyMap.get("Policy"));
            result.setSignature(policyMap.get("Signature"));
            result.setDir(dir);
            result.setCallback(callbackBase64);
            result.setHost(MINIO_ENDPOINT + "/" + MINIO_BUCKET_NAME);

        } catch (Exception e) {
            LOGGER.error("MinIO 签名生成失败", e);
        }
        return result;
    }

    /**
     * 上传回调（接口完全兼容 OSS）
     */
    @Override
    public OssCallbackResult callback(HttpServletRequest request) {
        OssCallbackResult result = new OssCallbackResult();
        String filename = request.getParameter("filename");
        String fileUrl = MINIO_ENDPOINT + "/" + MINIO_BUCKET_NAME + "/" + filename;

        result.setFilename(fileUrl);
        result.setSize(request.getParameter("size"));
        result.setMimeType(request.getParameter("mimeType"));
        result.setWidth(request.getParameter("width"));  // 前端可传
        result.setHeight(request.getParameter("height")); // 前端可传
        return result;
    }


}
