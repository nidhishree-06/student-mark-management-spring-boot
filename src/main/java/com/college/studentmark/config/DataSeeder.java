package com.college.studentmark.config;

import com.college.studentmark.entity.StudentMark;
import com.college.studentmark.repository.MarkRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Seeds the database with sample data on startup if the table is empty
 * and app.seed.enabled is true (default).
 * Writes through the repository (never from in-memory arrays as the final store).
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final MarkRepository markRepository;

    @Value("${app.seed.enabled:true}")
    private boolean seedEnabled;

    public DataSeeder(MarkRepository markRepository) {
        this.markRepository = markRepository;
    }

    @Override
    public void run(String... args) {
        // Only seed if enabled and table is empty
        if (!seedEnabled) {
            log.info("Data seeding is disabled (app.seed.enabled=false)");
            return;
        }

        if (markRepository.count() > 0) {
            log.info("Database already has data, skipping seed");
            return;
        }

        log.info("Seeding database with sample student marks...");

        // ~15 realistic rows across 5 subjects with a mix of fail (<40), pass (40-74),
        // and distinction (>=75) scores, plus some tied marks for top-N visibility.
        // Exam dates are in 2026 as specified.
        markRepository.save(new StudentMark("Amit Sharma", "Mathematics", 85, LocalDate.of(2026, 3, 15)));
        markRepository.save(new StudentMark("Priya Patel", "Mathematics", 72, LocalDate.of(2026, 3, 15)));
        markRepository.save(new StudentMark("Rahul Kumar", "Physics", 45, LocalDate.of(2026, 4, 10)));
        markRepository.save(new StudentMark("Sneha Reddy", "Physics", 91, LocalDate.of(2026, 4, 10)));
        markRepository.save(new StudentMark("Vikram Singh", "Chemistry", 33, LocalDate.of(2026, 5, 20)));
        markRepository.save(new StudentMark("Anita Desai", "Chemistry", 78, LocalDate.of(2026, 5, 20)));
        markRepository.save(new StudentMark("Kiran Joshi", "English", 56, LocalDate.of(2026, 6, 5)));
        markRepository.save(new StudentMark("Meera Nair", "English", 88, LocalDate.of(2026, 6, 5)));
        markRepository.save(new StudentMark("Arjun Verma", "Computer Science", 95, LocalDate.of(2026, 7, 12)));
        markRepository.save(new StudentMark("Divya Gupta", "Computer Science", 62, LocalDate.of(2026, 7, 12)));
        markRepository.save(new StudentMark("Suresh Menon", "Mathematics", 38, LocalDate.of(2026, 3, 15)));
        markRepository.save(new StudentMark("Pooja Iyer", "Physics", 85, LocalDate.of(2026, 4, 10)));
        markRepository.save(new StudentMark("Ravi Shankar", "Chemistry", 50, LocalDate.of(2026, 5, 20)));
        markRepository.save(new StudentMark("Lakshmi Rao", "English", 29, LocalDate.of(2026, 6, 5)));
        markRepository.save(new StudentMark("Naveen Pillai", "Computer Science", 75, LocalDate.of(2026, 7, 12)));

        log.info("Seeded {} student mark records", markRepository.count());
    }
}
