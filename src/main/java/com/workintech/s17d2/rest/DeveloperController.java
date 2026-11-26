package com.workintech.s17d2.rest;

import com.workintech.s17d2.model.Developer;
import com.workintech.s17d2.model.JuniorDeveloper;
import com.workintech.s17d2.model.MidDeveloper;
import com.workintech.s17d2.model.SeniorDeveloper;
import com.workintech.s17d2.tax.Taxable;
import jakarta.annotation.PostConstruct;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/developers")
public class DeveloperController {
    private final Taxable taxable;
    public Map<Integer, Developer> developers;

    public DeveloperController(Taxable taxable) {
        this.taxable = taxable;
    }

    @PostConstruct
    public void init() {
        developers = new HashMap<>();
    }
    private Developer createDeveloper(Developer developer) {
        Developer newDeveloper;
        double taxRate;
        double salary;
        switch (developer.getExperience()) {
            case JUNIOR:
                taxRate = taxable.getSimpleTaxRate();
                salary = developer.getSalary() - (developer.getSalary() * taxRate / 100);
                newDeveloper = new JuniorDeveloper(developer.getId(), developer.getName(), salary);
                break;
            case MID:
                taxRate = taxable.getMiddleTaxRate();
                salary = developer.getSalary() - (developer.getSalary() * taxRate / 100);
                newDeveloper = new MidDeveloper(developer.getId(), developer.getName(), salary);
                break;
            case SENIOR:
                taxRate = taxable.getUpperTaxRate();
                salary = developer.getSalary() - (developer.getSalary() * taxRate / 100);
                newDeveloper = new SeniorDeveloper(developer.getId(), developer.getName(), salary);
                break;
            default:
                throw new IllegalArgumentException("Invalid experience");
        }
        return newDeveloper;
    }

    @GetMapping
    public List<Developer> getAllDevelopers() {
        return new ArrayList<>(developers.values());
    }

    @GetMapping("/{id}")
    public Developer getDeveloperById(@PathVariable int id) {
        return developers.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Developer addDeveloper(@RequestBody Developer developer) {
        Developer newDeveloper= createDeveloper(developer);
        developers.put(newDeveloper.getId(),newDeveloper);
        return newDeveloper;
    }
    @PutMapping("/{id}")
    public Developer updateDeveloper(@PathVariable int id, @RequestBody Developer developer){
        if(!developers.containsKey(id)){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Developer not found");
        }
        developer.setId(id);
        Developer newDeveloper = createDeveloper(developer);
        developers.put(id,newDeveloper);
        return newDeveloper;
    }
    @DeleteMapping("/{id}")
    public Developer deleteDeveloper(@PathVariable int id){
        if(!developers.containsKey(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Developer not found");
        }
        return developers.remove(id);
    }
}
