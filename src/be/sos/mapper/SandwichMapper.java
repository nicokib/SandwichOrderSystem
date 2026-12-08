package be.sos.mapper;

import be.sos.model.Ingredient;
import be.sos.model.Sandwich;
import be.sos.model.TypeSandwich;
import be.sos.record.SandwichRecord; // À adapter selon votre package

import java.util.ArrayList;
import java.util.List;

public class SandwichMapper {

    // SandwichRecord -> Sandwich (lecture depuis le repository / fichier)
    public Sandwich toModel(SandwichRecord record, TypeSandwich typeSandwich) {
        if (record == null) {
            return null;
        }

        List<Ingredient> ingredients = record.getIngredients() == null
                ? new ArrayList<>()
                : new ArrayList<>(record.getIngredients());

        return new Sandwich(
                record.getId(),
                record.getNames(),
                typeSandwich,
                record.getPrice(),
                record.isCruditiesOptionAvailable(),
                ingredients
        );
    }

    // Sandwich -> SandwichRecord (écriture vers le repository / fichier)
    public SandwichRecord toRecord(Sandwich sandwich) {
        if (sandwich == null) {
            return null;
        }

        Integer typeSandwichId = sandwich.getTypeSandwich() != null
                ? sandwich.getTypeSandwich().getId()
                : null;

        List<Ingredient> ingredients = sandwich.getIngredients() == null
                ? new ArrayList<>()
                : new ArrayList<>(sandwich.getIngredients());

        return new SandwichRecord(
                sandwich.getId(),
                sandwich.getNames(),
                typeSandwichId,
                sandwich.getPrice(),
                sandwich.isCruditiesOptionAvailable(),
                ingredients
        );
    }
}