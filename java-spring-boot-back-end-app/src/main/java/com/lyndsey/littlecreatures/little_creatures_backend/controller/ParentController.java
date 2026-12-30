package com.lyndsey.littlecreatures.little_creatures_backend.controller;

import com.lyndsey.littlecreatures.little_creatures_backend.DTO.*;
import com.lyndsey.littlecreatures.little_creatures_backend.model.Child;
import com.lyndsey.littlecreatures.little_creatures_backend.model.Parent;
import com.lyndsey.littlecreatures.little_creatures_backend.repository.ChildRepository;
import com.lyndsey.littlecreatures.little_creatures_backend.repository.ParentRepository;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import com.lyndsey.littlecreatures.little_creatures_backend.exceptions.EmailAlreadyUsedException;
import com.lyndsey.littlecreatures.little_creatures_backend.exceptions.InvalidLoginException;
import com.lyndsey.littlecreatures.little_creatures_backend.service.CurrentParentService;
import com.lyndsey.littlecreatures.little_creatures_backend.service.PasswordAttemptService;
import com.lyndsey.littlecreatures.little_creatures_backend.service.PinGuardService;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("parent")
public class ParentController {

    @Autowired
    private ParentRepository parentRepository;

    @Autowired
    private ChildRepository childRepository;

    @Autowired
    private PinGuardService pinGuard;

    @Autowired
    private CurrentParentService currentParent;

    @Autowired
    private PasswordAttemptService passwordAttempts;

    private static final int MAX_PIN_ATTEMPTS = 5;
    private static final int PIN_LOCK_MINUTES = 5;

    @PostMapping
    public ParentResponseDTO createParent(@Valid @RequestBody ParentRequestDTO dto) {
        if (parentRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyUsedException("Email already in use");
        }

        Parent parent = new Parent(dto.getEmail(), dto.getPassword(), dto.getFirstName(), dto.getLastName());
        parent = parentRepository.save(parent);

        return new ParentResponseDTO(parent);
    }

    //Need this so the frontend has a way to check if the user is logged in and get the current parent info
    @GetMapping("me")
    public ParentResponseDTO getCurrentParent(HttpSession session) {
        Parent parent = currentParent.requireLoggedIn(session);

        return new ParentResponseDTO(parent);
    }

    @PutMapping("updateParent")
    public ParentResponseDTO updateParent(HttpSession session, @Valid @RequestBody ParentUpdateAccountRequestDTO dto) {
        Parent existingParent = currentParent.requireLoggedIn(session);
        pinGuard.requireUnlocked(session);

        // Only check when the email is changing, or parents could never save their own current email
        boolean emailIsChanging = !dto.getEmail().equalsIgnoreCase(existingParent.getEmail());
        if (emailIsChanging && parentRepository.existsByEmail(dto.getEmail())) {
            throw new EmailAlreadyUsedException("Email already in use");
        }

        existingParent.setEmail(dto.getEmail());
        existingParent.setFirstName(dto.getFirstName());
        existingParent.setLastName(dto.getLastName());

        Parent updatedParent = parentRepository.save(existingParent);

        return new ParentResponseDTO(updatedParent);
    }

    @PutMapping("updatePassword")
    public ResponseEntity<Void> updatePassword(HttpSession session, @Valid @RequestBody ParentUpdatePasswordRequestDTO dto) {
        Parent existingParent = currentParent.requireLoggedIn(session);
        pinGuard.requireUnlocked(session);

        existingParent.setPwHash(dto.getPassword());

        parentRepository.save(existingParent);

        return ResponseEntity.ok().build();
    }

    @DeleteMapping("deleteParent")
    public ResponseEntity<Void> deleteParent(HttpSession session) {
        Parent parent = currentParent.requireLoggedIn(session);
        pinGuard.requireUnlocked(session);
        parentRepository.delete(parent);
        session.invalidate(); // the account is gone, so its login must end too

        return ResponseEntity.ok().build();
    }

    @PostMapping("child")
    public ChildResponseDTO createChild(@Valid @RequestBody ChildRequestDTO dto, HttpSession session) {
        Parent parent = currentParent.requireLoggedIn(session);
        pinGuard.requireUnlocked(session);

        int starCount = dto.getStarCount() == null ? 0 : dto.getStarCount(); // new children start at 0 stars
        Child child = new Child(dto.getName(), dto.getAge(), starCount, dto.getCreatureChoice());
        parent.addChild(child);
        child = childRepository.save(child);

        return new ChildResponseDTO(child);
    }

    @PostMapping("login")
    public ParentResponseDTO login(@Valid @RequestBody LoginRequestDTO dto, HttpServletRequest request) {
        Optional<Parent> match = parentRepository.findByEmail(dto.getEmail());

        // Unknown emails are counted too, so being locked out doesn't reveal which emails have accounts
        String account = match.map(this::attemptKey)
                .orElse("email:" + dto.getEmail().toLowerCase(Locale.ROOT));
        passwordAttempts.requireNotLocked(account);

        if (match.isEmpty() || !match.get().isMatchingPassword(dto.getPassword())) {
            passwordAttempts.recordFailure(account);
            throw new InvalidLoginException("Invalid email or password");
        }

        Parent parent = match.get();
        passwordAttempts.clear(account);

        // Swap the session id at login, so an id someone knew beforehand is useless afterwards
        HttpSession session = request.getSession();
        request.changeSessionId();
        currentParent.logIn(session, parent);
        pinGuard.lock(session); // a new login always starts with the PIN locked

        return new ParentResponseDTO(parent);
    }

    // Login and PIN reset share one count, because both are guesses at the same password
    private String attemptKey(Parent parent) {
        return "parent:" + parent.getParentId();
    }

    // ---------------- Parental PIN ----------------

    // Lets React ask: does this parent have a PIN yet, and is the dashboard unlocked right now?
    @GetMapping("pin/status")
    public PinStatusResponseDTO getPinStatus(HttpSession session) {
        Parent parent = currentParent.requireLoggedIn(session);
        return new PinStatusResponseDTO(parent.hasPin(), pinGuard.isUnlocked(session));
    }

    // First-time PIN setup. Only allowed when no PIN exists yet (changing one goes through verify or reset).
    @PostMapping("pin")
    public ResponseEntity<Void> setPin(@Valid @RequestBody PinRequestDTO dto, HttpSession session) {
        Parent parent = currentParent.requireLoggedIn(session);

        if (parent.hasPin()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "PIN already set");
        }

        parent.setPin(dto.getPin());
        parentRepository.save(parent);
        pinGuard.markVerified(session);

        return ResponseEntity.ok().build();
    }

    @PostMapping("pin/verify")
    public ResponseEntity<Void> verifyPin(@Valid @RequestBody PinRequestDTO dto, HttpSession session) {
        Parent parent = currentParent.requireLoggedIn(session);

        if (!parent.hasPin()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "No PIN set yet");
        }

        if (parent.isPinLocked()) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "Too many incorrect attempts. Try again later.");
        }

        if (!parent.isMatchingPin(dto.getPin())) {
            parent.recordFailedPinAttempt(MAX_PIN_ATTEMPTS, PIN_LOCK_MINUTES);
            parentRepository.save(parent);
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Incorrect PIN");
        }

        parent.clearPinFailures();
        parentRepository.save(parent);
        pinGuard.markVerified(session);

        return ResponseEntity.ok().build();
    }

    // Forgot the PIN? Prove it's really the parent by re-entering the account password, then pick a new PIN.
    @PostMapping("pin/reset")
    public ResponseEntity<Void> resetPin(@Valid @RequestBody PinResetRequestDTO dto, HttpSession session) {
        Parent parent = currentParent.requireLoggedIn(session);

        passwordAttempts.requireNotLocked(attemptKey(parent));

        if (!parent.isMatchingPassword(dto.getPassword())) {
            passwordAttempts.recordFailure(attemptKey(parent));
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Incorrect password");
        }

        passwordAttempts.clear(attemptKey(parent));

        parent.setPin(dto.getNewPin());
        parentRepository.save(parent);
        pinGuard.markVerified(session);

        return ResponseEntity.ok().build();
    }

    // Lets React re-lock the dashboard right away (for example when a parent hands the device back to a child)
    @PostMapping("pin/lock")
    public ResponseEntity<Void> lockPin(HttpSession session) {
        currentParent.requireLoggedIn(session);
        pinGuard.lock(session);
        return ResponseEntity.ok().build();
    }

    @PostMapping("logout")
    public ResponseEntity<Void> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok().build();
    }

    @GetMapping("childList")
    public List<ChildResponseDTO> getChildList(HttpSession session) {
        Parent parent = currentParent.requireLoggedIn(session);
        List<ChildResponseDTO> responseList = new ArrayList<>();

        for (Child child : parent.getChildList()) {
            responseList.add(new ChildResponseDTO(child));
        }

        return responseList;
    }
}
