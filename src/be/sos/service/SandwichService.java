package be.sos.service;

import be.sos.mapper.SandwichMapper;
import be.sos.model.Sandwich;
import be.sos.model.TypeSandwich;
import be.sos.record.SandwichRecord;
import be.sos.repository.SandwichRepository;
import be.sos.repository.TypeSandwichRepository;
import be.sos.utils.I18n;
import be.sos.utils.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class SandwichService {

    private final SandwichRepository sandwichRepository;
    private final TypeSandwichRepository typeSandwichRepository;
    private final SandwichMapper sandwichMapper = new SandwichMapper();

    public SandwichService(SandwichRepository sandwichRepository,
                           TypeSandwichRepository typeSandwichRepository) {
        this.sandwichRepository = sandwichRepository;
        this.typeSandwichRepository = typeSandwichRepository;
    }

    public List<Sandwich> getAllSandwiches() {
        return sandwichRepository.findAll().stream()
                .map(this::convertToModel)
                .collect(Collectors.toList());
    }

    public Optional<Sandwich> getSandwichById(Integer id) {
        return sandwichRepository.findById(id)
                .map(this::convertToModel);
    }

    public Sandwich addSandwich(Sandwich sandwich) {
        // Conversion en Record pour la sauvegarde
        SandwichRecord recordToSave = sandwichMapper.toRecord(sandwich);
        SandwichRecord savedRecord = sandwichRepository.add(recordToSave);

        return convertToModel(savedRecord);
    }

    public Sandwich addSandwichWithId(Sandwich newSandwich) {
        SandwichRecord recordToSave = sandwichMapper.toRecord(newSandwich);
        SandwichRecord savedRecord = sandwichRepository.addWithId(recordToSave);

        return convertToModel(savedRecord);
    }

    public Sandwich updateSandwich(Sandwich sandwich) {
        SandwichRecord recordToUpdate = sandwichMapper.toRecord(sandwich);
        SandwichRecord updatedRecord = sandwichRepository.update(recordToUpdate);

        return convertToModel(updatedRecord);
    }

    public void deleteSandwich(Sandwich sandwich) {
        SandwichRecord recordToUpdate = sandwichMapper.toRecord(sandwich);
        sandwichRepository.delete(recordToUpdate.getId());
    }

    public void clearAllSandwiches() {
        sandwichRepository.clearAll();
    }

    private Sandwich convertToModel(SandwichRecord record) {
        TypeSandwich type = typeSandwichRepository.findById(record.getTypeSandwichId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "TypeSandwich introuvable pour l'ID : " + record.getTypeSandwichId()));

        return sandwichMapper.toModel(record, type);
    }

    public String getHeaderFile() {
        return sandwichRepository.getHeaderFile();
    }
}