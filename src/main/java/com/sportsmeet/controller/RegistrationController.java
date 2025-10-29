package com.sportsmeet.controller;

import com.sportsmeet.entity.Registration;
import com.sportsmeet.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/registrations")
@RequiredArgsConstructor
public class RegistrationController {
    
    private final RegistrationService registrationService;
    
    @GetMapping
    public ResponseEntity<List<Registration>> getAllRegistrations() {
        return ResponseEntity.ok(registrationService.getAllRegistrations());
    }
    
    @GetMapping("/details")
    public ResponseEntity<List<Registration>> getRegistrationDetails() {
        return ResponseEntity.ok(registrationService.getRegistrationDetails());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Registration> getRegistrationById(@PathVariable Long id) {
        Registration registration = registrationService.getRegistrationById(id);
        return registration != null ? ResponseEntity.ok(registration) : ResponseEntity.notFound().build();
    }
    
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Registration>> getRegistrationsByStudentId(@PathVariable Long studentId) {
        return ResponseEntity.ok(registrationService.getRegistrationsByStudentId(studentId));
    }
    
    @GetMapping("/sport/{sportId}")
    public ResponseEntity<List<Registration>> getRegistrationsBySportId(@PathVariable Long sportId) {
        return ResponseEntity.ok(registrationService.getRegistrationsBySportId(sportId));
    }
    
    @PostMapping
    public ResponseEntity<Boolean> registerSport(@RequestBody Registration registration) {
        return ResponseEntity.ok(registrationService.registerSport(registration));
    }
    
    @PutMapping
    public ResponseEntity<Boolean> updateRegistration(@RequestBody Registration registration) {
        return ResponseEntity.ok(registrationService.updateRegistration(registration));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteRegistration(@PathVariable Long id) {
        return ResponseEntity.ok(registrationService.deleteRegistration(id));
    }
}
