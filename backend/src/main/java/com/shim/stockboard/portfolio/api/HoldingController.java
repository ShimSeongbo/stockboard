package com.shim.stockboard.portfolio.api;

import com.shim.stockboard.portfolio.application.HoldingService;
import com.shim.stockboard.portfolio.domain.Holding;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/holdings")
public class HoldingController {

    private final HoldingService holdingService;

    public HoldingController(HoldingService holdingService) {
        this.holdingService = holdingService;
    }

    @GetMapping
    public List<HoldingResponse> findAll() {
        return holdingService.findAll().stream()
                .map(HoldingResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public HoldingResponse findById(@PathVariable Long id) {
        return HoldingResponse.from(holdingService.findById(id));
    }

    @PostMapping
    public ResponseEntity<HoldingResponse> create(@Valid @RequestBody CreateHoldingRequest request) {
        Holding created = holdingService.create(request.toCommand());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(HoldingResponse.from(created));
    }

    @PutMapping("/{id}")
    public HoldingResponse update(@PathVariable Long id, @Valid @RequestBody UpdateHoldingRequest request) {
        return HoldingResponse.from(holdingService.update(id, request.toCommand()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        holdingService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
