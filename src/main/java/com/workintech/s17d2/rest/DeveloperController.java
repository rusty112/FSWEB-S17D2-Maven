package com.workintech.s17d2.rest;

import com.workintech.s17d2.model.*;
import com.workintech.s17d2.tax.Taxable;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/developers")
public class DeveloperController {
    public Map<Integer, Developer> developers;
    private final Taxable taxable;

    @Autowired
    public DeveloperController(Taxable taxable) {
        this.taxable = taxable;
    }

    @PostConstruct
    public void init() {
        developers = new HashMap<>();
    }

    @GetMapping
    public List<Developer> getDevelopers() {
        return new ArrayList<>(developers.values());
    }

    @GetMapping("/{id}")
    public Developer getDeveloper(@PathVariable int id) {
        return developers.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Developer addDeveloper(@RequestBody Developer developer) {
        Developer created = createDeveloper(developer);
        developers.put(created.getId(), created);
        return created;
    }

    @PutMapping("/{id}")
    public Developer updateDeveloper(@PathVariable int id, @RequestBody Developer developer) {
        Developer updated = new Developer(id, developer.getName(), developer.getSalary(), developer.getExperience());
        developers.put(id, updated);
        return updated;
    }

    @DeleteMapping("/{id}")
    public Developer deleteDeveloper(@PathVariable int id) {
        return developers.remove(id);
    }

    private Developer createDeveloper(Developer developer) {
        int id = developer.getId();
        String name = developer.getName();
        double salary = developer.getSalary();
        return switch (developer.getExperience()) {
            case JUNIOR -> new JuniorDeveloper(id, name, netSalary(salary, taxable.getSimpleTaxRate()));
            case MID -> new MidDeveloper(id, name, netSalary(salary, taxable.getMiddleTaxRate()));
            case SENIOR -> new SeniorDeveloper(id, name, netSalary(salary, taxable.getUpperTaxRate()));
        };
    }

    // Vergi oranları yüzde olarak tutuluyor (15 -> %15)
    private double netSalary(double salary, double taxRate) {
        return salary - salary * taxRate / 100;
    }
}
