package com.idp.NotificationManagement.service;

import com.idp.NotificationManagement.model.Notification;
import com.idp.NotificationManagement.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

        @Autowired
        NotificationRepository notificationRepository;

        public Integer updateClaimStatus(int customerId){
            Notification notification = new Notification();
            notification.setCustomerId(customerId);
            notification.setMessage("Your claim status is updated.");
            Notification save = notificationRepository.save(notification);

            return save.getNotificationId();
        }

    public List<Notification> getAll() {
            return notificationRepository.findAll();
    }

    public Notification getNotificationById(int notificationId) {
             return notificationRepository.findById(notificationId)
                     .orElseThrow(() -> new RuntimeException("Notification Not Found"));
    }

    public List<Notification> getNotificationByCustomerId(int customerId) {
            return notificationRepository.findByCustomerId(customerId);
    }


    public List<Integer> getNotificationIdsByCustomerId(int customerId) {
            return notificationRepository.findByCustomerId(customerId)
                    .stream()
                    .map(Notification::getNotificationId)
                    .toList();
    }

    public Integer policyUpdate(int customerId, int policyId) {

        Notification notification = new Notification();
        notification.setCustomerId(customerId);
        notification.setMessage(String.format("Your policyId %d is updated.", policyId));
        Notification save = notificationRepository.save(notification);

        return save.getNotificationId();
    }

    public Integer policyPurchase(int customerId, int policyId) {
            Notification notification = new Notification();
            notification.setCustomerId(customerId);
            String message = "Dear customer, Your Policy " + policyId + " purchased Successfully!";
            notification.setMessage(message);
            Notification save = notificationRepository.save(notification);

            return save.getNotificationId();
    }
}
