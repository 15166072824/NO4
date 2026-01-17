package com.cl.service;

import com.cl.entity.JiuzhentongzhiEntity;
import com.cl.entity.YishengyuyueEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Calendar;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Service
public class NotificationService {

    private static final Logger logger = LoggerFactory.getLogger(NotificationService.class);
    
    @Autowired
    private JiuzhentongzhiService jiuzhentongzhiService;
    
    private static final int MAX_RETRY_COUNT = 3;
    private static final long RETRY_DELAY_MS = 5000;
    
    public enum Channel {
        SMS, EMAIL, SYSTEM
    }
    
    @Async
    @Transactional
    public void sendNotificationAsync(JiuzhentongzhiEntity notification, Channel channel) {
        sendWithRetry(notification, channel, 0);
    }
    
    @Transactional
    public void sendNotificationSync(JiuzhentongzhiEntity notification, Channel channel) {
        sendWithRetry(notification, channel, 0);
    }
    
    private void sendWithRetry(JiuzhentongzhiEntity notification, Channel channel, int attempt) {
        try {
            boolean success = send(notification, channel);
            
            if (success) {
                notification.setFasongzhuangtai(1);
                notification.setTongzhishijian(new Date());
            } else {
                notification.setFasongzhuangtai(2);
                notification.setCuowuxinxi("发送失败：渠道返回失败状态");
            }
        } catch (Exception e) {
            logger.error("通知发送失败，尝试次数: {}/{}", attempt + 1, MAX_RETRY_COUNT, e);
            notification.setFasongzhuangtai(2);
            notification.setCuowuxinxi(e.getMessage());
            
            if (attempt < MAX_RETRY_COUNT) {
                try {
                    TimeUnit.MILLISECONDS.sleep(RETRY_DELAY_MS);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                }
                sendWithRetry(notification, channel, attempt + 1);
                return;
            }
        }
        
        notification.setChongshucishu(attempt);
        jiuzhentongzhiService.updateById(notification);
    }
    
    private boolean send(JiuzhentongzhiEntity notification, Channel channel) {
        switch (channel) {
            case SMS:
                return sendSMS(notification);
            case EMAIL:
                return sendEmail(notification);
            case SYSTEM:
                return sendSystemNotification(notification);
            default:
                throw new IllegalArgumentException("不支持的通知渠道: " + channel);
        }
    }
    
    private boolean sendSMS(JiuzhentongzhiEntity notification) {
        logger.info("发送短信通知到: {}, 内容: {}", notification.getShouji(), notification.getTongzhibeizhu());
        
        return true;
    }
    
    private boolean sendEmail(JiuzhentongzhiEntity notification) {
        logger.info("发送邮件通知到: {}, 内容: {}", notification.getDianhua(), notification.getTongzhibeizhu());
        
        return true;
    }
    
    private boolean sendSystemNotification(JiuzhentongzhiEntity notification) {
        logger.info("发送系统通知给用户: {}, 内容: {}", notification.getZhanghao(), notification.getTongzhibeizhu());
        
        return true;
    }
    
    @Transactional
    public void createRemindersForAppointment(YishengyuyueEntity appointment) {
        Date appointmentTime = appointment.getYuyueshijian();
        
        JiuzhentongzhiEntity dayBefore = createReminder(appointment, appointmentTime, -24, "就诊前1天提醒");
        JiuzhentongzhiEntity hourBefore = createReminder(appointment, appointmentTime, -1, "就诊前1小时提醒");
        JiuzhentongzhiEntity halfHourBefore = createReminder(appointment, appointmentTime, -0.5, "就诊前30分钟提醒");
        
        jiuzhentongzhiService.insert(dayBefore);
        jiuzhentongzhiService.insert(hourBefore);
        jiuzhentongzhiService.insert(halfHourBefore);
        
        logger.info("为预约: {} 创建了3条提醒通知", appointment.getYuyuebianhao());
    }
    
    private JiuzhentongzhiEntity createReminder(YishengyuyueEntity appointment, Date appointmentTime, double offsetHours, String type) {
        JiuzhentongzhiEntity reminder = new JiuzhentongzhiEntity();
        reminder.setTongzhibianhao(generateNotificationNumber());
        reminder.setYishengzhanghao(appointment.getYishengzhanghao());
        reminder.setDianhua(appointment.getDianhua());
        reminder.setJiuzhenshijian(appointmentTime);
        reminder.setZhanghao(appointment.getZhanghao());
        reminder.setShouji(appointment.getShouji());
        reminder.setTongzhibeizhu(type + "：您的就诊时间是 " + appointmentTime + "，请准时到达。");
        reminder.setFasongzhuangtai(0);
        reminder.setChongshucishu(0);
        reminder.setAddtime(new Date());
        
        Calendar cal = Calendar.getInstance();
        cal.setTime(appointmentTime);
        
        int hours = (int) offsetHours;
        int minutes = (int) ((offsetHours - hours) * 60);
        cal.add(Calendar.HOUR_OF_DAY, hours);
        cal.add(Calendar.MINUTE, minutes);
        
        reminder.setTongzhishijian(cal.getTime());
        
        return reminder;
    }
    
    private String generateNotificationNumber() {
        return "NTF" + System.currentTimeMillis();
    }
    
    @Transactional
    public void retryFailedNotification(Long notificationId, Channel channel) {
        JiuzhentongzhiEntity notification = jiuzhentongzhiService.selectById(notificationId);
        if (notification == null) {
            throw new IllegalArgumentException("通知不存在: " + notificationId);
        }
        
        if (notification.getChongshucishu() >= MAX_RETRY_COUNT) {
            throw new IllegalArgumentException("通知已达到最大重试次数: " + notificationId);
        }
        
        sendNotificationAsync(notification, channel);
        logger.info("重新发送通知: {}", notificationId);
    }
    
    @Transactional
    public void sendImmediateNotification(YishengyuyueEntity appointment, String message) {
        JiuzhentongzhiEntity notification = new JiuzhentongzhiEntity();
        notification.setTongzhibianhao(generateNotificationNumber());
        notification.setYishengzhanghao(appointment.getYishengzhanghao());
        notification.setDianhua(appointment.getDianhua());
        notification.setJiuzhenshijian(appointment.getYuyueshijian());
        notification.setZhanghao(appointment.getZhanghao());
        notification.setShouji(appointment.getShouji());
        notification.setTongzhibeizhu(message);
        notification.setFasongzhuangtai(0);
        notification.setChongshucishu(0);
        notification.setTongzhishijian(new Date());
        notification.setAddtime(new Date());
        
        jiuzhentongzhiService.insert(notification);
        sendNotificationAsync(notification, Channel.SMS);
        
        logger.info("发送即时通知给用户: {}", appointment.getZhanghao());
    }
}