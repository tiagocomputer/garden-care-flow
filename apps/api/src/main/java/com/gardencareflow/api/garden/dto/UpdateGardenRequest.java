package com.gardencareflow.api.garden.dto;

import com.gardencareflow.api.garden.GardenType;

/** Campos opcionais; apenas os informados (não nulos) são atualizados. */
public record UpdateGardenRequest(
        String name,
        String location,
        GardenType type
) {
}
