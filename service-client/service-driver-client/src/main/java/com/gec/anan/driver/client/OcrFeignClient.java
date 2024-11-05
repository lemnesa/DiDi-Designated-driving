package com.gec.anan.driver.client;

import com.gec.anan.common.result.Result;
import com.gec.anan.model.vo.driver.DriverLicenseOcrVo;
import com.gec.anan.model.vo.driver.IdCardOcrVo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

@FeignClient(value = "service-driver")
public interface OcrFeignClient {

    @PostMapping(value = "/ocr/idCardOcr",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<IdCardOcrVo> idCardOcr(@RequestPart("file") MultipartFile multipartFile);

    @PostMapping(value = "/ocr/driverLicenseOcr",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<DriverLicenseOcrVo> driverLicenseOcr(@RequestPart("file")MultipartFile multipartFile);
}