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
    private Taxable taxable;

    @Autowired
    public DeveloperController(Taxable taxable) {
        this.taxable = taxable;
    }

    @PostConstruct
    public void init() {
        this.developers = new HashMap<>();
    }

    @GetMapping
    public List<Developer> getAll() {
        return new ArrayList<>(developers.values());
    }

    @GetMapping("/{id}")
    public Developer getById(@PathVariable int id) {
        return developers.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Developer add(@RequestBody Developer developer) {
        Developer created = createWithTax(developer);
        developers.put(created.getId(), created);
        return created;
    }

    @PutMapping("/{id}")
    public Developer update(@PathVariable int id, @RequestBody Developer developer) {
        Developer updated = new Developer(id, developer.getName(), developer.getSalary(), developer.getExperience());
        developers.put(id, updated);
        return updated;
    }

    @DeleteMapping("/{id}")
    public Developer delete(@PathVariable int id) {
        return developers.remove(id);
    }

    private Developer createWithTax(Developer developer) {
        int id = developer.getId();
        String name = developer.getName();
        double salary = developer.getSalary();

        if (developer.getExperience() == Experience.JUNIOR) {
            return new JuniorDeveloper(id, name, salary - salary * taxable.getSimpleTaxRate() / 100);
        } else if (developer.getExperience() == Experience.MID) {
            return new MidDeveloper(id, name, salary - salary * taxable.getMiddleTaxRate() / 100);
        } else if (developer.getExperience() == Experience.SENIOR) {
            return new SeniorDeveloper(id, name, salary - salary * taxable.getUpperTaxRate() / 100);
        }
        return developer;
    }
}