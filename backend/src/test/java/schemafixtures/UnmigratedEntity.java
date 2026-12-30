package schemafixtures;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** An entity whose table no migration creates. Outside com.budgevity, so no other test scans it. */
@Entity
@Table(name = "unmigrated_entity")
public class UnmigratedEntity {

    @Id
    private Long id;
}
