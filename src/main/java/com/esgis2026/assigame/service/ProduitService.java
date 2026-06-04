package com.esgis2026.assigame.service;

import com.esgis2026.assigame.entity.Produit;
import com.esgis2026.assigame.repository.ProduitRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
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

    public Produit createProduit(Produit produit, MultipartFile image) throws IOException{
        applyImage(produit, image);
        return produitRepository.save(produit);
    }

    public Produit updateProduit(Produit details, Long id, MultipartFile image) throws IOException{
        Produit produit = produitRepository.findById(id)
                .orElseThrow(()->new RuntimeException("produit not found with id "+id));
        
        if(details.getNom_produit() != null) {
            produit.setNom_produit(details.getNom_produit());
        }
        if(details.getPrix() != null) {
            produit.setPrix(details.getPrix());
        }
        if(details.getDescription() != null) {
            produit.setDescription(details.getDescription());
        }
        if(details.getStatut() != null) {
            produit.setStatut(details.getStatut());
        }
        if(details.getCategorie_produit() != null) {
            produit.setCategorie_produit(details.getCategorie_produit());
        }
        if(details.getDate_ajout() != null) {
            produit.setDate_ajout(details.getDate_ajout());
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
