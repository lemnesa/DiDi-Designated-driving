package com.gec.anan.map.service.impl;

import com.gec.anan.common.constant.RedisConstant;
import com.gec.anan.common.constant.SystemConstant;
import com.gec.anan.common.result.Result;
import com.gec.anan.driver.client.DriverInfoFeignClient;
import com.gec.anan.map.service.LocationService;
import com.gec.anan.model.entity.driver.DriverSet;
import com.gec.anan.model.form.map.SearchNearByDriverForm;
import com.gec.anan.model.form.map.UpdateDriverLocationForm;
import com.gec.anan.model.vo.map.NearByDriverVo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.*;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class LocationServiceImpl implements LocationService {
    @Autowired
    private RedisTemplate redisTemplate;
    @Autowired
    private DriverInfoFeignClient driverInfoFeignClient;

    //更新司机的信息
    @Override
    public Boolean updateDriverLocation(UpdateDriverLocationForm updateDriverLocationForm) {
        //司机经纬度信息
        Point point = new Point(updateDriverLocationForm.getLongitude().doubleValue(),
                updateDriverLocationForm.getLatitude().doubleValue());
        //司机开始接单，把坐标位置上传到redis的geo中
        redisTemplate.opsForGeo().add(RedisConstant.DRIVER_GEO_LOCATION,
                point,
                updateDriverLocationForm.getDriverId().toString());

        return true;
    }

    //删除司机信息
    @Override
    public Boolean removeDriverLocation(Long driverId) {
        redisTemplate.opsForGeo().remove(RedisConstant.DRIVER_GEO_LOCATION,
                driverId.toString());
        return true;
    }

    //搜索乘客方圆xkm匹配的坐标（司机的位置）
    @Override
    public List<NearByDriverVo> searchNearByDriver(SearchNearByDriverForm searchNearByDriverForm) {
//        Point point = new Point(searchNearByDriverForm.getLatitude().doubleValue(),
//                searchNearByDriverForm.getLongitude().doubleValue());
//        Distance distance = new Distance(5000);
//        Circle circle = new Circle(point, distance);
//        RedisGeoCommands.GeoRadiusCommandArgs args = RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
//                .includeDistance().includeCoordinates().sortAscending();
//        GeoResults<RedisGeoCommands.GeoLocation<String>> radius = redisTemplate.opsForGeo().radius(RedisConstant.DRIVER_GEO_LOCATION, circle, args);
//        List<GeoResult<RedisGeoCommands.GeoLocation<String>>> content = radius.getContent();
//        List<NearByDriverVo> list = new ArrayList<>();
//        //遍历list集合
//        for (GeoResult<RedisGeoCommands.GeoLocation<String>> result : content) {
//            String driverId = result.getContent().getName();
//            Result<DriverSet> driverSetResult = driverInfoFeignClient.getDriverSet(Long.parseLong(driverId));
//            DriverSet driverSet = driverSetResult.getData();
//
//            //当前的距离
//
//            BigDecimal currentDistance = new BigDecimal
//                    (result.getDistance().getValue()).setScale(2, RoundingMode.HALF_UP);
//
//            //判断条件
//            //条件1：离我太远不接
//            if (driverSet.getAcceptDistance().subtract(currentDistance).doubleValue() < 0 && driverSet.getAcceptDistance().doubleValue() != 0) {
//                continue;
//            }
//            //不满足我设置的订单里程我不接（价格太少了）
//            if (driverSet.getOrderDistance().subtract(searchNearByDriverForm.getMileageDistance()).doubleValue() < 0 && driverSet.getOrderDistance() != 0) {
//                continue;
//            }
//
//            //满足条件的添加
//            NearByDriverVo nearByDriverVo = new NearByDriverVo();
//            nearByDriverVo.setDriverId(driverSet.getDriverId());
//            nearByDriverVo.setDistance(currentDistance);
//            list.add(nearByDriverVo);
//        }
//        return list;


                //1.
        // 获取坐标位置
        Point point = new Point(searchNearByDriverForm.getLatitude().doubleValue(),
                searchNearByDriverForm.getLongitude().doubleValue());
        //设置距离
        Distance distance = new Distance(SystemConstant.NEARBY_DRIVER_RADIUS, RedisGeoCommands.DistanceUnit.KILOMETERS);
        //设置geo参数，返回结果携带的数据
        RedisGeoCommands.GeoRadiusCommandArgs args =
                RedisGeoCommands.GeoRadiusCommandArgs.newGeoRadiusArgs()
                        .includeDistance()//携带距离数据
                        .includeCoordinates()//携带坐标数据
                        .sortAscending();//升序

        //包含坐标和设定的距离
        Circle circle = new Circle(point, distance);

        //从redis的geo中拿出数据
        GeoResults<RedisGeoCommands.GeoLocation<String>> radius = redisTemplate.opsForGeo().radius(RedisConstant.DRIVER_GEO_LOCATION,
                circle,
                args);
        //2.返回list集合(匹配到的数据有一个或者多个)
        List<GeoResult<RedisGeoCommands.GeoLocation<String>>> content = radius.getContent();
        //3.遍历每个司机的数据，根据司机的status来判断是否接单(1-接单，0-不接单)
        List<NearByDriverVo> list = new ArrayList<>();
        if (!CollectionUtils.isEmpty(content)) {
            //遍历数据
            for (GeoResult<RedisGeoCommands.GeoLocation<String>> item : content) {
                Long driverId = Long.parseLong(item.getContent().getName());

                Result<DriverSet> driverSetResult = driverInfoFeignClient.getDriverSet(driverId);
                DriverSet driverSet = driverSetResult.getData();

                //当前司机与乘客的距离
                BigDecimal currentDistance = new BigDecimal(item.getDistance().getValue()).setScale(2, RoundingMode.HALF_UP);
                //司机接单条件(司机可以手动设置)
                //条件1，你离我太远不接
                if (driverSet.getAcceptDistance().doubleValue() != 0 &&
                        driverSet.getAcceptDistance().subtract(currentDistance)
                                .doubleValue() < 0) {
                    continue;
                }
                //司机接单的条件
                //条件2，总里程少于我设定的不接
                //acceptDistance==0;什么都接
                if (driverSet.getOrderDistance().doubleValue() != 0 &&
                        driverSet.getOrderDistance().subtract(searchNearByDriverForm.getMileageDistance())
                                .doubleValue()<0) {
                    continue;
                }
                //不满足条件的司机不在地图上显示，剩下的装到list中
                NearByDriverVo nearByDriverVo = new NearByDriverVo();
                nearByDriverVo.setDriverId(driverId);
                nearByDriverVo.setDistance(currentDistance);
                list.add(nearByDriverVo);

            }
        }

        return list;
    }

}
