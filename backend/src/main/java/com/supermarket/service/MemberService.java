package com.supermarket.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.supermarket.entity.Member;
import com.supermarket.util.PageResult;

public interface MemberService extends IService<Member> {
    PageResult getMemberList(Integer page, Integer pageSize, String keyword);
    Member registerMember(Member member);
    boolean addMember(Member member);
    boolean updateMember(Member member);
    boolean deleteMember(Integer memberId);
    boolean updatePoints(Integer memberId, Integer points);
    Member getMemberByPhone(String phone);
    Member getMemberByCard(String memberCard);
}