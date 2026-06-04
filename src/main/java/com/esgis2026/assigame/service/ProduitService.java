package com.esgis2026.assigame.service;

import com.esgis2026.assigame.entity.CategorieProduit;
import com.esgis2026.assigame.entity.Produit;
import com.esgis2026.assigame.entity.Utilisateur;
import com.esgis2026.assigame.repository.ProduitRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProduitService {

    final ProduitRepository produitRepository;

    public ProduitService(ProduitRepository produitRepository) {
        this.produitRepository = produitRepository;
    }

    public List<Produit> getAllProduits(){
        return produitRepository.findAll();
    }

    public Produit createProduit(String nomProduit, String statut, String description,
                              Double prix, Long idCategorie, Long idUtilisateur,
                              MultipartFile image) throws IOException {
    Produit produit = new Produit();
    produit.setNom_produit(nomProduit);
    produit.setStatut(statut);
    produit.setDescription(description);
    produit.setPrix(prix);
    produit.setDate_ajout(LocalDateTime.now());

    // Lier la catégorie si fournie
    if (idCategorie != null) {
        CategorieProduit cat = new CategorieProduit();
        cat.setIdcategorie_produit(idCategorie);
        produit.setCategorie_produit(cat);
    }

    // Lier l'utilisateur si fourni
    if (idUtilisateur != null) {
        Utilisateur user = new Utilisateur();
        user.setId_utilisateur(idUtilisateur);
        produit.setUtilisateur(user);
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
        Utilisateur user = new Utilisateur();
        user.setId_utilisateur(idUtilisateur);
        produit.setUtilisateur(user);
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
