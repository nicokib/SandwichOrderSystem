package be.sos.service;

import be.sos.model.Sandwich;
import be.sos.model.TypeSandwich;
import be.sos.repository.TypeSandwichRepository;

import java.util.List;
import java.util.Optional;

public class TypeSandwichService {

    private final TypeSandwichRepository typeSandwichRepository;

    public TypeSandwichService(TypeSandwichRepository typeSandwichRepository) {
        this.typeSandwichRepository = typeSandwichRepository;
    }

    public List<TypeSandwich> getAllTypeSandwiches() {
        return typeSandwichRepository.findAll();
    }

    public Optional<TypeSandwich> getTypeSandwichById(Integer id) {
        return typeSandwichRepository.findById(id);
    }

    public TypeSandwich addTypeSandwich(TypeSandwich newTypeSandwich) {
        return typeSandwichRepository.add(newTypeSandwich);
    }

    public TypeSandwich addTypeSandwichWithId(TypeSandwich newTypeSandwich) {
        return typeSandwichRepository.addWithId(newTypeSandwich);
    }

    public TypeSandwich updateTypeSandwich(TypeSandwich typeSandwich) {
        return typeSandwichRepository.update(typeSandwich);
    }

    public void deleteTypeSandwich(TypeSandwich typeSandwich) {
        typeSandwichRepository.delete(typeSandwich.getId());
    }

    public void clearAllTypeSandwiches() {
        typeSandwichRepository.clearAll();
    }


    public String getHeaderFile() {
        return typeSandwichRepository.getHeaderFile();
    }
}
