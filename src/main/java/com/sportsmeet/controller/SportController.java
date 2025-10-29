package com.sportsmeet.controller;

import com.sportsmeet.entity.Sport;
import com.sportsmeet.service.SportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/sports")
@RequiredArgsConstructor
public class SportController {
    
    private final SportService sportService;
    
    @GetMapping
    public ResponseEntity<List<Sport>> getAllSports() {
        return ResponseEntity.ok(sportService.getAllSports());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Sport> getSportById(@PathVariable Long id) {
        Sport sport = sportService.getSportById(id);
        return sport != null ? ResponseEntity.ok(sport) : ResponseEntity.notFound().build();
    }
    
    @PostMapping
    public ResponseEntity<Boolean> addSport(@RequestBody Sport sport) {
        return ResponseEntity.ok(sportService.addSport(sport));
    }
    
    @PutMapping
    public ResponseEntity<Boolean> updateSport(@RequestBody Sport sport) {
        return ResponseEntity.ok(sportService.updateSport(sport));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Boolean> deleteSport(@PathVariable Long id) {
        return ResponseEntity.ok(sportService.deleteSport(id));
    }
    
    @GetMapping("/type/{type}")
    public ResponseEntity<List<Sport>> getSportsByType(@PathVariable String type) {
        return ResponseEntity.ok(sportService.getSportsByType(type));
    }
}
