package com.gec.anan.driver.controller;

import com.gec.anan.common.login.AnanLogin;
import com.gec.anan.common.result.Result;
import com.gec.anan.driver.service.CosService;
import com.gec.anan.model.vo.driver.CosUploadVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@Tag(name = "腾讯云cos上传接口管理")
@RestController
@RequestMapping(value="/cos")
@SuppressWarnings({"unchecked", "rawtypes"})
public class CosController {
	@Autowired
    private CosService cosService;


    @Operation(summary = "文件上传")
    @AnanLogin
    @PostMapping("/upload")
    public Result<CosUploadVo> uploadVoResult(@RequestPart("file")MultipartFile multipartFile,
                                              @RequestParam(value = "path",defaultValue = "auth")String path){
        return Result.ok(cosService.upload(multipartFile,path));
    }
}

