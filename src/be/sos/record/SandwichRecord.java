package be.sos.record;

import be.sos.enumeration.Language;
import be.sos.model.Ingredient;
import be.sos.model.Sandwich;
import be.sos.model.TypeSandwich;
import be.sos.repository.Identifiable;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class SandwichRecord  implements Identifiable<Integer> {
    private Integer id;
    private Map<Language, String> names;
    private Integer typeSandwichId;
    private double price;
    private boolean cruditiesOptionAvailable;
    private List<Ingredient> ingredients;

    public SandwichRecord (Integer id, Map<Language, String> names, int typeSandwichId, double price, boolean cruditiesOptionAvailable, List<Ingredient> ingredients) {
        this.id = id;
        this.names = names;
        this.typeSandwichId = typeSandwichId;
        this.price = price;
        this.cruditiesOptionAvailable = cruditiesOptionAvailable;
        this.ingredients = ingredients;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName(Language language) {
        return names.get(language);
    }

    public void setName(Language language, String name) {
        this.names.put(language, name.replace(",", " ").replace(";", " ").replace("/", " "));
    }

    public Integer getTypeSandwichId() {
        return typeSandwichId;
    }

    public void setTypeSandwichId(Integer typeSandwichId) {
        this.typeSandwichId = typeSandwichId;
    }

    public double getPrice() {
        return price;
    }

    public Map<Language, String> getNames() {
        return names;
    }

    public void setNames(Map<Language, String> names) {
        this.names.clear();
        if (names != null) {
            names.forEach(this::setName);
        }
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isCruditiesOptionAvailable() {
        return cruditiesOptionAvailable;
    }

    public void setCruditiesOptionAvailable(boolean cruditiesOptionAvailable) {
        this.cruditiesOptionAvailable = cruditiesOptionAvailable;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public void setIngredients(List<Ingredient> ingredients) {
        this.ingredients = ingredients;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof SandwichRecord sandwich)) return false;
        return Objects.equals(names, sandwich.names);
    }

    @Override
    public int hashCode() {
        return Objects.hash(names);
    }

    @Override
    public String toString() {
        return "SandwichRecord{" +
                "id=" + id +
                ", names=" + names +
                ", typeSandwichId=" + typeSandwichId +
                ", price=" + price +
                ", cruditiesOptionAvailable=" + cruditiesOptionAvailable +
                ", ingredients=" + ingredients +
                '}';
    }
}
