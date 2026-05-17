package com.gym.controller;

import com.gym.model.Member;
import com.gym.model.Result;
import com.gym.service.MemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/members")
@CrossOrigin
public class MemberController {

    @Autowired
    private MemberService memberService;

    @GetMapping
    public Result<List<Member>> getAllMembers() {
        return Result.success(memberService.getAllMembers());
    }

    @PostMapping
    public Result<Member> createMember(@RequestBody Member member) {
        return memberService.createMember(member);
    }

    @GetMapping("/{id}")
    public Result<Member> getMemberById(@PathVariable String id) {
        return Result.success(memberService.getMemberById(id));
    }
}
