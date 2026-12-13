package com.diu.lostandfound.config;

import com.diu.lostandfound.model.HelpdeskRequest;
import com.diu.lostandfound.model.ItemPost;
import com.diu.lostandfound.model.PostStatus;
import com.diu.lostandfound.model.PostType;
import com.diu.lostandfound.model.RequestType;
import com.diu.lostandfound.repository.HelpdeskRequestRepository;
import com.diu.lostandfound.repository.ItemPostRepository;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Seeds the MySQL database on first startup with 6 realistic DIU campus
 * Lost & Found posts (3 Lost, 3 Found) and 2 pending Helpdesk requests.
 *
 * Runs ONLY when the item_posts table is empty so existing data is never overwritten.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final ItemPostRepository itemPostRepository;
    private final HelpdeskRequestRepository helpdeskRequestRepository;

    public DataInitializer(ItemPostRepository itemPostRepository,
                           HelpdeskRequestRepository helpdeskRequestRepository) {
        this.itemPostRepository = itemPostRepository;
        this.helpdeskRequestRepository = helpdeskRequestRepository;
    }

    @Override
    public void run(String... args) {
        if (itemPostRepository.count() > 0) {
            return;
        }

        // --- 3 LOST ITEM POSTS ---
        ItemPost lostCalculator = itemPostRepository.save(new ItemPost(
                "Casio fx-991EX Scientific Calculator",
                "Black ClassWiz calculator left on the second row desk after the CSE 221 quiz. Has a small blue sticker on the back cover.",
                "Electronics",
                "AB4 Building (Room 504)",
                LocalDate.now().minusDays(1),
                PostType.LOST,
                PostStatus.OPEN,
                "Tanvir Ahmed",
                "241-15-412",
                "tanvir241-15-412@diu.edu.bd",
                null
        ));

        ItemPost lostIdCard = itemPostRepository.save(new ItemPost(
                "DIU Student ID Card (CSE Department)",
                "Dropped my DIU student ID card with a green university lanyard near the main lunch counter.",
                "ID Card",
                "DSC Cafeteria",
                LocalDate.now().minusDays(2),
                PostType.LOST,
                PostStatus.OPEN,
                "Nusrat Jahan",
                "232-15-809",
                "01712-458921",
                null
        ));

        ItemPost lostNotebook = itemPostRepository.save(new ItemPost(
                "Java OOP & Data Structures Spiral Notebook",
                "Dark navy A4 spiral notebook containing midterm exam notes, UML class diagrams, and lab sheets.",
                "Books & Notes",
                "Knowledge Tower (Level 3)",
                LocalDate.now().minusDays(3),
                PostType.LOST,
                PostStatus.PENDING_APPROVAL,
                "Jawad Jafry Sadab",
                "252-15-256",
                "252-15-256@diu.edu.bd",
                null
        ));

        // --- 3 FOUND ITEM POSTS ---
        ItemPost foundEarbuds = itemPostRepository.save(new ItemPost(
                "Black JBL Wireless Earbuds Charging Case",
                "Found a matte black JBL earbuds case on the quiet study table near the window. Dropped off at the DIU Helpdesk.",
                "Electronics",
                "DSC Central Library (2nd Floor)",
                LocalDate.now().minusDays(1),
                PostType.FOUND,
                PostStatus.PENDING_APPROVAL,
                "Mehedi Hasan",
                "223-15-118",
                "mehedi223-15-118@diu.edu.bd",
                null
        ));

        ItemPost foundKeys = itemPostRepository.save(new ItemPost(
                "Silver Keychain with Hostel & Locker Keys",
                "Set of 3 keys attached to a silver metallic ring and a tiny DIU logo tag. Submitted to the Helpdesk counter.",
                "Keys",
                "Inspiration Building Lobby",
                LocalDate.now().minusDays(2),
                PostType.FOUND,
                PostStatus.OPEN,
                "Farhana Akter",
                "242-35-301",
                "01819-673210",
                null
        ));

        ItemPost foundUmbrella = itemPostRepository.save(new ItemPost(
                "Navy Blue Folding Umbrella",
                "Compact navy umbrella with a wooden handle left beside the ground floor notice board during rain.",
                "Accessories",
                "AB4 Building Main Stairs",
                LocalDate.now(),
                PostType.FOUND,
                PostStatus.OPEN,
                "Rakibul Islam",
                "231-15-645",
                "rakibul231-15-645@diu.edu.bd",
                null
        ));

        // --- 2 PENDING HELPDESK REQUESTS ---
        // 1) Ownership CLAIM on a FOUND item
        HelpdeskRequest sampleClaim = new HelpdeskRequest(
                foundEarbuds,
                RequestType.CLAIM,
                "Sadia Afrin",
                "241-15-920",
                "01688-331940",
                "These are my JBL Wave Beam earbuds. The inside lid has my initials 'SA' written with a silver marker, and my phone pairs automatically via Bluetooth."
        );
        helpdeskRequestRepository.save(sampleClaim);

        // 2) FOUND_REPORT on a LOST item
        HelpdeskRequest sampleFoundReport = new HelpdeskRequest(
                lostNotebook,
                RequestType.FOUND_REPORT,
                "Mahmudul Karim",
                "232-15-504",
                "mahmudul232-15-504@diu.edu.bd",
                "I found this spiral Java OOP notebook on a bench outside Room 302 in Knowledge Tower. I have dropped it off at the DIU Lost & Found Helpdesk desk today at 11:30 AM."
        );
        helpdeskRequestRepository.save(sampleFoundReport);

        // Suppress unused variable warnings for seed items without requests
        if (lostCalculator.getId() == null || lostIdCard.getId() == null
                || foundKeys.getId() == null || foundUmbrella.getId() == null) {
            throw new IllegalStateException("Failed to initialize sample DIU Lost & Found records.");
        }
    }
}
