package com.esgis2026.assigame.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "vendeur")
@PrimaryKeyJoinColumn(name = "id_utilisateur")
public class Vendeur extends Utilisateur {

    @Column
    private Integer age;

    @Column(length = 100)
    private String nationalite;

    @Column(length = 200)
    private String adresse;

    @Column(unique = true, length = 150)
    private String nomBoutique;

    @Column(length = 250)
    private String coordonneesBoutique;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "id_administrateur")
    private Administrateur administrateur;

    @JsonIgnore
    @OneToMany(mappedBy = "vendeur")
    private List<Produit> produits;

}
