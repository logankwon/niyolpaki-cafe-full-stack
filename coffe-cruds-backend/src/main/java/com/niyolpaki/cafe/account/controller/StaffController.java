package com.niyolpaki.cafe.account.controller;

import com.niyolpaki.cafe.account.dto.StaffMemberRequest;
import com.niyolpaki.cafe.account.dto.StaffMemberView;
import com.niyolpaki.cafe.account.service.StaffDirectoryService;
import com.niyolpaki.cafe.utilities.ApiEnvelope;
import com.niyolpaki.cafe.utilities.ResponseHandler;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/coffeecore/staff")
public class StaffController {

    private final StaffDirectoryService staffDirectoryService;
    private final ResponseHandler responseHandler;

    public StaffController(StaffDirectoryService staffDirectoryService, ResponseHandler responseHandler) {
        this.staffDirectoryService = staffDirectoryService;
        this.responseHandler = responseHandler;
    }

    @GetMapping
    @PreAuthorize("@access.allow('PERSONAL')")
    public ResponseEntity<ApiEnvelope<List<StaffMemberView>>> list() {
        return responseHandler.ok(staffDirectoryService.list());
    }

    @PostMapping
    @PreAuthorize("@access.edit('PERSONAL')")
    public ResponseEntity<ApiEnvelope<StaffMemberView>> create(@Valid @RequestBody StaffMemberRequest request) {
        return responseHandler.ok("Usuario registrado", staffDirectoryService.create(request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("@access.edit('PERSONAL')")
    public ResponseEntity<ApiEnvelope<Void>> deactivate(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails actor
    ) {
        staffDirectoryService.deactivate(id, actor.getUsername());
        return responseHandler.ok("Usuario dado de baja", null);
    }
}
