package net.engineeringdigest.journalApp.service;

import lombok.extern.slf4j.Slf4j;
import net.engineeringdigest.journalApp.entity.JournalEntry;
import net.engineeringdigest.journalApp.entity.User;
import net.engineeringdigest.journalApp.repository.JournalEntryRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
public class JournalEntryService {

    @Autowired
    private JournalEntryRepository journalEntryRepository;

    @Autowired
    private UserService userService;

    // --------------------------------------------------------
    // SAVE ENTRY (CREATE or UPDATE)
    // --------------------------------------------------------
    @Transactional
    public void saveEntry(JournalEntry journalEntry, String userName) {

        try {
            User user = userService.findByUserName(userName);

            if (user == null) {
                throw new RuntimeException("User not found with username: " + userName);
            }

            journalEntry.setDate(LocalDateTime.now());

            JournalEntry saved = journalEntryRepository.save(journalEntry);

            if (user.getJournalEntries().stream().noneMatch(e -> e.getId().equals(saved.getId()))) {
                user.getJournalEntries().add(saved);
            }

            userService.saveUser(user);

        } catch (Exception e) {
            log.error("Error saving journal entry for user: {}", userName, e);
            throw new RuntimeException("An error occurred while saving entry", e);
        }
    }

    // --------------------------------------------------------
    // GET ALL ENTRIES
    // --------------------------------------------------------
    public List<JournalEntry> getAll() {
        return journalEntryRepository.findAll();
    }

    // --------------------------------------------------------
    // GET ENTRY BY ID
    // --------------------------------------------------------
    public Optional<JournalEntry> findById(ObjectId id) {
        return journalEntryRepository.findById(id);
    }

    // --------------------------------------------------------
    // DELETE ENTRY
    // --------------------------------------------------------
    @Transactional
    public boolean deleteById(ObjectId id, String userName) {

        boolean removed = false;

        try {
            User user = userService.findByUserName(userName);

            if (user == null) {
                throw new RuntimeException("User not found with username: " + userName);
            }

            // Remove from user's list
            removed = user.getJournalEntries().removeIf(x -> x.getId().equals(id));

            if (removed) {
                userService.saveUser(user);
                journalEntryRepository.deleteById(id);
            }

        } catch (Exception e) {
            log.error("Error deleting entry {} for user {}", id, userName, e);
            throw new RuntimeException("An error occurred while deleting the entry", e);
        }

        return removed;
    }
}
