package com.lyndsey.littlecreatures.little_creatures_backend.service;

import com.lyndsey.littlecreatures.little_creatures_backend.exceptions.NotLoggedInException;
import com.lyndsey.littlecreatures.little_creatures_backend.model.Parent;
import com.lyndsey.littlecreatures.little_creatures_backend.repository.ParentRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

// Answers "who is logged in?" in one place, so every controller asks the same way
@Service
public class CurrentParentService {

    private static final String PARENT_ID = "parentId";

    @Autowired
    private ParentRepository parentRepository;

    public void logIn(HttpSession session, Parent parent) {
        session.setAttribute(PARENT_ID, parent.getParentId());
    }

    // Returns the logged-in parent, or stops the request with a 401
    public Parent requireLoggedIn(HttpSession session) {
        Integer parentId = (Integer) session.getAttribute(PARENT_ID);
        if (parentId == null) {
            throw new NotLoggedInException("Not logged in");
        }
        return parentRepository.findById(parentId)
                .orElseThrow(() -> new NotLoggedInException("Not logged in"));
    }
}
