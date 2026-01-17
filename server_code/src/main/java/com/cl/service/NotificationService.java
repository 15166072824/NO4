package com.cl.service;

import com.baomidou.mybatisplus.mapper.EntityWrapper;
import com.cl.entity.TongzhifasongjiluEntity;
import com.cl.entity.YishengyuyueEntity;
import com.cl.entity.YonghuEntity;
import com.cl.service.impl.TongzhifasongjiluServiceImpl;
import com.cl.service.impl.YishengyuyueServiceImpl;
import com.cl.service.impl.YonghuServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {

    @Autowired
    private TongzhifasongjiluService tongzhifasongjiluService;

    @Autowired
    private YonghuService yonghuService;

    @Autowired
    private YishengyuyueService yishengyuyueService;

    private static final int MAX_RETRY_COUNT = 3;

    @Transactional
    public void sendAllNotifications(YishengyuyueEntity yuyue) {
        YonghuEntity user = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", yuyue.getZhanghao()));
        if (user == null) {
            return;
        }

        String[] notificationTypes = {"预约确认通知", "就诊前提醒", "就诊时间通知"};
        
        for (String type : notificationTypes) {
            sendNotification(yuyue, user, type);
        }
    }

    @Transactional
    public void sendNotification(YishengyuyueEntity yuyue, YonghuEntity user, String notificationType) {
        if (!isChannelAvailable(user)) {
            return;
        }

        TongzhifasongjiluEntity record = createNotificationRecord(yuyue, user, notificationType);
        tongzhifasongjiluService.insert(record);

        boolean success = false;
        String failureReason = "";

        try {
            if ("短信".equals(user.getTongzhiqudao())) {
                success = sendSMS(user.getShouji(), record.getTongzhineirong());
            } else if ("邮件".equals(user.getTongzhiqudao())) {
                success = sendEmail(user.getYouxiang(), record.getTongzhineirong());
            }
        } catch (Exception e) {
            failureReason = e.getMessage();
        }

        record.setFasongshijian(new Date());
        if (success) {
            record.setFasongzhuangtai(1);
        } else {
            record.setFasongzhuangtai(0);
            record.setShibaiyuanyin(failureReason.isEmpty() ? "发送失败" : failureReason);
        }
        tongzhifasongjiluService.updateById(record);
    }

    private boolean isChannelAvailable(YonghuEntity user) {
        if (user.getTongzhiqudao() == null || user.getTongzhiqudao().isEmpty()) {
            return false;
        }
        if ("短信".equals(user.getTongzhiqudao()) && (user.getShouji() == null || user.getShouji().isEmpty())) {
            return false;
        }
        if ("邮件".equals(user.getTongzhiqudao()) && (user.getYouxiang() == null || user.getYouxiang().isEmpty())) {
            return false;
        }
        return !"禁用".equals(user.getQudaozhuangtai());
    }

    private TongzhifasongjiluEntity createNotificationRecord(YishengyuyueEntity yuyue, YonghuEntity user, String notificationType) {
        TongzhifasongjiluEntity record = new TongzhifasongjiluEntity();
        record.setJilubianhao("TZ" + System.currentTimeMillis());
        record.setYuyueid(yuyue.getId());
        record.setYuyuebianhao(yuyue.getYuyuebianhao());
        record.setZhanghao(user.getZhanghao());
        record.setShouji(user.getShouji());
        record.setTongzhiqudao(user.getTongzhiqudao());
        record.setTongzhileixing(notificationType);
        record.setTongzhineirong(generateNotificationContent(yuyue, notificationType));
        record.setFasongzhuangtai(0);
        record.setChongcishicishu(0);
        record.setChulizhuangtai("未处理");
        record.setAddtime(new Date());
        return record;
    }

    private String generateNotificationContent(YishengyuyueEntity yuyue, String notificationType) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        String time = sdf.format(yuyue.getJiuzhenshijian());
        
        switch (notificationType) {
            case "预约确认通知":
                return "尊敬的用户，您已成功预约" + yuyue.getYishengxingming() + "医生的门诊，就诊时间为：" + time + "，请准时就诊。";
            case "就诊前提醒":
                return "尊敬的用户，您预约的" + yuyue.getYishengxingming() + "医生门诊即将开始，就诊时间为：" + time + "，请携带相关证件准时就诊。";
            case "就诊时间通知":
                return "尊敬的用户，您的就诊时间为：" + time + "，医生：" + yuyue.getYishengxingming() + "，请准时到达医院。";
            default:
                return "您的预约信息已更新，请查看详情。";
        }
    }

    private boolean sendSMS(String phone, String content) {
        return true;
    }

    private boolean sendEmail(String email, String content) {
        return true;
    }

    @Scheduled(fixedDelay = 300000)
    @Transactional
    public void retryFailedNotifications() {
        EntityWrapper<TongzhifasongjiluEntity> wrapper = new EntityWrapper<>();
        wrapper.eq("fasongzhuangtai", 0);
        wrapper.lt("chongcishicishu", MAX_RETRY_COUNT);
        wrapper.eq("chulizhuangtai", "未处理");
        
        List<TongzhifasongjiluEntity> failedRecords = tongzhifasongjiluService.selectList(wrapper);
        
        for (TongzhifasongjiluEntity record : failedRecords) {
            retryNotification(record);
        }
    }

    @Transactional
    public void retryNotification(TongzhifasongjiluEntity record) {
        if (record.getChongcishicishu() >= MAX_RETRY_COUNT) {
            record.setChulizhuangtai("已放弃");
            tongzhifasongjiluService.updateById(record);
            return;
        }

        record.setChongcishicishu(record.getChongcishicishu() + 1);
        record.setChongcishijian(new Date());
        
        boolean success = false;
        String failureReason = "";
        
        try {
            if ("短信".equals(record.getTongzhiqudao())) {
                success = sendSMS(record.getShouji(), record.getTongzhineirong());
            } else if ("邮件".equals(record.getTongzhiqudao())) {
                YonghuEntity user = yonghuService.selectOne(new EntityWrapper<YonghuEntity>().eq("zhanghao", record.getZhanghao()));
                if (user != null) {
                    success = sendEmail(user.getYouxiang(), record.getTongzhineirong());
                }
            }
        } catch (Exception e) {
            failureReason = e.getMessage();
        }

        if (success) {
            record.setFasongzhuangtai(1);
            record.setShibaiyuanyin(null);
        } else {
            record.setShibaiyuanyin(failureReason.isEmpty() ? "重试失败" : failureReason);
            if (record.getChongcishicishu() >= MAX_RETRY_COUNT) {
                record.setChulizhuangtai("已放弃");
            }
        }
        tongzhifasongjiluService.updateById(record);
    }
}
