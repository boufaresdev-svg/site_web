package com.example.SMS2I.Services;

import com.example.SMS2I.Entity.Contact;
import com.example.SMS2I.Entity.Notification;
import com.example.SMS2I.Repository.ContactRepository;
import com.example.SMS2I.Repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;


@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactRepository contactRepository;
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    public void sendContactMessage(Contact contact) {
        contactRepository.save(contact);

        String subject = "📩 Nouveau message de contact - " +
                (contact.getSubject() != null ? contact.getSubject() : "Sans sujet");

        String content = String.format("""
    <html>
    <body>
      <h2>📩 Nouveau message via le formulaire de contact</h2>
      <p><strong>👤 Nom :</strong> %s</p>
      <p><strong>📧 Email :</strong> %s</p>
      <p><strong>📱 Téléphone :</strong> %s</p>
      <p><strong>📝 Sujet :</strong> %s</p>
      <p><strong>🔒 Consentement :</strong> %s</p>
      <p><strong>✉️ Message :</strong><br>%s</p>
      <hr>
      <p><strong>📅 Date de réception :</strong> %s</p>
    </body>
    </html>
    """,
                escapeHtml(contact.getName()),
                escapeHtml(contact.getEmail()),
                escapeHtml(contact.getPhone() != null ? contact.getPhone() : "Non précisé"),
                escapeHtml(contact.getSubject() != null ? contact.getSubject() : "Non précisé"),
                contact.isConsent() ? "Oui" : "Non",
                escapeHtml(contact.getMessage()).replace("\n", "<br>"),
                contact.getCreatedAt()
        );

        try {
            emailService.sendEmail("sms2i@sms2i.com.tn", subject, content);
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de l'envoi d'email : " + e.getMessage());
            e.printStackTrace();
            // Ici tu peux aussi logger l'erreur via un Logger SLF4J, ou envoyer une alerte admin
            // Mais surtout tu ne fais pas échouer toute la requête
        }

        Notification notif = new Notification();
        notif.setMessage("📬 Nouveau message de contact de " + contact.getName());
        notif.setType("contact");
        notif.setCreatedAt(new Date());
        notif.setSeen(false);

        notificationRepository.save(notif);
    }

    public boolean updateContact(Long id, Contact updatedContact) {
        Optional<Contact> optional = contactRepository.findById(id);
        if (optional.isEmpty()) return false;

        Contact contact = optional.get();
        contact.setName(updatedContact.getName());
        contact.setEmail(updatedContact.getEmail());
        contact.setPhone(updatedContact.getPhone());
        contact.setSubject(updatedContact.getSubject());
        contact.setMessage(updatedContact.getMessage());
        contact.setConsent(updatedContact.isConsent());

        contactRepository.save(contact);
        return true;
    }

    // ✅ 3. Supprimer un contact
    public boolean deleteContact(Long id) {
        if (!contactRepository.existsById(id)) return false;

        contactRepository.deleteById(id);
        return true;
    }


    private String escapeHtml(String input) {
        return input == null ? "" : input
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#x27;");
    }

}
