package com.gec.anan.driver.config;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "tencent.cloud")
public class TencentCloudProperties {
    private String SecretId;
    private String SecretKey;
    private String region;
    private String bucketPrivate;
    private String persionGroupId;
}
