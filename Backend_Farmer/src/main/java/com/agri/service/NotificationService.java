package com.agri.service;

import com.agri.entity.*;
import com.agri.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    
    @Transactional
    public Notification sendNotification(User user, String title, String message, Notification.NotificationType type) {
        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .isRead(false)
                .build();
        
        return notificationRepository.save(notification);
    }
    
    public List<Notification> getUserNotifications(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found!"));
        
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public Long getUnreadCount(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found!"));
        
        return notificationRepository.countUnreadNotifications(user);
    }
    
    @Transactional
    public void markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found!"));
        
        notification.setIsRead(true);
        notificationRepository.save(notification);
    }
    
    @Transactional
    public void markAllAsRead(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found!"));
        
        notificationRepository.markAllAsRead(user);
    }
    
    // ==================== BOOKING NOTIFICATIONS ====================
    
    public void notifyNewBookingRequest(Booking booking) {
        String message = String.format(
                "New booking request from %s for %s (%s quintals) at ₹%s/quintal",
                booking.getBuyer().getUser().getName(),
                booking.getCrop().getCropName(),
                booking.getQuantity(),
                booking.getPricePerQuintal()
        );
        
        sendNotification(
                booking.getFarmer().getUser(),
                "New Booking Request! 📦",
                message,
                Notification.NotificationType.BOOKING_REQUEST
        );
    }
    
    public void notifyBookingStatusChange(Booking booking) {
        String title;
        String message;
        
        switch (booking.getStatus()) {
            case ACCEPTED:
                title = "Booking Accepted! ✅";
                message = String.format("Your booking #%s has been accepted by %s",
                        booking.getBookingNumber(),
                        booking.getFarmer().getUser().getName());
                break;
            case REJECTED:
                title = "Booking Rejected ❌";
                message = String.format("Your booking #%s has been rejected. %s",
                        booking.getBookingNumber(),
                        booking.getRejectionReason() != null ? "Reason: " + booking.getRejectionReason() : "");
                break;
            case CANCELLED:
                title = "Booking Cancelled";
                message = String.format("Booking #%s has been cancelled by the buyer",
                        booking.getBookingNumber());
                // Notify farmer
                sendNotification(booking.getFarmer().getUser(), title, message, 
                        Notification.NotificationType.BOOKING_REJECTED);
                return;
            default:
                title = "Booking Update";
                message = String.format("Booking #%s status updated to %s",
                        booking.getBookingNumber(),
                        booking.getStatus());
        }
        
        sendNotification(
                booking.getBuyer().getUser(),
                title,
                message,
                Notification.NotificationType.BOOKING_ACCEPTED
        );
    }
    
    public void notifyAdminsNewBuyerRegistration(Buyer buyer) {
        List<User> admins = userRepository.findByRole(User.Role.ADMIN);
        
        for (User admin : admins) {
            sendNotification(
                    admin,
                    "New Buyer Registration 🆕",
                    String.format("New buyer %s (%s) has registered and is waiting for approval",
                            buyer.getUser().getName(),
                            buyer.getCompanyName()),
                    Notification.NotificationType.SYSTEM
            );
        }
    }
}