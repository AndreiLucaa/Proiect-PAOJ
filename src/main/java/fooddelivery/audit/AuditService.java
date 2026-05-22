package fooddelivery.audit;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Serviciu singleton de audit - scrie actiunile executate intr-un fisier CSV.
 * Format: nume_actiune,timestamp (ISO-8601)
 */
public class AuditService {
    private static AuditService instance;
    private static final String AUDIT_FILE = "audit.csv";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private AuditService() {
        // Scrie header-ul daca fisierul nu exista
        java.io.File file = new java.io.File(AUDIT_FILE);
        if (!file.exists()) {
            try (PrintWriter pw = new PrintWriter(new FileWriter(AUDIT_FILE))) {
                pw.println("nume_actiune,timestamp");
            } catch (IOException e) {
                System.err.println("Eroare la crearea fisierului de audit: " + e.getMessage());
            }
        }
    }

    public static synchronized AuditService getInstance() {
        if (instance == null) {
            instance = new AuditService();
        }
        return instance;
    }

    public void log(String actionName) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(AUDIT_FILE, true))) {
            pw.println(actionName + "," + LocalDateTime.now().format(FORMATTER));
        } catch (IOException e) {
            System.err.println("Eroare la scrierea in fisierul de audit: " + e.getMessage());
        }
    }
}
