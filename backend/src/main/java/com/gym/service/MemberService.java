package com.gym.service;

import com.gym.model.*;
import com.gym.store.DataStore;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MemberService {

    public List<Member> getAllMembers() {
        return new ArrayList<>(DataStore.members.values());
    }

    public Result<Member> createMember(Member member) {
        member.setId(DataStore.generateId());
        DataStore.members.put(member.getId(), member);
        return Result.success(member);
    }

    public Member getMemberById(String id) {
        return DataStore.members.get(id);
    }
}
