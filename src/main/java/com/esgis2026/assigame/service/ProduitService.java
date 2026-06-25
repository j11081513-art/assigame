package com.esgis2026.assigame.service;

import com.esgis2026.assigame.entity.CategorieProduit;
import com.esgis2026.assigame.entity.Produit;
import com.esgis2026.assigame.entity.Vendeur;
import com.esgis2026.assigame.repository.ProduitRepository;
import com.esgis2026.assigame.repository.VendeurRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProduitService {

    final ProduitRepository produitRepository;
    final VendeurRepository vendeurRepository;

    public ProduitService(ProduitRepository produitRepository, VendeurRepository vendeurRepository) {
        this.produitRepository = produitRepository;
        this.vendeurRepository = vendeurRepository;
    }

    public List<Produit> getAllProduits(){
        return produitRepository.findAll();
    }

    public List<Produit> getProduitsByVendeur(Long vendeurId) {
        return produitRepository.findByVendeurId(vendeurId);
    }

    public Produit createProduit(String nomProduit, String description, Double prix, Integer quantite, Integer garantieMois, 
                              String nomBoutique, String coordonneesBoutique, Long idCategorie, Long idVendeur,
                              MultipartFile image) throws IOException {

    // Validation 1 : Taille de l'image (Max 15 Mo)
    if (image != null && !image.isEmpty()) {
        long sizeInMb = image.getSize() / (1024 * 1024);
        if (sizeInMb > 15) {
            throw new RuntimeException("La taille de l'image ne doit pas dépasser 15 Mo.");
        }
    }

    // Validation 2 : Garantie minimum 1 mois
    if (garantieMois == null || garantieMois < 1) {
        throw new RuntimeException("La garantie minimum doit être de 1 mois.");
    }

    // Validation 3 : Nom de la boutique unique
    if (nomBoutique != null && !nomBoutique.trim().isEmpty()) {
        java.util.Optional<Vendeur> existingVendeur = vendeurRepository.findByNomBoutique(nomBoutique);
        if (existingVendeur.isPresent() && !existingVendeur.get().getId_utilisateur().equals(idVendeur)) {
            throw new RuntimeException("Le nom de boutique '" + nomBoutique + "' est déjà utilisé.");
        }
    }

    Produit produit = new Produit();
    produit.setNom_produit(nomProduit);
    produit.setStatut("VALIDE"); // Si on arrive ici, c'est validé automatiquement !
    produit.setDescription(description);
    produit.setPrix(prix);
    produit.setQuantite(quantite);
    produit.setGarantieMois(garantieMois);
    produit.setDate_ajout(LocalDateTime.now());

    if (idCategorie != null) {
        CategorieProduit cat = new CategorieProduit();
        cat.setIdcategorie_produit(idCategorie);
        produit.setCategorie_produit(cat);
    }

    if (idVendeur != null) {
        Vendeur vendeur = vendeurRepository.findById(idVendeur)
                .orElseThrow(() -> new RuntimeException("Vendeur introuvable"));
        
        // Mettre à jour les infos boutique du vendeur si elles sont fournies
        if (nomBoutique != null) vendeur.setNomBoutique(nomBoutique);
        if (coordonneesBoutique != null) vendeur.setCoordonneesBoutique(coordonneesBoutique);
        vendeurRepository.save(vendeur);

        produit.setVendeur(vendeur);
    }

    applyImage(produit, image);
    return produitRepository.save(produit);
}

public Produit updateProduit(String nomProduit, String statut, String description,
                              Double prix, Long idCategorie, Long idUtilisateur,
                              Long id, MultipartFile image) throws IOException {

    Produit produit = produitRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Produit not found with id " + id));

    if (nomProduit != null) produit.setNom_produit(nomProduit);
    if (statut != null) produit.setStatut(statut);
    if (description != null) produit.setDescription(description);
    if (prix != null) produit.setPrix(prix);

    if (idCategorie != null) {
        CategorieProduit cat = new CategorieProduit();
        cat.setIdcategorie_produit(idCategorie);
        produit.setCategorie_produit(cat);
    }

    if (idUtilisateur != null) {
        Vendeur user = new Vendeur();
        user.setId_utilisateur(idUtilisateur);
        produit.setVendeur(user);
    }

    applyImage(produit, image);
    return produitRepository.save(produit);
}

    public void deleteProduit(Long id){
        produitRepository.deleteById(id);
    }

    public Produit getProduitById(Long id){
        return produitRepository.findById(id)
                .orElseThrow(()->new RuntimeException("produit not found with id "+id));
    }

    public Produit uploadImage(Long id, MultipartFile file) throws IOException {
        Produit produit = getProduitById(id);
        applyImage(produit, file);
        return produitRepository.save(produit);
    }

    private void applyImage(Produit produit, MultipartFile image) throws IOException {
        if (image != null && !image.isEmpty()) {
            produit.setImage(image.getBytes());
            produit.setImage_type(image.getContentType());
        }
    }



    
}
