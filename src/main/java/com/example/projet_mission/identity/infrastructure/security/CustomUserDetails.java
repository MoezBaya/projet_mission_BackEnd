package com.example.projet_mission.identity.infrastructure.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.example.projet_mission.identity.domain.model.IdentifiantsCompte;

/**
 * Implémentation de UserDetails qui expose les informations
 * de l'utilisateur (email, rôle) — sans charger l'entité complète.
 *
 * ⚠️ Ne contient pas Utilisateur (domain) pour rester découplé.
 * Le controller peut récupérer l'utilisateur via email.
 */
public class CustomUserDetails implements UserDetails {

    private final IdentifiantsCompte identifiants;

    public CustomUserDetails(IdentifiantsCompte identifiants) {
        this.identifiants = identifiants;
    }

    public IdentifiantsCompte getIdentifiants() {
        return identifiants;
    }

    public String getEmail() {
        return identifiants.email();
    }

    public Long getUtilisateurId() {
        return identifiants.utilisateurId();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(
                "ROLE_" + identifiants.role().name()));
    }

    @Override
    public String getPassword() {
        return identifiants.hashMotDePasse();
    }

    @Override
    public String getUsername() {
        return identifiants.email();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
