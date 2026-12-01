package br.edu.ifrs.petbemestar.web;

import java.text.ParseException;
import java.util.Locale;

import org.springframework.format.Formatter;
import org.springframework.stereotype.Component;

import br.edu.ifrs.petbemestar.dominio.Animal;
import br.edu.ifrs.petbemestar.service.AnimalService;

@Component
public class AnimalFormatter implements Formatter<Animal> {

    private final AnimalService animalService;

    public AnimalFormatter(AnimalService animalService) {
        this.animalService = animalService;
    }

    @Override
    public Animal parse(String text, Locale locale) throws ParseException {
        if (text == null || text.isBlank()) {
            return null;
        }
        Long id = Long.valueOf(text);
        return animalService.buscarPorId(id);
    }

    @Override
    public String print(Animal animal, Locale locale) {
        return (animal != null && animal.getId() != null) ? animal.getId().toString() : "";
    }
}