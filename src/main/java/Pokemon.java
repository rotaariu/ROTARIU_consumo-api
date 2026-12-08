import java.util.List;

public record Pokemon(int id, String name, List<Type> types) {

    public String type1() {
        if(types != null && !types.isEmpty()) {
            return types.get(0).type().name();
        } else {
            return null;
        }
    }

    public String type2() {
        if(types != null && types.size()>1) {
            return types.get(1).type().name();
        } else {
            return null;
        }
    }

    public String formattedTypes() {
        String t1 = type1();
        String t2 = type2();

        if(t1==null) return "sconosciuto";

        if(t2==null || t2.isBlank()) {
            return t1;
        } else {
            return t1 + " / " + t2;
        }
    }

    @Override
    public String toString() {
        return "ID: %d\nNome: %s\nTipo: %s".formatted(id,name,formattedTypes());
    }
}
