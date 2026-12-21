package com.example.projet_mission.shared.storage;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Dossier où sont rangées les photos et scans (factures, constats, papiers du véhicule). */
@ConfigurationProperties(prefix = "app.storage")
public record StockageProperties(@DefaultValue("./data/fichiers") String dossier) {}
