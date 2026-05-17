package com.gym.service;

import com.gym.model.*;
import com.gym.store.DataStore;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BookingService {

    public Result<Object> bookCourse(String courseId, String memberId) {
        Course course = DataStore.courses.get(courseId);
        Member member = DataStore.members.get(memberId);

        if (course == null) {
            return Result.error("课程不存在");
        }
        if (member == null) {
            return Result.error("会员不存在");
        }

        boolean hasExistingBooking = DataStore.bookings.values().stream()
                .anyMatch(b -> b.getCourseId().equals(courseId) && b.getMemberId().equals(memberId) && "CONFIRMED".equals(b.getStatus()));
        if (hasExistingBooking) {
            return Result.error("您已预约该课程");
        }

        if (member.getRemainingBookings() <= 0) {
            return Result.error("剩余预约次数不足");
        }

        String memberLevel = member.getLevel();
        int availableSlots = course.getMaxCapacity() - course.getCurrentBookings();
        
        if ("普通会员".equals(memberLevel)) {
            if (availableSlots <= 0) {
            } else if (availableSlots <= 2) {
                return Result.error("该课程仅剩" + availableSlots + "个名额，仅对高级会员开放");
            }
        } else if ("黄金会员".equals(memberLevel)) {
            if (availableSlots <= 0) {
            } else if (availableSlots <= 1) {
                return Result.error("该课程仅剩" + availableSlots + "个名额，仅对钻石会员开放");
            }
        }

        if (course.getCurrentBookings() < course.getMaxCapacity()) {
            Booking booking = new Booking();
            booking.setId(DataStore.generateId());
            booking.setCourseId(courseId);
            booking.setCourseName(course.getName());
            booking.setMemberId(memberId);
            booking.setMemberName(member.getName());

            member.setRemainingBookings(member.getRemainingBookings() - 1);
            course.setCurrentBookings(course.getCurrentBookings() + 1);

            DataStore.bookings.put(booking.getId(), booking);

            CheckInRecord checkInRecord = new CheckInRecord();
            checkInRecord.setId(DataStore.generateId());
            checkInRecord.setCourseId(courseId);
            checkInRecord.setMemberId(memberId);
            checkInRecord.setMemberName(member.getName());
            checkInRecord.setCourseName(course.getName());
            DataStore.checkInRecords.put(checkInRecord.getId(), checkInRecord);

            return Result.success(booking);
        } else {
            WaitlistEntry waitlistEntry = new WaitlistEntry();
            waitlistEntry.setId(DataStore.generateId());
            waitlistEntry.setCourseId(courseId);
            waitlistEntry.setMemberId(memberId);
            waitlistEntry.setMemberName(member.getName());

            long currentWaitlistCount = DataStore.waitlistEntries.values().stream()
                    .filter(w -> w.getCourseId().equals(courseId) && "WAITING".equals(w.getStatus()))
                    .count();
            waitlistEntry.setQueuePosition((int) currentWaitlistCount + 1);

            DataStore.waitlistEntries.put(waitlistEntry.getId(), waitlistEntry);
            course.setWaitlistCount(course.getWaitlistCount() + 1);

            return Result.success(waitlistEntry);
        }
    }

    public Result<String> cancelBooking(String bookingId) {
        Booking booking = DataStore.bookings.get(bookingId);
        if (booking == null) {
            return Result.error("预约不存在");
        }

        Course course = DataStore.courses.get(booking.getCourseId());
        Member member = DataStore.members.get(booking.getMemberId());

        LocalDateTime now = LocalDateTime.now();
        long hoursBeforeStart = Duration.between(now, course.getStartTime()).toHours();

        if (hoursBeforeStart < 2) {
            member.setRemainingBookings(member.getRemainingBookings() - 1);
        } else {
            member.setRemainingBookings(member.getRemainingBookings() + 1);
        }

        booking.setStatus("CANCELLED");
        booking.setCancelTime(now);
        course.setCurrentBookings(course.getCurrentBookings() - 1);

        processWaitlist(course);

        return Result.success("取消成功");
    }

    private void processWaitlist(Course course) {
        List<WaitlistEntry> waitlist = DataStore.waitlistEntries.values().stream()
                .filter(w -> w.getCourseId().equals(course.getId()) && "WAITING".equals(w.getStatus()))
                .sorted(Comparator.comparing(WaitlistEntry::getAddedTime))
                .collect(Collectors.toList());

        if (!waitlist.isEmpty() && course.getCurrentBookings() < course.getMaxCapacity()) {
            WaitlistEntry nextEntry = waitlist.get(0);
            nextEntry.setStatus("CONVERTED");

            Member member = DataStore.members.get(nextEntry.getMemberId());
            if (member != null && member.getRemainingBookings() > 0) {
                member.setRemainingBookings(member.getRemainingBookings() - 1);

                Booking newBooking = new Booking();
                newBooking.setId(DataStore.generateId());
                newBooking.setCourseId(course.getId());
                newBooking.setCourseName(course.getName());
                newBooking.setMemberId(nextEntry.getMemberId());
                newBooking.setMemberName(nextEntry.getMemberName());
                newBooking.setIsFromWaitlist(true);

                DataStore.bookings.put(newBooking.getId(), newBooking);
                course.setCurrentBookings(course.getCurrentBookings() + 1);
                course.setWaitlistCount(course.getWaitlistCount() - 1);

                for (int i = 1; i < waitlist.size(); i++) {
                    waitlist.get(i).setQueuePosition(i);
                }
            }
        }
    }

    public Result<String> checkIn(String courseId, String memberId) {
        Optional<CheckInRecord> recordOpt = DataStore.checkInRecords.values().stream()
                .filter(r -> r.getCourseId().equals(courseId) && r.getMemberId().equals(memberId))
                .findFirst();

        if (recordOpt.isPresent()) {
            CheckInRecord record = recordOpt.get();
            record.setIsCheckedIn(true);
            record.setCheckInTime(LocalDateTime.now());

            Optional<Booking> bookingOpt = DataStore.bookings.values().stream()
                    .filter(b -> b.getCourseId().equals(courseId) && b.getMemberId().equals(memberId))
                    .findFirst();
            bookingOpt.ifPresent(b -> b.setIsCheckedIn(true));

            return Result.success("签到成功");
        }
        return Result.error("签到记录不存在");
    }

    public List<Booking> getAllBookings() {
        return new ArrayList<>(DataStore.bookings.values());
    }

    public List<WaitlistEntry> getWaitlistByCourseId(String courseId) {
        return DataStore.waitlistEntries.values().stream()
                .filter(w -> w.getCourseId().equals(courseId))
                .collect(Collectors.toList());
    }

    public List<WaitlistEntry> getAllWaitlistEntries() {
        return new ArrayList<>(DataStore.waitlistEntries.values());
    }
}
