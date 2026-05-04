package com.supermarket.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.supermarket.entity.Member;
import com.supermarket.mapper.MemberMapper;
import com.supermarket.service.MemberService;
import com.supermarket.util.PageResult;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.HashMap;

@Service
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    @Override
    public PageResult getMemberList(Integer page, Integer pageSize, String keyword) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Member::getMemberName, keyword)
                   .or()
                   .like(Member::getPhone, keyword)
                   .or()
                   .like(Member::getMemberCard, keyword);
        }
        Long total = baseMapper.selectCount(wrapper);

        wrapper.orderByDesc(Member::getCreateTime);
        wrapper.last("LIMIT " + (page - 1) * pageSize + ", " + pageSize);
        List<Member> list = baseMapper.selectList(wrapper);

        List<Map<String, Object>> result = new ArrayList<Map<String, Object>>();
        for (Member member : list) {
            Map<String, Object> map = new HashMap<String, Object>();
            map.put("memberId", member.getMemberId());
            map.put("memberName", member.getMemberName());
            map.put("phone", member.getPhone());
            map.put("memberCard", member.getMemberCard());
            map.put("points", member.getPoints());
            map.put("status", member.getStatus());
            result.add(map);
        }
        PageResult pageResult = new PageResult();
        pageResult.setTotal(total);
        pageResult.setRecords(result);
        return pageResult;
    }

    @Override
    public Member registerMember(Member member) {
        Member existingMember = getMemberByPhone(member.getPhone());
        if (existingMember != null) {
            throw new RuntimeException("该手机号已注册");
        }
        if (member.getStatus() == null) {
            member.setStatus(1);
        }
        if (member.getPoints() == null) {
            member.setPoints(100);
        }
        String memberCard = "MEM" + System.currentTimeMillis();
        member.setMemberCard(memberCard);
        baseMapper.insert(member);
        return member;
    }

    @Override
    public boolean addMember(Member member) {
        if (member.getStatus() == null) {
            member.setStatus(1);
        }
        if (member.getPoints() == null) {
            member.setPoints(0);
        }
        return baseMapper.insert(member) > 0;
    }

    @Override
    public boolean updateMember(Member member) {
        return baseMapper.updateById(member) > 0;
    }

    @Override
    public boolean deleteMember(Integer memberId) {
        return baseMapper.deleteById(memberId) > 0;
    }

    @Override
    public boolean updatePoints(Integer memberId, Integer points) {
        Member member = baseMapper.selectById(memberId);
        if (member == null) {
            throw new RuntimeException("会员不存在");
        }
        member.setPoints(member.getPoints() + points);
        return baseMapper.updateById(member) > 0;
    }

    @Override
    public Member getMemberByPhone(String phone) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getPhone, phone);
        return baseMapper.selectOne(wrapper);
    }

    @Override
    public Member getMemberByCard(String memberCard) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Member::getMemberCard, memberCard);
        return baseMapper.selectOne(wrapper);
    }
}