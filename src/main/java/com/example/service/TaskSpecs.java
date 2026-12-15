package com.example.service;

import com.example.entity.Task;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public final class TaskSpecs {

    private TaskSpecs() {}

    public static Specification<Task> search(Long userId, String q, String category,
                                             LocalDate from, LocalDate to) {
        return (root, query, cb) -> {
            List<Predicate> p = new ArrayList<>();

            // always: only this user's tasks
            p.add(cb.equal(root.get("user").get("id"), userId));

            if (q != null && !q.isBlank()) {
                String like = "%" + escape(q.trim().toLowerCase()) + "%";
                p.add(cb.or(
                        cb.like(cb.lower(root.get("title")), like, '\\'),
                        cb.like(cb.lower(root.get("description")), like, '\\')));
            }
            if (category != null && !category.isBlank()) {
                p.add(cb.equal(cb.lower(root.get("category")), category.trim().toLowerCase()));
            }
            if (from != null) {
                p.add(cb.greaterThanOrEqualTo(root.get("taskDetails").get("startDate"), from));
            }
            if (to != null) {
                p.add(cb.lessThanOrEqualTo(root.get("taskDetails").get("startDate"), to));
            }
            return cb.and(p.toArray(new Predicate[0]));
        };
    }

    // so a user typing % or _ searches for those characters, not wildcards
    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}