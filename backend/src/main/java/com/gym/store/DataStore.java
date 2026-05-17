package com.gym.store;

import com.gym.model.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class DataStore {
    public static final Map<String, Coach> coaches = new ConcurrentHashMap<>();
    public static final Map<String, Member> members = new ConcurrentHashMap<>();
    public static final Map<String, Course> courses = new ConcurrentHashMap<>();
    public static final Map<String, Booking> bookings = new ConcurrentHashMap<>();
    public static final Map<String, WaitlistEntry> waitlistEntries = new ConcurrentHashMap<>();
    public static final Map<String, CheckInRecord> checkInRecords = new ConcurrentHashMap<>();
    public static final Map<String, List<String>> venueTimeSlots = new ConcurrentHashMap<>();

    public static String generateId() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    static {
        Coach coach1 = new Coach();
        coach1.setId(generateId());
        coach1.setName("张教练");
        coach1.setPhone("13800138001");
        coach1.setSpecialty("瑜伽");
        coaches.put(coach1.getId(), coach1);

        Coach coach2 = new Coach();
        coach2.setId(generateId());
        coach2.setName("李教练");
        coach2.setPhone("13800138002");
        coach2.setSpecialty("力量训练");
        coaches.put(coach2.getId(), coach2);

        Coach coach3 = new Coach();
        coach3.setId(generateId());
        coach3.setName("王教练");
        coach3.setPhone("13800138003");
        coach3.setSpecialty("有氧舞蹈");
        coaches.put(coach3.getId(), coach3);

        Member member1 = new Member();
        member1.setId(generateId());
        member1.setName("会员A");
        member1.setPhone("13900139001");
        member1.setLevel("黄金会员");
        members.put(member1.getId(), member1);

        Member member2 = new Member();
        member2.setId(generateId());
        member2.setName("会员B");
        member2.setPhone("13900139002");
        member2.setLevel("普通会员");
        members.put(member2.getId(), member2);

        Member member3 = new Member();
        member3.setId(generateId());
        member3.setName("会员C");
        member3.setPhone("13900139003");
        member3.setLevel("钻石会员");
        members.put(member3.getId(), member3);
    }
}
