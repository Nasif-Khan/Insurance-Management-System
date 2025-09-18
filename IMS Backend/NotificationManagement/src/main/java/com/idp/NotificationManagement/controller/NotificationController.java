package com.idp.NotificationManagement.controller;

import com.idp.NotificationManagement.model.Notification;
import com.idp.NotificationManagement.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/health-check")
    public String healthCheck(){
        return "Notification Management Service is up and running";
    }

    @GetMapping("/get-all")
    public List<Notification> getAll(){
        return notificationService.getAll();
    }

    @GetMapping("/{notificationId}")
    public Notification getNotificationById(@PathVariable int notificationId){
        return notificationService.getNotificationById(notificationId);
    }

    @GetMapping("/customer/{customerId}")
    public List<Notification> getNotificationByCustomerId(@PathVariable int customerId){
        return notificationService.getNotificationByCustomerId(customerId);
    }

    @GetMapping("/customer/notif-ids/{customerId}")
    public List<Integer> getNotificationIdsByCustomerId(@PathVariable int customerId){
        return notificationService.getNotificationIdsByCustomerId(customerId);
    }

    @PostMapping("/claim-status-update")
    public Integer claimStatusUpdate(@RequestBody int customerId){
        return notificationService.updateClaimStatus(customerId);
//        return "Claim Status Updated Successfully";
    }
//    Notification for policy update
    @PostMapping("/policy-update/{policyId}")
    public Integer policyUpdate(@RequestBody int customerId, @PathVariable int policyId){
        return notificationService.policyUpdate(customerId, policyId);
    }

    @PostMapping("/policy-purchase/{policyId}")
    public Integer policyPurchase(@RequestBody int customerId, @PathVariable int policyId){
        return notificationService.policyPurchase(customerId,policyId);
    }

}
