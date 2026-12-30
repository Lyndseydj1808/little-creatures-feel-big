package com.lyndsey.littlecreatures.little_creatures_backend.controller;

import com.lyndsey.littlecreatures.little_creatures_backend.DTO.ChildRequestDTO;
import com.lyndsey.littlecreatures.little_creatures_backend.DTO.ChildResponseDTO;
import com.lyndsey.littlecreatures.little_creatures_backend.exceptions.ChildNotFoundException;
import com.lyndsey.littlecreatures.little_creatures_backend.model.Child;
import com.lyndsey.littlecreatures.little_creatures_backend.model.Parent;
import com.lyndsey.littlecreatures.little_creatures_backend.repository.ChildRepository;
import com.lyndsey.littlecreatures.little_creatures_backend.service.CurrentParentService;
import com.lyndsey.littlecreatures.little_creatures_backend.service.PinGuardService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("child")
public class ChildController {

    @Autowired
    private ChildRepository childRepository;

    @Autowired
    private CurrentParentService currentParent;

    @Autowired
    private PinGuardService pinGuard;

    // Every endpoint here must use this: logged in, PIN entered, and the child belongs to this parent.
    // Someone else's child gives the same 404 as a child that doesn't exist, so ids can't be probed.
    private Child requireOwnChild(int childId, HttpSession session) {
        Parent parent = currentParent.requireLoggedIn(session);
        pinGuard.requireUnlocked(session);
        return childRepository.findByChildIdAndParentParentId(childId, parent.getParentId())
                .orElseThrow(() -> new ChildNotFoundException("Child not found"));
    }

    @PutMapping("{childId}")
    public ChildResponseDTO updateChild(@PathVariable int childId, @Valid @RequestBody ChildRequestDTO dto, HttpSession session) {
        Child existingChild = requireOwnChild(childId, session);

        existingChild.setName(dto.getName());
        existingChild.setAge(dto.getAge());
        existingChild.setCreatureChoice(dto.getCreatureChoice());
        // The edit form doesn't send stars, so only change them when a number was actually sent
        if (dto.getStarCount() != null) {
            existingChild.setStarCount(dto.getStarCount());
        }

        return new ChildResponseDTO(childRepository.save(existingChild));
    }

    @DeleteMapping("{childId}")
    public void deleteChild(@PathVariable int childId, HttpSession session) {
        childRepository.delete(requireOwnChild(childId, session));
    }
}
