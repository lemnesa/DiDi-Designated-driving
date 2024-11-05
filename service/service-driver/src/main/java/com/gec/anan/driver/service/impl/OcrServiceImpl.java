package com.gec.anan.driver.service.impl;

import com.alibaba.nacos.common.codec.Base64;
import com.gec.anan.driver.config.TencentCloudProperties;
import com.gec.anan.driver.service.CosService;
import com.gec.anan.driver.service.OcrService;
import com.gec.anan.model.vo.driver.CosUploadVo;
import com.gec.anan.model.vo.driver.DriverLicenseOcrVo;
import com.gec.anan.model.vo.driver.IdCardOcrVo;
import com.tencentcloudapi.common.AbstractModel;
import com.tencentcloudapi.common.Credential;
import com.tencentcloudapi.common.exception.TencentCloudSDKException;
import com.tencentcloudapi.common.profile.ClientProfile;
import com.tencentcloudapi.common.profile.HttpProfile;
import com.tencentcloudapi.ocr.v20181119.OcrClient;
import com.tencentcloudapi.ocr.v20181119.models.*;
import lombok.extern.slf4j.Slf4j;
import org.joda.time.format.DateTimeFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.text.DateFormat;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class OcrServiceImpl implements OcrService {

    @Autowired
    private CosService cosService;
    @Autowired
    private TencentCloudProperties tencentCloudProperties;

    @Override
    public IdCardOcrVo idCardOcr(MultipartFile multipartFile) {
        String idCardBase64 = null;
        byte[] bytes = null;
        try {
            //1.使用base64编码将图片转化为byte、String类型
            bytes = Base64.encodeBase64(multipartFile.getBytes());
            idCardBase64 = new String(bytes);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        //2.try，catch代码为腾讯cor官方提供
        IDCardOCRResponse resp = null;
        try {
            // 实例化一个认证对象，入参需要传入腾讯云账户 SecretId 和 SecretKey，此处还需注意密钥对的保密
            // 代码泄露可能会导致 SecretId 和 SecretKey 泄露，并威胁账号下所有资源的安全性。以下代码示例仅供参考，建议采用更安全的方式来使用密钥，请参见：https://cloud.tencent.com/document/product/1278/85305
            // 密钥可前往官网控制台 https://console.cloud.tencent.com/cam/capi 进行获取
            Credential cred = new Credential(tencentCloudProperties.getSecretId(), tencentCloudProperties.getSecretKey());
            // 实例化一个http选项，可选的，没有特殊需求可以跳过
            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint("ocr.tencentcloudapi.com");
            // 实例化一个client选项，可选的，没有特殊需求可以跳过
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);
            // 实例化要请求产品的client对象,clientProfile是可选的
            OcrClient client = new OcrClient(cred, tencentCloudProperties.getRegion(), clientProfile);
            // 实例化一个请求对象,每个接口都会对应一个request对象
            IDCardOCRRequest req = new IDCardOCRRequest();
            req.setImageBase64(idCardBase64);
            // 返回的resp是一个IDCardOCRResponse的实例，与请求对象对应
            resp = client.IDCardOCR(req);
            // 输出json格式的字符串回包
            log.info(IDCardOCRResponse.toJsonString(resp));
            System.out.println(AbstractModel.toJsonString(resp));
        } catch (TencentCloudSDKException e) {
            System.out.println(e.toString());
        }

        //3.IdCardVo对象
        IdCardOcrVo idCardOcrVo = new IdCardOcrVo();
        //4.识别正反面
        if (StringUtils.hasText(resp.getName())) {
            //正面人头像
            idCardOcrVo.setName(resp.getName());
            idCardOcrVo.setGender(resp.getSex().equals("男") ? "1" : "2");
            idCardOcrVo.setBirthday(DateTimeFormat.forPattern("yyyy/MM/dd")
                    .parseDateTime(resp.getBirth()).toDate());
            idCardOcrVo.setIdcardNo(resp.getIdNum());
            idCardOcrVo.setIdcardAddress(resp.getAddress());

            //上传身份证正面图片到腾讯云cos
            CosUploadVo cosUploadVo = cosService.upload(multipartFile, "idCard");
            idCardOcrVo.setIdcardFrontUrl(cosUploadVo.getUrl());
            idCardOcrVo.setIdcardFrontShowUrl(cosUploadVo.getShowUrl());
        } else {
            //反面国徽像
            //证件有效期："2010.07.21-2020.07.21"
            String idcardExpireString = resp.getValidDate().split("-")[1];
            idCardOcrVo.setIdcardExpire(DateTimeFormat.forPattern("yyyy.MM.dd").parseDateTime(idcardExpireString).toDate());


            CosUploadVo cosUploadVo = cosService.upload(multipartFile, "idCard");
            idCardOcrVo.setIdcardBackUrl(cosUploadVo.getUrl());
            idCardOcrVo.setIdcardBackShowUrl(cosUploadVo.getShowUrl());
        }

        return idCardOcrVo;
    }

    @Override
    public DriverLicenseOcrVo driverLicenseOcr(MultipartFile multipartFile) {
        //1.用base64编码转化图片，byte，String
        String idCardBase64 = null;
        byte[] bytes = null;
        try {
             bytes = Base64.encodeBase64(multipartFile.getBytes());
             idCardBase64 = new String(bytes);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


        //2.腾讯云cor提供的代码
        DriverLicenseOCRResponse resp = null;
        try {
            // 实例化一个认证对象，入参需要传入腾讯云账户 SecretId 和 SecretKey，此处还需注意密钥对的保密
            // 代码泄露可能会导致 SecretId 和 SecretKey 泄露，并威胁账号下所有资源的安全性。以下代码示例仅供参考，建议采用更安全的方式来使用密钥，请参见：https://cloud.tencent.com/document/product/1278/85305
            // 密钥可前往官网控制台 https://console.cloud.tencent.com/cam/capi 进行获取
            Credential cred = new Credential(tencentCloudProperties.getSecretId(), tencentCloudProperties.getSecretKey());
            // 实例化一个http选项，可选的，没有特殊需求可以跳过
            HttpProfile httpProfile = new HttpProfile();
            httpProfile.setEndpoint("ocr.tencentcloudapi.com");
            // 实例化一个client选项，可选的，没有特殊需求可以跳过
            ClientProfile clientProfile = new ClientProfile();
            clientProfile.setHttpProfile(httpProfile);
            // 实例化要请求产品的client对象,clientProfile是可选的
            OcrClient client = new OcrClient(cred, tencentCloudProperties.getRegion(), clientProfile);
            // 实例化一个请求对象,每个接口都会对应一个request对象
            DriverLicenseOCRRequest req = new DriverLicenseOCRRequest();
            req.setImageBase64(idCardBase64);
            // 返回的resp是一个DriverLicenseOCRResponse的实例，与请求对象对应
            resp = client.DriverLicenseOCR(req);

            // 输出json格式的字符串回包
            log.info(":"+VehicleLicenseOCRResponse.toJsonString(resp));
            System.out.println(AbstractModel.toJsonString(resp));
        } catch (TencentCloudSDKException e) {
            System.out.println(e.toString());
        }
        DriverLicenseOcrVo driverLicenseOcrVo = new DriverLicenseOcrVo();
        //3.判断正反面
        if (StringUtils.hasText(resp.getName())) {
            //正面

            driverLicenseOcrVo.setName(resp.getName());
            driverLicenseOcrVo.setDriverLicenseClazz(resp.getClass_());
            driverLicenseOcrVo.setDriverLicenseNo(resp.getCardCode());
            driverLicenseOcrVo.setDriverLicenseIssueDate(DateTimeFormat.forPattern("yyyy-MM-dd")
                    .parseDateTime(resp.getDateOfFirstIssue()).toDate());
            driverLicenseOcrVo.setDriverLicenseExpire(DateTimeFormat.forPattern("yyyy-MM-dd")
                    .parseDateTime(resp.getEndDate()).toDate());
            //cos上传图片
            CosUploadVo cosUploadVo = cosService.upload(multipartFile, "driverLicense");
            driverLicenseOcrVo.setDriverLicenseFrontUrl(cosUploadVo.getUrl());
            driverLicenseOcrVo.setDriverLicenseFrontShowUrl(cosUploadVo.getShowUrl());
        } else {
            //反面

            //上传图片
            CosUploadVo cosUploadVo = cosService.upload(multipartFile, "driverLicense");
            driverLicenseOcrVo.setDriverLicenseBackUrl(cosUploadVo.getUrl());
            driverLicenseOcrVo.setDriverLicenseBackShowUrl(cosUploadVo.getShowUrl());
        }
        //4.返回vo对象
        return driverLicenseOcrVo;
    }
}
