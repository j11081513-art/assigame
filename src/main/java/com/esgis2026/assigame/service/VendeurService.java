package com.esgis2026.assigame.service;

import com.esgis2026.assigame.entity.Vendeur;
import com.esgis2026.assigame.repository.VendeurRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;

@Service
public class VendeurService {
    private final VendeurRepository vendeurRepository;

    public VendeurService(VendeurRepository vendeurRepository) {
        this.vendeurRepository = vendeurRepository;
    }

    public Vendeur registerVendeur(Vendeur vendeur) {
        // Generate Unique ID (e.g., VND-xxxxxx)
        String uniqueId = "VND-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        
        // This unique ID is used for connection
        vendeur.setLogin_utilisateur(uniqueId);
        vendeur.setPassword_utilisateur(uniqueId); 
        
        // Handling required fields of Utilisateur
        if (vendeur.getSexe_utilisateur() == null) vendeur.setSexe_utilisateur("M");
        if (vendeur.getTelephone_utilisateur() == null) vendeur.setTelephone_utilisateur(uniqueId);
        
        return vendeurRepository.save(vendeur);
    }

    public List<Vendeur> getAllVendeurs() {
        return vendeurRepository.findAll();
    }

    public Vendeur getVendeurById(Long id) {
        return vendeurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vendeur non trouvé"));
    }

    public void deleteVendeur(Long id) {
        vendeurRepository.deleteById(id);
    }
}
