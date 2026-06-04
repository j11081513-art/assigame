package com.esgis2026.assigame.controller;

import com.esgis2026.assigame.entity.Produit;
import com.esgis2026.assigame.service.ProduitService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;


@RestController
@RequestMapping("/api/produit")
public class ProduitController {
    final ProduitService produitService;

    public ProduitController(ProduitService produitService) {
        this.produitService = produitService;
    }

    @GetMapping("/list")
    public List<Produit> getAllProduit() {
        return produitService.getAllProduits();
    }
    @GetMapping("/{id}")
    public Produit getProduitById(@PathVariable Long id) {
        return produitService.getProduitById(id);
    }
    
    @PostMapping(value = "/add", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Produit createProduit(
            @RequestParam("nom_produit") String nomProduit,
            @RequestParam("statut") String statut,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "prix", required = false) Double prix,
            @RequestParam(value = "id_categorie", required = false) Long idCategorie,
            @RequestParam(value = "id_utilisateur", required = false) Long idUtilisateur,
            @RequestParam(value = "file", required = false) MultipartFile file
    ) throws IOException {
        return produitService.createProduit(nomProduit, statut, description, prix, idCategorie, idUtilisateur, file);
    }

    @DeleteMapping("/delete/{id}")
    public void deleteProduit(@PathVariable Long id) {
        produitService.deleteProduit(id);
    }

@PutMapping(value = "/update/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
public Produit updateProduit(
        @PathVariable Long id,
        @RequestParam(value = "nom_produit", required = false) String nomProduit,
        @RequestParam(value = "statut", required = false) String statut,
        @RequestParam(value = "description", required = false) String description,
        @RequestParam(value = "prix", required = false) Double prix,
        @RequestParam(value = "id_categorie", required = false) Long idCategorie,
        @RequestParam(value = "id_utilisateur", required = false) Long idUtilisateur,
        @RequestParam(value = "file", required = false) MultipartFile file
) throws IOException {
    return produitService.updateProduit(nomProduit, statut, description, prix, idCategorie, idUtilisateur, id, file);
}

    @PostMapping("/{id}/upload-image")
    public ResponseEntity<Produit> uploadImage(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().build();
            }
            Produit produit = produitService.uploadImage(id, file);
            return ResponseEntity.ok(produit);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/image")
    public ResponseEntity<byte[]> getImage(@PathVariable Long id) {
        try {
            Produit produit = produitService.getProduitById(id);
            if (produit.getImage() != null) {
                return ResponseEntity.ok()
                        .header("Content-Type", produit.getImage_type() != null ? produit.getImage_type() : "application/octet-stream")
                        .body(produit.getImage());
            }
            return ResponseEntity.notFound().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

}
