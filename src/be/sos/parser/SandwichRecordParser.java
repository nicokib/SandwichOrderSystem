package be.sos.parser;

import be.sos.enumeration.Language;
import be.sos.model.Ingredient;
import be.sos.record.SandwichRecord;

import java.util.*;

public class SandwichRecordParser implements Parser<SandwichRecord> {
    // csv format : id;names;typeSandwich;price;cruditiesOptionAvailable;ingredients

    private final NamesParser namesParser = new NamesParser();

    public List<Ingredient> parseIngredients(String input) {
        List<Ingredient> ingredients = new ArrayList<>();
        if (input == null || input.isBlank()) return ingredients;

        Language[] langues = Language.values(); // Prend l'ordre exact de l'enum

        for (String item : input.split(",")) {
            Map<Language, String> names = namesParser.parse(item);
            ingredients.add(new Ingredient(names));
        }
        return ingredients;
    }


    @Override
    public SandwichRecord parse(String line)  {
        int idxCol = 0;
        String [] parts = line.split(";", -1);

        if (parts.length < 6) {
            throw new IllegalArgumentException("Format de ligne invalide pour Sandwich : " + line);
        }

        Integer id = Integer.parseInt(parts[idxCol++].trim());

        Map<Language, String> names = namesParser.parse(parts[idxCol++].trim());

        int typeSandwichId = Integer.parseInt(parts[idxCol++].trim());
        double price = Double.parseDouble(parts[idxCol++].trim());
        boolean cruditiesOptionAvailable = Boolean.parseBoolean(parts[idxCol++].trim());
        List<Ingredient> ingredients = null;
        String lstIngredients = parts[idxCol++].trim();
        if (!lstIngredients.isEmpty()) {
            ingredients = parseIngredients(lstIngredients);
        }
        return new SandwichRecord(id, names, typeSandwichId, price, cruditiesOptionAvailable, ingredients);
    }

    @Override
    public String format(SandwichRecord s) {
        StringJoiner sj = new StringJoiner(";");

        sj.add(String.valueOf(s.getId()));

        sj.add(namesParser.format(s.getNames()));
        sj.add(String.valueOf(s.getTypeSandwichId()));
        sj.add(String.valueOf(s.getPrice()));
        sj.add(String.valueOf(s.isCruditiesOptionAvailable()));

        String ingredientsList;
        if(s.getIngredients() != null) {
            StringJoiner sjIngredients = new StringJoiner(",");

            for(Ingredient ingredient : s.getIngredients()) {
                sjIngredients.add(namesParser.format(ingredient.getNames()));
            }
            ingredientsList = sjIngredients.toString();
        }
        else ingredientsList = "";
        sj.add(ingredientsList);

        return sj.toString();
    }
}
