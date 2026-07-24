package com.example.assurance.model;

import java.time.LocalDate;

public record CropDeclaration(
        String farmerId,
        double hectares,
        String cropType,
        LocalDate semisDate,
        String zone
) {}