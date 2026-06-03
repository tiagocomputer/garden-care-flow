package com.gardencareflow.api.garden;

import com.gardencareflow.api.common.NotFoundException;
import com.gardencareflow.api.garden.dto.CreateGardenRequest;
import com.gardencareflow.api.garden.dto.GardenResponse;
import com.gardencareflow.api.garden.dto.UpdateGardenRequest;
import com.gardencareflow.api.user.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class GardenService {

    private final GardenRepository gardenRepository;
    private final UserRepository userRepository;

    public GardenService(GardenRepository gardenRepository, UserRepository userRepository) {
        this.gardenRepository = gardenRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public GardenResponse create(UUID userId, CreateGardenRequest request) {
        Garden garden = new Garden();
        garden.setUser(userRepository.getReferenceById(userId));
        garden.setName(request.name());
        garden.setLocation(request.location());
        garden.setType(request.type());
        return GardenResponse.from(gardenRepository.save(garden));
    }

    @Transactional(readOnly = true)
    public List<GardenResponse> list(UUID userId) {
        return gardenRepository.findByUserIdOrderByCreatedAtDesc(userId).stream()
                .map(GardenResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public GardenResponse get(UUID userId, UUID gardenId) {
        return GardenResponse.from(requireOwned(userId, gardenId));
    }

    @Transactional
    public GardenResponse update(UUID userId, UUID gardenId, UpdateGardenRequest request) {
        Garden garden = requireOwned(userId, gardenId);
        if (request.name() != null) {
            garden.setName(request.name());
        }
        if (request.location() != null) {
            garden.setLocation(request.location());
        }
        if (request.type() != null) {
            garden.setType(request.type());
        }
        return GardenResponse.from(gardenRepository.save(garden));
    }

    /** Usado por outros módulos para validar que a horta pertence ao usuário. */
    public Garden requireOwned(UUID userId, UUID gardenId) {
        return gardenRepository.findByIdAndUserId(gardenId, userId)
                .orElseThrow(() -> new NotFoundException("Horta não encontrada"));
    }
}
