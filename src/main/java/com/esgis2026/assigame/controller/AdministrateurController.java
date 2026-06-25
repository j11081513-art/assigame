package com.esgis2026.assigame.controller;

import com.esgis2026.assigame.entity.Administrateur;
import com.esgis2026.assigame.service.AdministrateurService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/administrateur")
public class AdministrateurController {
    
    private final AdministrateurService administrateurService;

    public AdministrateurController(AdministrateurService administrateurService) {
        this.administrateurService = administrateurService;
    }

    @GetMapping("/list")
    public List<Administrateur> getAllAdministrateurs() {
        return administrateurService.getAllAdministrateurs();
    }

    @PostMapping("/register")
    public ResponseEntity<Administrateur> createAdministrateur(@RequestBody Administrateur administrateur) {
        try {
            Administrateur newAdmin = administrateurService.createAdministrateur(administrateur);
            return ResponseEntity.ok(newAdmin);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @DeleteMapping("/delete/{id}")
    public void deleteAdministrateur(@PathVariable Long id) {
        administrateurService.deleteAdministrateur(id);
    }
}
