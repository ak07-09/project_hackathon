package com.expensemanager.controller;

import com.expensemanager.dto.SettlementDTO;
import com.expensemanager.service.SettlementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/groups/{groupId}/settlement")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class SettlementController {

    private final SettlementService settlementService;

    /**
     * GET /api/groups/{groupId}/settlement
     * Returns the full settlement summary: balances + optimal transactions.
     */
    @GetMapping
    public ResponseEntity<SettlementDTO.GroupSummary> getSettlement(@PathVariable Long groupId) {
        return ResponseEntity.ok(settlementService.getGroupSettlement(groupId));
    }
}
