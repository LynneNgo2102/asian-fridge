package com.fridgefeast.backend.repository;

import java.util.List;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class SubstituteRepository {

    public record SubtituteRow(String ingredient, String substitue, String note) {}

    private final JdbcClient jdbc;

    public SubstituteRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public List<SubtituteRow> findAll() {
        return jdbc.sql("""
                SELECT i.name AS ingredient, s.name AS substitute, x.note AS note
                FROM ingredient_substitute x
                JOIN ingredient i ON i.id = x.ingredient_id
                JOIN ingredient s ON s.id = x.substitute_id
                ORDER BY i.name, s.name
                """)
                .query(SubtituteRow.class)
                .list();
    }
}
