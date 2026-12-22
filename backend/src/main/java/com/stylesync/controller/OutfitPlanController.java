package com.stylesync.controller;

import com.stylesync.dto.common.ApiResponse;
import com.stylesync.dto.planner.OutfitPlanDto;
import com.stylesync.dto.planner.OutfitPlanRequest;
import com.stylesync.security.CustomUserDetails;
import com.stylesync.service.OutfitPlanService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/planner")
public class OutfitPlanController {

    private final OutfitPlanService planService;

    public OutfitPlanController(OutfitPlanService planService) {
        this.planService = planService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<OutfitPlanDto>>> getPlans(
            @AuthenticationPrincipal CustomUserDetails principal,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String dayOfWeek
    ) {
        return ResponseEntity.ok(ApiResponse.ok(
                planService.getPlans(principal.getId(), startDate, endDate, dayOfWeek)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<OutfitPlanDto>> getPlan(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(ApiResponse.ok(planService.getPlan(principal.getId(), id)));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<OutfitPlanDto>> addOrReplacePlan(
            @AuthenticationPrincipal CustomUserDetails principal,
            @Valid @RequestBody OutfitPlanRequest request
    ) {
        OutfitPlanDto saved = planService.createOrUpdateByDate(principal.getId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok("Outfit scheduled successfully.", saved));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<OutfitPlanDto>> updatePlan(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long id,
            @RequestBody OutfitPlanRequest request
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Outfit plan updated.",
                planService.updatePlan(principal.getId(), id, request)));
    }

    @PostMapping("/auto-fill")
    public ResponseEntity<ApiResponse<List<OutfitPlanDto>>> autoFillWeek(
            @AuthenticationPrincipal CustomUserDetails principal
    ) {
        return ResponseEntity.ok(ApiResponse.ok("Empty days auto-filled for this week.",
                planService.autoFillCurrentWeek(principal.getId())));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePlan(
            @AuthenticationPrincipal CustomUserDetails principal,
            @PathVariable Long id
    ) {
        planService.deletePlan(principal.getId(), id);
        return ResponseEntity.ok(ApiResponse.ok("Outfit plan removed.", null));
    }
}
