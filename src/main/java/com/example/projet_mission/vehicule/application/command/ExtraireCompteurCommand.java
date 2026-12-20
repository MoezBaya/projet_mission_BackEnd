package com.example.projet_mission.vehicule.application.command;

import java.io.InputStream;

public record ExtraireCompteurCommand(
        InputStream image,
        String contentType,
        long tailleOctets
) {}
