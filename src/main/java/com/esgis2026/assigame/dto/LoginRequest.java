package com.esgis2026.assigame.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String login_utilisateur;
    private String password_utilisateur;
}
