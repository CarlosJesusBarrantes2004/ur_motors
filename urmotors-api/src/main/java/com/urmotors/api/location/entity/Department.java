package com.urmotors.api.location.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "departments")
@Getter
@Setter
@NoArgsConstructor
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @OneToMany(
            mappedBy = "department",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    private List<Province> provinces = new ArrayList<>();

    public void addProvince(Province province) {
        provinces.add(province);
        province.setDepartment(this);
    }

    public void removeProvince(Province province) {
        provinces.remove(province);
        province.setDepartment(null);
    }
}
