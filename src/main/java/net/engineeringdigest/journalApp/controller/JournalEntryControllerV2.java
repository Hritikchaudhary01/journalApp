package net.engineeringdigest.journalApp.controller;

import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.entity.JournalEntries;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.service.JournalEntryService;
import net.engineeringdigest.journalApp.service.UserService;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/journal")
public class JournalEntryControllerV2 {

    @Autowired
    private JournalEntryService journalEntryService;

    @Autowired
    private UserService userService;

    // -------------------------------------------------------
    // 1. GET ALL JOURNAL ENTRIES OF LOGGED-IN USER
    // -------------------------------------------------------
    @GetMapping
    public ResponseEntity<?> getAllJournalEntriesOfUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        User user = userService.findByUserName(username);
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("User not found");
        }

        List<JournalEntries> all = user.getJournalEntries();
        return ResponseEntity.ok(all);
    }

    // -------------------------------------------------------
    // 2. CREATE A NEW ENTRY FOR LOGGED-IN USER
    // -------------------------------------------------------
    @PostMapping
    public ResponseEntity<?> createEntry(@RequestBody JournalEntry newEntry) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();

            // FIXED LINE ↓↓↓
            journalEntryService.saveEntry(newEntry, username);

            return new ResponseEntity<>(newEntry, HttpStatus.CREATED);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Failed to create entry");
        }
    }

    // -------------------------------------------------------
    // 3. GET ENTRY BY ID
    // -------------------------------------------------------
    @GetMapping("/{id}")
    public ResponseEntity<?> getJournalEntryById(@PathVariable ObjectId id) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        User user = userService.findByUserName(userName);

        boolean ownsEntry = user.getJournalEntries()
                .stream()
                .anyMatch(j -> j.getId().equals(id));

        if (!ownsEntry) {
            return new ResponseEntity<>("Entry not found for this user", HttpStatus.NOT_FOUND);
        }

        Optional<JournalEntry> journalEntry = journalEntryService.findById(id);

        return journalEntry
                .map(entry -> new ResponseEntity<>(entry, HttpStatus.OK))
                .orElseGet(() -> new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    // -------------------------------------------------------
    // 4. UPDATE ENTRY
    // -------------------------------------------------------
    @PutMapping("/{id}")
    public ResponseEntity<?> updateJournalById(
            @PathVariable ObjectId id,
            @RequestBody JournalEntry newEntry) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String userName = authentication.getName();
        User user = userService.findByUserName(userName);

        boolean ownsEntry = user.getJournalEntries()
                .stream()
                .anyMatch(x -> x.getId().equals(id));

        if (!ownsEntry) {
            return new ResponseEntity<>("Entry not found for this user", HttpStatus.NOT_FOUND);
        }

        Optional<JournalEntry> journalEntry = journalEntryService.findById(id);

        if (journalEntry.isPresent()) {
            JournalEntry old = journalEntry.get();

            old.setTitle(
                    newEntry.getTitle() != null && !newEntry.getTitle().isEmpty()
                            ? newEntry.getTitle()
                            : old.getTitle()
            );

            old.setContent(
                    newEntry.getContent() != null && !newEntry.getContent().isEmpty()
                            ? newEntry.getContent()
                            : old.getContent()
            );

            // UPDATED TO PASS USERNAME
            journalEntryService.saveEntry(old, userName);

            return new ResponseEntity<>(old, HttpStatus.OK);
        }

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // -------------------------------------------------------
    // 5. DELETE ENTRY
    // -------------------------------------------------------
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteJournalEntry(
            @PathVariable ObjectId id) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        boolean removed = journalEntryService.deleteById(id, username);

        if (removed) {
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } else {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }
}
