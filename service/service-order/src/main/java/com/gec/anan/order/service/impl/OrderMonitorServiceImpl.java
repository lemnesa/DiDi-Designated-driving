package com.gec.anan.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.gec.anan.model.entity.order.OrderMonitor;
import com.gec.anan.model.entity.order.OrderMonitorRecord;
import com.gec.anan.order.mapper.OrderMonitorMapper;
import com.gec.anan.order.repository.OrderMonitorRecordRepository;
import com.gec.anan.order.service.OrderMonitorService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

@Service
@SuppressWarnings({"unchecked", "rawtypes"})
public class OrderMonitorServiceImpl extends ServiceImpl<OrderMonitorMapper, OrderMonitor> implements OrderMonitorService {

    @Autowired
    private OrderMonitorRecordRepository orderMonitorRecordRepository;

    @Override
    public Boolean saveOrderMonitorRecord(OrderMonitorRecord orderMonitorRecord) {
        //加入业务表记录的存储[省略]
        //mongo的Repository的新增保存
        orderMonitorRecordRepository.save(orderMonitorRecord);
        return true;
    }

    @Override
    public OrderMonitor getOrderMonitor(Long orderId) {
        return this.getOne(
                new LambdaQueryWrapper<OrderMonitor>()
                        .eq(OrderMonitor::getOrderId, orderId)
        );
    }

    @Override
    public Boolean updateOrderMonitor(OrderMonitor orderMonitor) {
        return this.updateById(orderMonitor);
    }

}
