package com.lyndsey.littlecreatures.little_creatures_backend.repository;

import com.lyndsey.littlecreatures.little_creatures_backend.model.Child;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ChildRepository extends JpaRepository<Child, Integer> {
    // Finds a child only if it belongs to this parent
    Optional<Child> findByChildIdAndParentParentId(int childId, int parentId);
}
