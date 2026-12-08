package be.sos.repository;

import be.sos.enumeration.Language;
import be.sos.parser.SandwichRecordParser;
import be.sos.record.SandwichRecord;

import java.nio.file.Path;

public class SandwichFileRepository
        extends AbstractFileRepository<SandwichRecord, Integer>
        implements SandwichRepository {

    private static final String HEADER = "id;names;typeSandwich;price;cruditiesOptionAvailable;ingredients";

    private static final SandwichRecordParser parser = new SandwichRecordParser();

    public SandwichFileRepository(Path path) {
        super(path, HEADER, parser,0);
    }

    @Override
    protected Integer incrementId(Integer id) {
        return id + 1;
    }

    @Override
    protected String getRepositoryName() {
        return "Sandwich";
    }

    // getAll(), find(), add(), delete() already define in super class

    @Override
    public SandwichRecord update(SandwichRecord elt) {
        if(elt.getId() == null) throw new NullPointerException("Update SandwichRecord error : the id cannot be null");
        SandwichRecord sandwichToUpdate = findById(elt.getId()).orElseThrow(() -> new IllegalArgumentException("Update SandwichRecord error : SandwichRecord with id " + elt.getId() + " not found"));

        for(Language lang : Language.values())
            if(elements.stream().anyMatch(i -> !i.getId().equals(elt.getId()) && i.getName(lang).equals(elt.getName(lang)))) throw new IllegalArgumentException("Update SandwichRecord error : SandwichRecord name " + lang.getLabel() + " already exists be unique");

        sandwichToUpdate.setTypeSandwichId(elt.getTypeSandwichId());
        if (elt.getNames() != null) {
            sandwichToUpdate.getNames().putAll(elt.getNames());
        }
        sandwichToUpdate.setCruditiesOptionAvailable(elt.isCruditiesOptionAvailable());
        sandwichToUpdate.setPrice(elt.getPrice());
        sandwichToUpdate.setIngredients(elt.getIngredients());
        writeAllFile();
        return sandwichToUpdate;
    }

}