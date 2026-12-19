package com.example.projet_mission.chauffeur.application.command;

import java.io.InputStream;

public record ExtrairePermisCommand(
        InputStream image,
        String contentType,
        long tailleOctets
) {}
