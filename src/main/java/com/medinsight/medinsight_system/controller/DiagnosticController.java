package com.medinsight.medinsight_system.controller;

import com.medinsight.medinsight_system.model.Diagnostic;
import com.medinsight.medinsight_system.repository.DiagnosticRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/diagnostics")
public class DiagnosticController {

    @Autowired
    private DiagnosticRepository diagnosticRepository;

    @GetMapping
    public List<Diagnostic> getAllDiagnostics() {
        return diagnosticRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Diagnostic> getDiagnosticById(@PathVariable Long id) {
        Optional<Diagnostic> diagnostic = diagnosticRepository.findById(id);
        return diagnostic.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public Diagnostic createDiagnostic(@RequestBody Diagnostic diagnostic) {
        return diagnosticRepository.save(diagnostic);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Diagnostic> updateDiagnostic(@PathVariable Long id, @RequestBody Diagnostic details) {
        Optional<Diagnostic> optionalDiagnostic = diagnosticRepository.findById(id);
        if (!optionalDiagnostic.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        Diagnostic diagnostic = optionalDiagnostic.get();
        diagnostic.setPatientId(details.getPatientId());
        diagnostic.setDoctorId(details.getDoctorId());
        diagnostic.setDescription(details.getDescription());
        diagnostic.setDate(details.getDate());
        return ResponseEntity.ok(diagnosticRepository.save(diagnostic));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDiagnostic(@PathVariable Long id) {
        Optional<Diagnostic> diagnostic = diagnosticRepository.findById(id);
        if (!diagnostic.isPresent()) return ResponseEntity.notFound().build();
        diagnosticRepository.delete(diagnostic.get());
        return ResponseEntity.ok().build();
    }
}
