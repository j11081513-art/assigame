package com.esgis2026.assigame.service;

import com.esgis2026.assigame.entity.Utilisateur;
import com.esgis2026.assigame.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UtilisateurService {
    final UtilisateurRepository utilisateurRepository;

    public UtilisateurService(UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    public List<Utilisateur> getAllUtilisateurs() {
        return utilisateurRepository.findAll();
    }

    public Utilisateur createUtilisateur(Utilisateur utilisateur) {
        return utilisateurRepository.save(utilisateur);
    }

    public void deleteUtilisateur(Long idUtilisateur) {
        utilisateurRepository.deleteById(idUtilisateur);
    }

    public Utilisateur updateUtilisateur(Utilisateur details, Long idUtilisateur) {
        Utilisateur utiliateur = utilisateurRepository.findById(idUtilisateur)
                .orElseThrow(()->new RuntimeException("utilisateur n'existe pas"));
        utiliateur.setNom_utilisateur(details.getNom_utilisateur());
        utiliateur.setMail_utilisateur(details.getMail_utilisateur());
        utiliateur.setSexe_utilisateur(details.getSexe_utilisateur());
        utiliateur.setResidence_utilisateur(details.getResidence_utilisateur());
        utiliateur.setPrenom_utilisateur(details.getPrenom_utilisateur());
        utiliateur.setLogin_utilisateur(details.getLogin_utilisateur());
        utiliateur.setPassword_utilisateur(details.getPassword_utilisateur());

        return utilisateurRepository.save(utiliateur);
    }

    public Utilisateur authenticate(String login, String password) {
        Utilisateur utilisateur = utilisateurRepository.findByLogin(login)
                .orElseThrow(() -> new RuntimeException("Login ou mot de passe incorrect"));
        
        // Attention: Idéalement, il faut utiliser BCrypt pour vérifier le mot de passe hashé
        // Ici on compare en clair comme c'est actuellement le cas dans votre entité.
        if (!utilisateur.getPassword_utilisateur().equals(password)) {
            throw new RuntimeException("Login ou mot de passe incorrect");
        }
        
        return utilisateur;
    }
}
