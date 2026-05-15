package com.mycompany.project.ejb;

import javax.annotation.Resource;
import javax.ejb.EJB;
import javax.ejb.Singleton;
import javax.ejb.Timeout;
import javax.ejb.Timer;
import javax.ejb.TimerConfig;
import javax.ejb.TimerService;
import java.util.Date;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Hosts programmatic timers: fires 30 calendar days before training start to create warnings when not fully paid.
 */
@Singleton
public class PaymentReminderTimerBean {

    private static final Logger LOG = Logger.getLogger(PaymentReminderTimerBean.class.getName());

    @Resource
    private TimerService timerService;

    @EJB
    private TrainingReminderProcessor reminderProcessor;

    public void scheduleReminder(Long enrollmentId, Date trainingStartDate) {
        cancelReminders(enrollmentId);
        Date fireAt = EnrollmentDateUtils.addCalendarDays(trainingStartDate, -30);
        Date now = new Date();
        if (!fireAt.after(now)) {
            fireAt = new Date(now.getTime() + 3000L);
        }
        TimerConfig config = new TimerConfig();
        config.setInfo(enrollmentId);
        config.setPersistent(true);
        timerService.createSingleActionTimer(fireAt, config);
        LOG.log(Level.INFO, "Scheduled payment reminder timer for enrollment {0} at {1}",
                new Object[]{enrollmentId, fireAt});
    }

    public void cancelReminders(Long enrollmentId) {
        for (Timer timer : timerService.getTimers()) {
            try {
                Object info = timer.getInfo();
                if (enrollmentId.equals(info)) {
                    timer.cancel();
                }
            } catch (Exception ex) {
                LOG.log(Level.FINE, "Timer already cancelled or invalid", ex);
            }
        }
    }

    @Timeout
    public void onTimeout(Timer timer) {
        Object info = timer.getInfo();
        if (info instanceof Long) {
            reminderProcessor.handleTimer((Long) info);
        }
    }
}
