package com.esgis2026.assigame.controller;

import com.esgis2026.assigame.entity.Vendeur;
import com.esgis2026.assigame.service.VendeurService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api/vendeurs")
public class VendeurController {

    private final VendeurService vendeurService;

    public VendeurController(VendeurService vendeurService) {
        this.vendeurService = vendeurService;
    }

    @GetMapping("/list")
    public List<Vendeur> getAllVendeurs() {
        return vendeurService.getAllVendeurs();
    }

    @GetMapping("/{id}")
    public Vendeur getVendeurById(@PathVariable Long id) {
        return vendeurService.getVendeurById(id);
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Vendeur vendeur) {
        try {
            Vendeur savedVendeur = vendeurService.registerVendeur(vendeur);
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Inscription réussie");
            response.put("uniqueId", savedVendeur.getLogin_utilisateur());
            response.put("vendeur", savedVendeur);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur lors de l'inscription : " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteVendeur(@PathVariable Long id) {
        try {
            vendeurService.deleteVendeur(id);
            return ResponseEntity.ok("Vendeur supprimé avec succès");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Erreur : " + e.getMessage());
        }
    }
}

