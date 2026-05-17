package com.gym.service;

import com.gym.model.*;
import com.gym.store.DataStore;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ScheduledTaskService {

    @Scheduled(fixedRate = 60000)
    public void sendReminders() {
        LocalDateTime now = LocalDateTime.now();
        List<Course> upcomingCourses = DataStore.courses.values().stream()
                .filter(c -> {
                    long minutesUntilStart = Duration.between(now, c.getStartTime()).toMinutes();
                    return minutesUntilStart > 0 && minutesUntilStart <= 60;
                })
                .collect(Collectors.toList());

        for (Course course : upcomingCourses) {
            System.out.println("提醒: 课程【" + course.getName() + "】将在1小时内开始，请教练和会员做好准备！");
        }
    }

    @Scheduled(fixedRate = 120000)
    public void processNoShows() {
        LocalDateTime now = LocalDateTime.now();
        List<Course> completedCourses = DataStore.courses.values().stream()
                .filter(c -> now.isAfter(c.getEndTime()) && "SCHEDULED".equals(c.getStatus()))
                .collect(Collectors.toList());

        for (Course course : completedCourses) {
            List<CheckInRecord> records = DataStore.checkInRecords.values().stream()
                    .filter(r -> r.getCourseId().equals(course.getId()))
                    .collect(Collectors.toList());

            for (CheckInRecord record : records) {
                if (!record.getIsCheckedIn()) {
                    Member member = DataStore.members.get(record.getMemberId());
                    if (member != null) {
                        member.setCreditScore(member.getCreditScore() - 5);
                        member.setTotalNoShows(member.getTotalNoShows() + 1);
                        record.setRemarks("未签到，扣减信用分5分");
                        System.out.println("会员【" + member.getName() + "】未签到，扣减信用分5分");
                    }
                }
            }
            course.setStatus("COMPLETED");
        }
    }
}
