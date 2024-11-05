package com.gec.anan.driver.service;

import com.gec.anan.model.vo.driver.CosUploadVo;
import org.springframework.web.multipart.MultipartFile;

public interface CosService {


    CosUploadVo upload(MultipartFile multipartFile, String path);

    /**
     * 获取临时签名的url
     * @param path
     * @return
     */
    String getImageUrl(String path);
}
