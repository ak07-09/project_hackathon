package com.expensemanager.controller;

import com.expensemanager.dto.GroupDTO;
import com.expensemanager.model.Member;
import com.expensemanager.service.GroupService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/groups")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class GroupController {

    private final GroupService groupService;

    // ── Groups ────────────────────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<GroupDTO.Response> createGroup(@Valid @RequestBody GroupDTO.CreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(groupService.createGroup(request));
    }

    @GetMapping
    public ResponseEntity<List<GroupDTO.Response>> getAllGroups() {
        return ResponseEntity.ok(groupService.getAllGroups());
    }

    @GetMapping("/{id}")
    public ResponseEntity<GroupDTO.Response> getGroup(@PathVariable Long id) {
        return ResponseEntity.ok(groupService.getGroupById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<GroupDTO.Response> updateGroup(
            @PathVariable Long id,
            @Valid @RequestBody GroupDTO.CreateRequest request) {
        return ResponseEntity.ok(groupService.updateGroup(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroup(@PathVariable Long id) {
        groupService.deleteGroup(id);
        return ResponseEntity.noContent().build();
    }

    // ── Members ───────────────────────────────────────────────────────────────

    @PostMapping("/{groupId}/members")
    public ResponseEntity<Member> addMember(
            @PathVariable Long groupId,
            @RequestBody Map<String, String> body) {
        String name = body.get("name");
        String email = body.get("email");
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(groupService.addMember(groupId, name, email));
    }

    @GetMapping("/{groupId}/members")
    public ResponseEntity<List<Member>> getMembers(@PathVariable Long groupId) {
        return ResponseEntity.ok(groupService.getMembers(groupId));
    }

    @DeleteMapping("/{groupId}/members/{memberId}")
    public ResponseEntity<Void> removeMember(
            @PathVariable Long groupId,
            @PathVariable Long memberId) {
        groupService.removeMember(groupId, memberId);
        return ResponseEntity.noContent().build();
    }
}
