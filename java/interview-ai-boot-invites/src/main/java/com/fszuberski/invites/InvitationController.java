package com.fszuberski.invites;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
class InvitationController {
    private final InvitationService service;

    InvitationController(InvitationService service) {
        this.service = service;
    }

    record Redemption(String applicant) {}

    @PostMapping("/invitations/{id}/redeem")
    InvitationService.Receipt redeem(@PathVariable String id, @RequestBody Redemption request) {
        return service.redeem(id, request.applicant())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
