import java.io.IOException;
import java.util.Optional;

import static java.lang.IO.println;
import static java.lang.IO.readln;

void main() throws InterruptedException {
    API api = new API();
    PokemonDatabase db = new PokemonDatabase();

    while (true) {
        String query = readln("\nInserire nome o ID Pokemon (o 'esci'): ");
        if (query == null || query.isBlank()) {
            continue;
        }
        if (query.trim().equalsIgnoreCase("esci")) {
            break;
        }

        try {
            Optional<Pokemon> cached = db.find(query);
            if (cached.isPresent()) {
                println("[Da cache SQLite]");
                println(cached.get());
                continue;
            }

            Pokemon pokemon = api.getPokemon(query);
            db.save(pokemon);
            println("[Da PokéAPI - salvato in SQLite]");
            println(pokemon);
        } catch (IOException | InterruptedException e) {
            System.err.println(e.getMessage());
            Thread.sleep(50);
        }
    }
}