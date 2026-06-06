package com.digitalsociety.visitor.repository;

import com.digitalsociety.visitor.dto.request.VisitorSearchRequest;
import com.digitalsociety.visitor.entity.Visitor;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class VisitorSpecification {

    private VisitorSpecification() {}

    public static Specification<Visitor> withFilters(VisitorSearchRequest req) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // societyId
            if (req.getSocietyId() != null) {
                predicates.add(cb.equal(root.get("societyId"), req.getSocietyId()));
            }

            // flatId
            if (req.getFlatId() != null) {
                predicates.add(cb.equal(root.get("visitingFlatId"), req.getFlatId()));
            }

            // status
            if (req.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), req.getStatus()));
            }

            // visitType
            if (req.getVisitType() != null) {
                predicates.add(cb.equal(root.get("visitType"), req.getVisitType()));
            }

            // phoneNumber
            if (StringUtils.hasText(req.getPhoneNumber())) {
                predicates.add(cb.equal(root.get("phoneNumber"), req.getPhoneNumber()));
            }

            // visitorName — searches in firstName OR lastName (case-insensitive)
            if (StringUtils.hasText(req.getVisitorName())) {
                String pattern = "%" + req.getVisitorName().toLowerCase() + "%";
                Predicate firstNameMatch = cb.like(
                        cb.lower(root.get("firstName")), pattern);
                Predicate lastNameMatch  = cb.like(
                        cb.lower(root.get("lastName")), pattern);
                predicates.add(cb.or(firstNameMatch, lastNameMatch));
            }

            // dateFrom — createdAt >= dateFrom
            if (req.getDateFrom() != null) {
                predicates.add(cb.greaterThanOrEqualTo(
                        root.get("createdAt"), req.getDateFrom()));
            }

            // dateTo — createdAt <= dateTo
            if (req.getDateTo() != null) {
                predicates.add(cb.lessThanOrEqualTo(
                        root.get("createdAt"), req.getDateTo()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}