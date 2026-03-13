package com.snowCool.serviceImpl;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.snowCool.dto.EmailPreview;
import com.snowCool.dto.EmailRequest;
import com.snowCool.exception.CustomException;
import com.snowCool.model.Challan;
import com.snowCool.model.ChallanItem;
import com.snowCool.model.Customer;
import com.snowCool.model.Profile;
import com.snowCool.pdfgenerator.RecievedChallanPdf;
import com.snowCool.repositories.ChallanRepository;
import com.snowCool.repositories.CustomerRepository;
import com.snowCool.repositories.ProfileRepository;
import com.snowCool.service.EmailService;
import com.snowCool.service.ReminderService;

import jakarta.transaction.Transactional;

@Service
public class ReminderServiceImpl implements ReminderService {

    private final CustomerRepository customerRepository;
    private final ChallanRepository challanRepository;
    private final EmailService emailService;
    private final RecievedChallanPdf challanPdf;
    private final ProfileRepository profileRepository;

    private final TaskScheduler taskScheduler;

 // Update constructor (add the parameter)
 public ReminderServiceImpl(
     CustomerRepository customerRepository,
     ChallanRepository challanRepository,
     EmailService emailService,
     RecievedChallanPdf challanPdf,
     TaskScheduler taskScheduler,
     ProfileRepository profileRepository
 ) {
     this.customerRepository = customerRepository;
     this.challanRepository = challanRepository;
     this.emailService = emailService;
     this.challanPdf = challanPdf;
     this.taskScheduler = taskScheduler;
     this.profileRepository = profileRepository;
 }
    @Override
    @Transactional
    public void sendRemindersNow(String frequency) throws Exception {
        if (frequency == null) throw new IllegalArgumentException("frequency is required: Daily|Weekly|Monthly");
        String normalized = frequency.trim().toLowerCase();
        switch (normalized) {
            case "daily": sendForReminder("Daily"); break;
            case "weekly": sendForReminder("Weekly"); break;
            case "monthly": sendForReminder("Monthly"); break;
            default: throw new IllegalArgumentException("Unsupported frequency: " + frequency);
        }
    }

    @Override
    public EmailPreview previewReminderForCustomer(Integer customerId, String frequency) throws Exception {
        if (customerId == null) throw new IllegalArgumentException("customerId is required");
        Customer c = customerRepository.findById(customerId).orElse(null);
        if (c == null) throw new IllegalArgumentException("Customer not found: " + customerId);
        String normalized = frequency == null ? "Daily" : frequency.trim();

        // Build preview using same logic as sendForReminder but without sending
        List<Challan> pendingChallans = collectPendingChallansForCustomer(customerId);
        String subject = buildSubjectForPendingChallans(pendingChallans, normalized);
        String body = buildBodyForPendingChallans(c, pendingChallans);
        return new EmailPreview(subject, body);
    }

    @Override
    @Async
    public void sendChallanCreatedNotification(Challan challan) throws Exception {
        if (challan == null) return;
        Customer c = challan.getCustomer();
        if (c == null || c.getEmail() == null || c.getEmail().isBlank()) return;

        // Only schedule — do NOT send anything immediately
        taskScheduler.schedule(
                () -> sendChallanPdfEmail(challan.getId()),
                Instant.now().plusSeconds(60)   // 300 seconds = 5 minutes
        );
    }
    
    private void sendChallanPdfEmail(Integer challanId) {
        try {
            // Reload fresh entity
            Challan challan = challanRepository.findById(challanId)
                    .orElseThrow(() -> new RuntimeException("Challan not found for email: " + challanId));

            Customer customer = challan.getCustomer();
            if (customer == null) {
                System.err.println("No customer found for challan " + challanId);
                return;
            }

            // Get the email string (assuming it's stored in customer.getEmail())
            String emailString = customer.getEmail();
            if (emailString == null || emailString.trim().isEmpty()) {
                System.err.println("No email addresses provided for challan " + challanId);
                return;
            }

            // Split by '/' and clean up (trim spaces, remove empty entries)
            List<String> emailList = Arrays.stream(emailString.split("/"))
                    .map(String::trim)
                    .filter(email -> !email.isEmpty() && email.contains("@"))  // basic validation
                    .collect(Collectors.toList());

            if (emailList.isEmpty()) {
                System.err.println("No valid email addresses found in: " + emailString);
                return;
            }

            Profile profile = profileRepository.findById(1)
                    .orElseThrow(() -> new CustomException("Profile Not Found", HttpStatus.NOT_FOUND));

            String challanNo = challan.getChallanNumber() != null ? challan.getChallanNumber() : "(unknown)";
            String challanDate = challan.getDate() != null ? challan.getDate().toString() : "(date not provided)";

            String subject = "Your Challan - " + challanNo;

            StringBuilder body = new StringBuilder();
            String name = customer.getName() != null ? customer.getName() : "Customer";
            body.append("Dear ").append(name).append(",\n\n");
            body.append("Please find attached the PDF for your recent challan.\n\n");
            body.append("Challan Number: ").append(challanNo).append("\n");
            body.append("Date: ").append(challanDate).append("\n\n");
            body.append("If you have any questions, reply to this email or contact support.\n\n");
            body.append("Regards,\n");
            body.append("SnowCool Team\n\n");
            body.append("--\nSnowCool\nContact: +91-" + profile.getMobileNumber() + " | " + profile.getEmailId() + "\n");

            // Generate PDF once (important: generate only once, even if multiple recipients)
            byte[] pdfBytes = challanPdf.generatePdfForChallan(challan);

            if (pdfBytes == null || pdfBytes.length == 0) {
                System.err.println("PDF generation failed for challan " + challanNo);
                return;
            }

            // Send separate email to each valid address
            for (String toEmail : emailList) {
                try {
                    EmailRequest request = new EmailRequest();
                    request.setTo(List.of(toEmail));           // single recipient per email
                    request.setSubject(subject);
                    request.setBody(body.toString());

                    emailService.sendEmailWithAttachment(
                            request,
                            pdfBytes,
                            "challan-" + challanNo + ".pdf",
                            "application/pdf"
                    );

                    System.out.println("PDF email sent to: " + toEmail + " for challan: " + challanNo);

                } catch (Exception e) {
                    System.err.println("Failed to send email to " + toEmail + " for challan " + challanNo);
                    e.printStackTrace();
                }
            }

        } catch (Exception e) {
            System.err.println("Failed to process delayed PDF email for challan id " + challanId);
            e.printStackTrace();
        }
    }

    // Example scheduled tasks: runs at 9:00 AM server time
    @Scheduled(cron = "0 0 9 * * ?") // every day at 09:00
    public void scheduledDaily() {
        try { sendForReminder("Daily"); } catch (Exception ex) { ex.printStackTrace(); }
    }

    @Scheduled(cron = "0 0 10 ? * MON") // every Monday at 10:00
    public void scheduledWeekly() {
        try { sendForReminder("Weekly"); } catch (Exception ex) { ex.printStackTrace(); }
    }

    @Scheduled(cron = "0 0 11 1 * ?") // 1st day of month at 11:00
    public void scheduledMonthly() {
        try { sendForReminder("Monthly"); } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void sendForReminder(String reminderValue) throws Exception {
        List<Customer> customers = customerRepository.findByReminderIgnoreCase(reminderValue);
        if (customers == null || customers.isEmpty()) return;

        for (Customer c : customers) {
            if (c.getEmail() == null || c.getEmail().isBlank()) continue;

            List<Challan> pendingChallans = collectPendingChallansForCustomer(c.getId());
            if (pendingChallans.isEmpty()) continue; // nothing to remind

            String subject = buildSubjectForPendingChallans(pendingChallans, reminderValue);
            String body = buildBodyForPendingChallans(c, pendingChallans);

            try {
                EmailRequest r = new EmailRequest();
                r.setTo(List.of(c.getEmail()));
                r.setSubject(subject);
                r.setBody(body);
                emailService.sendSimpleEmail(r);
            } catch (Exception ex) {
                System.err.println("Failed to send reminder to " + c.getEmail());
                ex.printStackTrace();
            }
        }
    }

    // Collect only challans for which at least one item has Delivered - Received > 0
    private List<Challan> collectPendingChallansForCustomer(Integer customerId) {
        List<String> deliveredChallanNumbers = challanRepository.findChallanByCustomerId(customerId);
        List<Challan> pending = new ArrayList<>();
        if (deliveredChallanNumbers == null || deliveredChallanNumbers.isEmpty()) return pending;

        for (String chNo : deliveredChallanNumbers) {
            Optional<Challan> opt = challanRepository.findChallanByChallanNumberWithItems(chNo);
            if (opt.isEmpty()) continue;
            Challan ch = opt.get();
            boolean hasPending = ch.getItems() != null && ch.getItems().stream()
                    .anyMatch(item -> (item.getDeliveredQty() - item.getReceivedQty()) > 0);
            if (hasPending) pending.add(ch);
        }
        return pending;
    }

    private String buildSubjectForPendingChallans(List<Challan> pendingChallans, String frequency) {
        if (pendingChallans == null || pendingChallans.isEmpty()) return frequency + " Payment Reminder: No pending challans";
        String joined = pendingChallans.stream().map(Challan::getChallanNumber).limit(5).collect(Collectors.joining(", "));
        if (pendingChallans.size() > 5) joined += ", ...";
        return frequency + " Payment Reminder — Pending Challan(s): " + joined;
    }

    private String buildBodyForPendingChallans(Customer c, List<Challan> pendingChallans) {
        String name = c.getName() == null ? "Customer" : c.getName();
        StringBuilder sb = new StringBuilder();
        sb.append("Dear ").append(name).append(",\n\n");
        sb.append("This is a reminder for the following pending challan(s) and product balances:\\n\n");

        for (Challan ch : pendingChallans) {
            sb.append("Challan No: ").append(ch.getChallanNumber()).append("    Date: ").append(ch.getDate()).append("\n");
            sb.append(String.format("%-30s %-15s %-15s %-10s\n", "Cylinder Name", "Delivered QTY", "Received QTY", "Balance"));
            sb.append(String.format("%-30s %-15s %-15s %-10s\n", "------------", "------------", "------------", "-------"));
            for (ChallanItem it : ch.getItems()) {
                int delivered = it.getDeliveredQty();
                int received = it.getReceivedQty();
                int balance = Math.max(delivered - received, 0);
                if (balance <= 0) continue; // only show items that still have balance
                sb.append(String.format("%-30s %-15d %-15d %-10d\n", it.getName(), delivered, received, balance));
            }
            sb.append("\n");
        }

        sb.append("Please clear the above balances for all products listed against each challan. Once the balance for every product in a challan is zero, reminders for that challan will stop.\n\n");
        sb.append("If you have any questions, reply to this email or contact our support team.\n\n");
        sb.append("Regards,\n");
        sb.append("SnowCool Team\n\n");
        sb.append("--\n");
        sb.append("SnowCool\n");
        sb.append("Contact: +91-98765-43210 | support@snowcool.example\n");
        sb.append("Unsubscribe: https://portal.snowcool.example/unsubscribe/").append(c.getId()).append("\n");

        return sb.toString();
    }
}
