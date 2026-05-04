package com.supermarket.controller;

import com.supermarket.entity.Member;
import com.supermarket.service.MemberService;
import com.supermarket.util.PageResult;
import com.supermarket.util.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/member")
public class MemberController {

    @Autowired
    private MemberService memberService;

    @GetMapping("/list")
    public Result<?> getMemberList(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        PageResult result = memberService.getMemberList(page, pageSize, keyword);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<?> getMemberById(@PathVariable Integer id) {
        Member member = memberService.getById(id);
        return Result.success(member);
    }

    @GetMapping("/phone/{phone}")
    public Result<?> getMemberByPhone(@PathVariable String phone) {
        Member member = memberService.getMemberByPhone(phone);
        return Result.success(member);
    }

    @GetMapping("/card/{card}")
    public Result<?> getMemberByCard(@PathVariable String card) {
        Member member = memberService.getMemberByCard(card);
        return Result.success(member);
    }

    @PostMapping("/register")
    public Result<?> registerMember(@RequestBody Member member) {
        try {
            Member newMember = memberService.registerMember(member);
            return Result.success(newMember);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping
    public Result<?> addMember(@RequestBody Member member) {
        boolean result = memberService.addMember(member);
        return Result.success(result);
    }

    @PutMapping
    public Result<?> updateMember(@RequestBody Member member) {
        boolean result = memberService.updateMember(member);
        return Result.success(result);
    }

    @DeleteMapping("/{id}")
    public Result<?> deleteMember(@PathVariable Integer id) {
        boolean result = memberService.deleteMember(id);
        return Result.success(result);
    }

    @PutMapping("/{id}/points")
    public Result<?> updatePoints(@PathVariable Integer id, @RequestParam Integer points) {
        boolean result = memberService.updatePoints(id, points);
        return Result.success(result);
    }
}