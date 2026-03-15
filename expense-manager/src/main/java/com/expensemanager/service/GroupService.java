package com.expensemanager.service;

import com.expensemanager.dto.GroupDTO;
import com.expensemanager.model.Group;
import com.expensemanager.model.Member;
import com.expensemanager.repository.ExpenseRepository;
import com.expensemanager.repository.GroupRepository;
import com.expensemanager.repository.MemberRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class GroupService {

    private final GroupRepository groupRepository;
    private final MemberRepository memberRepository;
    private final ExpenseRepository expenseRepository;

    public GroupDTO.Response createGroup(GroupDTO.CreateRequest request) {
        Group group = Group.builder()
                .name(request.getName())
                .description(request.getDescription())
                .category(request.getCategory())
                .build();
        group = groupRepository.save(group);
        return toResponse(group);
    }

    @Transactional(readOnly = true)
    public List<GroupDTO.Response> getAllGroups() {
        return groupRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public GroupDTO.Response getGroupById(Long id) {
        Group group = findGroupById(id);
        return toResponse(group);
    }

    public GroupDTO.Response updateGroup(Long id, GroupDTO.CreateRequest request) {
        Group group = findGroupById(id);
        group.setName(request.getName());
        group.setDescription(request.getDescription());
        group.setCategory(request.getCategory());
        return toResponse(groupRepository.save(group));
    }

    public void deleteGroup(Long id) {
        Group group = findGroupById(id);
        groupRepository.delete(group);
    }

    // ── Member management ──────────────────────────────────────────────────────

    public Member addMember(Long groupId, String name, String email) {
        Group group = findGroupById(groupId);
        Member member = Member.builder()
                .name(name)
                .email(email)
                .group(group)
                .build();
        return memberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public List<Member> getMembers(Long groupId) {
        findGroupById(groupId); // validate exists
        return memberRepository.findByGroupId(groupId);
    }

    public void removeMember(Long groupId, Long memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException("Member not found: " + memberId));
        if (!member.getGroup().getId().equals(groupId)) {
            throw new IllegalArgumentException("Member does not belong to this group");
        }
        memberRepository.delete(member);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    public Group findGroupById(Long id) {
        return groupRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Group not found: " + id));
    }

    private GroupDTO.Response toResponse(Group group) {
        BigDecimal total = expenseRepository.sumAmountByGroupId(group.getId());
        return GroupDTO.Response.builder()
                .id(group.getId())
                .name(group.getName())
                .description(group.getDescription())
                .category(group.getCategory())
                .createdAt(group.getCreatedAt())
                .memberCount(memberRepository.findByGroupId(group.getId()).size())
                .expenseCount(group.getExpenses() != null ? group.getExpenses().size() : 0)
                .totalAmount(total != null ? total : BigDecimal.ZERO)
                .build();
    }
}
