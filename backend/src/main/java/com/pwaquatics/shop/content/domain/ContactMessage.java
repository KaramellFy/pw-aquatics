package com.pwaquatics.shop.content.domain;

import com.pwaquatics.shop.common.persistence.AbstractEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;

/** A message sent through the public contact form. */
@Entity
@Table(name = "contact_messages")
public class ContactMessage extends AbstractEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, columnDefinition = "citext")
    private String email;

    @Column(nullable = false, length = 200)
    private String subject;

    @Column(nullable = false, length = 5000)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20, updatable = false)
    private ContactMessageKind kind = ContactMessageKind.MESSAGE;

    @Column(name = "order_number", length = 20)
    private String orderNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ContactMessageStatus status = ContactMessageStatus.NEW;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected ContactMessage() {}

    public ContactMessage(
            String name, String email, String subject, String message, String orderNumber, Instant createdAt) {
        this.name = name;
        this.email = email;
        this.subject = subject;
        this.message = message;
        this.orderNumber = orderNumber;
        this.createdAt = createdAt;
    }

    /** A customer's withdrawal from a contract; kept longer than ordinary messages. */
    public static ContactMessage withdrawal(
            String name, String email, String subject, String statement, String orderNumber, Instant createdAt) {
        ContactMessage message = new ContactMessage(name, email, subject, statement, orderNumber, createdAt);
        message.kind = ContactMessageKind.WITHDRAWAL;
        return message;
    }

    /** The owner has read, answered or dismissed the message (or put it back to new). */
    public void changeStatus(ContactMessageStatus status) {
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getSubject() {
        return subject;
    }

    public String getMessage() {
        return message;
    }

    public ContactMessageKind getKind() {
        return kind;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public ContactMessageStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
