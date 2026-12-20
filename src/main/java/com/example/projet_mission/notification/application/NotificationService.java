package com.example.projet_mission.notification.application;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.projet_mission.notification.application.command.CreerNotificationCommand;
import com.example.projet_mission.notification.application.dto.NotificationDto;
import com.example.projet_mission.notification.domain.model.Notification;
import com.example.projet_mission.notification.domain.port.NotificationRepository;
import com.example.projet_mission.shared.domain.exception.NotFoundException;

@Service
@Transactional
public class NotificationService {

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    // -------------------------------------------------------------------------
    // Création (appelée par les autres modules via events ou directement)
    // -------------------------------------------------------------------------

    public NotificationDto creer(CreerNotificationCommand cmd) {
        Notification notification = new Notification(
                cmd.destinataireId(),
                cmd.type(),
                cmd.message());
        return NotificationDto.from(repository.save(notification));
    }

    // -------------------------------------------------------------------------
    // Consultation
    // -------------------------------------------------------------------------

    @Transactional(readOnly = true)
    public Page<NotificationDto> lister(Long destinataireId, Pageable pageable) {
        return repository.findByDestinataireId(destinataireId, pageable)
                .map(NotificationDto::from);
    }

    @Transactional(readOnly = true)
    public long compterNonLues(Long destinataireId) {
        return repository.countByDestinataireIdAndLueFalse(destinataireId);
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> listerNonLues(Long destinataireId) {
        return repository.findByDestinataireIdAndLueFalse(destinataireId)
                .stream()
                .map(NotificationDto::from)
                .toList();
    }

    // -------------------------------------------------------------------------
    // Actions
    // -------------------------------------------------------------------------

    public NotificationDto marquerLue(Long id, Long destinataireId) {
        Notification notification = charger(id);
        verifierDestinataire(notification, destinataireId);
        notification.marquerLue();
        return NotificationDto.from(repository.save(notification));
    }

    public void marquerToutesLues(Long destinataireId) {
        List<Notification> nonLues = repository
                .findByDestinataireIdAndLueFalse(destinataireId);
        nonLues.forEach(Notification::marquerLue);
        nonLues.forEach(repository::save);
    }

    public void supprimer(Long id, Long destinataireId) {
        Notification notification = charger(id);
        verifierDestinataire(notification, destinataireId);
        repository.deleteById(id);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private Notification charger(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Notification introuvable : " + id));
    }

    private void verifierDestinataire(Notification notification, Long destinataireId) {
        if (!notification.getDestinataireId().equals(destinataireId)) {
            throw new NotFoundException("Notification introuvable pour cet utilisateur");
        }
    }
}
